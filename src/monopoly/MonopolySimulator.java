package monopoly;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Simulates a single player moving around the classic Monopoly board for
 * a large numbers of turns.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class MonopolySimulator {
    private final Board board;
    private final Player player;
    private final Dice dice;
    private final CardDeck chanceDeck;
    private final CardDeck communityChestDeck;
    private final JailStrategy strategy;

    // Diagnostic trackers for anomaly detection
    private int maxJailTurnsObserved = 0;
    private int maxCardChainDepth = 0;

    /**
     * Creates a fresh, independent simulation instance with its own board,
     * player, shuffled card decks, and seeded random number generator.
     *
     * @param strategy Jail exit strategy (Strategy A or Strategy B).
     * @param seed     RNG seed to ensure independent yet reproducible runs.
     */
    public MonopolySimulator(JailStrategy strategy, long seed) {
        Random rng = new Random(seed);
        this.strategy = strategy;
        this.board = new Board();
        this.player = new Player();
        this.dice = new Dice(rng);
        this.chanceDeck = CardDeck.createChanceDeck(rng);
        this.communityChestDeck = CardDeck.createCommunityChestDeck(rng);
    }

    /**
     * Executes one full simulation up to the largest milestone,
     * capturing a SimulationSnapshot each time the turn counter hits a milestone.
     *
     * @param simulationId Identifier for this independent run (1..10).
     * @param milestones   Sorted array of turn counts (e.g., 1_000, 10_000, 100_000, 1_000_000).
     * @return List of snapshots captured at each requested turn milestone.
     */
    public List<SimulationSnapshot> runSimulation(int simulationId, int[] milestones) {
        int[] sortedMilestones = Arrays.copyOf(milestones, milestones.length);
        Arrays.sort(sortedMilestones);

        List<SimulationSnapshot> snapshots = new ArrayList<>(sortedMilestones.length);
        int maxTurns = sortedMilestones[sortedMilestones.length - 1];
        int nextMilestoneIdx = 0;

        for (int turn = 1; turn <= maxTurns; turn++) {
            takeTurn();

            if (turn == sortedMilestones[nextMilestoneIdx]) {
                snapshots.add(new SimulationSnapshot(
                    strategy,
                    simulationId,
                    turn,
                    board.getTotalMoves(),
                    board.getLandingCountsCopy(),
                    maxJailTurnsObserved,
                    maxCardChainDepth,
                    isDeckConservationValid()
                ));
                nextMilestoneIdx++;
            }
        }
        return snapshots;
    }

    /**
     * Simulates one complete player turn.
     */
    public void takeTurn() {
        board.incrementTurns();

        if (player.isInJail()) {
            handleJailTurn();
        } else {
            executeNormalRolls();
        }
    }

    /**
     * Resolves a turn that begins with the player currently in Jail,
     * applying either Strategy A or Strategy B.
     */
    private void handleJailTurn() {
        // Both strategies immediately use a Get Out of Jail Free card if available.
        if (player.hasGetOutOfJailCard()) {
            Card usedCard = player.useGetOutOfJailCard();
            returnCardToDeck(usedCard);
            player.releaseFromJail();
            // After leaving Jail via card before rolling, the player takes a normal turn
            // (including earning an extra roll if doubles are thrown).
            executeNormalRolls();
            return;
        }

        if (strategy == JailStrategy.STRATEGY_A_IMMEDIATE_EXIT) {
            // Strategy A: Assume $50 fine is paid before rolling; leave Jail immediately
            // and take a normal turn from square 10.
            player.releaseFromJail();
            executeNormalRolls();
            return;
        }

        // Strategy B: Try for doubles for up to 3 turns; if unsuccessful after 3 attempts,
        // assume the $50 fine is paid and leave Jail on the 4th turn.
        if (player.getJailTurns() >= 3) {
            // 4th turn after 3 failed doubles attempts, pay $50 and take a normal turn.
            player.releaseFromJail();
            executeNormalRolls();
            return;
        }

        // Attempt 1, 2, or 3 to roll doubles while in Jail
        player.incrementJailTurns();
        if (player.getJailTurns() > maxJailTurnsObserved) {
            maxJailTurnsObserved = player.getJailTurns();
        }

        dice.roll();
        if (dice.isDoubles()) {
            // Escaped Jail by rolling doubles: move forward by the roll, resolve space,
            // and record landing. Per official Hasbro rules, doubles rolled to exit Jail
            // do NOT grant an extra roll.
            player.releaseFromJail();
            player.moveForward(dice.getSum(), Board.BOARD_SIZE);
            resolveLandedSquare(0);
            board.recordLanding(player.getPosition());
        } else {
            // Failed to roll doubles: player remains in Jail (index 10) for the turn.
            board.recordLanding(player.getPosition());
        }
    }

    /**
     * Executes normal movement rolling, including chaining extra rolls on doubles
     * and enforcing the 3 consecutive doubles to Jail rule.
     */
    private void executeNormalRolls() {
        int consecutiveDoubles = 0;
        boolean keepRolling = true;

        while (keepRolling) {
            dice.roll();

            if (dice.isDoubles()) {
                consecutiveDoubles++;
                // Trowing doubles 3 times in succession sends the player
                // straight to Jail without moving the third roll and ends the turn.
                if (consecutiveDoubles == 3) {
                    player.sendToJail(Board.JAIL_INDEX);
                    board.recordLanding(player.getPosition());
                    return;
                }
            }

            // Advance clockwise around the 40-space board
            player.moveForward(dice.getSum(), Board.BOARD_SIZE);

            // Resolve Go To Jail, Chance, or Community Chest effects
            resolveLandedSquare(0);

            // Increment the landing counter for the final resting square of this roll
            board.recordLanding(player.getPosition());

            // A player who rolled doubles gets another roll only if not sent to Jail
            keepRolling = dice.isDoubles() && !player.isInJail();
        }
    }

    /**
     * Resolves any board space effect at the player's current position.
     * Uses a recursion depth counter to handle Chance (36), Go Back 3,
     * Community Chest (33) cleanly while guarding against card loops.
     *
     * @param depth Current chained card depth (0 on initial dice landing).
     */
    private void resolveLandedSquare(int depth) {
        if (depth > maxCardChainDepth) {
            maxCardChainDepth = depth;
        }
        if (depth > 5) {
            throw new IllegalStateException("Detected unexpected card recursion loop at depth " + depth);
        }

        Square currentSquare = board.getSquare(player.getPosition());
        switch (currentSquare.getType()) {
            case GO_TO_JAIL:
                // Immediately move player to Jail; Go To Jail (30) is never a final landing square
                player.sendToJail(Board.JAIL_INDEX);
                break;

            case CHANCE:
                applyCard(chanceDeck.drawCard(), depth + 1);
                break;

            case COMMUNITY_CHEST:
                applyCard(communityChestDeck.drawCard(), depth + 1);
                break;

            default:
                // Properties, Railroads, Utilities, Taxes, GO, Free Parking, and Just Visiting
                // require no additional movement in this simulation.
                break;
        }
    }

    /**
     * Applies the movement or Jail effect of a drawn Chance or Community Chest card
     * and manages card holding vs. discarding.
     */
    private void applyCard(Card card, int nextDepth) {
        // Hold Get Out of Jail Free cards until used; discard all other cards immediately
        if (card.getAction() == CardAction.GET_OUT_OF_JAIL_FREE) {
            player.addGetOutOfJailCard(card);
            return;
        }

        // Return regular cards to their deck's discard pile
        returnCardToDeck(card);

        switch (card.getAction()) {
            case MOVE_TO_SQUARE:
                player.setPosition(card.getTargetValue());
                // None of the fixed-target cards (GO, Boardwalk, Illinois, St. Charles, Reading RR)
                // land on Chance/CC/GoToJail, so no further movement is triggered.
                break;

            case MOVE_TO_NEAREST_RAILROAD:
                player.setPosition(board.findNearestRailroad(player.getPosition()));
                break;

            case MOVE_TO_NEAREST_UTILITY:
                player.setPosition(board.findNearestUtility(player.getPosition()));
                break;

            case MOVE_BACK_SPACES:
                player.moveBackward(card.getTargetValue(), Board.BOARD_SIZE);
                // Go Back 3 Spaces from Chance (36) lands on Community Chest (33),
                // which must then be drawn and resolved
                resolveLandedSquare(nextDepth);
                break;

            case GO_TO_JAIL:
                player.sendToJail(Board.JAIL_INDEX);
                break;

            case NONE:
            default:
                // Financial-only card; position does not change.
                break;
        }
    }

    /**
     * Returns a card to the discard pile of its originating deck.
     */
    private void returnCardToDeck(Card card) {
        if (card.getDeckType() == DeckType.CHANCE) {
            chanceDeck.discard(card);
        } else {
            communityChestDeck.discard(card);
        }
    }

    /**
     * Verifies card conservation: every deck must always account for exactly 16 cards
     * across draw pile + discard pile + any Get Out of Jail Free card held by the player.
     */
    public boolean isDeckConservationValid() {
        int chanceTotal = chanceDeck.getTotalCardsInDeck() + player.getHeldCardCount(DeckType.CHANCE);
        int ccTotal = communityChestDeck.getTotalCardsInDeck() + player.getHeldCardCount(DeckType.COMMUNITY_CHEST);
        return chanceTotal == CardDeck.STANDARD_DECK_SIZE && ccTotal == CardDeck.STANDARD_DECK_SIZE;
    }

    public int getMaxJailTurnsObserved() {
        return maxJailTurnsObserved;
    }

    public int getMaxCardChainDepth() {
        return maxCardChainDepth;
    }
}