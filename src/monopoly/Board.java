package monopoly;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Models the 40 square classic U.S. Monopoly board (indices 0 through 39),
 * maintains landing frequency counters for every square, tracks total moves
 * and total turns, and provides board space helper methods (nearest
 * Railroad and nearest Utility).
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class Board {
    public static final int BOARD_SIZE = 40;
    public static final int GO_INDEX = 0;
    public static final int READING_RR_INDEX = 5;
    public static final int JAIL_INDEX = 10;
    public static final int ST_CHARLES_INDEX = 11;
    public static final int ELECTRIC_COMPANY_INDEX = 12;
    public static final int PENNSYLVANIA_RR_INDEX = 15;
    public static final int ILLINOIS_AVE_INDEX = 24;
    public static final int BO_RR_INDEX = 25;
    public static final int WATER_WORKS_INDEX = 28;
    public static final int GO_TO_JAIL_INDEX = 30;
    public static final int SHORT_LINE_RR_INDEX = 35;
    public static final int BOARDWALK_INDEX = 39;

    private final List<Square> squares;
    private final long[] landingCounts;
    private long totalMoves;
    private long totalTurns;

    /**
     * Initializes the classic 40-square board and all movement statistics.
     */
    public Board() {
        this.squares = Collections.unmodifiableList(initializeClassicBoard());
        this.landingCounts = new long[BOARD_SIZE];
        this.totalMoves = 0;
        this.totalTurns = 0;
    }

    /**
     * Defines all 40 spaces in clockwise order starting at GO (0).
     */
    private List<Square> initializeClassicBoard() {
        List<Square> list = new ArrayList<>(BOARD_SIZE);
        list.add(new Square(0,  "GO", SquareType.GO));
        list.add(new Square(1,  "Mediterranean Avenue", SquareType.PROPERTY));
        list.add(new Square(2,  "Community Chest (1)", SquareType.COMMUNITY_CHEST));
        list.add(new Square(3,  "Baltic Avenue", SquareType.PROPERTY));
        list.add(new Square(4,  "Income Tax", SquareType.TAX));
        list.add(new Square(5,  "Reading Railroad", SquareType.RAILROAD));
        list.add(new Square(6,  "Oriental Avenue", SquareType.PROPERTY));
        list.add(new Square(7,  "Chance (1)", SquareType.CHANCE));
        list.add(new Square(8,  "Vermont Avenue", SquareType.PROPERTY));
        list.add(new Square(9,  "Connecticut Avenue", SquareType.PROPERTY));
        list.add(new Square(10, "Jail / Just Visiting", SquareType.JAIL));
        list.add(new Square(11, "St. Charles Place", SquareType.PROPERTY));
        list.add(new Square(12, "Electric Company", SquareType.UTILITY));
        list.add(new Square(13, "States Avenue", SquareType.PROPERTY));
        list.add(new Square(14, "Virginia Avenue", SquareType.PROPERTY));
        list.add(new Square(15, "Pennsylvania Railroad", SquareType.RAILROAD));
        list.add(new Square(16, "St. James Place", SquareType.PROPERTY));
        list.add(new Square(17, "Community Chest (2)", SquareType.COMMUNITY_CHEST));
        list.add(new Square(18, "Tennessee Avenue", SquareType.PROPERTY));
        list.add(new Square(19, "New York Avenue", SquareType.PROPERTY));
        list.add(new Square(20, "Free Parking", SquareType.FREE_PARKING));
        list.add(new Square(21, "Kentucky Avenue", SquareType.PROPERTY));
        list.add(new Square(22, "Chance (2)", SquareType.CHANCE));
        list.add(new Square(23, "Indiana Avenue", SquareType.PROPERTY));
        list.add(new Square(24, "Illinois Avenue", SquareType.PROPERTY));
        list.add(new Square(25, "B. & O. Railroad", SquareType.RAILROAD));
        list.add(new Square(26, "Atlantic Avenue", SquareType.PROPERTY));
        list.add(new Square(27, "Ventnor Avenue", SquareType.PROPERTY));
        list.add(new Square(28, "Water Works", SquareType.UTILITY));
        list.add(new Square(29, "Marvin Gardens", SquareType.PROPERTY));
        list.add(new Square(30, "Go To Jail", SquareType.GO_TO_JAIL));
        list.add(new Square(31, "Pacific Avenue", SquareType.PROPERTY));
        list.add(new Square(32, "North Carolina Avenue", SquareType.PROPERTY));
        list.add(new Square(33, "Community Chest (3)", SquareType.COMMUNITY_CHEST));
        list.add(new Square(34, "Pennsylvania Avenue", SquareType.PROPERTY));
        list.add(new Square(35, "Short Line", SquareType.RAILROAD));
        list.add(new Square(36, "Chance (3)", SquareType.CHANCE));
        list.add(new Square(37, "Park Place", SquareType.PROPERTY));
        list.add(new Square(38, "Luxury Tax", SquareType.TAX));
        list.add(new Square(39, "Boardwalk", SquareType.PROPERTY));
        return list;
    }

    public Square getSquare(int index) {
        return squares.get(index);
    }

    public List<Square> getSquares() {
        return squares;
    }

    /**
     * Records a completed landing on the specified square (after all card
     * and Go to Jail effects for the roll have resolved) and increments
     * total moves made.
     */
    public void recordLanding(int squareIndex) {
        landingCounts[squareIndex]++;
        totalMoves++;
    }

    /**
     * Increments the count of completed player turns.
     */
    public void incrementTurns() {
        totalTurns++;
    }

    /**
     * Finds the next Railroad moving clockwise from the current position.
     * Railroads sit at indices 5, 15, 25, and 35.
     *
     * Example: From Chance (36), advancing forward wraps past GO to Reading RR (5).
     */
    public int findNearestRailroad(int fromIndex) {
        if (fromIndex < READING_RR_INDEX || fromIndex >= SHORT_LINE_RR_INDEX) {
            return READING_RR_INDEX;
        } else if (fromIndex < PENNSYLVANIA_RR_INDEX) {
            return PENNSYLVANIA_RR_INDEX;
        } else if (fromIndex < BO_RR_INDEX) {
            return BO_RR_INDEX;
        } else {
            return SHORT_LINE_RR_INDEX;
        }
    }

    /**
     * Finds the next Utility moving clockwise from the current position.
     * Utilities sit at indices 12 (Electric Company) and 28 (Water Works).
     *
     * Example: From Chance (22) -> Water Works (28). From Chance (36) -> Electric Company (12).
     */
    public int findNearestUtility(int fromIndex) {
        if (fromIndex >= ELECTRIC_COMPANY_INDEX && fromIndex < WATER_WORKS_INDEX) {
            return WATER_WORKS_INDEX;
        }
        return ELECTRIC_COMPANY_INDEX;
    }

    /**
     * Returns a defensive copy of the landing count array for snapshot storage.
     */
    public long[] getLandingCountsCopy() {
        return Arrays.copyOf(landingCounts, landingCounts.length);
    }

    public long getTotalMoves() {
        return totalMoves;
    }

    public long getTotalTurns() {
        return totalTurns;
    }
}
