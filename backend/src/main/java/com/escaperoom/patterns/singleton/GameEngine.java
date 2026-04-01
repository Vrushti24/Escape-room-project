package com.escaperoom.patterns.singleton;

import com.escaperoom.model.Session;

import java.util.HashMap;
import java.util.Map;

/**
 * PATTERN: Singleton
 * Only one GameEngine instance can exist.
 * It holds all active sessions and acts as the central controller.
 */
public class GameEngine {

    private static GameEngine instance;

    // Tracks all active sessions by sessionId
    private final Map<Long, Session> activeSessions = new HashMap<>();

    private GameEngine() {
        System.out.println("GameEngine initialized.");
    }

    public static synchronized GameEngine getInstance() {
        if (instance == null) {
            instance = new GameEngine();
        }
        return instance;
    }

    public void registerSession(Session session) {
        activeSessions.put(session.getId(), session);
        System.out.println("Session registered: " + session.getId());
    }

    public void removeSession(Long sessionId) {
        activeSessions.remove(sessionId);
        System.out.println("Session ended: " + sessionId);
    }

    public Session getSession(Long sessionId) {
        return activeSessions.get(sessionId);
    }

    public Map<Long, Session> getAllActiveSessions() {
        return activeSessions;
    }

    public int getActiveSessionCount() {
        return activeSessions.size();
    }
}
