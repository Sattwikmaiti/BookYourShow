package com.moviebooking.notification.repository;

import com.moviebooking.notification.model.ScheduledNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ScheduledNotificationRepository extends JpaRepository<ScheduledNotification, String> {

    List<ScheduledNotification> findByNotifyAtBeforeAndSentFalse(Instant now);
}
