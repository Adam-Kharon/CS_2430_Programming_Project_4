package monopoly;

/**
 * Represents a single immutable square on the 40 space Monopoly board.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class Square {
    private final int index;
    private final String name;
    private final SquareType type;

    /**
     * Constructs a board square.
     *
     * @param index Board position from 0 (GO) to 39 (Boardwalk).
     * @param name  Official name printed on the classic U.S. Monopoly board.
     * @param type  Functional category of the square.
     */
    public Square(int index, String name, SquareType type) {
        this.index = index;
        this.name = name;
        this.type = type;
    }

    public int getIndex() {
        return index;
    }

    public String getName() {
        return name;
    }

    public SquareType getType() {
        return type;
    }

    @Override
    public String toString() {
        return String.format("[%02d] %s (%s)", index, name, type);
    }
}