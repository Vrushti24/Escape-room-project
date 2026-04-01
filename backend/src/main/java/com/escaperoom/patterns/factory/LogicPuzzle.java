package com.escaperoom.patterns.factory;

import com.escaperoom.enums.PuzzleType;
import com.escaperoom.model.Puzzle;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * PATTERN: Factory (Product)
 * A riddle or logic question. Player submits a plain text answer.
 */
@Entity
@DiscriminatorValue("LOGIC")
public class LogicPuzzle extends Puzzle {

    public LogicPuzzle() {
        setType(PuzzleType.LOGIC);
    }

    @Override
    public boolean validate(String playerAnswer) {
        if (playerAnswer == null) return false;
        return getAnswer().trim().equalsIgnoreCase(playerAnswer.trim());
    }
}
