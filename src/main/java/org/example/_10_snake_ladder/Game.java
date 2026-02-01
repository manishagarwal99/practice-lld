package org.example._10_snake_ladder;

import java.util.*;

public class Game {
    private Board board;
    private Queue<Player> players;
    private Dice dice;
    private MoveValidator moveValidator;
    private GameDisplay display;
    private WinChecker winChecker;

    public Game(Board board, List<Player> players, Dice dice) {
        this.board = board;
        this.dice = dice;
        this.players = new LinkedList<>(players);
        this.moveValidator = new MoveValidator(board);
        this.display = new GameDisplay();
        this.winChecker = new WinChecker(board);
    }

    public Player start() {
        display.showGameStart();

        while (true) {
            Player current = players.poll();

            executeTurn(current);

            if (winChecker.hasWon(current)) {
                display.showWinner(current);
                return current;
            }

            players.add(current);
        }
    }

    private Turn executeTurn(Player player) {
        int roll = dice.roll();
        display.showRoll(player, roll);

        MoveResult moveResult = moveValidator.validateAndMove(player, roll);

        display.showMoveResult(player, moveResult);

        return new Turn(player, roll, moveResult);
    }
}
