package org.example._11_tictactoe;

import org.example._10_snake_ladder.Player;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.random.RandomGenerator;

public class TestPractice {

    enum Piece{
        X, O;
    }

    class Board{
        Cell[][] cells;
        Board(){
            cells = new Cell[3][3];
        }
    }

    class Cell{
        boolean isEmpty;
        Piece piece;

        Cell(){
            this.isEmpty = true;
            this.piece = null;
        }
    }

    enum Status{
        PENDING, OVER;
    }

    class Player{
        String name;
        int id;
        Piece piece;
    }

    class Game{
        Board board;
        Queue<Player> playerQueue;
        Status status;
        Player winner;

        MoveValidator moveValidator;
        WinChecker winChecker;

        Game(Player p1, Player p2){
            board = new Board();
            playerQueue = new LinkedList<>(List.of(p1, p2));
            status = Status.PENDING;
        }

        void start(){

            while(true){
                Player current = playerQueue.poll();
                Random random = new Random();
                int i = random.nextInt(3);
                int j = random.nextInt(3);
                boolean isValidMove = moveValidator.validate(board, i, j, current);
                if (isValidMove){
                    board.cells[i][j].piece= current.piece;
                    board.cells[i][j].isEmpty= false;
                }
                else{
                    throw new RuntimeException("Invalid move. Try again");
                }
                if(winChecker.check(board, current)){

                }

            }
        }

    }

    class WinChecker{

    }

    class MoveValidator{

    }


}
