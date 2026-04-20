package com.escaperoom.controller;

import com.escaperoom.enums.DifficultyLevel;
import com.escaperoom.model.Room;
import com.escaperoom.patterns.prototype.RoomPrototype;
import com.escaperoom.repository.RoomRepository;
import com.escaperoom.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;
    private final RoomPrototype roomPrototype;
    private final RoomRepository roomRepository;

    public RoomController(RoomService roomService, RoomPrototype roomPrototype, RoomRepository roomRepository) {
        this.roomService = roomService;
        this.roomPrototype = roomPrototype;
        this.roomRepository = roomRepository;
    }

    @GetMapping
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> getRoom(@PathVariable Long id) {
        return ResponseEntity.ok(roomService.getRoomById(id));
    }

    @PostMapping
    public ResponseEntity<Room> createRoom(@RequestBody CreateRoomRequest request) {
        Room room = roomService.createRoom(
                request.theme(), request.description(), request.difficulty(),
                request.timeLimitMinutes(), request.maxHints(),
                request.puzzles(), request.devices()
        );
        return ResponseEntity.ok(room);
    }

    /** PROTOTYPE PATTERN — clone an existing room with a new theme */
    @PostMapping("/{id}/clone")
    public ResponseEntity<Room> cloneRoom(@PathVariable Long id, @RequestBody CloneRequest request) {
        Room original = roomService.getRoomById(id);
        Room cloned = roomPrototype.clone(original, request.newTheme());
        return ResponseEntity.ok(roomRepository.save(cloned));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }

    public record CreateRoomRequest(
            String theme, String description, DifficultyLevel difficulty,
            int timeLimitMinutes, int maxHints,
            List<RoomService.PuzzleRequest> puzzles,
            List<RoomService.DeviceRequest> devices) {}

    public record CloneRequest(String newTheme) {}
}