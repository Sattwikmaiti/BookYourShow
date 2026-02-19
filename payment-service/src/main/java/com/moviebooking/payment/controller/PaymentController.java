package com.moviebooking.payment.controller;

import com.moviebooking.payment.dto.PaymentRequest;
import com.moviebooking.payment.dto.PaymentResponse;
import com.moviebooking.payment.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Idempotent pay: same lockId returns same result (no double charge).
     * Mock: always succeeds.
     */
    @PostMapping("/pay")
    public ResponseEntity<?> pay(@RequestBody PaymentRequest request) {
        try {
            PaymentResponse response = paymentService.pay(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorBody(e.getMessage()));
        } catch (Exception e) {
            log.error("Payment failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorBody("Payment failed: " + e.getMessage()));
        }
    }

    private static class ErrorBody {
        public final String error;
        ErrorBody(String error) { this.error = error; }
    }
}
