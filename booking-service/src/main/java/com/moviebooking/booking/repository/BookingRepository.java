package com.moviebooking.booking.repository;

import com.moviebooking.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    Optional<Booking> findByLockId(String lockId);

    Optional<Booking> findByUserIdAndShowIdAndSeatIdsAndStatus(UUID userId, UUID showId, String seatIds, String status);

    List<Booking> findByUserId(UUID userId);

    List<Booking> findByShowId(UUID showId);

    List<Booking> findByShowIdAndStatus(UUID showId, String status);

    List<Booking> findByShowIdAndStatusIn(UUID showId, Collection<String> statuses);

    List<Booking> findByStatusAndCreatedAtBefore(String status, Instant before);
}
