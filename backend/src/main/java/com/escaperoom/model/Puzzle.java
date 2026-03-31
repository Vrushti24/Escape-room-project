package com.escaperoom.model;

import com.escaperoom.enums.PuzzleState;
import com.escaperoom.enums.PuzzleType;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "puzzle_type")
@Table(name = "puzzles")
public abstract class Puzzle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String answer;

    @Enumerated(EnumType.STRING)
    private PuzzleState state = PuzzleState.LOCKED;

    @Enumerated(EnumType.STRING)
    private PuzzleType type;

    private int orderIndex;

    @ElementCollection
    @CollectionTable(name = "puzzle_hints", joinColumns = @JoinColumn(name = "puzzle_id"))
    @Column(name = "hint")
    private List<String> hints = new ArrayList<>();

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    // Each puzzle type implements its own validation logic
    public abstract boolean validate(String playerAnswer);

    public String getHint(int hintIndex) {
        if (hints.isEmpty()) return "No hints available.";
        if (hintIndex >= hints.size()) return hints.get(hints.size() - 1);
        return hints.get(hintIndex);
    }

    public void activate() {
        this.state = PuzzleState.ACTIVE;
    }

    public void markSolved() {
        this.state = PuzzleState.SOLVED;
    }

    public Long getId()              { return id; }
    public String getTitle()         { return title; }
    public String getDescription()   { return description; }
    public String getAnswer()        { return answer; }
    public PuzzleState getState()    { return state; }
    public PuzzleType getType()      { return type; }
    public int getOrderIndex()       { return orderIndex; }
    public List<String> getHints()   { return hints; }
    public Room getRoom()            { return room; }

    public void setId(Long id)                { this.id = id; }
    public void setTitle(String title)        { this.title = title; }
    public void setDescription(String d)      { this.description = d; }
    public void setAnswer(String answer)      { this.answer = answer; }
    public void setState(PuzzleState state)   { this.state = state; }
    public void setType(PuzzleType type)      { this.type = type; }
    public void setOrderIndex(int i)          { this.orderIndex = i; }
    public void setHints(List<String> hints)  { this.hints = hints; }
    public void setRoom(Room room)            { this.room = room; }
}
