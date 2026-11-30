package monopoly;

/**
 * STRATEGY_A_IMMEDIATE_EXIT: Use Get Out of Jail Free card if held; otherwise pay $50 and exit
 * Jail immediately on the next turn.
 * STRATEGY_B_TRY_FOR_DOUBLES: Use Get Out of Jail Free card if held; otherwise attempt to roll
 * doubles for up to 3 turns; if all 3 attempts fail, pay $50 and exit on turn 4.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public enum JailStrategy {
    STRATEGY_A_IMMEDIATE_EXIT("Strategy A (Immediate Exit)", "StrategyA"),
    STRATEGY_B_TRY_FOR_DOUBLES("Strategy B (Try for Doubles)", "StrategyB");

    private final String displayName;
    private final String filePrefix;

    JailStrategy(String displayName, String filePrefix) {
        this.displayName = displayName;
        this.filePrefix = filePrefix;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getFilePrefix() {
        return filePrefix;
    }
}