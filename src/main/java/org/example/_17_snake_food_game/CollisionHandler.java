package org.example._17_snake_food_game;

import java.util.Map;


record CollisionResult(CollisionType type, Cell targetCell) {
}

enum CollisionType {
    MOVE, EAT, DIE
}

public class CollisionHandler {
    private final Board board;
    private final Map<String, Snake> players;

    public CollisionHandler(Board board, Map<String, Snake> players) {
        this.board = board;
        this.players = players;
    }

    public CollisionResult processCollision(String playerId, Snake snake, Cell nextCell) {
        if (isDeadly(nextCell)) {
            handlePlayerDeath(playerId);
            return new CollisionResult(CollisionType.DIE, nextCell);
        } else if (nextCell.getType() == Cell.CellType.FOOD) {
            snake.grow(nextCell);
            return new CollisionResult(CollisionType.EAT, nextCell);
        } else {
            snake.move(nextCell);
            return new CollisionResult(CollisionType.MOVE, nextCell);
        }
    }

    private boolean isDeadly(Cell nextCell) {
        // Wall collision or Snake collision
        return nextCell == null || nextCell.getType() == Cell.CellType.SNAKE_NODE;
    }

    private void handlePlayerDeath(String playerId) {
        Snake deadSnake = players.get(playerId);
        if (deadSnake != null) {
            for (Cell cell : deadSnake.getSnakeParts()) {
                cell.setType(Cell.CellType.EMPTY);
            }
            players.remove(playerId);
        }
    }
}
