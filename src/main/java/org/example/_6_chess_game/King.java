package org.example._6_chess_game;

public class King extends Piece {

    public King(Color color) {
        super(color);
    }

    @Override
    public boolean canMove(Board board, Position start, Position end) {
        int xDiff = Math.abs(start.getX() - end.getX());
        int yDiff = Math.abs(start.getY() - end.getY());

        if (xDiff + yDiff == 1 || (xDiff == 1 && yDiff == 1)) return true;
        return false;
    }
}
