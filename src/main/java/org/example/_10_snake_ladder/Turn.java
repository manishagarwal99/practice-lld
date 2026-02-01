package org.example._10_snake_ladder;

public class Turn {
    private Player player;
    private int diceRoll;
    private MoveResult moveResult;

    public Turn(Player player, int diceRoll, MoveResult moveResult) {
        this.player = player;
        this.diceRoll = diceRoll;
        this.moveResult = moveResult;
    }

    public Player getPlayer() { return player; }
    public int getDiceRoll() { return diceRoll; }
    public MoveResult getMoveResult() { return moveResult; }
}
