package midnightloop;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Level 3 mini-game.
 * Part 1: You're on a call with Lana. Her phone makes the tracker play a sound.
 *         Pick which item she holds up to her phone. The closer the item is to the tracker,
 *         the more beeps you hear and the more signal bars light up. Find it in 60 seconds
 *         (each wrong item costs 8 seconds).
 * Part 2: What should she do with the tracker now?
 */
public class TrackerScan implements MiniGame {

    private static final int TIME_LIMIT = 60;
    private static final int WRONG_PENALTY = 8;

    private static final String[] ITEMS = {"Keys", "Keychain", "Earbuds", "Notebook", "Wallet", "Noor's gift bag"};
    // signal strength 1 (far) to 5 (this is it). Keys are clipped next to the keychain, so they're close.
    private static final int[] SIGNAL = {4, 5, 2, 1, 2, 3};
    private static final String[] HINTS = {
        "Loud! Really close... but the keys are just metal. Something clipped right next to them?",
        "",
        "Quiet. Not the earbuds.",
        "Almost nothing. Not the notebook.",
        "Quiet. Not the wallet.",
        "A little louder... but it's paper and ribbon. It's probably just near something."
    };

    private final Runnable onWin;
    private final Runnable onLose;
    private int secondsLeft = TIME_LIMIT;
    private boolean won = false;
    private boolean lost = false;
    private boolean foundIt = false;
    private Timeline timer;
    private Timeline beeps;

    private final VBox view = new VBox(12);
    private final Label timeLabel = new Label();
    private final Label feedback = new Label();
    private final Rectangle[] bars = new Rectangle[5];

    /**
     * Creates the mini-game.
     * @param onWin runs when the player wins
     * @param onLose runs when the player loses
     */
    public TrackerScan(Runnable onWin, Runnable onLose) {
        this.onWin = onWin;
        this.onLose = onLose;
        view.setPadding(new Insets(20));
        view.setPrefWidth(640);
        view.setStyle("-fx-background-color: #14162a; -fx-background-radius: 14;"
                + "-fx-border-color: #8a5cff; -fx-border-radius: 14; -fx-border-width: 2;");
    }

