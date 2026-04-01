package com.escaperoom.patterns.builder;

import com.escaperoom.enums.DifficultyLevel;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Room;
import com.escaperoom.model.SmartDevice;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Builder
 * Constructs a Room object step by step.
 * The admin builds rooms by chaining method calls.
 */
@Component
public class RoomBuilder {

    private String theme;
    private String description;
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;
    private int timeLimitMinutes = 60;
    private int maxHints = 3;
    private final List<Puzzle> puzzles = new ArrayList<>();
    private final List<SmartDevice> devices = new ArrayList<>();

    public RoomBuilder setTheme(String theme) {
        this.theme = theme;
        return this;
    }

    public RoomBuilder setDescription(String description) {
        this.description = description;
        return this;
    }

    public RoomBuilder setDifficulty(DifficultyLevel difficulty) {
        this.difficulty = difficulty;
        return this;
    }

    public RoomBuilder setTimeLimit(int minutes) {
        this.timeLimitMinutes = minutes;
        return this;
    }

    public RoomBuilder setMaxHints(int maxHints) {
        this.maxHints = maxHints;
        return this;
    }

    public RoomBuilder addPuzzle(Puzzle puzzle) {
        puzzle.setOrderIndex(this.puzzles.size());
        this.puzzles.add(puzzle);
        return this;
    }

    public RoomBuilder addDevice(SmartDevice device) {
        this.devices.add(device);
        return this;
    }

    public Room build() {
        Room room = new Room();
        room.setTheme(theme);
        room.setDescription(description);
        room.setDifficulty(difficulty);
        room.setTimeLimitMinutes(timeLimitMinutes);
        room.setMaxHints(maxHints);

        puzzles.forEach(p -> p.setRoom(room));
        devices.forEach(d -> d.setRoom(room));

        room.getPuzzles().addAll(puzzles);
        room.getDevices().addAll(devices);

        // Reset builder for reuse
        reset();
        return room;
    }

    private void reset() {
        this.theme = null;
        this.description = null;
        this.difficulty = DifficultyLevel.MEDIUM;
        this.timeLimitMinutes = 60;
        this.maxHints = 3;
        this.puzzles.clear();
        this.devices.clear();
    }
}
