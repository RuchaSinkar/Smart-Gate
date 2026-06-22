package com.example.smartGate.service;

import com.example.smartGate.enums.UserTier;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TierResolver {

    private final StringRedisTemplate redisTemplate;
    private final BehaviorAnalyzer behaviorAnalyzer;

    // Trusted user IDs (internal services, admin)
    private static final Set<String> TRUSTED_USERS =
            Set.of("internal-service", "admin", "monitoring-bot");

    public UserTier resolveTier(String userId, String endpoint) {

        // Step 1: Is this a known trusted user?
        if (TRUSTED_USERS.contains(userId)) {
            return UserTier.TRUSTED;
        }

        // Step 2: Is this user already flagged as suspicious?
        String tierKey = "smartgate:tier:" + userId;
        Object storedTier = redisTemplate
                .opsForValue()
                .get(tierKey);

        if ("SUSPICIOUS".equals(storedTier)) {
            // Check if they've been good for 5 minutes
            // If yes, give them another chance
            if (!behaviorAnalyzer.isSuspicious(userId)) {
                redisTemplate.opsForValue()
                        .set(tierKey, "NORMAL",
                                Duration.ofMinutes(5));
                return UserTier.NORMAL;
            }
            return UserTier.SUSPICIOUS;
        }

        // Step 3: Analyze fresh behavior
        behaviorAnalyzer.recordRequest(userId, endpoint);

        if (behaviorAnalyzer.isSuspicious(userId)) {
            // Flag them — stays suspicious for 10 minutes
            redisTemplate.opsForValue()
                    .set(tierKey, "SUSPICIOUS",
                            Duration.ofMinutes(10));
            return UserTier.SUSPICIOUS;
        }

        return UserTier.NORMAL;
    }

    public int getLimitForTier(UserTier tier) {
        return switch (tier) {
            case TRUSTED    -> 500;
            case NORMAL     -> 100;
            case SUSPICIOUS -> 20;
        };
    }
}
