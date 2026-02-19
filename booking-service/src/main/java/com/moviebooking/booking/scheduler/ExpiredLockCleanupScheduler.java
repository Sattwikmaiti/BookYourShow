package com.moviebooking.booking.scheduler;

import com.moviebooking.booking.entity.Booking;
import com.moviebooking.booking.repository.BookingRepository;
import com.moviebooking.booking.service.SeatAvailabilityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Cleans up LOCKED bookings whose seat-lock TTL has expired.
 * Seat-lock Redis expires; our bookings table didn't - causing stale LOCKED in availability.
 */
@Component
public class ExpiredLockCleanupScheduler {

    private static final String STATUS_LOCKED = "LOCKED";
    private static final String STATUS_RELEASED = "RELEASED";
    private static final Logger log = LoggerFactory.getLogger(ExpiredLockCleanupScheduler.class);

    private final BookingRepository bookingRepository;
    private final SeatAvailabilityService seatAvailabilityService;

    @Value("${booking.lock-ttl-seconds:600}")
    private int lockTtlSeconds;

    public ExpiredLockCleanupScheduler(BookingRepository bookingRepository,
                                       SeatAvailabilityService seatAvailabilityService) {
        this.bookingRepository = bookingRepository;
        this.seatAvailabilityService = seatAvailabilityService;
    }

    @Scheduled(fixedRateString = "${booking.lock-cleanup-interval-ms:60000}")
    @Transactional
    public void releaseExpiredLocks() {
        Instant cutoff = Instant.now().minusSeconds(lockTtlSeconds);
        List<Booking> expired = bookingRepository.findByStatusAndCreatedAtBefore(STATUS_LOCKED, cutoff);
        if (expired.isEmpty()) return;

        Set<UUID> affectedShows = new HashSet<>();
        for (Booking b : expired) {
            b.setStatus(STATUS_RELEASED);
            bookingRepository.save(b);
            affectedShows.add(b.getShowId());
        }
        for (UUID showId : affectedShows) {
            seatAvailabilityService.invalidateCache(showId);
        }
        log.info("Released {} expired LOCKED bookings (older than {}s)", expired.size(), lockTtlSeconds);
    }
}
