package com.example.notification.consumer;

import com.example.notification.dto.UserEventDto;
import com.example.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(UserEventConsumer.class);
    private final NotificationService notificationService;

    public UserEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(
            topics = "${kafka.topic.user-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeUserEvent(UserEventDto event) {
        logger.info("Received user event: {}", event);

        try {
            notificationService.processUserEvent(event);
            logger.info("Successfully processed event for user: {}", event.getUserName());
        } catch (Exception e) {
            logger.error("Error processing user event: {}", event, e);
        }
    }
}
