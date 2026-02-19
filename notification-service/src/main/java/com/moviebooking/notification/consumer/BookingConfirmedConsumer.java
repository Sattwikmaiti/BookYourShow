package com.moviebooking.notification.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviebooking.notification.model.ScheduledNotification;
import com.moviebooking.notification.repository.ScheduledNotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class BookingConfirmedConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingConfirmedConsumer.class);

    private final ScheduledNotificationRepository repository;
    private final ObjectMapper objectMapper;
    private final int reminderMinutesBefore = 60;

    public BookingConfirmedConsumer(ScheduledNotificationRepository repository) {
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
    }

    @KafkaListener(topics = "booking.confirmed", groupId = "notification-group")
    @Transactional(rollbackFor = Exception.class)
    public void consume(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String bookingId = node.has("bookingId") ? node.get("bookingId").asText() : "";
            String userId = node.has("userId") ? node.get("userId").asText() : "";
            String movieName = node.has("movieName") ? node.get("movieName").asText() : "";
            Instant showTime = parseShowTime(node.get("showTime"));

            ScheduledNotification n = new ScheduledNotification();
            n.setBookingId(bookingId);
            n.setUserId(userId);
            n.setMovieName(movieName);
            n.setShowTime(showTime);
            n.setNotifyAt(showTime.minus(reminderMinutesBefore, ChronoUnit.MINUTES));
            n.setSent(false);
            repository.save(n);
            log.info("Scheduled reminder for booking {} at {}", bookingId, n.getNotifyAt());
        } catch (Exception e) {
            log.warn("Failed to process booking.confirmed: {}", e.getMessage());
        }
    }

    private Instant parseShowTime(JsonNode node) {
        if (node == null || node.isNull()) {
            return Instant.now().plus(2, ChronoUnit.HOURS);
        }
        if (node.isNumber()) {
            long epoch = node.asLong();
            return epoch > 1_000_000_000_000L ? Instant.ofEpochMilli(epoch) : Instant.ofEpochSecond(epoch);
        }
        try {
            return Instant.parse(node.asText());
        } catch (Exception e) {
            return Instant.now().plus(2, ChronoUnit.HOURS);
        }
    }
}