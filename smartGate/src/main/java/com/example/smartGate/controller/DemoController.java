package com.example.smartGate.controller;

import com.example.smartGate.annotation.RateLimited;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Map;



@RestController
@RequestMapping("/api")
public class DemoController {

    @RateLimited
    @GetMapping("/restaurants")
    public ResponseEntity<?> getRestaurants() {
        return ResponseEntity.ok(Map.of("data", "List of restaurants"));
    }

    @RateLimited
    @GetMapping("/menu")
    public ResponseEntity<?> getMenu() {
        return ResponseEntity.ok(Map.of("data", "Menu items"));
    }

    @RateLimited
    @PostMapping("/order")
    public ResponseEntity<?> placeOrder() {
        return ResponseEntity.ok(Map.of("data", "Order placed"));
    }
}