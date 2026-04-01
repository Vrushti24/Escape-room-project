package com.escaperoom.patterns.composite;

import com.escaperoom.enums.DeviceState;

/**
 * PATTERN: Composite (Component interface)
 * Both individual devices and groups of devices implement this.
 * GM can call turnOn() on a single light OR on an entire floor.
 */
public interface DeviceComponent {
    void turnOn();
    void turnOff();
    void lock();
    void unlock();
    String getName();
    DeviceState getState();
}
