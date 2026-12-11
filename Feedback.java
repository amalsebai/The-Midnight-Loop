package midnightloop;

import javafx.animation.TranslateTransition;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * Shows the player's mistakes and successes the same way everywhere in the game:
 *   mistake  -> red box with a cross, a short shake and an error sound
 *   success  -> green box with a tick
 */
public class Feedback {

    private static final String ERROR_STYLE =
            "-fx-background-color: #3a0d16; -fx-text-fill: #ff5c6c; -fx-font-size: 15px; -fx-font-weight: bold;"
            + "-fx-border-color: #ff2e4d; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8;"
            + "-fx-padding: 10 14 10 14;";

    private static final String SUCCESS_STYLE =
            "-fx-background-color: #0d3a24; -fx-text-fill: #5ef0a0; -fx-font-size: 15px; -fx-font-weight: bold;"
            + "-fx-border-color: #2ecc71; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8;"
            + "-fx-padding: 10 14 10 14;";

    /**
     * Shows a mistake: red box, cross, shake and error sound.
     * @param label the label to show it in
     * @param text the message
     */
    public static void error(Label label, String text) {
        label.setWrapText(true);
        label.setText("\u2716  " + text);
        label.setStyle(ERROR_STYLE);
        SoundManager.play("error");
        shake(label);
    }

    /**
     * Shows a success: green box with a tick.
     * @param label the label to show it in
     * @param text the message
     */
    public static void success(Label label, String text) {
        label.setWrapText(true);
        label.setText("\u2714  " + text);
        label.setStyle(SUCCESS_STYLE);
    }

    /**
     * Hides the message.
     * @param label the label to clear
     */
    public static void clear(Label label) {
        label.setText("");
        label.setStyle("");
    }

    /**
     * Shakes a label left and right quickly, so the player notices it.
     * @param label the label
     */
    public static void shake(Label label) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), label);
        shake.setFromX(-8);
        shake.setToX(8);
        shake.setAutoReverse(true);
        shake.setCycleCount(6);
        shake.setOnFinished(e -> label.setTranslateX(0));
        shake.play();
    }
}
