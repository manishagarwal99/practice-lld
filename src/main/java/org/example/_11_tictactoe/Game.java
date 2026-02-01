package org.example._11_tictactoe;

import java.util.Scanner;

public class Game {
    private Board board;
    private Player player1;
    private Player player2;

    public Game(int size) {
        board = new Board(size);
        player1 = new Player("Player 1", Piece.X);
        player2 = new Player("Player 2", Piece.O);
    }

    public void start() {
        Scanner sc = new Scanner(System.in);
        Player currentPlayer = player1;

        while (true) {
            printBoard();
            System.out.println(currentPlayer.getName() + " (" + currentPlayer.getPiece() + ") turn:");

            System.out.print("Enter row and column: ");
            int r = sc.nextInt();
            int c = sc.nextInt();

            if (!board.placePiece(r, c, currentPlayer.getPiece())) {
                System.out.println("Invalid move! Try again.");
                continue;
            }

            if (WinChecker.hasWon(board, currentPlayer.getPiece())) {
                printBoard();
                System.out.println("🏆 " + currentPlayer.getName() + " wins!");
                break;
            }

            if (board.isFull()) {
                printBoard();
                System.out.println("It's a DRAW!");
                break;
            }

            currentPlayer = (currentPlayer == player1) ? player2 : player1;
        }
        sc.close();
    }

    private void printBoard() {
        int n = board.getSize();
        System.out.println("\nCurrent Board:");
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                Piece p = board.getCell(i, j);
                System.out.print((p == null ? "-" : p) + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
}

