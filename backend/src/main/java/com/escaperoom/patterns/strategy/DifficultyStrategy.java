package com.escaperoom.patterns.strategy;

/**
 * PATTERN: Strategy (Interface)
 * Different difficulty strategies change how the game behaves —
 * how many hints are allowed, how fast auto-hints trigger, etc.
 */
public interface DifficultyStrategy {
    int getMaxHints();
    int getAutoHintIntervalSeconds(); // how long before an auto-hint fires
    int getTimeLimitMultiplier();     // percentage of base time (e.g. 120 = 20% more time)
    String getDescription();
}
