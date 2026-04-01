package com.escaperoom.patterns.command;

/**
 * PATTERN: Command (Interface)
 * Every GM device action is wrapped in a Command object.
 * This allows undo, logging, and queuing of actions.
 */
public interface DeviceCommand {
    void execute();
    void undo();
    String getDescription();
}
