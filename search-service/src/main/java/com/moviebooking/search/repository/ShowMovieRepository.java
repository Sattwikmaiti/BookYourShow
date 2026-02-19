package com.moviebooking.search.repository;

import com.moviebooking.search.entity.ShowMovie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ShowMovieRepository extends JpaRepository<ShowMovie, java.util.UUID> {

    @Query("SELECT DISTINCT s.movieName FROM ShowMovie s WHERE s.movieName IS NOT NULL AND s.movieName != ''")
    List<String> findDistinctMovieNames();
}
