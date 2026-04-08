package com.escaperoom.service;

import com.escaperoom.enums.PuzzleState;
import com.escaperoom.enums.RoomState;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Session;
import com.escaperoom.patterns.observer.EventManager;
import com.escaperoom.patterns.observer.GameEvent;
import com.escaperoom.patterns.strategy.DifficultyStrategy;
import com.escaperoom.patterns.strategy.DifficultyStrategyFactory;
import com.escaperoom.repository.PuzzleRepository;
import com.escaperoom.repository.SessionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Auto-Hint Engine
 * Polls every 30 seconds. If a player has been stuck on a puzzle
 * longer than the strategy's threshold, fires an automatic hint.
 */
@Service
public class AutoHintService {

    private final SessionRepository sessionRepository;
    private final PuzzleRepository puzzleRepository;
    private final EventManager eventManager;
    private final DifficultyStrategyFactory strategyFactory;

    // Tracks when each session started its current puzzle (sessionId -> System.currentTimeMillis)
    private final Map<Long, Long> puzzleStartTimes = new HashMap<>();

    public AutoHintService(SessionRepository sessionRepository,
                           PuzzleRepository puzzleRepository,
                           EventManager eventManager,
                           DifficultyStrategyFactory strategyFactory) {
        this.sessionRepository = sessionRepository;
        this.puzzleRepository = puzzleRepository;
        this.eventManager = eventManager;
        this.strategyFactory = strategyFactory;
    }

    public void recordPuzzleStart(Long sessionId) {
        puzzleStartTimes.put(sessionId, System.currentTimeMillis());
    }

    public void clearSession(Long sessionId) {
        puzzleStartTimes.remove(sessionId);
    }

    @Scheduled(fixedDelay = 30000) // runs every 30 seconds
    public void checkForAutoHints() {
        List<Session> runningSessions = sessionRepository.findByState(RoomState.RUNNING);

        for (Session session : runningSessions) {
            if (session.getDifficulty() == null) continue;

            DifficultyStrategy strategy = strategyFactory.getStrategy(session.getDifficulty());
            long thresholdMs = strategy.getAutoHintIntervalSeconds() * 1000L;

            Long startTime = puzzleStartTimes.get(session.getId());
            if (startTime == null) {
                puzzleStartTimes.put(session.getId(), System.currentTimeMillis());
                continue;
            }

            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed >= thresholdMs) {
                fireAutoHint(session);
                puzzleStartTimes.put(session.getId(), System.currentTimeMillis());
            }
        }
    }

    private void fireAutoHint(Session session) {
        List<Puzzle> puzzles = puzzleRepository.findByRoomIdOrderByOrderIndexAsc(session.getRoom().getId());
        Puzzle active = puzzles.stream()
                .filter(p -> p.getState() == PuzzleState.ACTIVE || p.getState() == PuzzleState.ATTEMPTING)
                .findFirst().orElse(null);

        if (active == null || active.getHints().isEmpty()) return;

        int hintIndex = session.getAutoHintsSentForCurrentPuzzle();
        if (hintIndex >= active.getHints().size()) return;

        String hint = active.getHints().get(hintIndex);
        session.setAutoHintsSentForCurrentPuzzle(hintIndex + 1);
        session.setGmHintMessage("[Auto-Hint] " + hint);
        sessionRepository.save(session);

        eventManager.notify(new GameEvent(
                GameEvent.EventType.HINT_SENT,
                session.getId(),
                "[Auto-Hint] " + hint,
                null
        ));
        System.out.println("[AutoHint] Sent hint to session " + session.getId() + ": " + hint);
    }
}
