package org.example._17_snake_food_game;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MultiPlayerGame {
    private final Map<String, Snake> players;
    private final Board board;
    private final FoodStrategy foodStrategy;
    private final CollisionHandler collisionHandler;
    private boolean isGameOver;

    public MultiPlayerGame(Board board, FoodStrategy strategy, CollisionHandler collisionHandler) {
        this.board = board;
        this.foodStrategy = strategy;
        this.collisionHandler = collisionHandler;
        this.players = new ConcurrentHashMap<>(); // Thread-safe for multiple inputs
    }

    public void addPlayer(String playerId, Cell startCell) {
        Snake newSnake = new Snake(startCell);
        players.put(playerId, newSnake);
    }

    // This would be called by a Timer Thread every X milliseconds
    public synchronized void tick() {
        for (Map.Entry<String, Snake> entry : players.entrySet()) {
            moveSnake(entry.getKey(), entry.getValue());
        }
    }

    private void moveSnake(String playerId, Snake snake) {
        Cell nextCell = board.getNextCell(snake.getHead(), snake.getDirection());
        CollisionResult collisionResult = collisionHandler.processCollision(playerId, snake, nextCell);
        if (collisionResult.type() == CollisionType.EAT){
            foodStrategy.generateFood(board);
        }
    }
}
