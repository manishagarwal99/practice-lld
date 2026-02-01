package org.example._10_snake_ladder;

import java.util.Random;

public class Dice {
    private int faces;
    private Random random = new Random();

    public Dice(int faces) {
        this.faces = faces;
    }

    public int roll() {
        return 1 + random.nextInt(faces);
    }
}
