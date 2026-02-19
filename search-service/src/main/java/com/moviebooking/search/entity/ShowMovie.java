package com.moviebooking.search.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Read-only entity mapping to the shared 'shows' table (populated by booking-service).
 * Used for cache-aside: fetching movie names from DB when Redis cache is empty.
 */
@Entity
@Table(name = "shows")
public class ShowMovie {

    @Id
    private UUID id;

    @Column(name = "movie_name", nullable = false)
    private String movieName;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getMovieName() {
        return movieName;
    }

    public void setMovieName(String movieName) {
        this.movieName = movieName;
    }
}
