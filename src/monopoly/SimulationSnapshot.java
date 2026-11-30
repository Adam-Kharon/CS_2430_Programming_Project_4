package monopoly;

/**
 * Immutable data container holding the empirical results of one simulation
 * run captured at a specific turn milestone (n = 1,000; 10,000; 100,000; or 1,000,000).
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class SimulationSnapshot {
    private final JailStrategy strategy;
    private final int simulationId;
    private final int turns;
    private final long totalLandings;
    private final long[] landingCounts;
    private final int maxJailTurnsObserved;
    private final int maxCardChainDepth;
    private final boolean deckConserved;

    public SimulationSnapshot(
            JailStrategy strategy,
            int simulationId,
            int turns,
            long totalLandings,
            long[] landingCounts,
            int maxJailTurnsObserved,
            int maxCardChainDepth,
            boolean deckConserved) {
        this.strategy = strategy;
        this.simulationId = simulationId;
        this.turns = turns;
        this.totalLandings = totalLandings;
        this.landingCounts = landingCounts;
        this.maxJailTurnsObserved = maxJailTurnsObserved;
        this.maxCardChainDepth = maxCardChainDepth;
        this.deckConserved = deckConserved;
    }

    public JailStrategy getStrategy() {
        return strategy;
    }

    public int getSimulationId() {
        return simulationId;
    }

    public int getTurns() {
        return turns;
    }

    public long getTotalLandings() {
        return totalLandings;
    }

    public long getCount(int squareIndex) {
        return landingCounts[squareIndex];
    }

    /**
     * Returns (count / n) * 100.
     * Note: Because doubles allow extra rolls within a single turn, the sum
     * across all 40 squares exceeds 100% (~115%–119%).
     */
    public double getPercentOfTurns(int squareIndex) {
        return (landingCounts[squareIndex] * 100.0) / turns;
    }

    /**
     * Returns (count / totalLandings) * 100, forming a true probability
     * distribution that sums to exactly 100.00%.
     */
    public double getNormalizedLandingPercent(int squareIndex) {
        return (landingCounts[squareIndex] * 100.0) / totalLandings;
    }

    public int getMaxJailTurnsObserved() {
        return maxJailTurnsObserved;
    }

    public int getMaxCardChainDepth() {
        return maxCardChainDepth;
    }

    public boolean isDeckConserved() {
        return deckConserved;
    }
}