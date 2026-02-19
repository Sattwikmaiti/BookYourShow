package com.moviebooking.booking.dto;

import java.util.List;

public class LockRequest {
    private String showId;
    private List<String> seatIds;
    private String userId;

    public LockRequest() {}
    public LockRequest(String showId, List<String> seatIds, String userId) {
        this.showId = showId;
        this.seatIds = seatIds;
        this.userId = userId;
    }
    public String getShowId() { return showId; }
    public void setShowId(String showId) { this.showId = showId; }
    public List<String> getSeatIds() { return seatIds; }
    public void setSeatIds(List<String> seatIds) { this.seatIds = seatIds; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
