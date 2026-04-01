package com.escaperoom.patterns.command;

import com.escaperoom.model.SmartDevice;

/**
 * PATTERN: Command (Concrete implementations)
 * Each command encapsulates one GM action on a device.
 * All support undo().
 */
class DeviceCommands {
    public class LockCommand implements DeviceCommand {
        private final SmartDevice device;

        public LockCommand(SmartDevice device) {
            this.device = device;
        }

        @Override
        public void execute() {
            device.lock();
            System.out.println("[Command] Locked: " + device.getName());
        }

        @Override
        public void undo() {
            device.unlock();
            System.out.println("[Command] Undo lock -> Unlocked: " + device.getName());
        }

        @Override
        public String getDescription() {
            return "Lock device: " + device.getName();
        }
    }

    class UnlockCommand implements DeviceCommand {
        private final SmartDevice device;

        public UnlockCommand(SmartDevice device) {
            this.device = device;
        }

        @Override
        public void execute() {
            device.unlock();
            System.out.println("[Command] Unlocked: " + device.getName());
        }

        @Override
        public void undo() {
            device.lock();
            System.out.println("[Command] Undo unlock -> Locked: " + device.getName());
        }

        @Override
        public String getDescription() {
            return "Unlock device: " + device.getName();
        }
    }

    class TurnOnCommand implements DeviceCommand {
        private final SmartDevice device;

        public TurnOnCommand(SmartDevice device) {
            this.device = device;
        }

        @Override
        public void execute() {
            device.turnOn();
            System.out.println("[Command] Turned ON: " + device.getName());
        }

        @Override
        public void undo() {
            device.turnOff();
            System.out.println("[Command] Undo ON -> OFF: " + device.getName());
        }

        @Override
        public String getDescription() {
            return "Turn on device: " + device.getName();
        }
    }

    class TurnOffCommand implements DeviceCommand {
        private final SmartDevice device;

        public TurnOffCommand(SmartDevice device) {
            this.device = device;
        }

        @Override
        public void execute() {
            device.turnOff();
            System.out.println("[Command] Turned OFF: " + device.getName());
        }

        @Override
        public void undo() {
            device.turnOn();
            System.out.println("[Command] Undo OFF -> ON: " + device.getName());
        }

        @Override
        public String getDescription() {
            return "Turn off device: " + device.getName();
        }
    }
}
