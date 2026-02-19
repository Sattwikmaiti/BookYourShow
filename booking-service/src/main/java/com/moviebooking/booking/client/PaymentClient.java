package com.moviebooking.booking.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class PaymentClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String paymentServiceUrl;

    public PaymentClient(@Value("${payment.service.url:http://localhost:8085}") String paymentServiceUrl) {
        this.paymentServiceUrl = paymentServiceUrl;
    }

    /**
     * Idempotent: same lockId returns same payment (no double charge).
     */
    public PaymentResult pay(String lockId, BigDecimal amount) {
        String url = paymentServiceUrl + "/api/payments/pay";
        Map<String, Object> body = Map.of(
                "lockId", lockId,
                "amount", amount != null ? amount : 500,
                "currency", "INR"
        );
        ResponseEntity<Map> resp = restTemplate.postForEntity(url, body, Map.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new RuntimeException("Payment failed: " + resp.getStatusCode());
        }
        Map<?, ?> r = resp.getBody();
        return new PaymentResult(
                (String) r.get("paymentId"),
                (String) r.get("status"),
                Boolean.TRUE.equals(r.get("idempotent"))
        );
    }

    public static class PaymentResult {
        public final String paymentId;
        public final String status;
        public final boolean idempotent;

        public PaymentResult(String paymentId, String status, boolean idempotent) {
            this.paymentId = paymentId;
            this.status = status;
            this.idempotent = idempotent;
        }
    }
}
