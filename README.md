# CS_2430_Programming_Project_4
This project analyses a series of simulations of the classic Monopoly board game, abiding mostly by the 2018 U.S. standard rule set. This analysis answers and provides evidence for the project specified questions of probability, such as: "Which squares are landed on the most?" and "How do different 'get out of jail' strategies affect long-run landing probabilities?".

## Prerequisites

* [Git](https://git-scm.com/)
* JDK 17 or newer

## Installation

1. **Clone the repository: (If you don't already have the zip file)**
   ```cmd
   git clone https://github.com/Adam-Kharon/CS_2430_Programming_Project_4.git
   ```
2. **Enter username and password**

## Running the Application

1. **Import files into Eclipse:**
   * File -> Import -> General -> Existing Projects into Workspace.
   * Select the zip file or root directory of cloned repo.

3. **Navigate to the CS_2430_Progamming_Project_4 folder**

4. **Navigate to the src folder**

5. **Run Main.java and view the console**

6. **Navigate to the output folder for additional information**

# Project Structure:

### docs/CONTRIBUTIONS.md
  - Confirms roles and contributions

### docs/DesignNotes.md
  - An elaboration on the process of composing the various src classes.

### docs/Scope_ProjectRequirements.md
  - Documents project requirements

### docs/UML.md
  - Displays the principle classes along with their relationships.

### docs/proj_4_plan.md
  - Records roles, tasks, deadlines, and progress.

### output/datasets
  - A comprehensive collection of every strategy A and B simulation dataset.

### output/StrategyA_aggregated.csv
  - An aggregation of statistically significant values from all strategy A simulations.

### output/StrategyB_aggregated.csv
  - An aggregation of statistically significant values from all strategy B simulations.

### output/report_summary.txt
  - Instance of console output from Main.java

### output/strategy_comparison_chart.svg
  - Bar graph visualization of simulated square landing probabilities.

### src/Board.java
  - Initializes the 40 squares that compose the monopoly board.
  - Contains methods for board relevant information collection.

### src/Card.java
  - Models basic data and functionality of the every monopoly card.

### src/CardAction.java
  - Defines the effects the various monopoly cards can trigger as enums.

### src/CardDeck.java
  - Composes and initializes the various cards into specific groups.
  - Contains methods for deck related functions.

### src/DeckType.java
  - Defines the two kinds of monopoly decks as enums.

### src/Dice.java
  - Simulates the rolling of six sided dice.
  - Contains methods for dice relevant information collection.

### src/JailStrategy.java
  - Defines the two relevant strategies as enums.
  - Contains methods to retrieve labels associated with each enum.

### src/Main.java
  - Operator for the Main method.

### src/MonopolySimulator.java
  - Simulates the monopoly game with turn structure.

### src/Player.java
  - Composes the player's functionality and retains its relevant data.

### src/ReportGenerator.java
  - Composes, prints, and exports simulation results and other relevant report data.

### src/SimulationSnapshot.java
  - Retains the results of simulations.
  - Contains methods for simulation information collection.

### src/Square.java
  - Models basic data and functionality of the every monopoly tile.

### src/SquareType.java
  - Defines the various kinds of monopoly tiles as enums.

### src/TestingMonopoly.java
  - JUnit tests for the src classes.
