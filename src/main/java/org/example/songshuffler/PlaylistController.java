package org.example.songshuffler;

import java.util.Map;

public class PlaylistController {

    private Map<Integer, ShuffleSession> shuffleSession;
    private ShuffleSession currentSession;

    public void startShuffle(Playlist playlist) {
        currentSession = new ShuffleSession(playlist);
        shuffleSession.put(currentSession.getSessionId(), currentSession);
    }

    public int getNextSong(Integer shuffleId) {
        var session = shuffleSession.get(shuffleId);
        if (session == null)
            throw new IllegalStateException("No active session");
        return session.getNextRandom();
    }

    public void reset() {
        if (currentSession != null)
            currentSession.reset();
    }

    public void addSongToPlaylist(Playlist playlist, int songId) {
        playlist.addSong(songId);
        if (currentSession != null) {
            currentSession.addSong(songId);
        }
    }

    public void removeSongFromPlaylist(Playlist playlist, int songId) {
        playlist.removeSong(songId);
        if (currentSession != null) {
            currentSession.removeSong(songId);
        }
    }
}
