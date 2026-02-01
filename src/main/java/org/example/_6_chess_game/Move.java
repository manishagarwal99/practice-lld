package org.example._6_chess_game;

public class Move {
    private Position from;
    private Position to;
    private Piece pieceMoved;
    private Piece pieceKilled;

    public Move(Position from, Position to, Piece moved, Piece killed) {
        this.from = from;
        this.to = to;
        this.pieceMoved = moved;
        this.pieceKilled = killed;
    }
}
