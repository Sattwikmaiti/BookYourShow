package com.moviebooking.search.service;

import com.moviebooking.search.model.MovieDocument;
import com.moviebooking.search.repository.MovieCacheRepository;
import com.moviebooking.search.repository.ShowMovieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Cache-aside / read-through provider for movie catalog.
 * 1. Check Redis cache first
 * 2. If cache empty → fetch from PostgreSQL (shows table)
 * 3. If DB has data → write to cache, return
 * 4. If both empty → return empty list
 */
@Service
public class MovieCatalogProvider {

    private static final Logger log = LoggerFactory.getLogger(MovieCatalogProvider.class);

    private final MovieCacheRepository movieCacheRepository;
    private final ShowMovieRepository showMovieRepository;

    public MovieCatalogProvider(MovieCacheRepository movieCacheRepository,
                                ShowMovieRepository showMovieRepository) {
        this.movieCacheRepository = movieCacheRepository;
        this.showMovieRepository = showMovieRepository;
    }

    public List<MovieDocument> getMovies() {
        List<MovieDocument> fromCache = movieCacheRepository.findAllTitles();
        if (!fromCache.isEmpty()) {
            log.debug("Cache hit: {} movies from Redis", fromCache.size());
            return fromCache;
        }

        List<String> fromDb = showMovieRepository.findDistinctMovieNames();
        if (fromDb.isEmpty()) {
            log.debug("Cache miss and DB empty: returning empty catalog");
            return Collections.emptyList();
        }

        List<MovieDocument> documents = fromDb.stream()
                .map(name -> new MovieDocument(UUID.randomUUID().toString(), name))
                .collect(Collectors.toList());
        movieCacheRepository.saveAll(documents);
        log.info("Cache miss: loaded {} movies from DB and wrote to Redis", documents.size());
        return documents;
    }
}
