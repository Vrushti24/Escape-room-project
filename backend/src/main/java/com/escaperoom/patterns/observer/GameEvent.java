package com.escaperoom.patterns.observer;

/**
 * PATTERN: Observer (Event object)
 * Carries information about what happened in the game.
 */
public class GameEvent {

    public enum EventType {
        PUZZLE_SOLVED,
        PUZZLE_FAILED,
        HINT_REQUESTED,
        HINT_SENT,
        DEVICE_TRIGGERED,
        SESSION_STARTED,
        SESSION_PAUSED,
        SESSION_COMPLETED,
        DIFFICULTY_CHANGED
    }

    private final EventType type;
    private final Long sessionId;
    private final String message;
    private final Object payload;

    public GameEvent(EventType type, Long sessionId, String message, Object payload) {
        this.type = type;
        this.sessionId = sessionId;
        this.message = message;
        this.payload = payload;
    }

    public EventType getType()     { return type; }
    public Long getSessionId()     { return sessionId; }
    public String getMessage()     { return message; }
    public Object getPayload()     { return payload; }
}
