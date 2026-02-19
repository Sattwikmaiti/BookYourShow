package com.moviebooking.notification.scheduler;

import com.moviebooking.notification.model.ScheduledNotification;
import com.moviebooking.notification.repository.ScheduledNotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class ReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReminderScheduler.class);

    private final ScheduledNotificationRepository repository;

    public ReminderScheduler(ScheduledNotificationRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedRate = 60000)
    public void sendDueReminders() {
        List<ScheduledNotification> due = repository.findByNotifyAtBeforeAndSentFalse(Instant.now());
        for (ScheduledNotification n : due) {
            log.info("REMINDER: User {} - Movie '{}' at {} (booking {})", n.getUserId(), n.getMovieName(), n.getShowTime(), n.getBookingId());
            n.setSent(true);
            repository.save(n);
        }
    }
}
