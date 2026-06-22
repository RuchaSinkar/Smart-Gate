package com.example.smartGate.enums;

public enum UserTier {
    TRUSTED,     // internal services, premium users
    NORMAL,      // regular users
    SUSPICIOUS   // bot-like behavior detected
}