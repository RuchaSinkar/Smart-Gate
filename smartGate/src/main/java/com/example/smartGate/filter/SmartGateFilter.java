package com.example.smartGate.filter;


import com.example.smartGate.annotation.RateLimited;
import com.example.smartGate.enums.UserTier;
import com.example.smartGate.service.RateLimiterService;
import com.example.smartGate.service.TierResolver;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
@Component
@RequiredArgsConstructor
public class SmartGateFilter implements HandlerInterceptor {

    private final TierResolver tierResolver;
    private final RateLimiterService rateLimiterService;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // Only check methods annotated with @RateLimited
        if (handler instanceof HandlerMethod method) {
            if (!method.hasMethodAnnotation(
                    RateLimited.class)) {
                return true; // not rate limited, skip
            }
        }

        // Get userId from request header
        // In real app this comes from JWT token
        String userId = request.getHeader("X-User-Id");
        if (userId == null || userId.isBlank()) {
            sendError(response, 400,
                    "Missing X-User-Id header");
            return false;
        }

        String endpoint = request.getRequestURI();

        // Resolve what tier this user is in
        UserTier tier = tierResolver
                .resolveTier(userId, endpoint);

        // Get their limit based on tier
        int limit = tierResolver.getLimitForTier(tier);

        // Check if they're within the limit
        boolean allowed = rateLimiterService
                .isAllowed(userId, tier, limit);

        if (!allowed) {
            sendError(response, 429,
                    "Too many requests. You are in tier: "
                            + tier.name()
                            + ". Limit: " + limit + " req/min");
            return false;
        }

        // Attach tier info to request (useful for logging)
        request.setAttribute("userTier", tier);
        return true; // allow request to reach controller
    }

    private void sendError(HttpServletResponse response,
                           int status,
                           String message) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(
                objectMapper.writeValueAsString(
                        Map.of(
                                "status", status,
                                "message", message,
                                "timestamp",
                                System.currentTimeMillis()
                        )
                )
        );
    }
}
