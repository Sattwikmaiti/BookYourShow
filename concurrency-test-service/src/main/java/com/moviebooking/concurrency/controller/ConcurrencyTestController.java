package com.moviebooking.concurrency.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.*;

@RestController
@RequestMapping("/test")
public class ConcurrencyTestController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String bookingBaseUrl;

    public ConcurrencyTestController(@Value("${booking.service.url:http://localhost:8082}") String bookingBaseUrl) {
        this.bookingBaseUrl = bookingBaseUrl;
    }

    /**
     * Fires two lock requests in parallel for the SAME show and SAME seat.
     * One should succeed, one should get "already locked".
     */
    @PostMapping("/concurrent-lock")
    public ResponseEntity<Map<String, Object>> concurrentLock(@RequestBody Map<String, Object> body) {
        String showId = (String) body.get("showId");
        String seatId = (String) body.get("seatId");
        String user1 = body.containsKey("user1") ? (String) body.get("user1") : "user-1";
        String user2 = body.containsKey("user2") ? (String) body.get("user2") : "user-2";
        if (showId == null || seatId == null) {
            return ResponseEntity.badRequest().build();
        }
        String url = bookingBaseUrl + "/api/bookings/lock";
        Map<String, Object> req1 = Map.of("showId", showId, "seatIds", List.of(seatId), "userId", user1);
        Map<String, Object> req2 = Map.of("showId", showId, "seatIds", List.of(seatId), "userId", user2);

        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<Map> f1 = exec.submit(() -> restTemplate.postForObject(url, req1, Map.class));
        Future<Map> f2 = exec.submit(() -> restTemplate.postForObject(url, req2, Map.class));
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Map r1 = f1.get(5, TimeUnit.SECONDS);
            Map r2 = f2.get(5, TimeUnit.SECONDS);
            result.put("request1", r1);
            result.put("request2", r2);
            boolean oneSuccess = Boolean.TRUE.equals(r1.get("success")) || Boolean.TRUE.equals(r2.get("success"));
            boolean oneFail = Boolean.FALSE.equals(r1.get("success")) || Boolean.FALSE.equals(r2.get("success"));
            result.put("concurrencyOk", oneSuccess && oneFail);
        } catch (Exception e) {
            result.put("error", e.getMessage());
        } finally {
            exec.shutdown();
        }
        return ResponseEntity.ok(result);
    }
}
