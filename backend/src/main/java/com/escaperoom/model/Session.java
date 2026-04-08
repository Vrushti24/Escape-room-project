package com.escaperoom.model;

import com.escaperoom.enums.DifficultyLevel;
import com.escaperoom.enums.RoomState;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sessions")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_id")
    private Room room;

    private int currentPuzzleIndex = 0;

    private int hintsUsed = 0;

    @Enumerated(EnumType.STRING)
    private RoomState state = RoomState.RUNNING;

    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficulty;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String gmHintMessage;

    // How many hints have been auto-sent for current puzzle
    private int autoHintsSentForCurrentPuzzle = 0;

    public Long getId()                    { return id; }
    public Room getRoom()                  { return room; }
    public int getCurrentPuzzleIndex()     { return currentPuzzleIndex; }
    public int getHintsUsed()              { return hintsUsed; }
    public RoomState getState()            { return state; }
    public DifficultyLevel getDifficulty() { return difficulty; }
    public LocalDateTime getStartTime()    { return startTime; }
    public LocalDateTime getEndTime()      { return endTime; }
    public String getGmHintMessage()       { return gmHintMessage; }

    public void setId(Long id)                        { this.id = id; }
    public void setRoom(Room room)                    { this.room = room; }
    public void setCurrentPuzzleIndex(int i)          { this.currentPuzzleIndex = i; }
    public void setHintsUsed(int hintsUsed)           { this.hintsUsed = hintsUsed; }
    public void setState(RoomState state)             { this.state = state; }
    public void setDifficulty(DifficultyLevel d)      { this.difficulty = d; }
    public void setStartTime(LocalDateTime t)         { this.startTime = t; }
    public void setEndTime(LocalDateTime t)           { this.endTime = t; }
    public void setGmHintMessage(String msg)          { this.gmHintMessage = msg; }
    public int getAutoHintsSentForCurrentPuzzle()       { return autoHintsSentForCurrentPuzzle; }
    public void setAutoHintsSentForCurrentPuzzle(int i) { this.autoHintsSentForCurrentPuzzle = i; }
}
