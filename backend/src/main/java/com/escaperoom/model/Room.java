package com.escaperoom.model;

import com.escaperoom.enums.DifficultyLevel;
import com.escaperoom.enums.RoomState;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String theme;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private RoomState state = RoomState.IDLE;

    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

    private int timeLimitMinutes = 60;

    private int maxHints = 3;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @OrderBy("orderIndex ASC")
    private List<Puzzle> puzzles = new ArrayList<>();

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<SmartDevice> devices = new ArrayList<>();

    public Long getId()                      { return id; }
    public String getTheme()                 { return theme; }
    public String getDescription()           { return description; }
    public RoomState getState()              { return state; }
    public DifficultyLevel getDifficulty()   { return difficulty; }
    public int getTimeLimitMinutes()         { return timeLimitMinutes; }
    public int getMaxHints()                 { return maxHints; }
    public List<Puzzle> getPuzzles()         { return puzzles; }
    public List<SmartDevice> getDevices()    { return devices; }

    public void setId(Long id)                        { this.id = id; }
    public void setTheme(String theme)                { this.theme = theme; }
    public void setDescription(String d)              { this.description = d; }
    public void setState(RoomState state)             { this.state = state; }
    public void setDifficulty(DifficultyLevel d)      { this.difficulty = d; }
    public void setTimeLimitMinutes(int t)            { this.timeLimitMinutes = t; }
    public void setMaxHints(int maxHints)             { this.maxHints = maxHints; }
    public void setPuzzles(List<Puzzle> puzzles)      { this.puzzles = puzzles; }
    public void setDevices(List<SmartDevice> devices) { this.devices = devices; }
}
