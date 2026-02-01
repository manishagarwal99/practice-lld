package org.example._10_snake_ladder.multi_session;

import org.example._10_snake_ladder.Game;
import org.example._10_snake_ladder.Player;

public class GameSession {

    public enum GameState {
        CREATED, IN_PROGRESS, COMPLETED
    }

    private String sessionId;
    private Game game;
    private GameState state;
    private Player winner;

    public GameSession(String sessionId, Game game) {
        this.sessionId = sessionId;
        this.game = game;
        this.state = GameState.CREATED;
    }

    public void start() {
        if (state != GameState.CREATED) {
            throw new IllegalStateException("Game already started or completed");
        }

        this.state = GameState.IN_PROGRESS;
        this.winner = game.start();
        this.state = GameState.COMPLETED;
    }

    public String getSessionId() { return sessionId; }
    public GameState getState() { return state; }
    public Player getWinner() { return winner; }
    public Game getGame() { return game; }
}

