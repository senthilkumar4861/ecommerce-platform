package com.ecommerce.notification_service;


import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationConsumer {

    @KafkaListener(topics = "user.registered", groupId = "notification-group")
    public void handleUserRegistered(String message) {
        log.info("New user registered event received: {}", message);

        // TODO: send email or push notification
    }
}