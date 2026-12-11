package midnightloop;

/**
 * Interface the levels use to report a score when the player wins.
 * The main app implements it (with a lambda) to save the score to the file.
 */
public interface ScoreListener {

    /**
     * Called when a level is won.
     * @param level the level number (1-3)
     * @param score the score earned
     */
    void levelWon(int level, int score);
}
