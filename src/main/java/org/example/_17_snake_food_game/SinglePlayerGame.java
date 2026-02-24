package org.example._17_snake_food_game;

public class SinglePlayerGame {
    private Snake snake;
    private Board board;
    private Direction direction;
    private boolean isGameOver;
    private FoodStrategy foodStrategy;

    public SinglePlayerGame(Snake snake, Board board, FoodStrategy strategy) {
        this.snake = snake;
        this.board = board;
        this.foodStrategy = strategy;
        this.direction = Direction.RIGHT; // Default
    }

    public void update() {
        if (isGameOver) return;

        Cell nextCell = board.getNextCell(snake.getHead(), direction);

        if (nextCell == null || snake.checkCrash(nextCell)) {
            isGameOver = true;
            System.out.println("Game Over!");
        } else if (nextCell.getType() == Cell.CellType.FOOD) {
            snake.grow(nextCell);
            foodStrategy.generateFood(board);
        } else {
            snake.move(nextCell);
        }
    }
    public void setDirection(Direction newDirection) {
        // Prevent 180-degree turns
        if (this.direction == Direction.UP && newDirection == Direction.DOWN) return;
        if (this.direction == Direction.DOWN && newDirection == Direction.UP) return;
        if (this.direction == Direction.LEFT && newDirection == Direction.RIGHT) return;
        if (this.direction == Direction.RIGHT && newDirection == Direction.LEFT) return;

        this.direction = newDirection;
    }

    public boolean isGameOver() {
        return isGameOver;
    }
}