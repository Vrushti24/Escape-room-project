package com.escaperoom.patterns.observer;

/**
 * PATTERN: Observer (Interface)
 * Any component that wants to react to game events implements this.
 */
public interface GameEventListener {
    void onEvent(GameEvent event);
}
