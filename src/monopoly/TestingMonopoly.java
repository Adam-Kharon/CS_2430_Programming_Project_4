package monopoly;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.Random;
/**
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Mustafa-Alrubaye
 */

public class TestingMonopoly {
/*
checking for do we have the 40 squares on the board
 */
    @Test
    public void testSize()
    {
        Board board = new Board();
        assertEquals(40, board.getSquares().size());
    }
    /*
    checking for the name of each square on the board
     */
    @Test
    public void testEachSquare(){
        Board board = new Board();
        assertEquals("GO", board.getSquare(0).getName());
        assertEquals("Mediterranean Avenue", board.getSquare(1).getName());
        assertEquals("Community Chest (1)", board.getSquare(2).getName());
        assertEquals("Baltic Avenue", board.getSquare(3).getName());
        assertEquals("Income Tax", board.getSquare(4).getName());
        assertEquals("Reading Railroad", board.getSquare(5).getName());
        assertEquals("Oriental Avenue", board.getSquare(6).getName());
        assertEquals("Chance (1)", board.getSquare(7).getName());
        assertEquals("Vermont Avenue", board.getSquare(8).getName());
        assertEquals("Connecticut Avenue", board.getSquare(9).getName());
        assertEquals("Jail / Just Visiting", board.getSquare(10).getName());
        assertEquals("St. Charles Place", board.getSquare(11).getName());
        assertEquals("Electric Company", board.getSquare(12).getName());
        assertEquals("States Avenue", board.getSquare(13).getName());
        assertEquals("Virginia Avenue", board.getSquare(14).getName());
        assertEquals("Pennsylvania Railroad", board.getSquare(15).getName());
        assertEquals("St. James Place", board.getSquare(16).getName());
        assertEquals("Community Chest (2)", board.getSquare(17).getName());
        assertEquals("Tennessee Avenue", board.getSquare(18).getName());
        assertEquals("New York Avenue", board.getSquare(19).getName());
        assertEquals("Free Parking", board.getSquare(20).getName());
        assertEquals("Kentucky Avenue", board.getSquare(21).getName());
        assertEquals("Chance (2)", board.getSquare(22).getName());
        assertEquals("Indiana Avenue", board.getSquare(23).getName());
        assertEquals("Illinois Avenue", board.getSquare(24).getName());
        assertEquals("B. & O. Railroad", board.getSquare(25).getName());
        assertEquals("Atlantic Avenue", board.getSquare(26).getName());
        assertEquals("Ventnor Avenue", board.getSquare(27).getName());
        assertEquals("Water Works", board.getSquare(28).getName());
        assertEquals("Marvin Gardens", board.getSquare(29).getName());
        assertEquals("Go To Jail", board.getSquare(30).getName());
        assertEquals("Pacific Avenue", board.getSquare(31).getName());
        assertEquals("North Carolina Avenue", board.getSquare(32).getName());
        assertEquals("Community Chest (3)", board.getSquare(33).getName());
        assertEquals("Pennsylvania Avenue", board.getSquare(34).getName());
        assertEquals("Short Line", board.getSquare(35).getName());
        assertEquals("Chance (3)", board.getSquare(36).getName());
        assertEquals("Park Place", board.getSquare(37).getName());
        assertEquals("Luxury Tax", board.getSquare(38).getName());
        assertEquals("Boardwalk", board.getSquare(39).getName());
    }
    /*
    checking for the nearest railroad to each square
     */
    @Test
    public void testNextRailroad(){
        Board board = new Board();
        assertEquals(5, board.findNearestRailroad(0));
        assertEquals(15, board.findNearestRailroad(10));
        assertEquals(25, board.findNearestRailroad(20));
        assertEquals(35, board.findNearestRailroad(30));
    }

