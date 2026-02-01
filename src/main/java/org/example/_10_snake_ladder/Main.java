package org.example._10_snake_ladder;

import java.util.*;

public class Main {
    public static void main(String[] args) {

        List<Snake> snakes = Arrays.asList(
            new Snake(14, 7),
            new Snake(31, 26),
            new Snake(98, 1)
        );

        List<Ladder> ladders = Arrays.asList(
            new Ladder(3, 22),
            new Ladder(5, 8),
            new Ladder(20, 29)
        );

        Board board = new Board(100, snakes, ladders);
        Dice dice = new Dice(6);

        List<Player> players = Arrays.asList(
            new Player("Alice"),
            new Player("Bob")
        );

        Game game = new Game(board, players, dice);
        game.start();
    }
}
