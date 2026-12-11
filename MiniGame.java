package midnightloop;

import javafx.scene.Node;

/**
 * Every level's mini-game implements this, so the Level class can run any of them the same way.
 */
public interface MiniGame {

    /** Starts (or restarts) the mini-game. */
    void start();

    /** @return true once the player has won */
    boolean isWon();

    /** @return true once the player has lost */
    boolean isLost();

    /** @return the screen of the mini-game, shown inside a panel */
    Node getView();

    /** Pauses any timer inside the mini-game. */
    void pause();

    /** Resumes the timer after a pause. */
    void resume();
}
