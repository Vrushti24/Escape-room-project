package com.escaperoom.service;

import com.escaperoom.enums.DifficultyLevel;
import com.escaperoom.enums.PuzzleType;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Room;
import com.escaperoom.model.SmartDevice;
import com.escaperoom.patterns.builder.RoomBuilder;
import com.escaperoom.patterns.factory.PuzzleFactory;
import com.escaperoom.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomBuilder roomBuilder;
    private final PuzzleFactory puzzleFactory;

    public RoomService(RoomRepository roomRepository, RoomBuilder roomBuilder, PuzzleFactory puzzleFactory) {
        this.roomRepository = roomRepository;
        this.roomBuilder = roomBuilder;
        this.puzzleFactory = puzzleFactory;
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found: " + id));
    }

    /**
     * Uses Builder pattern to create a room with puzzles and devices
     */
    public Room createRoom(String theme, String description,
                           DifficultyLevel difficulty, int timeLimit, int maxHints,
                           List<PuzzleRequest> puzzleRequests,
                           List<DeviceRequest> deviceRequests) {

        roomBuilder.setTheme(theme)
                   .setDescription(description)
                   .setDifficulty(difficulty)
                   .setTimeLimit(timeLimit)
                   .setMaxHints(maxHints);

        // Use Factory to create each puzzle
        for (PuzzleRequest pr : puzzleRequests) {
            Puzzle puzzle = puzzleFactory.createPuzzle(pr.type());
            puzzle.setTitle(pr.title());
            puzzle.setDescription(pr.description());
            puzzle.setAnswer(pr.answer());
            puzzle.getHints().addAll(pr.hints());
            roomBuilder.addPuzzle(puzzle);
        }

        for (DeviceRequest dr : deviceRequests) {
            SmartDevice device = new SmartDevice();
            device.setName(dr.name());
            device.setDeviceType(dr.deviceType());
            device.setMetadata(dr.metadata());
            roomBuilder.addDevice(device);
        }

        Room room = roomBuilder.build();
        return roomRepository.save(room);
    }

    public void deleteRoom(Long id) {
        roomRepository.deleteById(id);
    }

    // Simple request records for cleaner API
    public record PuzzleRequest(String title, String description, String answer,
                                PuzzleType type, List<String> hints) {}

    public record DeviceRequest(String name, String deviceType, String metadata) {}
}
