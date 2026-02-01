package org.example._10_snake_ladder;

public class Snake {
    private int head;
    private int tail;

    public Snake(int head, int tail) {
        if (tail >= head) throw new IllegalArgumentException("Snake tail must be below head");
        this.head = head;
        this.tail = tail;
    }

    public int getHead() { return head; }
    public int getTail() { return tail; }
}
