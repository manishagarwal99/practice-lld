package org.example._10_snake_ladder;

import java.util.*;

public class Board {
    private int size;
    private Map<Integer, Integer> transitions;

    public Board(int size, List<Snake> snakes, List<Ladder> ladders) {
        this.size = size;
        this.transitions = new HashMap<>();

        for (Snake s : snakes) {
            transitions.put(s.getHead(), s.getTail());
        }
        for (Ladder l : ladders) {
            transitions.put(l.getStart(), l.getEnd());
        }
    }

    public int getSize() {
        return size;
    }

    public int getAdjustedPosition(int pos) {
        return transitions.getOrDefault(pos, pos);
    }
}
