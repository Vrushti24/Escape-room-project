package com.escaperoom.service;

import com.escaperoom.model.SmartDevice;
import com.escaperoom.patterns.command.CommandHistory;
import com.escaperoom.repository.SmartDeviceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceService {

    private final SmartDeviceRepository deviceRepository;
    private final CommandHistory commandHistory;

    public DeviceService(SmartDeviceRepository deviceRepository, CommandHistory commandHistory) {
        this.deviceRepository = deviceRepository;
        this.commandHistory = commandHistory;
    }

    public SmartDevice getDevice(Long deviceId) {
        return deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("Device not found: " + deviceId));
    }

    public List<SmartDevice> getDevicesByRoom(Long roomId) {
        return deviceRepository.findByRoomId(roomId);
    }

    /** GM turns a device on — wrapped in Command for undo support */
    public SmartDevice turnOn(Long deviceId) {
        SmartDevice device = getDevice(deviceId);
        commandHistory.turnOn(device);
        return deviceRepository.save(device);
    }

    /** GM turns a device off */
    public SmartDevice turnOff(Long deviceId) {
        SmartDevice device = getDevice(deviceId);
        commandHistory.turnOff(device);
        return deviceRepository.save(device);
    }

    /** GM locks a device */
    public SmartDevice lock(Long deviceId) {
        SmartDevice device = getDevice(deviceId);
        commandHistory.lock(device);
        return deviceRepository.save(device);
    }

    /** GM unlocks a device */
    public SmartDevice unlock(Long deviceId) {
        SmartDevice device = getDevice(deviceId);
        commandHistory.unlock(device);
        return deviceRepository.save(device);
    }

    /** Undo last GM action */
    public void undoLastAction() {
        commandHistory.undo();
    }
}
