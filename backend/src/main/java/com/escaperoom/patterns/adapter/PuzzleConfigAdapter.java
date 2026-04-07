package com.escaperoom.patterns.adapter;

import com.escaperoom.enums.PuzzleType;
import com.escaperoom.model.Puzzle;
import com.escaperoom.patterns.factory.PuzzleFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * PATTERN: Adapter
 * Adapts an external puzzle configuration format (JSON map) into
 * the system's standard Puzzle objects.
 *
 * Without this adapter, the system only knows how to create puzzles
 * through the PuzzleFactory with explicit fields. With the adapter,
 * we can accept puzzle data in any external format and convert it.
 *
 * Real-world use: load puzzles from a config file, external API, or
 * a different application's data format.
 */
@Component
public class PuzzleConfigAdapter {

    private final PuzzleFactory puzzleFactory;

    public PuzzleConfigAdapter(PuzzleFactory puzzleFactory) {
        this.puzzleFactory = puzzleFactory;
    }

    /**
     * Adapts a list of JSON-style maps into Puzzle objects.
     * Each map represents one puzzle with keys: title, description, answer, type, hints
     *
     * Example input:
     * [
     *   { "title": "The Clock", "answer": "midnight", "type": "LOGIC", "description": "...", "hints": ["..."] }
     * ]
     */
    public List<Puzzle> adaptFromJsonConfig(List<Map<String, Object>> jsonConfigs) {
        List<Puzzle> puzzles = new ArrayList<>();
        int index = 0;

        for (Map<String, Object> config : jsonConfigs) {
            try {
                String typeStr = (String) config.getOrDefault("type", "LOGIC");
                PuzzleType type = PuzzleType.valueOf(typeStr.toUpperCase());

                Puzzle puzzle = puzzleFactory.createPuzzle(type);
                puzzle.setTitle((String) config.getOrDefault("title", "Untitled Puzzle"));
                puzzle.setDescription((String) config.getOrDefault("description", ""));
                puzzle.setAnswer((String) config.getOrDefault("answer", ""));
                puzzle.setOrderIndex(index++);

                Object hintsObj = config.get("hints");
                if (hintsObj instanceof List<?> hintList) {
                    for (Object h : hintList) {
                        puzzle.getHints().add(h.toString());
                    }
                }

                puzzles.add(puzzle);
                System.out.println("[PuzzleConfigAdapter] Adapted puzzle: " + puzzle.getTitle());
            } catch (Exception e) {
                System.err.println("[PuzzleConfigAdapter] Failed to adapt puzzle config: " + e.getMessage());
            }
        }
        return puzzles;
    }

    /**
     * Adapts a single puzzle config map into a Puzzle object.
     */
    public Puzzle adaptSingle(Map<String, Object> config, int orderIndex) {
        List<Map<String, Object>> single = new ArrayList<>();
        single.add(config);
        List<Puzzle> result = adaptFromJsonConfig(single);
        if (!result.isEmpty()) {
            result.get(0).setOrderIndex(orderIndex);
            return result.get(0);
        }
        throw new RuntimeException("Failed to adapt puzzle config");
    }
}
