package com.escaperoom.patterns.strategy;

import com.escaperoom.enums.DifficultyLevel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * PATTERN: Strategy (Context/Factory)
 * Returns the right strategy based on DifficultyLevel.
 */
@Component
public class DifficultyStrategyFactory {

    private final DifficultyStrategy easyStrategy;
    private final DifficultyStrategy mediumStrategy;
    private final DifficultyStrategy hardStrategy;

    public DifficultyStrategyFactory(
            @Qualifier("easyStrategy") DifficultyStrategy easyStrategy,
            @Qualifier("mediumStrategy") DifficultyStrategy mediumStrategy,
            @Qualifier("hardStrategy") DifficultyStrategy hardStrategy) {
        this.easyStrategy = easyStrategy;
        this.mediumStrategy = mediumStrategy;
        this.hardStrategy = hardStrategy;
    }

    public DifficultyStrategy getStrategy(DifficultyLevel level) {
        return switch (level) {
            case EASY   -> easyStrategy;
            case MEDIUM -> mediumStrategy;
            case HARD   -> hardStrategy;
        };
    }
}
