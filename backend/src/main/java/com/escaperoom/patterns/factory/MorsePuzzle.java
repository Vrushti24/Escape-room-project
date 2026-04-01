package com.escaperoom.patterns.factory;

import com.escaperoom.enums.PuzzleType;
import com.escaperoom.model.Puzzle;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * PATTERN: Factory (Product)
 * Player is shown morse code and must decode it.
 */
@Entity
@DiscriminatorValue("MORSE")
public class MorsePuzzle extends Puzzle {

    private static final Map<String, String> MORSE_MAP = new HashMap<>();

    static {
        MORSE_MAP.put(".-", "A"); MORSE_MAP.put("-...", "B"); MORSE_MAP.put("-.-.", "C");
        MORSE_MAP.put("-..", "D"); MORSE_MAP.put(".", "E"); MORSE_MAP.put("..-.", "F");
        MORSE_MAP.put("--.", "G"); MORSE_MAP.put("....", "H"); MORSE_MAP.put("..", "I");
        MORSE_MAP.put(".---", "J"); MORSE_MAP.put("-.-", "K"); MORSE_MAP.put(".-..", "L");
        MORSE_MAP.put("--", "M"); MORSE_MAP.put("-.", "N"); MORSE_MAP.put("---", "O");
        MORSE_MAP.put(".--.", "P"); MORSE_MAP.put("--.-", "Q"); MORSE_MAP.put(".-.", "R");
        MORSE_MAP.put("...", "S"); MORSE_MAP.put("-", "T"); MORSE_MAP.put("..-", "U");
        MORSE_MAP.put("...-", "V"); MORSE_MAP.put(".--", "W"); MORSE_MAP.put("-..-", "X");
        MORSE_MAP.put("-.--", "Y"); MORSE_MAP.put("--..", "Z");
    }

    public MorsePuzzle() {
        setType(PuzzleType.MORSE);
    }

    @Override
    public boolean validate(String playerAnswer) {
        if (playerAnswer == null) return false;
        return getAnswer().trim().equalsIgnoreCase(playerAnswer.trim());
    }

    // Helper: convert plain text to morse for display
    public static String toMorse(String text) {
        Map<String, String> reverseMap = new HashMap<>();
        MORSE_MAP.forEach((k, v) -> reverseMap.put(v, k));
        StringBuilder sb = new StringBuilder();
        for (char c : text.toUpperCase().toCharArray()) {
            if (c == ' ') {
                sb.append("  ");
            } else {
                sb.append(reverseMap.getOrDefault(String.valueOf(c), "?")).append(" ");
            }
        }
        return sb.toString().trim();
    }
}
