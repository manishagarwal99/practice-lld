package org.example._6_chess_game;

public abstract class Piece {
    protected Color color;
    protected boolean killed = false;

    public Piece(Color color) {
        this.color = color;
    }

    public Color getColor() { return color; }
    public boolean isKilled() { return killed; }
    public void setKilled(boolean killed) { this.killed = killed; }

    public abstract boolean canMove(Board board, Position start, Position end);
}
