package com.moviebooking.booking.controller;

import com.moviebooking.booking.dto.LockRequest;
import com.moviebooking.booking.dto.LockResponse;
import com.moviebooking.booking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/lock")
    public ResponseEntity<LockResponse> lock(@RequestBody LockRequest request) {
        if (request.getUserId() == null) request.setUserId("anonymous");
        return ResponseEntity.ok(bookingService.lockSeats(request));
    }

    @PostMapping("/confirm")
    public ResponseEntity<Void> confirm(@RequestBody Map<String, Object> body) {
        String lockId = (String) body.get("lockId");
        String showId = (String) body.get("showId");
        @SuppressWarnings("unchecked")
        List<String> seatIds = (List<String>) body.get("seatIds");
        String userId = body.containsKey("userId") ? (String) body.get("userId") : "anonymous";
        Object amt = body.get("amount");
        java.math.BigDecimal amount = amt != null ? new java.math.BigDecimal(amt.toString()) : new java.math.BigDecimal("500");
        bookingService.confirmBooking(lockId, showId, seatIds, userId, amount);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/release")
    public ResponseEntity<Void> release(@RequestBody Map<String, Object> body) {
        String showId = (String) body.get("showId");
        @SuppressWarnings("unchecked")
        List<String> seatIds = (List<String>) body.get("seatIds");
        String userId = body.containsKey("userId") ? (String) body.get("userId") : "anonymous";
        bookingService.releaseSeats(showId, seatIds, userId);
        return ResponseEntity.ok().build();
    }
}
