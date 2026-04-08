package com.escaperoom.patterns.bridge;

public interface HintDelivery {
    HintResult deliver(String hintContent, Long sessionId);
}