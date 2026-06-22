package com.example.smartGate.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class BehaviorAnalyzer {

    private final StringRedisTemplate redisTemplate;

    // Tracks which endpoints this user has hit
    public void recordRequest(String userId, String endpoint) {
        String endpointKey = "smartgate:endpoints:" + userId;
        String burstKey    = "smartgate:burst:" + userId;
        long now = System.currentTimeMillis();

        // Store unique endpoints visited (last 10 minutes)
        redisTemplate.opsForZSet()
                .add(endpointKey, endpoint, now);
        redisTemplate.expire(endpointKey,
                Duration.ofMinutes(10));

        // Track rapid requests (last 5 seconds)
        redisTemplate.opsForZSet()
                .add(burstKey, now + "", now);
        redisTemplate.opsForZSet()
                .removeRangeByScore(burstKey, 0,
                        now - 5000);
        redisTemplate.expire(burstKey,
                Duration.ofSeconds(30));
    }

    // Is this user behaving like a bot?
    public boolean isSuspicious(String userId) {
        String endpointKey = "smartgate:endpoints:" + userId;
        String burstKey    = "smartgate:burst:" + userId;
        long now = System.currentTimeMillis();

        // Check 1: Has user hit more than 6 different
        //          endpoints in last 10 minutes?
        //          Normal humans don't do this — scrapers do
        Long uniqueEndpoints = redisTemplate
                .opsForZSet()
                .zCard(endpointKey);

        // Check 2: More than 20 requests in last 5 seconds?
        //          That's inhuman speed
        Long burstCount = redisTemplate
                .opsForZSet()
                .count(burstKey, now - 5000, now);

        return (uniqueEndpoints != null
                && uniqueEndpoints > 6)
                || (burstCount != null
                && burstCount > 20);
    }
}
