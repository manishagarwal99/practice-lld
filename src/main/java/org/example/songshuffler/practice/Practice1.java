package org.example.songshuffler.practice;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class Practice1 {
    static class Song{
        int id;
        String name;
        Duration durationInSeconds;
    }

    static class Playlist{
        List<Song> songs;
    }

    static class ShuffleSession{
        UUID id;
        int boundary;
        int[] songIds;
        Random random;

        public ShuffleSession( Playlist playlist) {
            this.id = UUID.randomUUID();

            this.boundary = playlist.songs.size();
            this.songIds = new int[boundary];
            for (int i = 0; i < boundary; i++) {
                this.songIds[i] = playlist.songs.get(i).id;
            }
            this.random = new Random();
        }

        private int getRandomSongId(){
            int rand = random.nextInt(this.boundary);
            var randomSong = this.songIds[rand];
            var boundarySong = this.songIds[boundary-1];
            this.songIds[boundary-1] = randomSong;
            this.songIds[rand] = boundarySong;
            this.boundary -=1;
            return randomSong;
        }

        void addSong(Song song){}

        void removeSong(Song song){}
    }
}
