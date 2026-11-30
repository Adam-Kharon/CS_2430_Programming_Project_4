package monopoly;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dataset Export, Comparative Analysis, Cross Validation, 
 * and SVG Bar Chart Visualization.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public class ReportGenerator {

	/**
     * Published long run landing probabilities under Short Stay 
     * (Strategy A - Immediate Exit), sourced from Truman Collins's
     * Markov chain analysis ("Probabilities in the Game of Monopoly",
     * http://www.tkcs-collins.com/truman/monopoly/monopoly.shtml).
     *
     * Note: Collins's "In Jail + Just Visiting" combined probability is ~5.89%
     * (3.95% sent to jail + 2.27% just visiting.)
     */
    private static final Map<Integer, Double> PUBLISHED_SHORT_STAY_PROBS = new LinkedHashMap<>();
    static {
        PUBLISHED_SHORT_STAY_PROBS.put(10, 5.89); // Jail (In Jail + Just Visiting)
        PUBLISHED_SHORT_STAY_PROBS.put(24, 3.18); // Illinois Avenue
        PUBLISHED_SHORT_STAY_PROBS.put(0,  3.09); // GO
        PUBLISHED_SHORT_STAY_PROBS.put(25, 3.07); // B. & O. Railroad
        PUBLISHED_SHORT_STAY_PROBS.put(19, 3.09); // New York Avenue
        PUBLISHED_SHORT_STAY_PROBS.put(5,  2.96); // Reading Railroad
        PUBLISHED_SHORT_STAY_PROBS.put(18, 2.94); // Tennessee Avenue
        PUBLISHED_SHORT_STAY_PROBS.put(20, 2.88); // Free Parking
        PUBLISHED_SHORT_STAY_PROBS.put(39, 2.63); // Boardwalk
        PUBLISHED_SHORT_STAY_PROBS.put(1,  2.13); // Mediterranean Avenue
    }

    /**
     * Exports all 80 individual datasets (40 for Strategy A, 40 for Strategy B)
     * and aggregated summary CSVs for each strategy.
     */
    public static void exportAllDatasets(
            List<SimulationSnapshot> snapshots,
            Board board,
            Path outputDir) throws IOException {

        Path datasetDir = outputDir.resolve("datasets");
        Files.createDirectories(datasetDir);

        // 1. Export each of the 80 individual simulation datasets
        for (SimulationSnapshot snap : snapshots) {
            String fileName = String.format(
                "%s_sim%02d_n%d.csv",
                snap.getStrategy().getFilePrefix(),
                snap.getSimulationId(),
                snap.getTurns()
            );
            Path csvPath = datasetDir.resolve(fileName);

            try (BufferedWriter writer = Files.newBufferedWriter(csvPath)) {
                writer.write("SquareIndex,SquareName,SquareType,RawCount,PercentOfTurns(count/n),NormalizedLandingPercent(count/totalLandings)\n");
                for (int i = 0; i < Board.BOARD_SIZE; i++) {
                    Square sq = board.getSquare(i);
                    writer.write(String.format(
                        Locale.US,
                        "%d,\"%s\",%s,%d,%.6f,%.6f%n",
                        sq.getIndex(),
                        sq.getName(),
                        sq.getType(),
                        snap.getCount(i),
                        snap.getPercentOfTurns(i),
                        snap.getNormalizedLandingPercent(i)
                    ));
                }
            }
        }

        // 2. Export aggregated 10-run averages for Strategy A and Strategy B across all n
        for (JailStrategy strategy : JailStrategy.values()) {
            Path aggPath = outputDir.resolve(strategy.getFilePrefix() + "_aggregated.csv");
            try (BufferedWriter writer = Files.newBufferedWriter(aggPath)) {
                writer.write("SquareIndex,SquareName,MeanPct_n1000,MeanPct_n10000,MeanPct_n100000,MeanPct_n1000000,StdDev_n1000000,MeanCountOverN_n1000000\n");

                int[] milestones = {1_000, 10_000, 100_000, 1_000_000};
                double[][] meansByN = new double[milestones.length][Board.BOARD_SIZE];
                double[] stdDev1M = new double[Board.BOARD_SIZE];
                double[] meanCountOverN1M = new double[Board.BOARD_SIZE];

                for (int m = 0; m < milestones.length; m++) {
                    List<SimulationSnapshot> filtered = filter(snapshots, strategy, milestones[m]);
                    for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
                        meansByN[m][sq] = computeMeanNormalizedPct(filtered, sq);
                        if (milestones[m] == 1_000_000) {
                            stdDev1M[sq] = computeStdDevNormalizedPct(filtered, sq, meansByN[m][sq]);
                            meanCountOverN1M[sq] = computeMeanTurnPct(filtered, sq);
                        }
                    }
                }

                for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
                    writer.write(String.format(
                        Locale.US,
                        "%d,\"%s\",%.4f,%.4f,%.4f,%.4f,%.4f,%.4f%n",
                        sq,
                        board.getSquare(sq).getName(),
                        meansByN[0][sq],
                        meansByN[1][sq],
                        meansByN[2][sq],
                        meansByN[3][sq],
                        stdDev1M[sq],
                        meanCountOverN1M[sq]
                    ));
                }
            }
        }
    }

    /**
     * Produces a comparative summary covering:
     * 1. Top 5 most landed on squares and consistency across all 10 runs.
     * 2. Convergence analysis across n = 1,000 - 1,000,000 and Strategy A vs. B comparison.
     * 3. Automated anomaly checks (Go To Jail = 0, stuck in Jail, card loops, deck conservation).
     * 4. Cross validation against published probabilities.
     */
    public static String generateComparativeReport(
            List<SimulationSnapshot> snapshots,
            Board board,
            Path reportFile) throws IOException {

        StringBuilder sb = new StringBuilder();
        sb.append("================================================================================\n");
        sb.append("                    MONOPOLY SIMULATION – COMPARATIVE SUMMARY                   \n");
        sb.append("================================================================================\n\n");

        List<SimulationSnapshot> stratA1M = filter(snapshots, JailStrategy.STRATEGY_A_IMMEDIATE_EXIT, 1_000_000);
        List<SimulationSnapshot> stratB1M = filter(snapshots, JailStrategy.STRATEGY_B_TRY_FOR_DOUBLES, 1_000_000);

        double[] meanA = new double[Board.BOARD_SIZE];
        double[] meanB = new double[Board.BOARD_SIZE];
        double[] meanTurnPctA = new double[Board.BOARD_SIZE];
        double[] meanTurnPctB = new double[Board.BOARD_SIZE];

        for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
            meanA[sq] = computeMeanNormalizedPct(stratA1M, sq);
            meanB[sq] = computeMeanNormalizedPct(stratB1M, sq);
            meanTurnPctA[sq] = computeMeanTurnPct(stratA1M, sq);
            meanTurnPctB[sq] = computeMeanTurnPct(stratB1M, sq);
        }

        // TOP 5 SQUARES & CONSISTENCY
        sb.append("1. TOP 5 MOST-LANDED-ON SQUARES (n = 1,000,000 across 10 independent runs)\n");
        sb.append("--------------------------------------------------------------------------------\n");
        appendTopSquaresSection(sb, JailStrategy.STRATEGY_A_IMMEDIATE_EXIT, stratA1M, meanA, meanTurnPctA, board);
        sb.append("\n");
        appendTopSquaresSection(sb, JailStrategy.STRATEGY_B_TRY_FOR_DOUBLES, stratB1M, meanB, meanTurnPctB, board);

        // STRATEGY A vs. STRATEGY B CONVERGENCE
        sb.append("\n2. CONVERGENCE ANALYSIS: STRATEGY A vs. STRATEGY B AT n = 1,000,000\n");
        sb.append("--------------------------------------------------------------------------------\n");

        double totalVariationDist = 0.0;
        double maxAbsDiff = 0.0;
        int maxDiffSquare = -1;
        for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
            double diff = Math.abs(meanB[sq] - meanA[sq]);
            totalVariationDist += diff;
            if (diff > maxAbsDiff) {
                maxAbsDiff = diff;
                maxDiffSquare = sq;
            }
        }
        totalVariationDist *= 0.5; // L1 distance / 2

        double avgStdDev1kA = computeAverageStdDevAcrossBoard(filter(snapshots, JailStrategy.STRATEGY_A_IMMEDIATE_EXIT, 1_000));
        double avgStdDev1MA = computeAverageStdDevAcrossBoard(stratA1M);
        double avgStdDev1kB = computeAverageStdDevAcrossBoard(filter(snapshots, JailStrategy.STRATEGY_B_TRY_FOR_DOUBLES, 1_000));
        double avgStdDev1MB = computeAverageStdDevAcrossBoard(stratB1M);

        sb.append(String.format(Locale.US, "Within-strategy convergence (avg std dev across 40 squares, 10 runs):%n"));
        sb.append(String.format(Locale.US, "  - Strategy A: %.4f%% at n=1,000  |  %.4f%% at n=1,000,000%n", avgStdDev1kA, avgStdDev1MA));
        sb.append(String.format(Locale.US, "  - Strategy B: %.4f%% at n=1,000  |  %.4f%% at n=1,000,000%n%n", avgStdDev1kB, avgStdDev1MB));

        sb.append(String.format(Locale.US, "Between-strategy divergence at n = 1,000,000:%n"));
        sb.append(String.format(Locale.US, "  - Total Variation Distance (0.5 * sum |B - A|): %.4f percentage points%n", totalVariationDist));
        sb.append(String.format(Locale.US, "  - Largest single-square shift: [%02d] %s (A: %.3f%%, B: %.3f%%, Diff: %+.3f%%)%n",
            maxDiffSquare, board.getSquare(maxDiffSquare).getName(),
            meanA[maxDiffSquare], meanB[maxDiffSquare], meanB[maxDiffSquare] - meanA[maxDiffSquare]));

        boolean convergedSame = maxAbsDiff < 0.15;
        sb.append("  - Conclusion: Strategy A and Strategy B DO ")
          .append(convergedSame ? "" : "NOT ")
          .append("converge to the same distribution.\n");
        sb.append("    Staying in Jail to try for doubles (Strategy B) substantially raises the\n");
        sb.append("    landing share of Jail (index 10) because failed escape turns end on Jail,\n");
        sb.append("    while proportionally lowering nearly every other square on the board.\n");

        // 40-SQUARE COMPARISON TABLE
        sb.append("\n3. 40-SQUARE COMPARISON AT n = 1,000,000 (10-RUN MEAN)\n");
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append(String.format("%-4s %-24s | %9s %9s | %9s %9s | %8s%n",
            "Idx", "Square Name", "A Norm%", "A (c/n)%", "B Norm%", "B (c/n)%", "B-A Norm"));
        sb.append("--------------------------------------------------------------------------------\n");
        for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
            sb.append(String.format(Locale.US, "%02d   %-24s | %8.3f%% %8.3f%% | %8.3f%% %8.3f%% | %+7.3f%%%n",
                sq,
                board.getSquare(sq).getName(),
                meanA[sq], meanTurnPctA[sq],
                meanB[sq], meanTurnPctB[sq],
                meanB[sq] - meanA[sq]
            ));
        }

        // ANOMALY DIAGNOSTICS
        sb.append("\n4. ANOMALY CHECKS (ALL 80 DATASETS)\n");
        sb.append("--------------------------------------------------------------------------------\n");
        long totalGoToJailLandings = 0;
        int maxJailTurnsA = 0;
        int maxJailTurnsB = 0;
        int maxCardDepth = 0;
        boolean allDecksConserved = true;
        double maxNormSumDeviation = 0.0;

        for (SimulationSnapshot snap : snapshots) {
            totalGoToJailLandings += snap.getCount(Board.GO_TO_JAIL_INDEX);
            if (snap.getStrategy() == JailStrategy.STRATEGY_A_IMMEDIATE_EXIT) {
                maxJailTurnsA = Math.max(maxJailTurnsA, snap.getMaxJailTurnsObserved());
            } else {
                maxJailTurnsB = Math.max(maxJailTurnsB, snap.getMaxJailTurnsObserved());
            }
            maxCardDepth = Math.max(maxCardDepth, snap.getMaxCardChainDepth());
            allDecksConserved &= snap.isDeckConserved();

            double normSum = 0.0;
            for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
                normSum += snap.getNormalizedLandingPercent(sq);
            }
            maxNormSumDeviation = Math.max(maxNormSumDeviation, Math.abs(100.0 - normSum));
        }

        sb.append(String.format("  - Go To Jail (index 30) final landings : %d (Expected: 0) : %s%n",
            totalGoToJailLandings, totalGoToJailLandings == 0 ? "PASS" : "ANOMALY"));
        sb.append(String.format("  - Max consecutive Jail rolls (Strat A) : %d (Expected: 0) : %s%n",
            maxJailTurnsA, maxJailTurnsA == 0 ? "PASS" : "ANOMALY"));
        sb.append(String.format("  - Max consecutive Jail rolls (Strat B) : %d (Expected: <= 3) : %s%n",
            maxJailTurnsB, maxJailTurnsB <= 3 ? "PASS" : "ANOMALY"));
        sb.append(String.format("  - Max chained card depth observed      : %d (Expected: <= 2, Chance 36 -> CC 33) : %s%n",
            maxCardDepth, maxCardDepth <= 2 ? "PASS" : "ANOMALY"));
        sb.append(String.format("  - Deck card conservation (16 cards)    : %s%n",
            allDecksConserved ? "PASS" : "ANOMALY"));
        sb.append(String.format(Locale.US, "  - Max normalized probability sum error : %.8f%% : %s%n",
            maxNormSumDeviation, maxNormSumDeviation < 1e-6 ? "PASS" : "ANOMALY"));

        // CROSS-VALIDATION
        sb.append("\n5. CROSS-VALIDATION VS. PUBLISHED DISTRIBUTION (STRATEGY A)\n");
        sb.append("   Source: Truman Collins, \"Probabilities in the Game of Monopoly\" (Short Stay)\n");
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append(String.format("%-4s %-24s | %10s | %10s | %10s%n",
            "Idx", "Square Name", "Simulated%", "Published%", "Diff (S-P)"));
        sb.append("--------------------------------------------------------------------------------\n");
        for (Map.Entry<Integer, Double> entry : PUBLISHED_SHORT_STAY_PROBS.entrySet()) {
            int sq = entry.getKey();
            double pub = entry.getValue();
            double sim = meanA[sq];
            sb.append(String.format(Locale.US, "%02d   %-24s | %9.3f%% | %9.3f%% | %+9.3f%%%n",
                sq, board.getSquare(sq).getName(), sim, pub, sim - pub));
        }

        String reportText = sb.toString();
        Files.createDirectories(reportFile.getParent());
        Files.writeString(reportFile, reportText);
        return reportText;
    }

    /**
     * Generates a SVG grouped horizontal bar chart comparing Strategy A vs. 
     * Strategy B normalized landing percentages at n = 1,000,000.
     */
    public static void generateSvgBarChart(
            List<SimulationSnapshot> snapshots,
            Board board,
            Path svgFile) throws IOException {

        List<SimulationSnapshot> stratA1M = filter(snapshots, JailStrategy.STRATEGY_A_IMMEDIATE_EXIT, 1_000_000);
        List<SimulationSnapshot> stratB1M = filter(snapshots, JailStrategy.STRATEGY_B_TRY_FOR_DOUBLES, 1_000_000);

        double[] meanA = new double[Board.BOARD_SIZE];
        double[] meanB = new double[Board.BOARD_SIZE];
        double maxPct = 0.0;

        for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
            meanA[sq] = computeMeanNormalizedPct(stratA1M, sq);
            meanB[sq] = computeMeanNormalizedPct(stratB1M, sq);
            maxPct = Math.max(maxPct, Math.max(meanA[sq], meanB[sq]));
        }

        double axisMax = Math.max(12.0, Math.ceil(maxPct));
        int width = 980;
        int leftMargin = 230;
        int rightMargin = 90;
        int topMargin = 95;
        int bottomMargin = 55;
        int rowHeight = 24;
        int chartWidth = width - leftMargin - rightMargin;
        int chartHeight = Board.BOARD_SIZE * rowHeight;
        int height = topMargin + chartHeight + bottomMargin;

        StringBuilder svg = new StringBuilder();
        svg.append(String.format(
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\" viewBox=\"0 0 %d %d\">%n",
            width, height, width, height
        ));
        svg.append("  <rect width=\"100%\" height=\"100%\" fill=\"#FFFFFF\"/>\n");
        svg.append("  <style>\n");
        svg.append("    .title { font: bold 18px sans-serif; fill: #111827; }\n");
        svg.append("    .subtitle { font: 12px sans-serif; fill: #4B5563; }\n");
        svg.append("    .label { font: 11px sans-serif; fill: #1F2937; }\n");
        svg.append("    .val { font: 9px monospace; fill: #374151; }\n");
        svg.append("    .axis { font: 11px sans-serif; fill: #4B5563; }\n");
        svg.append("  </style>\n");

        // Title & Subtitle
        svg.append("  <text x=\"490\" y=\"30\" text-anchor=\"middle\" class=\"title\">Monopoly Square Landing Probabilities (n = 1,000,000 Turns, 10-Run Mean)</text>\n");
        svg.append("  <text x=\"490\" y=\"50\" text-anchor=\"middle\" class=\"subtitle\">Normalized Landing Percentage: Strategy A (Immediate Exit) vs. Strategy B (Try for Doubles)</text>\n");

        // Legend
        svg.append("  <rect x=\"300\" y=\"64\" width=\"14\" height=\"10\" fill=\"#2563EB\"/>\n");
        svg.append("  <text x=\"320\" y=\"73\" class=\"label\">Strategy A (Immediate Exit)</text>\n");
        svg.append("  <rect x=\"510\" y=\"64\" width=\"14\" height=\"10\" fill=\"#EA580C\"/>\n");
        svg.append("  <text x=\"530\" y=\"73\" class=\"label\">Strategy B (Try for Doubles)</text>\n");

        // Vertical gridlines every 2%
        for (int tick = 0; tick <= (int) axisMax; tick += 2) {
            double x = leftMargin + (tick / axisMax) * chartWidth;
            svg.append(String.format(Locale.US,
                "  <line x1=\"%.1f\" y1=\"%d\" x2=\"%.1f\" y2=\"%d\" stroke=\"#E5E7EB\" stroke-width=\"1\"/>%n",
                x, topMargin, x, topMargin + chartHeight));
            svg.append(String.format(Locale.US,
                "  <text x=\"%.1f\" y=\"%d\" text-anchor=\"middle\" class=\"axis\">%d%%</text>%n",
                x, topMargin + chartHeight + 20, tick));
        }
        svg.append(String.format(
            "  <text x=\"%d\" y=\"%d\" text-anchor=\"middle\" class=\"label\">Normalized Landing Probability (%%)</text>%n",
            leftMargin + chartWidth / 2, topMargin + chartHeight + 42));

        // Bars for each of the 40 squares
        for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
            int y = topMargin + sq * rowHeight;
            double barA = (meanA[sq] / axisMax) * chartWidth;
            double barB = (meanB[sq] / axisMax) * chartWidth;

            if (sq % 2 == 1) {
                svg.append(String.format(
                    "  <rect x=\"%d\" y=\"%d\" width=\"%d\" height=\"%d\" fill=\"#F9FAFB\"/>%n",
                    leftMargin, y, chartWidth, rowHeight));
            }

            String label = String.format("%02d  %s", sq, board.getSquare(sq).getName());
            svg.append(String.format(
                "  <text x=\"%d\" y=\"%d\" text-anchor=\"end\" class=\"label\">%s</text>%n",
                leftMargin - 8, y + 16, escapeXml(label)));

            // Strategy A bar (top)
            svg.append(String.format(Locale.US,
                "  <rect x=\"%d\" y=\"%d\" width=\"%.2f\" height=\"8\" fill=\"#2563EB\"/>%n",
                leftMargin, y + 3, barA));
            // Strategy B bar (bottom)
            svg.append(String.format(Locale.US,
                "  <rect x=\"%d\" y=\"%d\" width=\"%.2f\" height=\"8\" fill=\"#EA580C\"/>%n",
                leftMargin, y + 13, barB));

            // Inline percentages at the end of the longer bar
            double labelX = leftMargin + Math.max(barA, barB) + 5;
            svg.append(String.format(Locale.US,
                "  <text x=\"%.1f\" y=\"%d\" class=\"val\">A:%.2f%% B:%.2f%%</text>%n",
                labelX, y + 15, meanA[sq], meanB[sq]));
        }

        // Left Y-axis border
        svg.append(String.format(
            "  <line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"#9CA3AF\" stroke-width=\"1.2\"/>%n",
            leftMargin, topMargin, leftMargin, topMargin + chartHeight));
        svg.append("</svg>\n");

        Files.createDirectories(svgFile.getParent());
        Files.writeString(svgFile, svg.toString());
    }

    /**
     * Appends a formatted summary table of the top five most frequently visited board
     * squares for a given jail strategy to the StringBuilder.
     * @param sb          the StringBuilder to append the formatted section to
     * @param strategy    the JailStrategy evaluated in these runs, used as the section header
     * @param runsAt1M    snapshots from independent simulation runs at the 1M turn mark, used to
     *                    calculate standard deviations and per run top 5 consistency
     * @param meanNormPct array of mean normalized landing percentages, indexed by square ID
     * @param meanTurnPct array of mean per turn landing percentages, indexed by square ID
     * @param board       the Board used to resolve square indices to their display names
     */
    private static void appendTopSquaresSection(
            StringBuilder sb,
            JailStrategy strategy,
            List<SimulationSnapshot> runsAt1M,
            double[] meanNormPct,
            double[] meanTurnPct,
            Board board) {

        // Rank all 40 squares descending by 10-run mean normalized landing %
        List<Integer> order = new ArrayList<>(Board.BOARD_SIZE);
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            order.add(i);
        }
        order.sort(Comparator.comparingDouble((Integer sq) -> meanNormPct[sq]).reversed());

        // Count how many of the 10 independent runs each square appeared in the Top 5
        int[] top5Appearances = new int[Board.BOARD_SIZE];
        for (SimulationSnapshot snap : runsAt1M) {
            List<Integer> runOrder = new ArrayList<>(Board.BOARD_SIZE);
            for (int i = 0; i < Board.BOARD_SIZE; i++) {
                runOrder.add(i);
            }
            runOrder.sort(Comparator.comparingLong((Integer sq) -> snap.getCount(sq)).reversed());
            for (int rank = 0; rank < 5; rank++) {
                top5Appearances[runOrder.get(rank)]++;
            }
        }

        sb.append(strategy.getDisplayName()).append(":\n");
        sb.append(String.format("  %-4s %-24s | %9s | %9s | %8s | %s%n",
            "Rank", "Square", "Norm %", "(cnt/n)%", "StdDev", "In Top 5"));
        for (int rank = 0; rank < 5; rank++) {
            int sq = order.get(rank);
            double sd = computeStdDevNormalizedPct(runsAt1M, sq, meanNormPct[sq]);
            sb.append(String.format(Locale.US, "  #%-3d %-24s | %8.3f%% | %8.3f%% | %7.4f%% | %d/%d runs%n",
                rank + 1,
                board.getSquare(sq).getName(),
                meanNormPct[sq],
                meanTurnPct[sq],
                sd,
                top5Appearances[sq],
                runsAt1M.size()));
        }
    }

    private static List<SimulationSnapshot> filter(
            List<SimulationSnapshot> all,
            JailStrategy strategy,
            int turns) {
        List<SimulationSnapshot> result = new ArrayList<>();
        for (SimulationSnapshot s : all) {
            if (s.getStrategy() == strategy && s.getTurns() == turns) {
                result.add(s);
            }
        }
        return result;
    }

    private static double computeMeanNormalizedPct(List<SimulationSnapshot> snaps, int sq) {
        double sum = 0.0;
        for (SimulationSnapshot s : snaps) {
            sum += s.getNormalizedLandingPercent(sq);
        }
        return sum / snaps.size();
    }

    private static double computeMeanTurnPct(List<SimulationSnapshot> snaps, int sq) {
        double sum = 0.0;
        for (SimulationSnapshot s : snaps) {
            sum += s.getPercentOfTurns(sq);
        }
        return sum / snaps.size();
    }

    private static double computeStdDevNormalizedPct(List<SimulationSnapshot> snaps, int sq, double mean) {
        double sumSq = 0.0;
        for (SimulationSnapshot s : snaps) {
            double diff = s.getNormalizedLandingPercent(sq) - mean;
            sumSq += diff * diff;
        }
        return Math.sqrt(sumSq / snaps.size());
    }

    private static double computeAverageStdDevAcrossBoard(List<SimulationSnapshot> snaps) {
        double totalStdDev = 0.0;
        for (int sq = 0; sq < Board.BOARD_SIZE; sq++) {
            double mean = computeMeanNormalizedPct(snaps, sq);
            totalStdDev += computeStdDevNormalizedPct(snaps, sq, mean);
        }
        return totalStdDev / Board.BOARD_SIZE;
    }

    /**
     * Escapes special XML characters (e.g., '&' in "B. & O. Railroad") so SVG stays valid.
     */
    private static String escapeXml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }
}