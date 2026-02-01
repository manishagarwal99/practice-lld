package org.example._6_chess_game;

public class Board {
    private final Cell[][] cells = new Cell[8][8];

    public Board() {
        initialize();
    }

    private void initialize() {
        // Setup pieces on the board
        // Example: Place rooks, knights, bishops, etc.
        cells[0][0] = new Cell(new Position(0,0), new King(Color.WHITE));
        // ... other pieces
    }

    public Cell getCell(Position position) {
        return cells[position.getX()][position.getY()];
    }

    public void movePiece(Position from, Position to) {
        Cell source = getCell(from);
        Cell destination = getCell(to);

        Piece movedPiece = source.getPiece();
        destination.setPiece(movedPiece);
        source.setPiece(null);
    }
}
