package com.moviebooking.booking.controller;

import com.moviebooking.booking.entity.Show;
import com.moviebooking.booking.repository.ShowRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowRepository showRepository;

    public ShowController(ShowRepository showRepository) {
        this.showRepository = showRepository;
    }

    @PostMapping
    public ResponseEntity<Show> create(@RequestBody Show show) {
        return ResponseEntity.ok(showRepository.save(show));
    }

    @GetMapping
    public ResponseEntity<List<Show>> list() {
        return ResponseEntity.ok(showRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Show> get(@PathVariable UUID id) {
        return showRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
