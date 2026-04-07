package com.escaperoom.patterns.template;

import com.escaperoom.enums.PuzzleState;
import com.escaperoom.enums.RoomState;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Session;
import com.escaperoom.patterns.observer.EventManager;
import com.escaperoom.patterns.observer.GameEvent;
import com.escaperoom.repository.PuzzleRepository;
import com.escaperoom.repository.SessionRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * PATTERN: Template Method (Concrete implementation)
 * Fills in the abstract steps of PuzzleSolveTemplate with actual game logic.
 */
@Component
public class StandardPuzzleSolveTemplate extends PuzzleSolveTemplate {

    private final PuzzleRepository puzzleRepository;
    private final SessionRepository sessionRepository;
    private final EventManager eventManager;

    public StandardPuzzleSolveTemplate(PuzzleRepository puzzleRepository,
                                       SessionRepository sessionRepository,
                                       EventManager eventManager) {
        this.puzzleRepository = puzzleRepository;
        this.sessionRepository = sessionRepository;
        this.eventManager = eventManager;
    }

    @Override
    protected void onCorrectAnswer(Session session, Puzzle puzzle) {
        puzzle.markSolved();
        puzzleRepository.save(puzzle);
        System.out.println("[Template] Correct! Puzzle marked SOLVED: " + puzzle.getTitle());
    }

    @Override
    protected void onWrongAnswer(Session session, Puzzle puzzle) {
        puzzle.setState(PuzzleState.ACTIVE);
        puzzleRepository.save(puzzle);
        System.out.println("[Template] Wrong answer for: " + puzzle.getTitle());
    }

    @Override
    protected void updateState(Session session, Puzzle puzzle, boolean correct) {
        if (!correct) return;

        List<Puzzle> puzzles = puzzleRepository.findByRoomIdOrderByOrderIndexAsc(session.getRoom().getId());
        int nextIndex = puzzle.getOrderIndex() + 1;

        if (nextIndex < puzzles.size()) {
            Puzzle next = puzzles.get(nextIndex);
            next.activate();
            puzzleRepository.save(next);
            session.setCurrentPuzzleIndex(nextIndex);
        } else {
            session.setState(RoomState.COMPLETED);
            session.setEndTime(LocalDateTime.now());
        }
        sessionRepository.save(session);
    }

    @Override
    protected void notifyObservers(Session session, Puzzle puzzle, boolean correct) {
        if (correct) {
            List<Puzzle> puzzles = puzzleRepository.findByRoomIdOrderByOrderIndexAsc(session.getRoom().getId());
            int nextIndex = puzzle.getOrderIndex() + 1;
            if (nextIndex < puzzles.size()) {
                eventManager.notify(new GameEvent(
                        GameEvent.EventType.PUZZLE_SOLVED, session.getId(),
                        "Solved: " + puzzle.getTitle() + " | Next: " + puzzles.get(nextIndex).getTitle(), puzzle));
            } else {
                eventManager.notify(new GameEvent(
                        GameEvent.EventType.SESSION_COMPLETED, session.getId(),
                        "All puzzles solved! Room escaped.", session));
            }
        } else {
            eventManager.notify(new GameEvent(
                    GameEvent.EventType.PUZZLE_FAILED, session.getId(),
                    "Wrong answer for: " + puzzle.getTitle(), puzzle));
        }
    }
}