    @Test
    public void testLandings(){
        Board board = new Board();
        board.recordLanding(0);
        board.recordLanding(1);
        board.recordLanding(2);
        board.recordLanding(3);
        assertEquals(4, board.getTotalMoves());
    }
    @Test
    public void testChanceCards(){
        CardDeck deck = CardDeck.createChanceDeck(new Random(1));
        assertNotNull(deck.drawCard());
        assertNotNull(deck.drawCard());
        assertNotNull(deck.drawCard());
        assertEquals(13, deck.getTotalCardsInDeck());
    }
    @Test
    public void testCommunityChestCards(){
        CardDeck deck = CardDeck.createCommunityChestDeck(new Random(1));
        assertNotNull(deck.drawCard());
        assertNotNull(deck.drawCard());
        assertNotNull(deck.drawCard());
        assertEquals(13, deck.getTotalCardsInDeck());
    }
    /*
    teasting if the dice work correctly or not
     */
    @Test
    public void testDice(){
        Dice dice = new Dice(new Random(1));
        for(int i = 0; i < 100; i++){
            dice.roll();
            assertTrue(dice.getDie1() >= 1 && dice.getDie1() <= 6);
            assertTrue(dice.getDie2() >= 1 && dice.getDie2() <= 6);

        }
    }
    /*
    testing if the player is moving forward and backward
     */
    @Test
    public void testPlayerMovements(){
        Player player = new Player();
        player.setPosition(0);
        player.moveForward(15, 40);
        assertEquals(15, player.getPosition());
        player.moveBackward(2, 40);
        assertEquals(13, player.getPosition());
    }
    /*
    testing if the player is in jail or not also testing if you can leave jail or not
     */
    @Test
    public void testGoToJailAndLeaveJail(){
        Player player = new Player();
        player.sendToJail(10);
        assertEquals(10, player.getPosition());
        player.releaseFromJail();
        assertFalse(player.isInJail());


    }
    /*
    testing the jail strategies A and B and if they work correctly or not
     */
    @Test
    public void testJailStrategy(){
        assertEquals("Strategy A (Immediate Exit)", JailStrategy.STRATEGY_A_IMMEDIATE_EXIT.getDisplayName());
        assertEquals("Strategy B (Try for Doubles)", JailStrategy.STRATEGY_B_TRY_FOR_DOUBLES.getDisplayName());
    }
    /*
    testing the card actions and if they work
     */
    @Test
    public void testCardAction(){
        assertEquals("MOVE_TO_SQUARE", CardAction.MOVE_TO_SQUARE.name());
        assertEquals("MOVE_BACK_SPACES", CardAction.MOVE_BACK_SPACES.name());
        assertEquals("GO_TO_JAIL", CardAction.GO_TO_JAIL.name());
        assertEquals("GET_OUT_OF_JAIL_FREE", CardAction.GET_OUT_OF_JAIL_FREE.name());
        assertEquals("NONE", CardAction.NONE.name());
        assertEquals("MOVE_TO_NEAREST_RAILROAD", CardAction.MOVE_TO_NEAREST_RAILROAD.name());
        assertEquals("MOVE_TO_NEAREST_UTILITY", CardAction.MOVE_TO_NEAREST_UTILITY.name());


    }
    /*
    testing the strategy A simulation
     */
    @Test
    public void testSimA(){
        int[] milestones = {1000};
        MonopolySimulator simA = new MonopolySimulator(JailStrategy.STRATEGY_A_IMMEDIATE_EXIT, 1L);
        SimulationSnapshot snapshot = simA.runSimulation(1, milestones).get(0);
        assertEquals(0, snapshot.getCount(Board.GO_TO_JAIL_INDEX));
        assertEquals(0, snapshot.getMaxJailTurnsObserved());
        assertTrue(snapshot.isDeckConserved());
    }
    /*
    testing the strategy B simulation
     */
    @Test
    public void testSimB(){
        int[] milestones = {1000};
        MonopolySimulator simB = new MonopolySimulator(JailStrategy.STRATEGY_B_TRY_FOR_DOUBLES, 1L);
        SimulationSnapshot snapshot = simB.runSimulation(1, milestones).get(0);
        assertEquals(0, snapshot.getCount(Board.GO_TO_JAIL_INDEX));
        assertTrue(snapshot.getMaxJailTurnsObserved() <= 3);
        assertTrue(snapshot.isDeckConserved());

    }
}


