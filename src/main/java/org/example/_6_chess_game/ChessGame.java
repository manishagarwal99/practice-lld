package org.example._6_chess_game;

import java.util.ArrayList;
import java.util.List;

public class ChessGame {
    private Board board;
    private Player[] players;
    private Color currentTurn;
    private List<Move> moveHistory;

    public ChessGame(Player p1, Player p2) {
        this.players = new Player[]{p1, p2};
        this.board = new Board();
        this.currentTurn = Color.WHITE;
        this.moveHistory = new ArrayList<>();
    }

    public boolean makeMove(Position from, Position to) {
        Cell startCell = board.getCell(from);
        Piece piece = startCell.getPiece();

        if (piece == null || piece.getColor() != currentTurn) return false;

        if (!piece.canMove(board, from, to)) return false;

        Cell endCell = board.getCell(to);
        Piece target = endCell.getPiece();

        Move move = new Move(from, to, piece, target);
        moveHistory.add(move);

        board.movePiece(from, to);
        currentTurn = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;

        return true;
    }
}

