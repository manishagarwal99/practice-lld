package org.example._11_tictactoe;

public class Board {
    private Piece[][] grid;
    private int size;

    public Board(int size) {
        this.size = size;
        this.grid = new Piece[size][size];
    }

    public boolean placePiece(int row, int col, Piece piece) {
        if (row < 0 || col < 0 || row >= size || col >= size)
            return false;

        if (grid[row][col] != null)
            return false;

        grid[row][col] = piece;
        return true;
    }

    public Piece getCell(int row, int col) {
        return grid[row][col];
    }

    public int getSize() {
        return size;
    }

    public boolean isFull() {
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                if (grid[i][j] == null)
                    return false;
        return true;
    }
}

