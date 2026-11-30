# Programming Project 4 Design Notes
## Capstone: Monopoly Simulation

---

## Team Information

**Team Name:** Team Two

**Course:** CS 2430

**Semester:** Fall 2026

**Project:** Programming Project 4 – Monopoly Simulation

### Team Members

- Danielle Major
- Adam Sarraj
- Mustafa Alrubaye

---

# 1. Project Overview

The purpose of this project is to create a Monopoly movement simulator that can be used to analyze the probability of landing on different spaces on the Monopoly board. Instead of creating a full Monopoly game, this simulation focuses only on the rules that affect player movement and location.

The program will simulate a single player repeatedly taking turns around the board while tracking where the player lands. The collected data will then be analyzed to determine which squares are visited most often and whether different jail-exit strategies significantly impact landing probabilities.

This project applies concepts from probability, simulation, data structures, object-oriented programming, testing, and software design.

---

# 2. Problem Statement

The primary research question for this project is:

> Which Monopoly squares are landed on most frequently, and how does the choice of jail strategy affect long-run landing probabilities?

To answer this question, the simulation must accurately model:

- Dice rolls
- Player movement
- Chance cards
- Community Chest cards
- Jail rules
- Get Out of Jail Free cards
- Consecutive doubles rules

The simulation will produce statistical data over large numbers of turns, allowing landing percentages to be compared between jail strategies.

---

# 3. Scope

## Included Features

The simulation will include:

- Standard 40-space Monopoly board
- Two six-sided dice
- Board movement
- Chance cards
- Community Chest cards
- Get Out of Jail Free cards
- Jail mechanics
- Three consecutive doubles rule
- Landing statistics collection
- Multiple simulation runs
- Comparison of jail strategies

## Excluded Features

The simulation will NOT include:

- Money management
- Property ownership
- Rent collection
- Auctions
- Mortgages
- House or hotel purchases
- Trading
- Bankruptcy
- Multiple-player strategy

These features are excluded because they do not affect landing probabilities, which is the focus of this project.

---

# 4. High-Level Design

The program will be organized into several major components.

## Major Components

### Board

Stores all Monopoly spaces in the correct order.

### Player

Tracks:

- Current position
- Jail status
- Number of jail turns
- Get Out of Jail Free cards
- Consecutive doubles

### Dice System

Responsible for generating random dice rolls.

### Card Decks

Manages:

- Chance cards
- Community Chest cards
- Shuffle behavior
- Discard pile
- Card drawing

### Simulation Engine

Controls the game loop and turn processing.

### Statistics Collector

Records landing counts and calculates percentages.

---

# 5. Board Representation

The Monopoly board contains 40 spaces.

A board collection will store all spaces in sequential order.

Example:

```java
ArrayList<Square> board;
```

Every square will have:

- Name
- Type
- Position Index

Example structure:

```java
class Square
{
    private String name;
    private SquareType type;
    private int boardIndex;
}
```

Using an ordered collection allows simple movement calculations while maintaining the correct Monopoly layout.

---

# 6. Square Type Design

A square type enumeration will be used to identify board spaces.

```java
enum SquareType
{
    GO,
    PROPERTY,
    RAILROAD,
    UTILITY,
    CHANCE,
    COMMUNITY_CHEST,
    TAX,
    JAIL,
    GO_TO_JAIL,
    FREE_PARKING
}
```

Benefits:

- Cleaner code
- Easier switch statements
- Simplified movement resolution

---

# 7. Player Design

The Player class represents the simulated Monopoly player.

Example fields:

```java
class Player
{
    private int position;

    private boolean inJail;

    private int jailTurns;

    private int getOutOfJailCards;

    private int consecutiveDoubles;
}
```

Responsibilities include:

- Tracking board position
- Tracking jail status
- Applying jail strategy rules
- Tracking doubles
- Managing Get Out of Jail Free cards

---

# 8. Dice Design

The project uses two standard six-sided dice.

Each roll generates:

- Die 1 value
- Die 2 value
- Total movement value
- Whether doubles were rolled

Example:

```java
public DiceResult rollDice()
```

Example output:

```java
Die 1 = 4
Die 2 = 4
Total = 8
Double = true
```

The dice component remains independent from the rest of the simulation, making testing easier.

---

# 9. Chance and Community Chest Design

Two separate decks will be maintained:

- Chance Deck
- Community Chest Deck

Each deck behaves similarly to a real Monopoly deck.

### Required Behavior

1. Cards are shuffled before use.
2. Cards are drawn from the deck.
3. Used cards move to a discard pile.
4. When the deck becomes empty:
   - The discard pile is shuffled.
   - A new deck is created.

This approach ensures realistic deck behavior.

---

# 10. Card Representation

Cards will be represented using a Card class.

Example:

```java
class Card
{
    private String description;
    private CardAction action;
}
```

Each card contains enough information for the simulation engine to execute its movement effect.

Example movement cards:

- Advance to GO
- Advance to Illinois Avenue
- Advance to Reading Railroad
- Go Back Three Spaces
- Go Directly to Jail
- Get Out of Jail Free

Money-only instructions will be ignored because money is not modeled.

---

# 11. Simulation Turn Design

The simulation processes one complete turn at a time.

## Standard Turn Sequence

