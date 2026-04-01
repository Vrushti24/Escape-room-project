package com.escaperoom.patterns.factory;

import com.escaperoom.enums.PuzzleType;
import com.escaperoom.model.Puzzle;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * PATTERN: Factory (Product)
 * A puzzle where the player has to decode a Caesar cipher.
 * The answer stored is the plain text; player submits decoded text.
 */
@Entity
@DiscriminatorValue("CIPHER")
public class CipherPuzzle extends Puzzle {

    private int shift = 3; // Caesar cipher shift

    public CipherPuzzle() {
        setType(PuzzleType.CIPHER);
    }

    @Override
    public boolean validate(String playerAnswer) {
        if (playerAnswer == null) return false;
        // Case-insensitive comparison
        return getAnswer().trim().equalsIgnoreCase(playerAnswer.trim());
    }

    // Helper: encode plain text to Caesar cipher for display
    public String encode(String plainText) {
        StringBuilder sb = new StringBuilder();
        for (char c : plainText.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                sb.append((char) ((c - base + shift) % 26 + base));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
