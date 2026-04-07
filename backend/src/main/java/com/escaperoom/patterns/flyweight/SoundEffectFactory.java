package com.escaperoom.patterns.flyweight;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * PATTERN: Flyweight (Factory / Pool)
 * Manages the pool of shared SoundEffectFlyweight instances.
 * If an effect has already been created, returns the existing one.
 * This means 100 rooms all sharing the same "creaking door" effect
 * use only ONE object in memory instead of 100.
 */
@Component
public class SoundEffectFactory {

    private final Map<String, SoundEffectFlyweight> pool = new HashMap<>();

    public SoundEffectFactory() {
        // Pre-load common effects into the pool at startup
        register("creaking_door",   "sounds/creaking_door.mp3",   "TRIGGER", 2000);
        register("thunder_rumble",  "sounds/thunder.mp3",         "AMBIENT",  4000);
        register("puzzle_solved",   "sounds/success_chime.mp3",   "SUCCESS",  1500);
        register("wrong_answer",    "sounds/wrong_buzz.mp3",      "ALERT",    800);
        register("fog_machine",     "sounds/fog_hiss.mp3",        "AMBIENT",  3000);
        register("lock_click",      "sounds/lock_click.mp3",      "TRIGGER",  500);
        register("glass_break",     "sounds/glass_break.mp3",     "TRIGGER",  1200);
        register("eerie_music",     "sounds/eerie_loop.mp3",      "AMBIENT",  30000);
        System.out.println("[SoundEffectFactory] Pool initialized with " + pool.size() + " shared effects.");
    }

    private void register(String key, String fileRef, String category, int durationMs) {
        pool.put(key, new SoundEffectFlyweight(key, fileRef, category, durationMs));
    }

    /**
     * Returns existing flyweight or creates a new one if not found.
     * This is the key to the pattern — objects are never duplicated.
     */
    public SoundEffectFlyweight getEffect(String name) {
        if (!pool.containsKey(name)) {
            pool.put(name, new SoundEffectFlyweight(name, "sounds/" + name + ".mp3", "CUSTOM", 1000));
        }
        return pool.get(name);
    }

    public Collection<SoundEffectFlyweight> getAllEffects() {
        return pool.values();
    }

    public int getPoolSize() {
        return pool.size();
    }
}
