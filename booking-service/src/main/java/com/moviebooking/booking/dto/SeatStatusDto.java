package com.moviebooking.booking.dto;

public class SeatStatusDto {

    private String seatId;
    private String status; // AVAILABLE, LOCKED, CONFIRMED

    public SeatStatusDto() {
    }

    public SeatStatusDto(String seatId, String status) {
        this.seatId = seatId;
        this.status = status;
    }

    public String getSeatId() {
        return seatId;
    }

    public void setSeatId(String seatId) {
        this.seatId = seatId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
