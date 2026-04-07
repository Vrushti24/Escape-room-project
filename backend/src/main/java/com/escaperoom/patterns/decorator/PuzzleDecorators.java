package com.escaperoom.patterns.decorator;

import com.escaperoom.model.Puzzle;

/**
 * PATTERN: Decorator (Concrete Decorators)
 * Each decorator adds a specific extra behavior to any puzzle at runtime.
 */

/** Adds extra time to the session when this puzzle is solved */
class PuzzleDecorators {
    public class TimeBonusDecorator extends PuzzleDecorator {

        private final int bonusSeconds;

        public TimeBonusDecorator(Puzzle puzzle, int bonusSeconds) {
            super(puzzle);
            this.bonusSeconds = bonusSeconds;
        }

        @Override
        public boolean validate(String playerAnswer) {
            boolean result = wrappedPuzzle.validate(playerAnswer);
            if (result) {
                System.out.println("[TimeBonusDecorator] Puzzle solved! +" + bonusSeconds + "s bonus awarded.");
            }
            return result;
        }

        public int getBonusSeconds() { return bonusSeconds; }

        @Override
        public String getDecoratorDescription() {
            return "Time Bonus: +" + bonusSeconds + " seconds on solve";
        }
    }

    /** Applies a time penalty if the player answers wrong more than once */
    class PenaltyDecorator extends PuzzleDecorator {

        private final int penaltySeconds;
        private int wrongAttempts = 0;

        public PenaltyDecorator(Puzzle puzzle, int penaltySeconds) {
            super(puzzle);
            this.penaltySeconds = penaltySeconds;
        }

        @Override
        public boolean validate(String playerAnswer) {
            boolean result = wrappedPuzzle.validate(playerAnswer);
            if (!result) {
                wrongAttempts++;
                System.out.println("[PenaltyDecorator] Wrong attempt #" + wrongAttempts + ". Penalty: -" + penaltySeconds + "s");
            }
            return result;
        }

        public int getPenaltySeconds() { return penaltySeconds; }
        public int getWrongAttempts()  { return wrongAttempts; }

        @Override
        public String getDecoratorDescription() {
            return "Penalty: -" + penaltySeconds + " seconds per wrong answer";
        }
    }

    /** Allows the player to skip this puzzle once */
    class SkipTokenDecorator extends PuzzleDecorator {

        private boolean skipAvailable = true;

        public SkipTokenDecorator(Puzzle puzzle) {
            super(puzzle);
        }

        public boolean useSkip() {
            if (skipAvailable) {
                skipAvailable = false;
                System.out.println("[SkipTokenDecorator] Puzzle skipped!");
                return true;
            }
            return false;
        }

        public boolean isSkipAvailable() { return skipAvailable; }

        @Override
        public String getDecoratorDescription() {
            return "Skip token available — player can skip this puzzle once";
        }
    }
}

