package com.moviebooking.booking.repository;

import com.moviebooking.booking.entity.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, UUID> {

    List<ShowSeat> findByShowId(UUID showId);

    boolean existsByShowIdAndSeatId(UUID showId, String seatId);
}
