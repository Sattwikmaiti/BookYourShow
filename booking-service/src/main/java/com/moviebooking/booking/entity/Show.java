package com.moviebooking.booking.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shows")
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "movie_name", nullable = false)
    private String movieName;
    @Column(name = "show_time", nullable = false)
    private Instant showTime;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getMovieName() { return movieName; }
    public void setMovieName(String movieName) { this.movieName = movieName; }
    public Instant getShowTime() { return showTime; }
    public void setShowTime(Instant showTime) { this.showTime = showTime; }
}
