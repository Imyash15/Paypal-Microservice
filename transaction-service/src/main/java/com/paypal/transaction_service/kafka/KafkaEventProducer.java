package com.paypal.transaction_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paypal.transaction_service.entity.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class KafkaEventProducer {

    private static final String TOPIC_NAME = "transaction-events";
    private final KafkaTemplate<String, Transaction> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaEventProducer(KafkaTemplate<String, Transaction> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    //Register module  to handle LocalDateTime
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public void sendTransactionEvent(String key, Transaction transaction) {
    log.info("Sending message='{}' with key='{}' to topic='{}'", transaction, key, TOPIC_NAME);
        CompletableFuture<SendResult<String, Transaction>> future = kafkaTemplate.send(TOPIC_NAME, key, transaction);

        future.thenAccept(result ->{
            RecordMetadata metadata= result.getRecordMetadata();
            log.info("Message sent successfully to topic='{}' at partition='{}' with offset='{}'",
                    metadata.topic(), metadata.partition(), metadata.offset());
        }).exceptionally(ex -> {
            log.error("Error sending message", ex);
            return null;
        });
    }
}
