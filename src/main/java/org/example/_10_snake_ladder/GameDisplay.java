package org.example._10_snake_ladder;

public class GameDisplay {
    public void showGameStart() {
        System.out.println("Game started!");
    }

    public void showRoll(Player player, int roll) {
        System.out.println(player.getName() + " rolled a " + roll);
    }

    public void showMoveResult(Player player, MoveResult result) {
        switch (result.getMoveType()) {
            case INVALID:
                System.out.println(player.getName() + " cannot move");
                break;
            case SNAKE:
                System.out.println("Oops! Snake bites " + player.getName());
                System.out.println(player.getName() + " moved to " + result.getToPosition());
                break;
            case LADDER:
                System.out.println(player.getName() + " climbs a ladder!");
                System.out.println(player.getName() + " moved to " + result.getToPosition());
                break;
            case NORMAL:
                System.out.println(player.getName() + " moved to " + result.getToPosition());
                break;
        }
    }

    public void showWinner(Player player) {
        System.out.println("\n🏆 WINNER: " + player.getName() + " 🏆");
    }
}
