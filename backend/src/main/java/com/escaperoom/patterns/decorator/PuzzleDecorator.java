package com.escaperoom.patterns.decorator;

import com.escaperoom.enums.PuzzleState;
import com.escaperoom.enums.PuzzleType;
import com.escaperoom.model.Puzzle;
import com.escaperoom.model.Room;

import java.util.List;

/**
 * PATTERN: Decorator (Abstract Decorator)
 * Wraps a Puzzle and adds extra behavior at runtime.
 * Subclasses add bonuses, penalties, or skip tokens without changing the original puzzle.
 */
public abstract class PuzzleDecorator extends Puzzle {

    protected final Puzzle wrappedPuzzle;

    public PuzzleDecorator(Puzzle puzzle) {
        this.wrappedPuzzle = puzzle;
    }

    @Override
    public boolean validate(String playerAnswer) {
        return wrappedPuzzle.validate(playerAnswer);
    }

    @Override
    public Long getId()              { return wrappedPuzzle.getId(); }
    @Override
    public String getTitle()         { return wrappedPuzzle.getTitle(); }
    @Override
    public String getDescription()   { return wrappedPuzzle.getDescription(); }
    @Override
    public String getAnswer()        { return wrappedPuzzle.getAnswer(); }
    @Override
    public PuzzleState getState()    { return wrappedPuzzle.getState(); }
    @Override
    public PuzzleType getType()      { return wrappedPuzzle.getType(); }
    @Override
    public int getOrderIndex()       { return wrappedPuzzle.getOrderIndex(); }
    @Override
    public List<String> getHints()   { return wrappedPuzzle.getHints(); }
    @Override
    public Room getRoom()            { return wrappedPuzzle.getRoom(); }
    @Override
    public void setState(PuzzleState s)  { wrappedPuzzle.setState(s); }

    public abstract String getDecoratorDescription();
}
