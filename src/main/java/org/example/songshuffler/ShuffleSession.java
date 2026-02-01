package org.example.songshuffler;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.random.RandomGenerator;

class ShuffleSession {
    private final int sessionId;
    private int playlistId;
    private int[] songs;
    private int boundary;
    private final Random random = new Random();
    private final Map<Integer, Integer> indexMap = new HashMap<>();

    public ShuffleSession(Playlist playlist) {
        this.sessionId = UUID.randomUUID().hashCode();
        this.playlistId = playlist.getId();
        this.songs = playlist.getSongIds().stream().mapToInt(Integer::intValue).toArray();
        this.boundary = songs.length - 1;
        for (int i = 0; i < songs.length; i++) {
            indexMap.put(songs[i], i);
        }
    }

    public int getSessionId() {return sessionId;}

    public boolean hasNext() {return boundary >= 0;}

    public int getNextRandom() {
        if (!hasNext()) throw new IllegalStateException("No more songs left!");
        int r = random.nextInt(boundary + 1);
        swap(r, boundary);
        int songId = songs[boundary];
        boundary--;
        return songId;
    }

    public void reset() {this.boundary = songs.length - 1;}

    public void removeSong(int songId) {
        Integer index = indexMap.get(songId);
        if (index == null) return; // not in session

        if (index <= boundary) { // still unplayed
            swap(index, boundary);
            boundary--;
        }
        indexMap.remove(songId);
    }

    public void addSong(int songId) {
        if (indexMap.containsKey(songId)) return; // already present
        if (boundary + 1 == songs.length) {
            songs = Arrays.copyOf(songs, songs.length * 2); // grow array
        }
        songs[++boundary] = songId;
        indexMap.put(songId, boundary);
    }

    private void swap(int i, int j) {
        int temp = songs[i];
        songs[i] = songs[j];
        songs[j] = temp;
        indexMap.put(songs[i], i);
        indexMap.put(songs[j], j);
    }
}