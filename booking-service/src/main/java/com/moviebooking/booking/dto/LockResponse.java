package com.moviebooking.booking.dto;

public class LockResponse {
    private boolean success;
    private String lockId;
    private String message;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getLockId() { return lockId; }
    public void setLockId(String lockId) { this.lockId = lockId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
