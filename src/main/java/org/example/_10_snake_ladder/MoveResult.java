package org.example._10_snake_ladder;

public class MoveResult {
    private int fromPosition;
    private int toPosition;
    private MoveType moveType;

    public MoveResult(int fromPosition, int toPosition, MoveType moveType) {
        this.fromPosition = fromPosition;
        this.toPosition = toPosition;
        this.moveType = moveType;
    }

    public int getFromPosition() { return fromPosition; }
    public int getToPosition() { return toPosition; }
    public MoveType getMoveType() { return moveType; }
}
