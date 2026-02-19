package com.moviebooking.search.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviebooking.search.model.MovieDocument;
import com.moviebooking.search.repository.MovieCacheRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
public class RedisMovieCacheRepository implements MovieCacheRepository {

    private static final String CACHE_KEY = "movie:search:catalog";

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RedisMovieCacheRepository(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public List<MovieDocument> findAllTitles() {
        String json = redisTemplate.opsForValue().get(CACHE_KEY);
        if (json == null) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Override
    public void saveAll(List<MovieDocument> movies) {
        try {
            String json = objectMapper.writeValueAsString(movies);
            redisTemplate.opsForValue().set(CACHE_KEY, json);
        } catch (Exception ignored) {
        }
    }
}
