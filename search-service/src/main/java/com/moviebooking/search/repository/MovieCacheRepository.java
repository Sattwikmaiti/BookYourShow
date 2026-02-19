package com.moviebooking.search.repository;

import com.moviebooking.search.model.MovieDocument;

import java.util.List;

/**
 * Repository contract for movie catalog used by Trie (backed by Redis cache).
 */
public interface MovieCacheRepository {

    List<MovieDocument> findAllTitles();

    void saveAll(List<MovieDocument> movies);
}
