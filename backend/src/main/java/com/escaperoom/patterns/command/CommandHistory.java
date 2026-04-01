package com.escaperoom.patterns.command;

import com.escaperoom.model.SmartDevice;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * PATTERN: Command (Invoker)
 * Executes commands and maintains a history stack for undo.
 */
@Component
public class CommandHistory {

    private final Deque<DeviceCommand> history = new ArrayDeque<>();

    public void execute(DeviceCommand command) {
        command.execute();
        history.push(command);
    }

    public void undo() {
        if (!history.isEmpty()) {
            DeviceCommand last = history.pop();
            last.undo();
        } else {
            System.out.println("[CommandHistory] Nothing to undo.");
        }
    }

    public boolean hasHistory() {
        return !history.isEmpty();
    }

    public void clear() {
        history.clear();
    }
    // Factory methods so callers don't import concrete classes
    public void lock(SmartDevice device) {
        execute(new DeviceCommands().new LockCommand(device));
    }

    public void unlock(SmartDevice device) {
        execute(new DeviceCommands().new UnlockCommand(device));
    }

    public void turnOn(SmartDevice device) {
        execute(new DeviceCommands().new TurnOnCommand(device));
    }

    public void turnOff(SmartDevice device) {
        execute(new DeviceCommands().new TurnOffCommand(device));
    }
}
