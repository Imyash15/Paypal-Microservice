package com.paypal.notification_service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paypal.notification_service.entity.Notification;
import com.paypal.notification_service.entity.Transaction;
import com.paypal.notification_service.repository.NotificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
public class NotificationConsumer {
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    public NotificationConsumer(NotificationRepository notificationRepository, ObjectMapper objectMapper) {
        this.notificationRepository = notificationRepository;

        this.objectMapper = objectMapper;
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    @KafkaListener(topics = "transaction-events",groupId = "notification-group")
    public void consumeTransactionEvent(Transaction transaction) throws JsonProcessingException {
        //Transaction transaction = objectMapper.readValue(message, Transaction.class);
        log.info("Received transaction event: {}", transaction);

        Notification notification = new Notification();
        log.info("Creating notification for transaction: {}", transaction);

        notification.setUserId(transaction.getReceiverId());
        log.info("Setting user id: {}", transaction.getReceiverId());
        notification.setSentAt(LocalDateTime.now());
        notification.setMessage("Transaction of " + transaction.getAmount() + " received from " + transaction.getSenderId());
        notificationRepository.save(notification);
    }

}
