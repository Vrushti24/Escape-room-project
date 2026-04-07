package com.escaperoom.patterns.prototype;

import com.escaperoom.enums.PuzzleState;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Room;
import com.escaperoom.model.SmartDevice;
import com.escaperoom.patterns.factory.CipherPuzzle;
import com.escaperoom.patterns.factory.LogicPuzzle;
import com.escaperoom.patterns.factory.MorsePuzzle;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Prototype
 * Clones an existing Room into a new Room object.
 * The admin can use an existing room as a template and create a new themed version
 * without rebuilding every puzzle and device from scratch.
 */
@Component
public class RoomPrototype {

    /**
     * Deep-clones a Room. The cloned room gets a new theme but copies
     * all puzzles, devices, difficulty, and time settings from the original.
     */
    public Room clone(Room original, String newTheme) {
        Room cloned = new Room();
        cloned.setTheme(newTheme);
        cloned.setDescription("Cloned from: " + original.getTheme() + ". " + (original.getDescription() != null ? original.getDescription() : ""));
        cloned.setDifficulty(original.getDifficulty());
        cloned.setTimeLimitMinutes(original.getTimeLimitMinutes());
        cloned.setMaxHints(original.getMaxHints());

        // Deep clone puzzles
        List<Puzzle> clonedPuzzles = new ArrayList<>();
        for (Puzzle p : original.getPuzzles()) {
            Puzzle copy = clonePuzzle(p);
            copy.setRoom(cloned);
            clonedPuzzles.add(copy);
        }
        cloned.setPuzzles(clonedPuzzles);

        // Deep clone devices
        List<SmartDevice> clonedDevices = new ArrayList<>();
        for (SmartDevice d : original.getDevices()) {
            SmartDevice copy = new SmartDevice();
            copy.setName(d.getName());
            copy.setDeviceType(d.getDeviceType());
            copy.setMetadata(d.getMetadata());
            copy.setRoom(cloned);
            clonedDevices.add(copy);
        }
        cloned.setDevices(clonedDevices);

        System.out.println("[RoomPrototype] Cloned room '" + original.getTheme() + "' -> '" + newTheme + "'");
        return cloned;
    }

    private Puzzle clonePuzzle(Puzzle original) {
        Puzzle copy;
        switch (original.getType()) {
            case CIPHER -> copy = new CipherPuzzle();
            case MORSE  -> copy = new MorsePuzzle();
            default     -> copy = new LogicPuzzle();
        }
        copy.setTitle(original.getTitle());
        copy.setDescription(original.getDescription());
        copy.setAnswer(original.getAnswer());
        copy.setOrderIndex(original.getOrderIndex());
        copy.setState(PuzzleState.LOCKED);
        copy.setHints(new ArrayList<>(original.getHints()));
        return copy;
    }
}
