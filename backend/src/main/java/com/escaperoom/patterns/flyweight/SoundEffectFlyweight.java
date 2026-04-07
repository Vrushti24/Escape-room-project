package com.escaperoom.patterns.flyweight;

/**
 * PATTERN: Flyweight (Flyweight object)
 * Shared, immutable metadata about a sound/light effect.
 * Instead of creating a new object every time a device triggers an effect,
 * we reuse the same shared instance across all rooms and sessions.
 *
 * Intrinsic state (shared, immutable): name, fileRef, category, durationMs
 * Extrinsic state (varies per use): volume, roomId — passed in at call time
 */
public class SoundEffectFlyweight {

    private final String name;
    private final String fileRef;
    private final String category; // AMBIENT, TRIGGER, ALERT, SUCCESS
    private final int durationMs;

    public SoundEffectFlyweight(String name, String fileRef, String category, int durationMs) {
        this.name = name;
        this.fileRef = fileRef;
        this.category = category;
        this.durationMs = durationMs;
        System.out.println("[Flyweight] Created shared effect: " + name);
    }

    /** Play the effect — extrinsic state (volume, roomId) passed in here */
    public void play(int volume, Long roomId) {
        System.out.println("[Flyweight] Playing '" + name + "' at vol=" + volume
                + " in room " + roomId + " | file=" + fileRef + " | duration=" + durationMs + "ms");
    }

    public String getName()     { return name; }
    public String getFileRef()  { return fileRef; }
    public String getCategory() { return category; }
    public int getDurationMs()  { return durationMs; }
}
