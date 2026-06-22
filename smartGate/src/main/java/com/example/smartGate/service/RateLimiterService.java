package com.example.smartGate.service;

import com.example.smartGate.enums.UserTier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimiterService {

    private final StringRedisTemplate stringRedisTemplate;
    private final DefaultRedisScript<Long> rateLimitScript;

    public boolean isAllowed(String userId, UserTier tier,
                             int limitPerMinute) {

        String key = "smartgate:requests:" + userId;

        long now      = System.currentTimeMillis();
        long windowMs = 60_000L;

        log.info("Checking rate limit → key: {} limit: {}",
                key, limitPerMinute);

        Long result = stringRedisTemplate.execute(
                rateLimitScript,
                List.of(key),
                String.valueOf(now),
                String.valueOf(windowMs),
                String.valueOf(limitPerMinute)
        );

        log.info("Lua result → {}", result);

        return result != null && result == 1L;
    }
}