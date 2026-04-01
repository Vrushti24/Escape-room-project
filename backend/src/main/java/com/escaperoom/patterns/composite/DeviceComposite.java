package com.escaperoom.patterns.composite;

import com.escaperoom.enums.DeviceState;
import com.escaperoom.model.SmartDevice;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Composite (Leaf)
 * Wraps a single SmartDevice as a DeviceComponent.
 */
class DeviceComposite{
    public class DeviceLeaf implements DeviceComponent {

        private final SmartDevice device;

        public DeviceLeaf(SmartDevice device) {
            this.device = device;
        }

        @Override public void turnOn()  { device.turnOn(); }
        @Override public void turnOff() { device.turnOff(); }
        @Override public void lock()    { device.lock(); }
        @Override public void unlock()  { device.unlock(); }
        @Override public String getName() { return device.getName(); }
        @Override public DeviceState getState() { return device.getState(); }
    }

    /**
     * PATTERN: Composite (Composite node)
     * A group of devices (e.g. "All lights in Room 1").
     * Calling turnOn() on the group turns on every device inside it.
     */
    class DeviceGroup implements DeviceComponent {

        private final String name;
        private final List<DeviceComponent> children = new ArrayList<>();

        public DeviceGroup(String name) {
            this.name = name;
        }

        public void add(DeviceComponent component) {
            children.add(component);
        }

        public void remove(DeviceComponent component) {
            children.remove(component);
        }

        @Override
        public void turnOn() {
            System.out.println("[Composite] Turning ON group: " + name);
            children.forEach(DeviceComponent::turnOn);
        }

        @Override
        public void turnOff() {
            System.out.println("[Composite] Turning OFF group: " + name);
            children.forEach(DeviceComponent::turnOff);
        }

        @Override
        public void lock() {
            children.forEach(DeviceComponent::lock);
        }

        @Override
        public void unlock() {
            children.forEach(DeviceComponent::unlock);
        }

        @Override
        public String getName() { return name; }

        @Override
        public DeviceState getState() {
            // Group state = ON if any child is ON
            return children.stream()
                    .anyMatch(c -> c.getState() == DeviceState.ON)
                    ? DeviceState.ON : DeviceState.OFF;
        }

        public List<DeviceComponent> getChildren() {
            return children;
        }
    }
}

