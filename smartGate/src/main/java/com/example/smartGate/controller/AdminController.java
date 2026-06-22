package com.example.smartGate.controller;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final RedisTemplate<String, Object> redisTemplate;

    public AdminController(
            RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<?> getUserStatus(
            @PathVariable String userId) {

        String tierKey    = "smartgate:tier:" + userId;
        String endpointKey= "smartgate:endpoints:" + userId;
        String burstKey   = "smartgate:burst:" + userId;

        Object tier = redisTemplate
                .opsForValue().get(tierKey);

        Long uniqueEndpoints = redisTemplate
                .opsForZSet().zCard(endpointKey);

        Long recentBurst = redisTemplate
                .opsForZSet().count(
                        burstKey,
                        System.currentTimeMillis() - 5000,
                        System.currentTimeMillis()
                );

        return ResponseEntity.ok(Map.of(
                "userId",           userId,
                "currentTier",      tier != null
                        ? tier : "NORMAL",
                "uniqueEndpoints",  uniqueEndpoints != null
                        ? uniqueEndpoints : 0,
                "burstLast5Sec",    recentBurst != null
                        ? recentBurst : 0
        ));
    }
}
