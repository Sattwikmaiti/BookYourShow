package com.moviebooking.search.controller;

import com.moviebooking.search.services.MovieSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final MovieSearchService movieSearchService;

    public SearchController(MovieSearchService movieSearchService) {
        this.movieSearchService = movieSearchService;
    }

    @GetMapping
    public ResponseEntity<List<String>> search(@RequestParam("q") String query) {
        if (query == null || query.isBlank()) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(movieSearchService.searchByPrefix(query.trim()));
    }
}
