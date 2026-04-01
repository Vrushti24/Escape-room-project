package com.escaperoom.patterns.factory;

import com.escaperoom.enums.PuzzleType;
import com.escaperoom.model.Puzzle;
import org.springframework.stereotype.Component;

/**
 * PATTERN: Factory
 * Creates the correct Puzzle subclass based on the PuzzleType.
 * The caller doesn't need to know which class is being instantiated.
 */
@Component
public class PuzzleFactory {

    public Puzzle createPuzzle(PuzzleType type) {
        return switch (type) {
            case CIPHER -> new CipherPuzzle();
            case MORSE  -> new MorsePuzzle();
            case LOGIC  -> new LogicPuzzle();
        };
    }
}
