package com.moviebooking.payment.service;

import com.moviebooking.payment.dto.PaymentRequest;
import com.moviebooking.payment.dto.PaymentResponse;
import com.moviebooking.payment.model.Payment;
import com.moviebooking.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final String STATUS_PAID = "PAID";

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentResponse pay(PaymentRequest request) {
        if (request.getLockId() == null || request.getLockId().isBlank()) {
            throw new IllegalArgumentException("lockId is required");
        }
        BigDecimal amount = request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) > 0
                ? request.getAmount() : new BigDecimal("500");
        String currency = request.getCurrency() != null ? request.getCurrency() : "INR";

        Payment existing = repository.findByLockId(request.getLockId()).orElse(null);
        if (existing != null) {
            log.info("Idempotent: payment already exists for lockId={}", request.getLockId());
            return toResponse(existing, true);
        }

        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setLockId(request.getLockId());
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setStatus(STATUS_PAID);
        repository.save(payment);
        log.info("Payment created: paymentId={}, lockId={}", payment.getId(), payment.getLockId());
        return toResponse(payment, false);
    }

    private PaymentResponse toResponse(Payment p, boolean idempotent) {
        PaymentResponse r = new PaymentResponse();
        r.setPaymentId(p.getId());
        r.setLockId(p.getLockId());
        r.setAmount(p.getAmount());
        r.setCurrency(p.getCurrency());
        r.setStatus(p.getStatus());
        r.setCreatedAt(p.getCreatedAt());
        r.setIdempotent(idempotent);
        return r;
    }
}
