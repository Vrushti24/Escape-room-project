package com.escaperoom.patterns.facade;

import com.escaperoom.enums.PuzzleState;
import com.escaperoom.enums.RoomState;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Session;
import com.escaperoom.patterns.observer.EventManager;
import com.escaperoom.patterns.observer.GameEvent;
import com.escaperoom.patterns.singleton.GameEngine;
import com.escaperoom.repository.PuzzleRepository;
import com.escaperoom.repository.SessionRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * PATTERN: Facade
 * Hides the complexity of the puzzle solve pipeline behind a single method.
 * Instead of the controller calling validate + trigger + update + notify + log separately,
 * it just calls GameFacade.solvePuzzle() and everything happens automatically.
 *
 * Steps hidden behind the facade:
 * 1. Validate the answer
 * 2. Update puzzle state
 * 3. Activate the next puzzle
 * 4. Fire observer event
 * 5. Check session completion
 * 6. Log the action
 */
@Component
public class GameFacade {

    private final PuzzleRepository puzzleRepository;
    private final SessionRepository sessionRepository;
    private final EventManager eventManager;

    public GameFacade(PuzzleRepository puzzleRepository,
                      SessionRepository sessionRepository,
                      EventManager eventManager) {
        this.puzzleRepository = puzzleRepository;
        this.sessionRepository = sessionRepository;
        this.eventManager = eventManager;
    }

    /**
     * The single entry point for solving a puzzle.
     * Caller doesn't need to know about any of the internal steps.
     */
    public boolean solvePuzzle(Session session, Long puzzleId, String answer) {
        // Step 1: Validate
        Puzzle puzzle = puzzleRepository.findById(puzzleId)
                .orElseThrow(() -> new RuntimeException("Puzzle not found"));

        if (puzzle.getState() == PuzzleState.LOCKED)
            throw new RuntimeException("Puzzle is still locked.");
        if (puzzle.getState() == PuzzleState.SOLVED)
            throw new RuntimeException("Puzzle already solved.");

        puzzle.setState(PuzzleState.ATTEMPTING);
        boolean correct = puzzle.validate(answer);

        if (correct) {
            // Step 2: Update puzzle state
            puzzle.markSolved();
            puzzleRepository.save(puzzle);

            // Step 3: Activate next puzzle
            List<Puzzle> puzzles = puzzleRepository.findByRoomIdOrderByOrderIndexAsc(session.getRoom().getId());
            int nextIndex = puzzle.getOrderIndex() + 1;

            if (nextIndex < puzzles.size()) {
                Puzzle next = puzzles.get(nextIndex);
                next.activate();
                puzzleRepository.save(next);
                session.setCurrentPuzzleIndex(nextIndex);

                // Step 4: Fire observer event
                eventManager.notify(new GameEvent(
                        GameEvent.EventType.PUZZLE_SOLVED,
                        session.getId(),
                        "Solved: " + puzzle.getTitle() + " | Next: " + next.getTitle(),
                        puzzle
                ));
            } else {
                // Step 5: Check session completion
                session.setState(RoomState.COMPLETED);
                session.setEndTime(LocalDateTime.now());
                GameEngine.getInstance().removeSession(session.getId());

                eventManager.notify(new GameEvent(
                        GameEvent.EventType.SESSION_COMPLETED,
                        session.getId(),
                        "All puzzles solved! Room escaped.",
                        session
                ));
            }
            sessionRepository.save(session);

            // Step 6: Log
            System.out.println("[GameFacade] Puzzle solved: " + puzzle.getTitle() + " in session " + session.getId());
        } else {
            puzzle.setState(PuzzleState.ACTIVE);
            puzzleRepository.save(puzzle);

            eventManager.notify(new GameEvent(
                    GameEvent.EventType.PUZZLE_FAILED,
                    session.getId(),
                    "Wrong answer for: " + puzzle.getTitle(),
                    puzzle
            ));

            System.out.println("[GameFacade] Wrong answer for: " + puzzle.getTitle());
        }

        return correct;
    }
}