    /** Starts (or restarts) the mini-game. */
    @Override
    public void start() {
        secondsLeft = TIME_LIMIT;
        won = false;
        lost = false;
        foundIt = false;
        if (timer != null) {
            timer.stop();
        }
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> countDown()));
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
        showPartOne();
    }

    /** Takes one second off the timer. */
    private void countDown() {
        secondsLeft = secondsLeft - 1;
        updateTime();
        if (secondsLeft <= 0) {
            finish(false, "Time's up. They found her before you found it.");
        }
    }

    /** Updates the timer text. */
    private void updateTime() {
        timeLabel.setText("Time left: " + Math.max(0, secondsLeft) + "s");
    }

    /** Part 1: the call screen with the signal meter and the bag items. */
    private void showPartOne() {
        view.getChildren().clear();

        Label call = new Label("\uD83D\uDCDE  On a call with Lana  \u2022  her phone is making the tracker beep");
        call.setWrapText(true);
        call.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label ask = new Label("Tell Lana which item to hold up to her phone. Listen to the beeps and watch the signal.");
        ask.setWrapText(true);
        ask.setStyle("-fx-text-fill: #b9b3d9; -fx-font-size: 13px;");

        // signal meter: 5 bars that get taller
        HBox meter = new HBox(6);
        meter.setAlignment(Pos.BOTTOM_LEFT);
        for (int i = 0; i < bars.length; i++) {
            bars[i] = new Rectangle(22, 14 + i * 10, Color.web("#2a2d3e"));
            bars[i].setArcWidth(6);
            bars[i].setArcHeight(6);
            meter.getChildren().add(bars[i]);
        }
        Label signalText = new Label("Signal");
        signalText.setStyle("-fx-text-fill: #8b8fa8; -fx-font-size: 12px;");
        HBox meterRow = new HBox(12, meter, signalText);
        meterRow.setAlignment(Pos.BOTTOM_LEFT);

        FlowPane items = new FlowPane(8, 8);
        for (int i = 0; i < ITEMS.length; i++) {
            Button item = new Button(ITEMS[i]);
            item.setStyle("-fx-background-color: #24264a; -fx-text-fill: white; -fx-font-size: 14px;"
                    + "-fx-border-color: #8a5cff; -fx-border-radius: 10; -fx-background-radius: 10;"
                    + "-fx-padding: 8 14 8 14; -fx-cursor: hand;");
            int index = i;
            item.setOnAction(e -> tryItem(index, item));
            items.getChildren().add(item);
        }

        timeLabel.setStyle("-fx-text-fill: #a98bff; -fx-font-size: 14px; -fx-font-weight: bold;");
        updateTime();
        Feedback.clear(feedback);
        feedback.setWrapText(true);
        feedback.setStyle("-fx-text-fill: #f3d36b; -fx-font-size: 13px;");

        view.getChildren().addAll(call, ask, meterRow, items, timeLabel, feedback);
    }

    /**
     * Lana holds up an item: show the signal and play the beeps.
     * @param index which item
     * @param button the item's button
     */
    private void tryItem(int index, Button button) {
        if (won || lost || foundIt) {
            return;
        }
        int strength = SIGNAL[index];
        showSignal(strength);
        playBeeps(strength);

        if (strength == 5) {
            foundIt = true;
            Feedback.success(feedback, "BEEP BEEP BEEP! It's coming from the keychain!");
            pauseThen(1.5, () -> showPartTwo());
        } else {
            button.setDisable(true);
            secondsLeft = secondsLeft - WRONG_PENALTY;
            updateTime();
            Feedback.error(feedback, HINTS[index] + " (-" + WRONG_PENALTY + "s)");
            if (secondsLeft <= 0) {
                finish(false, "Time's up. They found her before you found it.");
            }
        }
    }

    /**
     * Lights up the signal bars.
     * @param strength 1 to 5
     */
    private void showSignal(int strength) {
        for (int i = 0; i < bars.length; i++) {
            if (i < strength) {
                bars[i].setFill(Color.web(strength == 5 ? "#ff8fa3" : "#8a5cff"));
            } else {
                bars[i].setFill(Color.web("#2a2d3e"));
            }
        }
    }

    /**
     * Plays a number of beeps: more and faster when closer.
     * @param strength 1 to 5
     */
    private void playBeeps(int strength) {
        if (beeps != null) {
            beeps.stop();
        }
        double gap = 0.5 - strength * 0.07;   // closer = faster
        beeps = new Timeline(new KeyFrame(Duration.seconds(gap), e -> SoundManager.play("beep", 0.3 + strength * 0.14)));
        beeps.setCycleCount(strength * 2);
        beeps.play();
    }

    /**
     * Waits, then runs some code.
     * @param seconds how long to wait
     * @param action what to run
     */
    private void pauseThen(double seconds, Runnable action) {
        javafx.animation.PauseTransition wait = new javafx.animation.PauseTransition(Duration.seconds(seconds));
        wait.setOnFinished(e -> {
            if (!lost) {
                action.run();
            }
        });
        wait.play();
    }

    /** Part 2: what should Lana do with the tracker? */
    private void showPartTwo() {
        view.getChildren().clear();
        Label good = new Label("Lana opens the seam on the keychain. A tiny round tracker is inside.");
        good.setWrapText(true);
        good.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");
        Label ask = new Label("What should she do with it?");
        ask.setStyle("-fx-text-fill: #b9b3d9; -fx-font-size: 14px;");
        Feedback.clear(feedback);

        String[] options = {
            "Throw it in the trash outside the caf\u00E9",
            "Smash it on the table",
            "Take the battery out and keep it as evidence"
        };
        String[] replies = {
            "It would still send its location, and they'd know she found it. And the evidence would be gone. (-5s)",
            "That destroys the evidence that proves who planted it. (-5s)",
            ""
        };
        VBox buttons = new VBox(8);
        for (int i = 0; i < options.length; i++) {
            Button option = new Button(options[i]);
            option.setWrapText(true);
            option.setMaxWidth(Double.MAX_VALUE);
            option.setStyle("-fx-background-color: #24264a; -fx-text-fill: white; -fx-font-size: 14px;"
                    + "-fx-border-color: #8a5cff; -fx-border-radius: 10; -fx-background-radius: 10;"
                    + "-fx-padding: 8 12 8 12; -fx-cursor: hand; -fx-alignment: center-left;");
            int index = i;
            option.setOnAction(e -> {
                if (index == 2) {
                    finish(true, "Battery out. The tracker is dead, and it's evidence.");
                } else {
                    secondsLeft = secondsLeft - 5;
                    updateTime();
                    Feedback.error(feedback, replies[index]);
                    if (secondsLeft <= 0) {
                        finish(false, "Time's up. They found her before you found it.");
                    }
                }
            });
            buttons.getChildren().add(option);
        }
        view.getChildren().addAll(good, ask, buttons, timeLabel, feedback);
    }

    /**
     * Ends the mini-game.
     * @param playerWon true if the player won
     * @param message text to show
     */
    private void finish(boolean playerWon, String message) {
        if (won || lost) {
            return;
        }
        if (timer != null) {
            timer.stop();
        }
        if (beeps != null) {
            beeps.stop();
        }
        if (playerWon) {
            won = true;
            onWin.run();
        } else {
            lost = true;
            view.getChildren().clear();
            Label end = new Label(message);
            end.setWrapText(true);
            end.setStyle("-fx-text-fill: #ff8fa3; -fx-font-size: 16px; -fx-font-weight: bold;");
            view.getChildren().add(end);
            onLose.run();
        }
    }

    /** @return true if the player won */
    @Override
    public boolean isWon() {
        return won;
    }

    /** @return true if the player lost */
    @Override
    public boolean isLost() {
        return lost;
    }

    /** @return the mini-game screen */
    @Override
    public Node getView() {
        return view;
    }

    /** Pauses the timer. */
    @Override
    public void pause() {
        if (timer != null) {
            timer.pause();
        }
    }

    /** Resumes the timer after a pause. */
    @Override
    public void resume() {
        if (timer != null && !won && !lost) {
            timer.play();
        }
    }
}
