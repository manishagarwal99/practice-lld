package org.example._11_tictactoe;

public class WinChecker {

    public static boolean hasWon(Board board, Piece piece) {
        int n = board.getSize();

        // Check rows
        for (int i = 0; i < n; i++) {
            boolean rowWin = true;
            for (int j = 0; j < n; j++)
                if (board.getCell(i, j) != piece)
                    rowWin = false;

            if (rowWin) return true;
        }

        // Check columns
        for (int j = 0; j < n; j++) {
            boolean colWin = true;
            for (int i = 0; i < n; i++)
                if (board.getCell(i, j) != piece)
                    colWin = false;

            if (colWin) return true;
        }

        // Check main diagonal
        boolean diag1 = true;
        for (int i = 0; i < n; i++)
            if (board.getCell(i, i) != piece)
                diag1 = false;

        if (diag1) return true;

        // Check anti-diagonal
        boolean diag2 = true;
        for (int i = 0; i < n; i++)
            if (board.getCell(i, n - i - 1) != piece)
                diag2 = false;

        return diag2;
    }
}
