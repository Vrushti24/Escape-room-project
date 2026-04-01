package com.escaperoom.patterns.strategy;

import org.springframework.stereotype.Component;

/**
 * PATTERN: Strategy (Concrete implementations)
 * Each class defines different game behavior.
 * The GM can swap these at runtime without touching any other code.
 */

@Component("easyStrategy")
class EasyDifficultyStrategy implements DifficultyStrategy {
    @Override public int getMaxHints() { return 5; }
    @Override public int getAutoHintIntervalSeconds() { return 60; }
    @Override public int getTimeLimitMultiplier() { return 130; } // 30% more time
    @Override public String getDescription() { return "Easy — more hints, more time, hints come faster"; }
}

@Component("mediumStrategy")
class MediumDifficultyStrategy implements DifficultyStrategy {
    @Override public int getMaxHints() { return 3; }
    @Override public int getAutoHintIntervalSeconds() { return 120; }
    @Override public int getTimeLimitMultiplier() { return 100; } // base time
    @Override public String getDescription() { return "Medium — standard hints and time limit"; }
}

@Component("hardStrategy")
class HardDifficultyStrategy implements DifficultyStrategy {
    @Override public int getMaxHints() { return 1; }
    @Override public int getAutoHintIntervalSeconds() { return 300; }
    @Override public int getTimeLimitMultiplier() { return 80; } // 20% less time
    @Override public String getDescription() { return "Hard — minimal hints, less time, you're on your own"; }
}
