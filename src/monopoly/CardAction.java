package monopoly;

/**
 * Defines effects that a Chance or Community Chest card can trigger.
 * @Team_Name Team-2
 * @Team_Members Adam-Sarraj, Danielle-Major, Mustafa-Alrubaye
 * @Course_And_Section CS 2430 / 001
 * @Project_Name Programming Project 4, Capstone - Fall 2026
 * @author Adam-Sarraj
 */
public enum CardAction {
    NONE,
    MOVE_TO_SQUARE,
    MOVE_TO_NEAREST_RAILROAD,
    MOVE_TO_NEAREST_UTILITY,
    MOVE_BACK_SPACES,
    GO_TO_JAIL,
    GET_OUT_OF_JAIL_FREE
}