package com.moviebooking.booking.service;

import com.moviebooking.booking.dto.LockRequest;
import com.moviebooking.booking.dto.LockResponse;

import java.util.List;

public interface BookingService {
    LockResponse lockSeats(LockRequest request);
    void confirmBooking(String lockId, String showId, List<String> seatIds, String userId, java.math.BigDecimal amount);
    void releaseSeats(String showId, List<String> seatIds, String userId);
}
