package org.example._17_snake_food_game;

public class Board {
    private final int rows, cols;
    private Cell[][] cells;

    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        cells = new Cell[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cells[i][j] = new Cell(i, j);
            }
        }
    }

    public Cell getNextCell(Cell currentPosition, Direction direction) {
        int row = currentPosition.getRow();
        int col = currentPosition.getCol();

        if (direction == Direction.UP) row--;
        else if (direction == Direction.DOWN) row++;
        else if (direction == Direction.LEFT) col--;
        else if (direction == Direction.RIGHT) col++;

        // Handle boundary conditions (or throw Game Over)
        if (row < 0 || row >= rows || col < 0 || col >= cols) return null;

        return cells[row][col];
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Cell[][] getCells() {
        return cells;
    }

    // Getters...
}
