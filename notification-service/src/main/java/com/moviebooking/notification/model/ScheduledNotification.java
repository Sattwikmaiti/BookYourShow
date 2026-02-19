package com.moviebooking.notification.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "scheduled_notifications")
public class ScheduledNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String bookingId;
    private String userId;
    private String movieName;
    private Instant showTime;
    private Instant notifyAt;
    private boolean sent;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getMovieName() { return movieName; }
    public void setMovieName(String movieName) { this.movieName = movieName; }
    public Instant getShowTime() { return showTime; }
    public void setShowTime(Instant showTime) { this.showTime = showTime; }
    public Instant getNotifyAt() { return notifyAt; }
    public void setNotifyAt(Instant notifyAt) { this.notifyAt = notifyAt; }
    public boolean isSent() { return sent; }
    public void setSent(boolean sent) { this.sent = sent; }
}
