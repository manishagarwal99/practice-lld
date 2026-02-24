package org.example._17_snake_food_game;

import org.example._10_snake_ladder.Game;

public class SnakeGameApplication {
    public static void main(String[] args) throws InterruptedException {
        // 1. Initialize Components
        Board board = new Board(10, 10);
        Cell startCell = board.getCells()[5][5];
        Snake snake = new Snake(startCell);
        FoodStrategy foodStrategy = new UniformFoodGeneration();

        // 2. Initialize Game
        SinglePlayerGame snakeGame = new SinglePlayerGame(snake, board, foodStrategy);
        foodStrategy.generateFood(board); // Place first piece of food

        // 3. Simple Game Loop Simulation
        // In a real interview, you'd mention using a ScheduledExecutorService
        while (!snakeGame.isGameOver()) {
            // In a real app, 'setDirection' would be called by an Input Listener
            // For simulation:
            snakeGame.update();
            renderBoard(board);

            Thread.sleep(500); // Control game speed (500ms per move)
        }
    }

    // Basic visualization for the console
    private static void renderBoard(Board board) {
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                Cell.CellType type = board.getCells()[i][j].getType();
                if (type == Cell.CellType.SNAKE_NODE) System.out.print("S ");
                else if (type == Cell.CellType.FOOD) System.out.print("F ");
                else System.out.print(". ");
            }
            System.out.println();
        }
        System.out.println("-----------");
    }
}
