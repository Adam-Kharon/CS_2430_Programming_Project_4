package monopoly;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Operator for Monopoly Probability Simulator.
 * - Runs 10 independent simulations for Strategy A (Immediate Exit)
 * - Runs 10 independent simulations for Strategy B (Try for Doubles)
 * - Collects landing snapshots at n = 1,000; 10,000; 100,000; and 1,000,000 turns
 *   (80 datasets total)
 * - Exports all CSV files, prints/saves the comparative summary,
 *   and generates the SVG bar chart.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class Main {
    public static final int NUM_SIMULATIONS = 10;
    public static final int[] MILESTONES = {1_000, 10_000, 100_000, 1_000_000};

    // Base seed for deterministic, reproducible experiments
    private static final long BASE_SEED = 20180001L;

    public static void main(String[] args) {
        Path outputDir = Paths.get("output");
        Board referenceBoard = new Board();
        List<SimulationSnapshot> allSnapshots = new ArrayList<>(80);

        System.out.println("Monopoly Probability Simulation");
        System.out.printf("Configuration: 2 strategies x %d runs x %d milestones = %d total datasets%n%n",
            NUM_SIMULATIONS, MILESTONES.length, 2 * NUM_SIMULATIONS * MILESTONES.length);

        // Execute all 10 simulations for Strategy A, then all 10 simulations for Strategy B
        int seedOffset = 0;
        for (JailStrategy strategy : JailStrategy.values()) {
            System.out.println("Running " + strategy.getDisplayName());
            for (int simId = 1; simId <= NUM_SIMULATIONS; simId++) {
                long runSeed = BASE_SEED + (++seedOffset * 9973L);
                MonopolySimulator simulator = new MonopolySimulator(strategy, runSeed);
                List<SimulationSnapshot> runSnapshots = simulator.runSimulation(simId, MILESTONES);
                allSnapshots.addAll(runSnapshots);
                System.out.printf("  Completed Simulation %02d/%02d (seed=%d)%n", simId, NUM_SIMULATIONS, runSeed);
            }
            System.out.println();
        }

        // Export all datasets, comparative summary, and SVG chart
        try {
            ReportGenerator.exportAllDatasets(allSnapshots, referenceBoard, outputDir);
            String summary = ReportGenerator.generateComparativeReport(
                allSnapshots, referenceBoard, outputDir.resolve("report_summary.txt"));
            ReportGenerator.generateSvgBarChart(
                allSnapshots, referenceBoard, outputDir.resolve("strategy_comparison_chart.svg"));

            System.out.println(summary);
            System.out.printf("All 80 CSV datasets, report_summary.txt, and strategy_comparison_chart.svg%n"
                + "saved to '%s'.%n", outputDir.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to write output files: " + e.getMessage());
            e.printStackTrace();
        }
    }
}