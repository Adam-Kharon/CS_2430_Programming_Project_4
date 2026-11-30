package monopoly;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Tracks the single simulated player's state on the board:
 * current square index, Jail status, failed Jail roll counter,
 * and any Get Out of Jail Free cards currently held.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class Player {
    private int position;
    private boolean inJail;
    private int jailTurns;
    // A player can legally hold up to 2 Get Out of Jail Free cards simultaneously (one from Chance, one from CC)
    private final Deque<Card> heldGetOutOfJailCards;

    public Player() {
        this.position = Board.GO_INDEX;
        this.inJail = false;
        this.jailTurns = 0;
        this.heldGetOutOfJailCards = new ArrayDeque<>(2);
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    /**
     * Advances the token clockwise around the circular 40 square board.
     */
    public void moveForward(int spaces, int boardSize) {
        this.position = (this.position + spaces) % boardSize;
    }

    /**
     * Moves the token counter clockwise (used by "Go Back 3 Spaces"),
     * safely handling wrap around past index 0.
     */
    public void moveBackward(int spaces, int boardSize) {
        this.position = ((this.position - spaces) % boardSize + boardSize) % boardSize;
    }

    public boolean isInJail() {
        return inJail;
    }

    public int getJailTurns() {
        return jailTurns;
    }

    /**
     * Places the player directly into Jail and resets the Jail turn counter.
     */
    public void sendToJail(int jailIndex) {
        this.position = jailIndex;
        this.inJail = true;
        this.jailTurns = 0;
    }

    /**
     * Releases the player from Jail (still positioned on square 10 until moving).
     */
    public void releaseFromJail() {
        this.inJail = false;
        this.jailTurns = 0;
    }

    public void incrementJailTurns() {
        this.jailTurns++;
    }

    public boolean hasGetOutOfJailCard() {
        return !heldGetOutOfJailCards.isEmpty();
    }

    public void addGetOutOfJailCard(Card card) {
        heldGetOutOfJailCards.addLast(card);
    }

    /**
     * Consumes the oldest held Get Out of Jail Free card so it can be
     * returned to its originating deck.
     */
    public Card useGetOutOfJailCard() {
        return heldGetOutOfJailCards.pollFirst();
    }

    /**
     * Counts how many Get Out of Jail Free cards from a specific deck the player currently holds.
     */
    public int getHeldCardCount(DeckType deckType) {
        int count = 0;
        for (Card c : heldGetOutOfJailCards) {
            if (c.getDeckType() == deckType) {
                count++;
            }
        }
        return count;
    }
}