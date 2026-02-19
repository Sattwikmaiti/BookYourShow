package com.moviebooking.booking.service;

import com.moviebooking.booking.client.PaymentClient;
import com.moviebooking.booking.dto.LockRequest;
import com.moviebooking.booking.dto.LockResponse;
import com.moviebooking.booking.entity.Booking;
import com.moviebooking.booking.event.BookingConfirmedEvent;
import com.moviebooking.booking.entity.Show;
import com.moviebooking.booking.repository.BookingRepository;
import com.moviebooking.booking.repository.ShowSeatRepository;
import com.moviebooking.booking.repository.ShowRepository;
import com.moviebooking.booking.repository.UserRepository;
import com.moviebooking.grpc.seatlock.*;
import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookingServiceImpl implements BookingService {

    private static final String TOPIC_BOOKING_CONFIRMED = "booking.confirmed";
    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    private static final String STATUS_LOCKED = "LOCKED";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_RELEASED = "RELEASED";

    private final SeatLockServiceGrpc.SeatLockServiceBlockingStub seatLockStub;
    private final KafkaTemplate<String, BookingConfirmedEvent> kafkaTemplate;
    private final PaymentClient paymentClient;
    private final UserRepository userRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final SeatAvailabilityService seatAvailabilityService;

    @Value("${booking.lock-ttl-seconds:600}")
    private int lockTtlSeconds;

    public BookingServiceImpl(SeatLockServiceGrpc.SeatLockServiceBlockingStub seatLockStub,
                              KafkaTemplate<String, BookingConfirmedEvent> kafkaTemplate,
                              PaymentClient paymentClient,
                              UserRepository userRepository,
                              ShowRepository showRepository,
                              ShowSeatRepository showSeatRepository,
                              BookingRepository bookingRepository,
                              SeatAvailabilityService seatAvailabilityService) {
        this.seatLockStub = seatLockStub;
        this.kafkaTemplate = kafkaTemplate;
        this.paymentClient = paymentClient;
        this.userRepository = userRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.seatAvailabilityService = seatAvailabilityService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LockResponse lockSeats(LockRequest request) {
        LockResponse response = new LockResponse();
        if (request.getShowId() == null || request.getSeatIds() == null || request.getSeatIds().isEmpty()) {
            response.setSuccess(false);
            response.setMessage("showId and seatIds required");
            return response;
        }
        UUID showId; UUID userId;
        try { showId = UUID.fromString(request.getShowId()); } catch (Exception e) {
            response.setSuccess(false); response.setMessage("Invalid showId UUID"); return response;
        }
        String userIdStr = request.getUserId() != null ? request.getUserId() : "anonymous";
        try { userId = UUID.fromString(userIdStr); } catch (Exception e) {
            response.setSuccess(false); response.setMessage("Invalid userId UUID"); return response;
        }
        if (!userRepository.existsById(userId)) {
            response.setSuccess(false); response.setMessage("User not found"); return response;
        }
        if (!showRepository.existsById(showId)) {
            response.setSuccess(false); response.setMessage("Show not found"); return response;
        }
        for (String seatId : request.getSeatIds()) {
            if (!showSeatRepository.existsByShowIdAndSeatId(showId, seatId)) {
                response.setSuccess(false); response.setMessage("Seat not found: " + seatId); return response;
            }
        }
        String seatIdsStr = String.join(",", request.getSeatIds());
        Optional<Booking> existing = bookingRepository.findByUserIdAndShowIdAndSeatIdsAndStatus(userId, showId, seatIdsStr, STATUS_LOCKED);
        if (existing.isPresent()) {
            response.setSuccess(true);
            response.setLockId(existing.get().getLockId());
            response.setMessage("Already locked (idempotent)");
            return response;
        }
        try {
            LockSeatsResponse r = seatLockStub.lockSeats(LockSeatsRequest.newBuilder()
                    .setShowId(request.getShowId())
                    .addAllSeatIds(request.getSeatIds())
                    .setUserId(userIdStr)
                    .setTtlSeconds(lockTtlSeconds)
                    .build());
            response.setSuccess(r.getSuccess());
            response.setLockId(r.getLockId());
            response.setMessage(r.getMessage());
            if (r.getSuccess() && r.getLockId() != null && !r.getLockId().isEmpty()) {
                boolean alreadyLockedBySomeone = bookingRepository.findByShowIdAndStatus(showId, STATUS_LOCKED).stream()
                        .anyMatch(b -> b.getSeatIds().equals(seatIdsStr));
                if (alreadyLockedBySomeone) {
                    response.setSuccess(false);
                    response.setLockId("");
                    response.setMessage("Seats already locked (duplicate)");
                    return response;
                }
                Booking b = new Booking();
                b.setUserId(userId);
                b.setShowId(showId);
                b.setSeatIds(seatIdsStr);
                b.setLockId(r.getLockId());
                b.setStatus(STATUS_LOCKED);
                bookingRepository.save(b);
                seatAvailabilityService.invalidateCache(showId);
            }
        } catch (StatusRuntimeException e) {
            log.warn("gRPC lock failed: {}", e.getStatus());
            response.setSuccess(false);
            response.setMessage(e.getStatus().getDescription());
        }
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmBooking(String lockId, String showId, List<String> seatIds, String userId, BigDecimal amount) {
        if (lockId == null || lockId.isBlank()) {
            throw new IllegalArgumentException("lockId is required for confirm (payment idempotency)");
        }
        Booking booking = bookingRepository.findByLockId(lockId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found for lockId: " + lockId));
        PaymentClient.PaymentResult payment = paymentClient.pay(lockId, amount);
        if (!"PAID".equals(payment.status)) {
            throw new RuntimeException("Payment failed or not PAID: " + payment.status);
        }
        log.info("Payment ok: paymentId={}, idempotent={}", payment.paymentId, payment.idempotent);
        try {
            seatLockStub.confirmSeats(ConfirmSeatsRequest.newBuilder()
                    .setShowId(showId)
                    .addAllSeatIds(seatIds)
                    .setUserId(userId)
                    .build());
            booking.setStatus(STATUS_CONFIRMED);
            booking.setPaymentId(payment.paymentId);
            bookingRepository.save(booking);
            Show show = showRepository.findById(booking.getShowId()).orElse(null);
            BookingConfirmedEvent event = new BookingConfirmedEvent();
            event.setBookingId(payment.paymentId);
            event.setUserId(userId);
            event.setShowId(showId);
            event.setMovieName(show != null ? show.getMovieName() : "Movie");
            event.setShowTime(show != null ? show.getShowTime() : Instant.now().plusSeconds(3600));
            kafkaTemplate.send(TOPIC_BOOKING_CONFIRMED, event.getBookingId(), event);
            seatAvailabilityService.invalidateCache(booking.getShowId());
            log.info("Booking confirmed: bookingId={}, user notified via Kafka", event.getBookingId());
        } catch (StatusRuntimeException e) {
            log.warn("Confirm failed: {}", e.getStatus());
            throw new RuntimeException("Confirm failed: " + e.getStatus());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseSeats(String showId, List<String> seatIds, String userId) {
        try {
            seatLockStub.unlockSeats(UnlockSeatsRequest.newBuilder()
                    .setShowId(showId)
                    .addAllSeatIds(seatIds)
                    .setUserId(userId != null ? userId : "anonymous")
                    .build());
            try {
                UUID showUuid = UUID.fromString(showId);
                UUID userUuid = UUID.fromString(userId != null ? userId : "");
                String seatIdsStr = String.join(",", seatIds);
                bookingRepository.findByUserId(userUuid).stream()
                        .filter(b -> b.getShowId().equals(showUuid) && b.getSeatIds().equals(seatIdsStr) && STATUS_LOCKED.equals(b.getStatus()))
                        .findFirst()
                        .ifPresent(b -> {
                            b.setStatus(STATUS_RELEASED);
                            bookingRepository.save(b);
                            seatAvailabilityService.invalidateCache(showUuid);
                        });
            } catch (IllegalArgumentException ignored) { }
        } catch (StatusRuntimeException e) {
            log.warn("Unlock failed: {}", e.getStatus());
        }
    }
}