1. Roll dice.
2. Move player.
3. Resolve board space.
4. Draw cards if required.
5. Resolve card movement.
6. Handle jail effects.
7. Record final landing position.
8. Update statistics.

Only the final location after all movements have been resolved is counted as a landing.

---

# 12. Consecutive Doubles Rule

The simulation must implement Monopoly's doubles rule.

### Rule

If doubles are rolled:

- The player receives another roll during the same turn.

If doubles are rolled three consecutive times:

- The player is immediately sent to Jail.
- The turn ends.

Implementation requires tracking the number of consecutive doubles rolled during the current turn.

---

# 13. Jail Strategy A: Immediate Exit

Strategy A prioritizes leaving Jail as quickly as possible.

### Algorithm

```text
If player has a Get Out of Jail Free card:
    Use card immediately

Otherwise:
    Pay $50
    Leave jail on next turn
```

Expected effect:

- More movement around the board
- Less time spent in Jail

---

# 14. Jail Strategy B: Attempt Doubles

Strategy B follows the classic "try for doubles" approach.

### Algorithm

```text
If player has a Get Out of Jail Free card:
    Use it immediately

Otherwise:
    Attempt doubles for up to three turns

    If doubles occur:
        Leave jail immediately

    If no doubles after three turns:
        Pay $50 and leave on the fourth turn
```

Expected effect:

- Increased time spent in Jail
- Different landing distributions nearby

---

# 15. Get Out of Jail Free Cards

Get Out of Jail Free cards require special handling.

### Behavior

When drawn:

- Card becomes player property.
- Card is removed from deck.

When used:

- Card returns to its corresponding deck.
- Card becomes available for future draws.

This follows Monopoly rules more closely than immediately reshuffling the card.

---

# 16. Landing Statistics

Landing statistics form the core dataset for the project.

A counter will be maintained for every square.

Example:

```java
long[] landingCounts = new long[40];
```

When a turn finishes:

```java
landingCounts[playerPosition]++;
```

Each simulation records:

- Raw landing counts
- Landing percentages

Percentage formula:

```java
percentage = (landingCount / totalTurns) * 100
```

---

# 17. Batch Simulation Design

For each jail strategy:

### Number of Simulations

```text
10 independent simulation runs
```

### Turn Counts

```text
1,000 turns
10,000 turns
100,000 turns
1,000,000 turns
```

### Total Datasets

```text
2 strategies × 10 runs × 4 turn counts = 80 datasets
```

Each dataset will contain all 40 board positions.

---

# 18. Output Design

The output should be easy to copy into the final report.

Example format:

```text
Square Name
Landing Count
Landing Percentage
```

Example:

```text
Illinois Avenue
Count: 31,248
Percent: 3.12%
```

---

# 19. Summary Output

In addition to detailed statistics, the program will generate summary information.

### Strategy Summary

For each strategy:

- Top 5 most-landed-on squares
- Top 5 least-landed-on squares
- Highest probability square
- Lowest probability square

### Comparison Summary

Comparisons between Strategy A and Strategy B:

- Differences in percentages
- Top-ranked squares
- Convergence observations
- Possible anomalies

This summary is intended for direct inclusion in the final report.

---

# 20. Testing Plan

The project will be tested incrementally.

## Board Testing

Verify:

- Exactly 40 spaces exist
- Spaces are in correct order
- Board wraps correctly

## Dice Testing

Verify:

- Values remain between 1 and 6
- Totals calculated correctly
- Doubles detected correctly

## Jail Testing

Verify:

- Go To Jail functions correctly
- Strategy A works correctly
- Strategy B works correctly
- Three doubles sends player to jail

## Card Testing

Verify:

- Cards are drawn correctly
- Decks shuffle correctly
- Discard pile functions correctly
- Get Out of Jail cards are reused correctly

## Statistics Testing

Verify:

- Landing counts increase correctly
- Landing percentages are calculated correctly
- Percentages total approximately 100%

---

# 21. Assumptions and Simplifications

The following assumptions are made:

1. Only one player exists.
2. Property ownership is ignored.
3. Rent payments are ignored.
4. Money is not tracked.
5. Auctions are ignored.
6. Trading is ignored.
7. Mortgage rules are ignored.
8. Only movement-related card effects are processed.
9. Monopoly rules are based on the 2018 Hasbro standard edition.

These assumptions are consistent with the assignment requirements and focus the simulation on landing probabilities.

---

# 22. Expected Results

Based on previous Monopoly probability studies, the team expects:

- Jail to be one of the most frequently visited spaces.
- Illinois Avenue to rank highly due to Chance card movement.
- Railroads to receive increased traffic because of card instructions.
- Probability distributions to stabilize as the number of turns increases.
- Strategy A and Strategy B to show noticeable differences near Jail and card-target spaces.

The team expects simulations with 100,000 and 1,000,000 turns to demonstrate clear convergence toward stable landing probabilities.

---

# 23. Future Improvements

If this project were expanded beyond current requirements, possible features include:

- Multiple player simulation
- Property ownership
- Rent calculations
- Trading strategies
- AI-controlled players
- House and hotel purchases
- Bankruptcy conditions
- Full game completion simulation

These features are outside the current project scope but could build on the existing design.

---

# Approval

This document represents the initial design plan for the team's Monopoly Simulation project and may be refined during implementation as testing and development reveal additional requirements or improvements.
