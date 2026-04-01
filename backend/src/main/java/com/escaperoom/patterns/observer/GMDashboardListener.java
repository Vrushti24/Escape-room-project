package com.escaperoom.patterns.observer;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Observer (Subscriber)
 * The GM dashboard listens to all game events.
 * Stores a log so the GM can see everything that happened.
 */
@Component
public class GMDashboardListener implements GameEventListener {

    private final List<String> eventLog = new ArrayList<>();

    @Override
    public void onEvent(GameEvent event) {
        String log = "[GM] Session " + event.getSessionId() + " | " + event.getType() + " — " + event.getMessage();
        eventLog.add(log);
        System.out.println(log);
    }

    public List<String> getEventLog() {
        return new ArrayList<>(eventLog);
    }

    public void clearLog() {
        eventLog.clear();
    }
}
