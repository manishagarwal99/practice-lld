package org.example._10_snake_ladder;

public class WinChecker {
    private Board board;

    public WinChecker(Board board) {
        this.board = board;
    }

    public boolean hasWon(Player player) {
        return player.getPosition() == board.getSize();
    }
}