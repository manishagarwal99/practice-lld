package org.example._10_snake_ladder;

public class MoveValidator {
    private Board board;

    public MoveValidator(Board board) {
        this.board = board;
    }

    public MoveResult validateAndMove(Player player, int diceRoll) {
        int currentPos = player.getPosition();
        int nextPos = currentPos + diceRoll;

        // Boundary check
        if (nextPos > board.getSize()) {
            return new MoveResult(currentPos, currentPos, MoveType.INVALID);
        }

        // Check for snake/ladder
        int adjustedPos = board.getAdjustedPosition(nextPos);
        MoveType moveType = determineMoveType(nextPos, adjustedPos);

        player.setPosition(adjustedPos);

        return new MoveResult(currentPos, adjustedPos, moveType);
    }

    private MoveType determineMoveType(int before, int after) {
        if (before == after) return MoveType.NORMAL;
        if (after < before) return MoveType.SNAKE;
        return MoveType.LADDER;
    }
}
