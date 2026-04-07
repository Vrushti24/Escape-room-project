package com.escaperoom.patterns.template;

import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Session;

/**
 * PATTERN: Template Method
 * Defines the fixed skeleton of the puzzle-solve pipeline.
 * Each step is a method that subclasses can override individually.
 *
 * The order is always:
 * 1. validateAnswer
 * 2. onCorrectAnswer OR onWrongAnswer
 * 3. triggerDevices
 * 4. updateState
 * 5. notifyObservers
 * 6. logResult
 */
public abstract class PuzzleSolveTemplate {

    /**
     * The fixed pipeline — subclasses cannot change the order of steps.
     */
    public final boolean execute(Session session, Puzzle puzzle, String answer) {
        boolean correct = validateAnswer(puzzle, answer);

        if (correct) {
            onCorrectAnswer(session, puzzle);
        } else {
            onWrongAnswer(session, puzzle);
        }

        triggerDevices(session, puzzle, correct);
        updateState(session, puzzle, correct);
        notifyObservers(session, puzzle, correct);
        logResult(session, puzzle, correct);

        return correct;
    }

    // ── Steps (subclasses override these) ──────────────────────────

    protected boolean validateAnswer(Puzzle puzzle, String answer) {
        return puzzle.validate(answer);
    }

    protected abstract void onCorrectAnswer(Session session, Puzzle puzzle);

    protected abstract void onWrongAnswer(Session session, Puzzle puzzle);

    protected void triggerDevices(Session session, Puzzle puzzle, boolean correct) {
        System.out.println("[Template] triggerDevices — correct=" + correct);
    }

    protected abstract void updateState(Session session, Puzzle puzzle, boolean correct);

    protected abstract void notifyObservers(Session session, Puzzle puzzle, boolean correct);

    protected void logResult(Session session, Puzzle puzzle, boolean correct) {
        System.out.println("[Template] Session " + session.getId()
                + " | Puzzle: " + puzzle.getTitle()
                + " | Result: " + (correct ? "SOLVED" : "FAILED"));
    }
}
