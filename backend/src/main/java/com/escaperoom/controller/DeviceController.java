package com.escaperoom.controller;

import com.escaperoom.model.SmartDevice;
import com.escaperoom.service.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<SmartDevice>> getDevicesByRoom(@PathVariable Long roomId) {
        return ResponseEntity.ok(deviceService.getDevicesByRoom(roomId));
    }

    @PostMapping("/{id}/on")
    public ResponseEntity<SmartDevice> turnOn(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.turnOn(id));
    }

    @PostMapping("/{id}/off")
    public ResponseEntity<SmartDevice> turnOff(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.turnOff(id));
    }

    @PostMapping("/{id}/lock")
    public ResponseEntity<SmartDevice> lock(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.lock(id));
    }

    @PostMapping("/{id}/unlock")
    public ResponseEntity<SmartDevice> unlock(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.unlock(id));
    }

    /** Undo last GM device action (Command pattern) */
    @PostMapping("/undo")
    public ResponseEntity<Void> undo() {
        deviceService.undoLastAction();
        return ResponseEntity.ok().build();
    }
}
