package com.escaperoom.service;

import com.escaperoom.enums.DifficultyLevel;
import com.escaperoom.enums.PuzzleState;
import com.escaperoom.enums.RoomState;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Room;
import com.escaperoom.model.Session;
import com.escaperoom.patterns.observer.EventManager;
import com.escaperoom.patterns.observer.GameEvent;
import com.escaperoom.patterns.observer.GMDashboardListener;
import com.escaperoom.patterns.observer.PlayerInterfaceListener;
import com.escaperoom.patterns.singleton.GameEngine;
import com.escaperoom.patterns.strategy.DifficultyStrategy;
import com.escaperoom.patterns.strategy.DifficultyStrategyFactory;
import com.escaperoom.repository.PuzzleRepository;
import com.escaperoom.repository.SessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final PuzzleRepository puzzleRepository;
    private final RoomService roomService;
    private final EventManager eventManager;
    private final GMDashboardListener gmListener;
    private final PlayerInterfaceListener playerListener;
    private final DifficultyStrategyFactory strategyFactory;

    public SessionService(SessionRepository sessionRepository, PuzzleRepository puzzleRepository,
                      RoomService roomService, EventManager eventManager,
                      GMDashboardListener gmListener, PlayerInterfaceListener playerListener,
                      DifficultyStrategyFactory strategyFactory) {
        this.sessionRepository = sessionRepository;
        this.puzzleRepository = puzzleRepository;
        this.roomService = roomService;
        this.eventManager = eventManager;
        this.gmListener = gmListener;
        this.playerListener = playerListener;
        this.strategyFactory = strategyFactory;
    }

    /**
     * Start a new session for a room.
     * Singleton GameEngine tracks it. Observer listeners subscribed here.
     */
    public Session startSession(Long roomId, DifficultyLevel difficulty) {
        Room room = roomService.getRoomById(roomId);

        // Subscribe listeners (Observer pattern)
        eventManager.subscribe(gmListener);
        eventManager.subscribe(playerListener);

        // Apply Strategy pattern — set hints/time based on difficulty
        DifficultyStrategy strategy = strategyFactory.getStrategy(difficulty);

        Session session = new Session();
        session.setRoom(room);
        session.setDifficulty(difficulty);
        session.setState(RoomState.RUNNING);
        session.setStartTime(LocalDateTime.now());

        // Activate first puzzle
        List<Puzzle> puzzles = puzzleRepository.findByRoomIdOrderByOrderIndexAsc(roomId);
        if (!puzzles.isEmpty()) {
            puzzles.get(0).setState(PuzzleState.ACTIVE);
            puzzleRepository.save(puzzles.get(0));
        }

        Session saved = sessionRepository.save(session);

        // Register with Singleton GameEngine
        GameEngine.getInstance().registerSession(saved);

        // Fire event (Observer)
        eventManager.notify(new GameEvent(
                GameEvent.EventType.SESSION_STARTED,
                saved.getId(),
                "Session started for room: " + room.getTheme() + " | Difficulty: " + strategy.getDescription(),
                saved
        ));

        return saved;
    }

    /**
     * Player submits an answer.
     * Uses State pattern — puzzle must be ACTIVE to be attempted.
     * On success, fires Observer event and activates next puzzle.
     */
    public boolean submitAnswer(Long sessionId, Long puzzleId, String answer) {
        Session session = getSessionById(sessionId);

        if (session.getState() != RoomState.RUNNING) {
            throw new RuntimeException("Session is not running.");
        }

        Puzzle puzzle = puzzleRepository.findById(puzzleId)
                .orElseThrow(() -> new RuntimeException("Puzzle not found"));

        // State check
        if (puzzle.getState() == PuzzleState.LOCKED) {
            throw new RuntimeException("This puzzle is still locked.");
        }
        if (puzzle.getState() == PuzzleState.SOLVED) {
            throw new RuntimeException("Puzzle already solved.");
        }

        puzzle.setState(PuzzleState.ATTEMPTING);

        boolean correct = puzzle.validate(answer);

        if (correct) {
            puzzle.markSolved();
            puzzleRepository.save(puzzle);

            // Activate next puzzle
            List<Puzzle> puzzles = puzzleRepository.findByRoomIdOrderByOrderIndexAsc(session.getRoom().getId());
            int nextIndex = puzzle.getOrderIndex() + 1;

            if (nextIndex < puzzles.size()) {
                Puzzle next = puzzles.get(nextIndex);
                next.activate();
                puzzleRepository.save(next);
                session.setCurrentPuzzleIndex(nextIndex);

                eventManager.notify(new GameEvent(
                        GameEvent.EventType.PUZZLE_SOLVED,
                        sessionId,
                        "Puzzle solved: " + puzzle.getTitle() + ". Next: " + next.getTitle(),
                        puzzle
                ));
            } else {
                // All puzzles solved — session complete
                session.setState(RoomState.COMPLETED);
                session.setEndTime(LocalDateTime.now());
                GameEngine.getInstance().removeSession(sessionId);

                eventManager.notify(new GameEvent(
                        GameEvent.EventType.SESSION_COMPLETED,
                        sessionId,
                        "Room escaped! All puzzles solved.",
                        session
                ));
            }
            sessionRepository.save(session);
        } else {
            puzzle.setState(PuzzleState.ACTIVE);
            puzzleRepository.save(puzzle);

            eventManager.notify(new GameEvent(
                    GameEvent.EventType.PUZZLE_FAILED,
                    sessionId,
                    "Wrong answer for: " + puzzle.getTitle(),
                    puzzle
            ));
        }

        return correct;
    }

    /**
     * GM sends a hint to players manually.
     */
    public void sendHint(Long sessionId, String hintMessage) {
        Session session = getSessionById(sessionId);
        session.setGmHintMessage(hintMessage);
        sessionRepository.save(session);

        eventManager.notify(new GameEvent(
                GameEvent.EventType.HINT_SENT,
                sessionId,
                hintMessage,
                null
        ));
    }

    /**
     * GM pauses the session.
     */
    public Session pauseSession(Long sessionId) {
        Session session = getSessionById(sessionId);
        session.setState(RoomState.PAUSED);
        sessionRepository.save(session);

        eventManager.notify(new GameEvent(
                GameEvent.EventType.SESSION_PAUSED,
                sessionId,
                "Session paused by Game Master.",
                null
        ));
        return session;
    }

    /**
     * GM resumes a paused session.
     */
    public Session resumeSession(Long sessionId) {
        Session session = getSessionById(sessionId);
        session.setState(RoomState.RUNNING);
        return sessionRepository.save(session);
    }

    /**
     * GM switches difficulty mid-session using Strategy pattern.
     */
    public Session changeDifficulty(Long sessionId, DifficultyLevel newDifficulty) {
        Session session = getSessionById(sessionId);
        session.setDifficulty(newDifficulty);
        sessionRepository.save(session);

        DifficultyStrategy strategy = strategyFactory.getStrategy(newDifficulty);
        eventManager.notify(new GameEvent(
                GameEvent.EventType.DIFFICULTY_CHANGED,
                sessionId,
                "Difficulty changed to: " + strategy.getDescription(),
                null
        ));
        return session;
    }

    public Session getSessionById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found: " + id));
    }

    public List<String> getGMEventLog() {
        return gmListener.getEventLog();
    }

    public List<String> getPlayerNotifications() {
        return playerListener.getNotifications();
    }
}
