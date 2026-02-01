package org.example._10_snake_ladder.multi_session;

import org.example._10_snake_ladder.Board;
import org.example._10_snake_ladder.Dice;
import org.example._10_snake_ladder.Game;
import org.example._10_snake_ladder.Ladder;
import org.example._10_snake_ladder.Player;
import org.example._10_snake_ladder.Snake;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GameManager {
    private Map<String, GameSession> sessions;

    public GameManager() {
        this.sessions = new HashMap<>();
    }

    public String createGame(List<Player> players) {
        String sessionId = UUID.randomUUID().toString();
        Game game = new Game(createDefaultBoard(), players, new Dice(6));
        GameSession session = new GameSession(sessionId, game);

        sessions.put(sessionId, session);
        System.out.println("Game created with ID: " + sessionId);
        return sessionId;
    }

    public void startGame(String sessionId) {
        GameSession session = sessions.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        session.start();
    }

    public GameSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public List<GameSession> getAllSessions() {
        return new ArrayList<>(sessions.values());
    }

    public List<GameSession> getActiveGames() {
        List<GameSession> active = new ArrayList<>();
        for (GameSession session : sessions.values()) {
            if (session.getState() == GameSession.GameState.IN_PROGRESS) {
                active.add(session);
            }
        }
        return active;
    }

    private Board createDefaultBoard() {
        List<Snake> snakes = Arrays.asList(
            new Snake(14, 7),
            new Snake(31, 26),
            new Snake(98, 1)
        );

        List<Ladder> ladders = Arrays.asList(
            new Ladder(3, 22),
            new Ladder(5, 8),
            new Ladder(20, 29)
        );

        return new Board(100, snakes, ladders);
    }
}
