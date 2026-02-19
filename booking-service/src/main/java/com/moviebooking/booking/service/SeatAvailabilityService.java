package com.moviebooking.booking.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviebooking.booking.dto.SeatStatusDto;
import com.moviebooking.booking.entity.ShowSeat;
import com.moviebooking.booking.repository.BookingRepository;
import com.moviebooking.booking.repository.ShowRepository;
import com.moviebooking.booking.repository.ShowSeatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Seat availability with Redis cache (2-3 sec TTL).
 * Invalidate on lock/confirm/release for concert-scale polling.
 */
@Service
public class SeatAvailabilityService {

    private static final String CACHE_KEY_PREFIX = "seats:availability:";
    private static final String STATUS_AVAILABLE = "AVAILABLE";
    private static final String STATUS_LOCKED = "LOCKED";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final Logger log = LoggerFactory.getLogger(SeatAvailabilityService.class);

    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${booking.availability-cache-ttl-seconds:3}")
    private int cacheTtlSeconds;

    public SeatAvailabilityService(ShowSeatRepository showSeatRepository,
                                  BookingRepository bookingRepository,
                                  ShowRepository showRepository,
                                  StringRedisTemplate redisTemplate) {
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.showRepository = showRepository;
        this.redisTemplate = redisTemplate;
    }

    public List<SeatStatusDto> getSeatAvailability(UUID showId) {
        if (!showRepository.existsById(showId)) {
            return Collections.emptyList();
        }

        String cacheKey = CACHE_KEY_PREFIX + showId;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, new TypeReference<>() {});
            } catch (Exception e) {
                log.debug("Cache parse error, recomputing: {}", e.getMessage());
            }
        }

        List<SeatStatusDto> result = computeAvailability(showId);
        try {
            String json = objectMapper.writeValueAsString(result);
            redisTemplate.opsForValue().set(cacheKey, json, Duration.ofSeconds(cacheTtlSeconds));
        } catch (Exception e) {
            log.warn("Failed to cache availability: {}", e.getMessage());
        }
        return result;
    }

    public void invalidateCache(UUID showId) {
        String cacheKey = CACHE_KEY_PREFIX + showId;
        redisTemplate.delete(cacheKey);
        log.debug("Invalidated availability cache for show {}", showId);
    }

    private List<SeatStatusDto> computeAvailability(UUID showId) {
        List<ShowSeat> allSeats = showSeatRepository.findByShowId(showId);
        Set<String> lockedSeats = new HashSet<>();
        Set<String> confirmedSeats = new HashSet<>();

        List<com.moviebooking.booking.entity.Booking> activeBookings = bookingRepository
                .findByShowIdAndStatusIn(showId, List.of(STATUS_LOCKED, STATUS_CONFIRMED));

        for (var b : activeBookings) {
            List<String> seatIds = Arrays.asList(b.getSeatIds().split(","));
            if (STATUS_LOCKED.equals(b.getStatus())) {
                lockedSeats.addAll(seatIds);
            } else {
                confirmedSeats.addAll(seatIds);
            }
        }

        return allSeats.stream()
                .map(s -> {
                    String status;
                    if (confirmedSeats.contains(s.getSeatId())) {
                        status = STATUS_CONFIRMED;
                    } else if (lockedSeats.contains(s.getSeatId())) {
                        status = STATUS_LOCKED;
                    } else {
                        status = STATUS_AVAILABLE;
                    }
                    return new SeatStatusDto(s.getSeatId(), status);
                })
                .collect(Collectors.toList());
    }
}
