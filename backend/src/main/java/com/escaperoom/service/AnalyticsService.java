package com.escaperoom.service;

import com.escaperoom.enums.PuzzleState;
import com.escaperoom.enums.RoomState;
import com.escaperoom.model.Analytics;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Session;
import com.escaperoom.repository.AnalyticsRepository;
import com.escaperoom.repository.PuzzleRepository;
import com.escaperoom.repository.SessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final SessionRepository sessionRepository;
    private final PuzzleRepository puzzleRepository;

    public AnalyticsService(AnalyticsRepository analyticsRepository,
                            SessionRepository sessionRepository,
                            PuzzleRepository puzzleRepository) {
        this.analyticsRepository = analyticsRepository;
        this.sessionRepository = sessionRepository;
        this.puzzleRepository = puzzleRepository;
    }

    /** Called when a session ends — records analytics */
    public Analytics recordSession(Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        List<Puzzle> puzzles = puzzleRepository.findByRoomIdOrderByOrderIndexAsc(session.getRoom().getId());
        long solved = puzzles.stream().filter(p -> p.getState() == PuzzleState.SOLVED).count();

        int totalSeconds = 0;
        if (session.getStartTime() != null) {
            LocalDateTime end = session.getEndTime() != null ? session.getEndTime() : LocalDateTime.now();
            totalSeconds = (int) ChronoUnit.SECONDS.between(session.getStartTime(), end);
        }

        Analytics analytics = new Analytics();
        analytics.setSessionId(sessionId);
        analytics.setRoomId(session.getRoom().getId());
        analytics.setRoomTheme(session.getRoom().getTheme());
        analytics.setEscaped(session.getState() == RoomState.COMPLETED);
        analytics.setTotalTimeSeconds(totalSeconds);
        analytics.setHintsUsed(session.getHintsUsed());
        analytics.setPuzzlesSolved((int) solved);
        analytics.setTotalPuzzles(puzzles.size());
        analytics.setDifficulty(session.getDifficulty() != null ? session.getDifficulty().name() : "MEDIUM");
        analytics.setCompletedAt(LocalDateTime.now());

        return analyticsRepository.save(analytics);
    }

    /** Summary stats for the analytics dashboard */
    public Map<String, Object> getDashboardStats() {
        List<Analytics> all = analyticsRepository.findAllOrderedByDate();

        long totalSessions = all.size();
        long totalEscaped = all.stream().filter(Analytics::isEscaped).count();
        double escapeRate = totalSessions > 0 ? (double) totalEscaped / totalSessions * 100 : 0;

        OptionalDouble avgTime = all.stream()
                .filter(Analytics::isEscaped)
                .mapToInt(Analytics::getTotalTimeSeconds)
                .average();

        OptionalDouble avgHints = all.stream()
                .mapToInt(Analytics::getHintsUsed)
                .average();

        // Per-room stats
        Map<String, Map<String, Object>> roomStats = new LinkedHashMap<>();
        for (Analytics a : all) {
            roomStats.computeIfAbsent(a.getRoomTheme(), k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("theme", a.getRoomTheme()); m.put("roomId", a.getRoomId());
                m.put("total", 0L); m.put("escaped", 0L);
                return m;
            });
            Map<String, Object> rs = roomStats.get(a.getRoomTheme());
            rs.put("total", (Long) rs.get("total") + 1);
            if (a.isEscaped()) rs.put("escaped", (Long) rs.get("escaped") + 1);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSessions", totalSessions);
        result.put("totalEscaped", totalEscaped);
        result.put("escapeRate", Math.round(escapeRate));
        result.put("avgEscapeTimeSeconds", avgTime.isPresent() ? (int) avgTime.getAsDouble() : 0);
        result.put("avgHintsUsed", avgHints.isPresent() ? Math.round(avgHints.getAsDouble() * 10.0) / 10.0 : 0);
        result.put("roomStats", new ArrayList<>(roomStats.values()));
        result.put("recentSessions", all.stream().limit(10).toList());
        return result;
    }

    public List<Analytics> getAllAnalytics() {
        return analyticsRepository.findAllOrderedByDate();
    }
}
