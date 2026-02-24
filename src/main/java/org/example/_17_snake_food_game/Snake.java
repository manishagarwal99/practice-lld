package org.example._17_snake_food_game;

import org.example._17_snake_food_game.Cell.CellType;

import java.util.LinkedList;

public class Snake {
    private LinkedList<Cell> snakeParts = new LinkedList<>();
    private Cell head;
    private Direction direction; // Now owned by the Snake

    public Snake(Cell startCell) {
        head = startCell;
        snakeParts.add(head);
        head.setType(CellType.SNAKE_NODE);
        this.direction = Direction.RIGHT;
    }

    public void move(Cell nextCell) {
        // Add new head
        snakeParts.addFirst(nextCell);
        nextCell.setType(CellType.SNAKE_NODE);

        // Remove tail
        Cell tail = snakeParts.removeLast();
        tail.setType(CellType.EMPTY);
        head = nextCell;
    }

    public void grow(Cell nextCell) {
        snakeParts.addFirst(nextCell);
        nextCell.setType(CellType.SNAKE_NODE);
        head = nextCell;
    }

    public boolean checkCrash(Cell nextCell) {
        return nextCell.getType() == CellType.SNAKE_NODE;
    }

    public Cell getHead() {
        return this.head;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public LinkedList<Cell> getSnakeParts() {
        return this.snakeParts;
    }

    // Getters for head...
}
