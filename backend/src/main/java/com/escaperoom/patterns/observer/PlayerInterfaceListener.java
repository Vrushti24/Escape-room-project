package com.escaperoom.patterns.observer;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Observer (Subscriber)
 * The player interface listens for hints and puzzle unlock events.
 * Stores latest notifications so the frontend can poll and display them.
 */
@Component
public class PlayerInterfaceListener implements GameEventListener {

    private final List<String> notifications = new ArrayList<>();

    @Override
    public void onEvent(GameEvent event) {
        switch (event.getType()) {
            case HINT_SENT ->
                notifications.add("Hint from GM: " + event.getMessage());
            case PUZZLE_SOLVED ->
                notifications.add("Puzzle solved! " + event.getMessage());
            case SESSION_COMPLETED ->
                notifications.add("Congratulations! You escaped! " + event.getMessage());
            case SESSION_PAUSED ->
                notifications.add("Session paused by Game Master.");
            default -> { /* player doesn't need to know about other events */ }
        }
    }

   public List<String> getNotifications() {
        List<String> copy = new ArrayList<>(notifications);
        notifications.clear();
        return copy;
    }

    public void clearNotifications() {
        notifications.clear();
    }
}
