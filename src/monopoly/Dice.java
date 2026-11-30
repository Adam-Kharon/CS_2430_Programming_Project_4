package monopoly;

import java.util.Random;

/**
 * Simulates rolling two six sided
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj.
 */
public class Dice {
    private final Random rng;
    private int die1;
    private int die2;

    public Dice(Random rng) {
        this.rng = rng;
    }

    /**
     * Rolls both dice independently, producing integers uniformly in [1, 6].
     */
    public void roll() {
        this.die1 = rng.nextInt(6) + 1;
        this.die2 = rng.nextInt(6) + 1;
    }

    public int getDie1() {
        return die1;
    }

    public int getDie2() {
        return die2;
    }

    public int getSum() {
        return die1 + die2;
    }

    public boolean isDoubles() {
        return die1 == die2;
    }
}