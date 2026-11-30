```mermaid
classDiagram
    direction TB

    class Main {
        +int NUM_SIMULATIONS = 10
        +int[] MILESTONES
        +main(String[] args) void
    }

    class MonopolySimulator {
        -Board board
        -Player player
        -Dice dice
        -CardDeck chanceDeck
        -CardDeck communityChestDeck
        -JailStrategy strategy
        -int maxJailTurnsObserved
        -int maxCardChainDepth
        +MonopolySimulator(JailStrategy strategy, long seed)
        +runSimulation(int simulationId, int[] milestones) List~SimulationSnapshot~
        +takeTurn() void
        -handleJailTurn() void
        -executeNormalRolls() void
        -resolveLandedSquare(int depth) void
        -applyCard(Card card, int depth) void
        -returnCardToDeck(Card card) void
        +isDeckConservationValid() boolean
        +getMaxJailTurnsObserved() int
        +getMaxCardChainDepth() int
    }

    class Board {
        +int BOARD_SIZE = 40
        +int GO_INDEX = 0
        +int JAIL_INDEX = 10
        +int GO_TO_JAIL_INDEX = 30
        -List~Square~ squares
        -long[] landingCounts
        -long totalMoves
        -long totalTurns
        +Board()
        -initializeClassicBoard() void
        +getSquare(int index) Square
        +getSquares() List~Square~
        +recordLanding(int squareIndex) void
        +incrementTurns() void
        +findNearestRailroad(int fromIndex) int
        +findNearestUtility(int fromIndex) int
        +getLandingCountsCopy() long[]
        +getTotalMoves() long
        +getTotalTurns() long
    }

    class Square {
        -int index
        -String name
        -SquareType type
        +Square(int index, String name, SquareType type)
        +getIndex() int
        +getName() String
        +getType() SquareType
    }

    class SquareType {
        <<enumeration>>
        GO
        PROPERTY
        COMMUNITY_CHEST
        TAX
        RAILROAD
        CHANCE
        JAIL
        UTILITY
        FREE_PARKING
        GO_TO_JAIL
    }

    class Player {
        -int position
        -boolean inJail
        -int jailTurns
        -Deque~Card~ heldGetOutOfJailCards
        +Player()
        +moveForward(int spaces, int boardSize) void
        +moveBackward(int spaces, int boardSize) void
        +sendToJail(int jailIndex) void
        +releaseFromJail() void
        +incrementJailTurns() void
        +hasGetOutOfJailCard() boolean
        +addGetOutOfJailCard(Card card) void
        +useGetOutOfJailCard() Card
        +getHeldCardCount(DeckType type) int
    }

    class Dice {
        -Random rng
        -int die1
        -int die2
        +Dice(Random rng)
        +roll() void
        +getDie1() int
        +getDie2() int
        +getSum() int
        +isDoubles() boolean
    }

    class CardDeck {
        -DeckType deckType
        -Deque~Card~ drawPile
        -List~Card~ discardPile
        -Random rng
        +CardDeck(DeckType deckType, List~Card~ initialCards, Random rng)
        +drawCard() Card
        +discard(Card card) void
        -reshuffleDiscardIntoDrawPile() void
        +getTotalCardsInDeck() int
        +createChanceDeck(Random rng)$ CardDeck
        +createCommunityChestDeck(Random rng)$ CardDeck
    }

    class Card {
        -String description
        -DeckType deckType
        -CardAction action
        -int targetValue
        +Card(String description, DeckType deckType, CardAction action, int targetValue)
        +getDescription() String
        +getDeckType() DeckType
        +getAction() CardAction
        +getTargetValue() int
    }

    class DeckType {
        <<enumeration>>
        CHANCE
        COMMUNITY_CHEST
    }

    class CardAction {
        <<enumeration>>
        NONE
        MOVE_TO_SQUARE
        MOVE_TO_NEAREST_RAILROAD
        MOVE_TO_NEAREST_UTILITY
        MOVE_BACK_SPACES
        GO_TO_JAIL
        GET_OUT_OF_JAIL_FREE
    }

    class JailStrategy {
        <<enumeration>>
        STRATEGY_A_IMMEDIATE_EXIT
        STRATEGY_B_TRY_FOR_DOUBLES
        +getDisplayName() String
        +getFilePrefix() String
    }

    class SimulationSnapshot {
        -JailStrategy strategy
        -int simulationId
        -int turns
        -long totalLandings
        -long[] landingCounts
        -int maxJailTurnsObserved
        -int maxCardChainDepth
        -boolean deckConserved
        +getCount(int squareIndex) long
        +getPercentOfTurns(int squareIndex) double
        +getNormalizedLandingPercent(int squareIndex) double
    }

    class ReportGenerator {
        -Map~Integer, Double~ PUBLISHED_SHORT_STAY_PROBS$
        +exportAllDatasets(List~SimulationSnapshot~ snapshots, Board board, Path outputDir)$ void
        +generateComparativeReport(List~SimulationSnapshot~ snapshots, Board board, Path reportFile)$ String
        +generateSvgBarChart(List~SimulationSnapshot~ snapshots, Board board, Path svgFile)$ void
    }

    Main ..> MonopolySimulator : runs batch simulations
    Main ..> ReportGenerator : exports CSVs, report & SVG
    MonopolySimulator *-- Board : owns
    MonopolySimulator *-- Player : owns
    MonopolySimulator *-- Dice : owns
    MonopolySimulator *-- CardDeck : owns 2 (Chance & CC)
    MonopolySimulator --> JailStrategy : uses
    MonopolySimulator ..> SimulationSnapshot : creates
    Board *-- Square : contains 40
    Square --> SquareType : has
    CardDeck *-- Card : manages 16
    CardDeck --> DeckType : typed by
    Card --> DeckType : belongs to
    Card --> CardAction : executes
    Player o-- Card : holds GOOJF cards
    SimulationSnapshot --> JailStrategy : records
    ReportGenerator ..> SimulationSnapshot : analyzes
    ReportGenerator ..> Board : reads square names
```
