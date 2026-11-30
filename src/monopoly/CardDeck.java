package monopoly;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Represents either the 16-card Chance deck or the 16-card Community Chest deck. 
 * Cards are drawn from the top of the draw pile; regular cards are moved to the 
 * discard pile after resolution, while Get Out of Jail Free cards remain with the 
 * player until spent and then return to the discard pile. Whenever the draw pile 
 * becomes empty, the discard pile is shuffled and promoted to the draw pile.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class CardDeck {
    public static final int STANDARD_DECK_SIZE = 16;

    private final DeckType deckType;
    private final Deque<Card> drawPile;
    private final List<Card> discardPile;
    private final Random rng;

    /**
     * Builds and shuffles a new card deck.
     *
     * @param deckType     CHANCE or COMMUNITY_CHEST.
     * @param initialCards Full list of 16 cards for this deck.
     * @param rng          Seeded Random instance for reproducible shuffling.
     */
    public CardDeck(DeckType deckType, List<Card> initialCards, Random rng) {
        this.deckType = deckType;
        this.rng = rng;
        this.drawPile = new ArrayDeque<>(initialCards.size());
        this.discardPile = new ArrayList<>(initialCards);
        // Shuffle the initial cards into the draw pile
        reshuffleDiscardIntoDrawPile();
    }

    /**
     * Draws the top card from the deck. If the draw pile is empty, reshuffles
     * all cards currently in the discard pile back into the draw pile first.
     */
    public Card drawCard() {
        if (drawPile.isEmpty()) {
            reshuffleDiscardIntoDrawPile();
        }
        return drawPile.pop();
    }

    /**
     * Places a resolved card (or a newly used Get Out of Jail Free card)
     * into the discard pile.
     */
    public void discard(Card card) {
        if (card.getDeckType() != this.deckType) {
            throw new IllegalArgumentException(
                "Attempted to return a " + card.getDeckType() + " card to " + this.deckType + " deck."
            );
        }
        discardPile.add(card);
    }

    /**
     * Shuffles the discard pile using the deck's RNG and moves all cards
     * into the draw pile.
     */
    private void reshuffleDiscardIntoDrawPile() {
        Collections.shuffle(discardPile, rng);
        for (Card card : discardPile) {
            drawPile.push(card);
        }
        discardPile.clear();
    }

    public DeckType getDeckType() {
        return deckType;
    }

    /**
     * Returns how many cards are currently inside the deck (draw + discard).
     * Used by anomaly detection to verify card conservation (must equal 16
     * when added to any Get Out of Jail Free card held by the player for this deck).
     */
    public int getTotalCardsInDeck() {
        return drawPile.size() + discardPile.size();
    }

    /**
     * Chance deck:
     * - 10 movement cards (including 2 "Advance to Nearest Railroad" cards)
     * - 1 Get Out of Jail Free card
     * - 5 non-movement financial cards
     */
    public static CardDeck createChanceDeck(Random rng) {
        List<Card> cards = new ArrayList<>(STANDARD_DECK_SIZE);
        cards.add(new Card("Advance to Boardwalk", DeckType.CHANCE, CardAction.MOVE_TO_SQUARE, Board.BOARDWALK_INDEX));
        cards.add(new Card("Advance to Go (Collect $200)", DeckType.CHANCE, CardAction.MOVE_TO_SQUARE, Board.GO_INDEX));
        cards.add(new Card("Advance to Illinois Avenue", DeckType.CHANCE, CardAction.MOVE_TO_SQUARE, Board.ILLINOIS_AVE_INDEX));
        cards.add(new Card("Advance to St. Charles Place", DeckType.CHANCE, CardAction.MOVE_TO_SQUARE, Board.ST_CHARLES_INDEX));
        cards.add(new Card("Advance to the nearest Railroad (#1)", DeckType.CHANCE, CardAction.MOVE_TO_NEAREST_RAILROAD, -1));
        cards.add(new Card("Advance to the nearest Railroad (#2)", DeckType.CHANCE, CardAction.MOVE_TO_NEAREST_RAILROAD, -1));
        cards.add(new Card("Advance token to nearest Utility", DeckType.CHANCE, CardAction.MOVE_TO_NEAREST_UTILITY, -1));
        cards.add(new Card("Take a trip to Reading Railroad", DeckType.CHANCE, CardAction.MOVE_TO_SQUARE, Board.READING_RR_INDEX));
        cards.add(new Card("Go Back 3 Spaces", DeckType.CHANCE, CardAction.MOVE_BACK_SPACES, 3));
        cards.add(new Card("Go to Jail. Go directly to Jail.", DeckType.CHANCE, CardAction.GO_TO_JAIL, Board.JAIL_INDEX));
        cards.add(new Card("Get Out of Jail Free", DeckType.CHANCE, CardAction.GET_OUT_OF_JAIL_FREE, -1));

        // 5 non-movement cards (financial effects ignored in movement simulation)
        cards.add(new Card("Bank pays you dividend of $50", DeckType.CHANCE, CardAction.NONE, -1));
        cards.add(new Card("Make general repairs on all your property", DeckType.CHANCE, CardAction.NONE, -1));
        cards.add(new Card("Speeding fine $15", DeckType.CHANCE, CardAction.NONE, -1));
        cards.add(new Card("You have been elected Chairman of the Board", DeckType.CHANCE, CardAction.NONE, -1));
        cards.add(new Card("Your building loan matures (Collect $150)", DeckType.CHANCE, CardAction.NONE, -1));

        return new CardDeck(DeckType.CHANCE, cards, rng);
    }

    /**
     * Community Chest deck:
     * - 2 movement cards (Advance to Go, Go to Jail)
     * - 1 Get Out of Jail Free card
     * - 13 non-movement financial cards
     */
    public static CardDeck createCommunityChestDeck(Random rng) {
        List<Card> cards = new ArrayList<>(STANDARD_DECK_SIZE);
        cards.add(new Card("Advance to Go (Collect $200)", DeckType.COMMUNITY_CHEST, CardAction.MOVE_TO_SQUARE, Board.GO_INDEX));
        cards.add(new Card("Go to Jail. Go directly to Jail.", DeckType.COMMUNITY_CHEST, CardAction.GO_TO_JAIL, Board.JAIL_INDEX));
        cards.add(new Card("Get Out of Jail Free", DeckType.COMMUNITY_CHEST, CardAction.GET_OUT_OF_JAIL_FREE, -1));

        // 13 non-movement cards (financial effects ignored in movement simulation)
        cards.add(new Card("Bank error in your favor (Collect $200)", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("Doctor's fee (Pay $50)", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("From sale of stock you get $50", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("Holiday fund matures (Receive $100)", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("Income tax refund (Collect $20)", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("It is your birthday (Collect $10 from every player)", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("Life insurance matures (Collect $100)", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("Pay hospital fees of $100", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("Pay school fees of $50", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("Receive $25 consultancy fee", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("You are assessed for street repairs", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("You have won second prize in a beauty contest", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));
        cards.add(new Card("You inherit $100", DeckType.COMMUNITY_CHEST, CardAction.NONE, -1));

        return new CardDeck(DeckType.COMMUNITY_CHEST, cards, rng);
    }
}