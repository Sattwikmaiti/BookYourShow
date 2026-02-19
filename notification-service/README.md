# Notification Service

Consumes `booking.confirmed` from Kafka, schedules reminders (notify_at = showTime - 1 hour), and sends (logs) them when due.

## Port

8084

## Depends on

Kafka (localhost:9092). Uses H2 in-memory DB for scheduled_notifications.
