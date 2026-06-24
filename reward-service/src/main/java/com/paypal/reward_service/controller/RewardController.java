package com.paypal.reward_service.controller;

import com.paypal.reward_service.entity.Reward;
import com.paypal.reward_service.service.RewardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {
    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @PostMapping("/send")
    public ResponseEntity<Reward> sendReward(@RequestBody Reward reward) {
        Reward sentReward = rewardService.sendReward(reward);
        return ResponseEntity.ok(sentReward);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Reward>> getRewardsByUserId(@PathVariable Long userId) {
        List<Reward> rewards = rewardService.getRewardsByUserId(userId);
        return ResponseEntity.ok(rewards);
    }
}
