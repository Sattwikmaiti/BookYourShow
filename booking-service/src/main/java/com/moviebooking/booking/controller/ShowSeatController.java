package com.moviebooking.booking.controller;

import com.moviebooking.booking.dto.SeatStatusDto;
import com.moviebooking.booking.entity.ShowSeat;
import com.moviebooking.booking.repository.ShowSeatRepository;
import com.moviebooking.booking.repository.ShowRepository;
import com.moviebooking.booking.service.SeatAvailabilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/shows/{showId}/seats")
public class ShowSeatController {

    private final ShowSeatRepository showSeatRepository;
    private final ShowRepository showRepository;
    private final SeatAvailabilityService seatAvailabilityService;

    public ShowSeatController(ShowSeatRepository showSeatRepository,
                              ShowRepository showRepository,
                              SeatAvailabilityService seatAvailabilityService) {
        this.showSeatRepository = showSeatRepository;
        this.showRepository = showRepository;
        this.seatAvailabilityService = seatAvailabilityService;
    }

    @PostMapping
    public ResponseEntity<?> addSeats(@PathVariable UUID showId, @RequestBody List<String> seatIds) {
        if (!showRepository.existsById(showId)) {
            return ResponseEntity.notFound().build();
        }
        for (String seatId : seatIds) {
            if (showSeatRepository.existsByShowIdAndSeatId(showId, seatId)) continue;
            ShowSeat s = new ShowSeat();
            s.setShowId(showId);
            s.setSeatId(seatId);
            showSeatRepository.save(s);
        }
        return ResponseEntity.ok(showSeatRepository.findByShowId(showId));
    }

    @GetMapping
    public ResponseEntity<List<ShowSeat>> list(@PathVariable UUID showId) {
        return ResponseEntity.ok(showSeatRepository.findByShowId(showId));
    }

    /**
     * Seat availability with status (AVAILABLE, LOCKED, CONFIRMED).
     * Redis-cached (3 sec TTL), invalidated on lock/confirm/release.
     * Poll every 5s for concert-scale.
     */
    @GetMapping("/availability")
    public ResponseEntity<List<SeatStatusDto>> availability(@PathVariable UUID showId) {
        List<SeatStatusDto> seats = seatAvailabilityService.getSeatAvailability(showId);
        if (seats.isEmpty() && !showRepository.existsById(showId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(seats);
    }
}
