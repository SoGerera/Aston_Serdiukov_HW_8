package com.example.notification.service;

import com.example.notification.dto.UserEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    public void processUserEvent(UserEventDto event) {
        switch (event.getEventType()) {
            case "USER_CREATED":
                sendWelcomeNotification(event);
                break;
            case "USER_UPDATED":
                sendUpdateNotification(event);
                break;
            case "USER_DELETED":
                sendGoodbyeNotification(event);
                break;
            default:
                logger.warn("Unknown event type: {}", event.getEventType());
        }
    }

    private void sendWelcomeNotification(UserEventDto event) {
        logger.info("╔══════════════════════════════════════════════════════════════╗");
        logger.info("║            WELCOME NOTIFICATION                              ║");
        logger.info("╠══════════════════════════════════════════════════════════════╣");
        logger.info("║ To: {}                                           ║", event.getUserEmail());
        logger.info("║ Subject: Welcome to our platform!                            ║");
        logger.info("║                                                              ║");
        logger.info("║ Hello {},                                        ║", event.getUserName());
        logger.info("║ Your account has been successfully created!                  ║");
        logger.info("║ User ID: {}                                              ║", event.getUserId());
        logger.info("║ Timestamp: {}                              ║", event.getTimestamp());
        logger.info("╚══════════════════════════════════════════════════════════════╝");

        // В реальном приложении здесь была бы отправка email/SMS/push notification
    }

    private void sendUpdateNotification(UserEventDto event) {
        logger.info("╔══════════════════════════════════════════════════════════════╗");
        logger.info("║            UPDATE NOTIFICATION                               ║");
        logger.info("╠══════════════════════════════════════════════════════════════╣");
        logger.info("║ To: {}                                           ║", event.getUserEmail());
        logger.info("║ Subject: Your profile has been updated                       ║");
        logger.info("║                                                              ║");
        logger.info("║ Hello {},                                        ║", event.getUserName());
        logger.info("║ Your profile information has been successfully updated.      ║");
        logger.info("║ User ID: {}                                              ║", event.getUserId());
        logger.info("║ Timestamp: {}                              ║", event.getTimestamp());
        logger.info("╚══════════════════════════════════════════════════════════════╝");
    }

    private void sendGoodbyeNotification(UserEventDto event) {
        logger.info("╔══════════════════════════════════════════════════════════════╗");
        logger.info("║            GOODBYE NOTIFICATION                              ║");
        logger.info("╠══════════════════════════════════════════════════════════════╣");
        logger.info("║ To: {}                                           ║", event.getUserEmail());
        logger.info("║ Subject: Account deleted                                     ║");
        logger.info("║                                                              ║");
        logger.info("║ Goodbye {},                                      ║", event.getUserName());
        logger.info("║ Your account has been deleted from our system.               ║");
        logger.info("║ User ID: {}                                              ║", event.getUserId());
        logger.info("║ Timestamp: {}                              ║", event.getTimestamp());
        logger.info("╚══════════════════════════════════════════════════════════════╝");
    }
}
