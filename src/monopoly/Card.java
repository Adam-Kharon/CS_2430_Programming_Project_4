package monopoly;

/**
 * Represents a single Chance or Community Chest card.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye.
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class Card {
    private final String description;
    private final DeckType deckType;
    private final CardAction action;
    private final int targetValue;

    /**
     * Constructs a Monopoly card.
     *
     * @param description Text printed on the card.
     * @param deckType    Originating deck (CHANCE or COMMUNITY_CHEST).
     * @param action      Movement or Jail effect of the card.
     * @param targetValue Target square index (for MOVE_TO_SQUARE) or step count
     *                    (for MOVE_BACK_SPACES); -1 when unused.
     */
    public Card(String description, DeckType deckType, CardAction action, int targetValue) {
        this.description = description;
        this.deckType = deckType;
        this.action = action;
        this.targetValue = targetValue;
    }

    public String getDescription() {
        return description;
    }

    public DeckType getDeckType() {
        return deckType;
    }

    public CardAction getAction() {
        return action;
    }

    public int getTargetValue() {
        return targetValue;
    }

    @Override
    public String toString() {
        return "[" + deckType + "] " + description;
    }
}
