package com.paypal.reward_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paypal.reward_service.entity.Reward;
import com.paypal.reward_service.entity.Transaction;
import com.paypal.reward_service.repository.RewardRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
public class RewardConsumer {

    private final RewardRepository rewardRepository;
    private final ObjectMapper objectMapper;


    public RewardConsumer(RewardRepository rewardRepository, ObjectMapper objectMapper) {
        this.rewardRepository = rewardRepository;

        this.objectMapper = objectMapper;
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    @KafkaListener(topics = "transaction-events",groupId = "reward-group")
    public void consumeTransactionEvent(Transaction transaction) {
        log.info("Received transaction event: {}", transaction);

        try {
            if (rewardRepository.existsByTransactionId(transaction.getId())) {
                log.info("Reward already exists for transaction: {}", transaction.getId());
                return;
            }
            log.info("Creating reward for transaction: {}", transaction.getId());
            Reward reward = new Reward();
            reward.setUserId(transaction.getSenderId());
            reward.setPoints(transaction.getAmount() * 10);
            reward.setTransactionId(transaction.getId());
            reward.setCreatedAt(LocalDateTime.now());
            rewardRepository.save(reward);
            log.info("Reward created successfully"+reward);
        }catch (Exception e){
            log.error("Error creating reward for transaction: {}", transaction.getId(), e);
            throw e;
        }

    }
}
