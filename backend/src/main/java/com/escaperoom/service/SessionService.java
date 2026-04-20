package com.escaperoom.service;

import com.escaperoom.enums.DifficultyLevel;
import com.escaperoom.enums.PuzzleState;
import com.escaperoom.enums.RoomState;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Room;
import com.escaperoom.model.Session;
import com.escaperoom.patterns.facade.GameFacade;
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
    private final GameFacade gameFacade;
    private final AutoHintService autoHintService;
    private final AnalyticsService analyticsService;

    public SessionService(SessionRepository sessionRepository,
                          PuzzleRepository puzzleRepository,
                          RoomService roomService,
                          EventManager eventManager,
                          GMDashboardListener gmListener,
                          PlayerInterfaceListener playerListener,
                          DifficultyStrategyFactory strategyFactory,
                          GameFacade gameFacade,
                          AutoHintService autoHintService,
                          AnalyticsService analyticsService) {
        this.sessionRepository = sessionRepository;
        this.puzzleRepository = puzzleRepository;
        this.roomService = roomService;
        this.eventManager = eventManager;
        this.gmListener = gmListener;
        this.playerListener = playerListener;
        this.strategyFactory = strategyFactory;
        this.gameFacade = gameFacade;
        this.autoHintService = autoHintService;
        this.analyticsService = analyticsService;
    }

    public Session startSession(Long roomId, DifficultyLevel difficulty) {
        Room room = roomService.getRoomById(roomId);

        eventManager.subscribe(gmListener);
        eventManager.subscribe(playerListener);

        DifficultyStrategy strategy = strategyFactory.getStrategy(difficulty);

        Session session = new Session();
        session.setRoom(room);
        session.setDifficulty(difficulty);
        session.setState(RoomState.RUNNING);
        session.setStartTime(LocalDateTime.now());

        List<Puzzle> puzzles = puzzleRepository.findByRoomIdOrderByOrderIndexAsc(roomId);
        if (!puzzles.isEmpty()) {
            puzzles.get(0).setState(PuzzleState.ACTIVE);
            puzzleRepository.save(puzzles.get(0));
        }

        Session saved = sessionRepository.save(session);
        GameEngine.getInstance().registerSession(saved);
        autoHintService.recordPuzzleStart(saved.getId());

        eventManager.notify(new GameEvent(
                GameEvent.EventType.SESSION_STARTED,
                saved.getId(),
                "Session started for room: " + room.getTheme() + " | Difficulty: " + strategy.getDescription(),
                saved
        ));

        return saved;
    }

    /** Uses GameFacade (Facade pattern) — one call handles everything */
    public boolean submitAnswer(Long sessionId, Long puzzleId, String answer) {
        Session session = getSessionById(sessionId);

        if (session.getState() != RoomState.RUNNING)
            throw new RuntimeException("Session is not running.");

        Puzzle puzzle = puzzleRepository.findById(puzzleId)
                .orElseThrow(() -> new RuntimeException("Puzzle not found"));

        boolean correct = gameFacade.solvePuzzle(session, puzzle.getId(), answer);

        if (correct) {
            autoHintService.recordPuzzleStart(sessionId);
            Session updated = getSessionById(sessionId);
            if (updated.getState() == RoomState.COMPLETED) {
                analyticsService.recordSession(sessionId);
                autoHintService.clearSession(sessionId);
            }
        }

        return correct;
    }

    public void sendHint(Long sessionId, String hintMessage) {
        Session session = getSessionById(sessionId);
        session.setGmHintMessage(hintMessage);
        session.setHintsUsed(session.getHintsUsed() + 1);
        sessionRepository.save(session);
        eventManager.notify(new GameEvent(
                GameEvent.EventType.HINT_SENT, sessionId, hintMessage, null));
    }

    public Session pauseSession(Long sessionId) {
        Session session = getSessionById(sessionId);
        session.setState(RoomState.PAUSED);
        sessionRepository.save(session);
        eventManager.notify(new GameEvent(
                GameEvent.EventType.SESSION_PAUSED, sessionId, "Session paused by Game Master.", null));
        return session;
    }

    public Session resumeSession(Long sessionId) {
        Session session = getSessionById(sessionId);
        session.setState(RoomState.RUNNING);
        return sessionRepository.save(session);
    }

    public Session changeDifficulty(Long sessionId, DifficultyLevel newDifficulty) {
        Session session = getSessionById(sessionId);
        session.setDifficulty(newDifficulty);
        sessionRepository.save(session);
        DifficultyStrategy strategy = strategyFactory.getStrategy(newDifficulty);
        eventManager.notify(new GameEvent(
                GameEvent.EventType.DIFFICULTY_CHANGED, sessionId,
                "Difficulty changed to: " + strategy.getDescription(), null));
        return session;
    }

    public Session getSessionById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found: " + id));
    }

    public List<String> getGMEventLog()          { return gmListener.getEventLog(); }
    public List<String> getPlayerNotifications() { return playerListener.getNotifications(); }
}