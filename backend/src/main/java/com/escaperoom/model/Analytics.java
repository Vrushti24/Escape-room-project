package com.escaperoom.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "analytics")
public class Analytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;
    private Long roomId;
    private String roomTheme;
    private boolean escaped;
    private int totalTimeSeconds;
    private int hintsUsed;
    private int puzzlesSolved;
    private int totalPuzzles;
    private String difficulty;
    private LocalDateTime completedAt;

    public Long getId()               { return id; }
    public Long getSessionId()        { return sessionId; }
    public Long getRoomId()           { return roomId; }
    public String getRoomTheme()      { return roomTheme; }
    public boolean isEscaped()        { return escaped; }
    public int getTotalTimeSeconds()  { return totalTimeSeconds; }
    public int getHintsUsed()         { return hintsUsed; }
    public int getPuzzlesSolved()     { return puzzlesSolved; }
    public int getTotalPuzzles()      { return totalPuzzles; }
    public String getDifficulty()     { return difficulty; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    public void setId(Long id)                     { this.id = id; }
    public void setSessionId(Long s)               { this.sessionId = s; }
    public void setRoomId(Long r)                  { this.roomId = r; }
    public void setRoomTheme(String t)             { this.roomTheme = t; }
    public void setEscaped(boolean e)              { this.escaped = e; }
    public void setTotalTimeSeconds(int t)         { this.totalTimeSeconds = t; }
    public void setHintsUsed(int h)                { this.hintsUsed = h; }
    public void setPuzzlesSolved(int p)            { this.puzzlesSolved = p; }
    public void setTotalPuzzles(int t)             { this.totalPuzzles = t; }
    public void setDifficulty(String d)            { this.difficulty = d; }
    public void setCompletedAt(LocalDateTime t)    { this.completedAt = t; }
}
