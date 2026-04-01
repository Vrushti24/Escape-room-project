package com.escaperoom.patterns.observer;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Observer (Publisher)
 * Holds a list of listeners and notifies them all when an event occurs.
 * GMDashboard and PlayerInterface both subscribe to this.
 */
@Component
public class EventManager {

    private final List<GameEventListener> listeners = new ArrayList<>();

    public void subscribe(GameEventListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(GameEventListener listener) {
        listeners.remove(listener);
    }

    public void notify(GameEvent event) {
        System.out.println("[EventManager] Broadcasting: " + event.getType() + " for session " + event.getSessionId());
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}
