package org.example.songshuffler;

import java.util.List;
import java.util.stream.Collectors;

public class Playlist {
    private final List<Integer> songs;
    private final int id;
    private final List<Integer> songIds;

    public Playlist(List<Integer> songs, int id) {
        this.songs = songs;
        this.id = id;
        this.songIds = songs.stream().mapToInt(Integer::intValue).boxed().collect(Collectors.toList());
    }

    public List<Integer> getSongIds() {
        return songIds;
    }

    public int getId() {
        return id;
    }

    public void addSong(int songId) {
        songIds.add(songId);
    }

    public void removeSong(int songId) {
        songIds.remove(songId);
    }
}
