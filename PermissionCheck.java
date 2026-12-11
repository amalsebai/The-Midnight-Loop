package midnightloop;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Level 2 mini-game.
 * Part 1: Lana sends a screenshot of her app permissions. Everything is ON.
 *         Turn OFF what an app doesn't need, then press "Send to Lana". 75 seconds.
 *         A wrong answer costs 10 seconds; try again until it's right or time runs out.
 * Part 2: Phone Cleaner is still on her phone. Choose what she should do.
 */
public class PermissionCheck implements MiniGame {

    private static final int TIME_LIMIT = 75;
    private static final int WRONG_PENALTY = 10;

    // each row: app, permission, should it stay ON?
    private static final String[] APPS = {
        "Phone Cleaner", "Phone Cleaner", "Phone Cleaner",
        "Maps", "Camera", "WhatsApp", "WhatsApp",
        "Flashlight Pro", "Flashlight Pro", "Calculator+", "Notes"
    };
    private static final String[] PERMS = {
        "Record your screen", "Accessibility (control your screen)", "Read your messages",
        "Location", "Camera", "Microphone", "Contacts",
        "Contacts", "Location", "Microphone", "Storage"
    };
    private static final boolean[] SHOULD_STAY_ON = {
        false, false, false,
        true, true, true, true,
        false, false, false, true
    };

    private final Runnable onWin;
    private final Runnable onLose;
    private final ToggleButton[] toggles = new ToggleButton[APPS.length];
    private int secondsLeft = TIME_LIMIT;
    private boolean won = false;
    private boolean lost = false;
    private boolean inPartOne = true;
    private Timeline timer;

    private final VBox view = new VBox(12);
    private final Label timeLabel = new Label();
    private final Label feedback = new Label();

    /**
     * Creates the mini-game.
     * @param onWin runs when the player wins
     * @param onLose runs when the player loses
     */
    public PermissionCheck(Runnable onWin, Runnable onLose) {
        this.onWin = onWin;
        this.onLose = onLose;
        view.setPadding(new Insets(20));
        view.setPrefWidth(640);
        view.setStyle("-fx-background-color: #f4f5fa; -fx-background-radius: 14;");
    }

    /** Starts (or restarts) the mini-game. */
    @Override
    public void start() {
        secondsLeft = TIME_LIMIT;
        won = false;
        lost = false;
        inPartOne = true;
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
            finish(false, "Time's up. The spyware kept recording.");
        }
    }

    /** Updates the timer text. */
    private void updateTime() {
        timeLabel.setText("Time left: " + Math.max(0, secondsLeft) + "s");
    }

    /** Part 1: the permissions screen with ON/OFF switches. */
    private void showPartOne() {
        view.getChildren().clear();

        Label title = new Label("Lana's phone  \u2192  Settings  \u2192  App permissions");
        title.setStyle("-fx-text-fill: #222; -fx-font-size: 17px; -fx-font-weight: bold;");
        Label ask = new Label("Everything is ON because she pressed Allow every time. "
                + "Turn OFF what each app doesn't need, then send it to Lana.");
        ask.setWrapText(true);
        ask.setStyle("-fx-text-fill: #444; -fx-font-size: 13px;");
        timeLabel.setStyle("-fx-text-fill: #5b3cc4; -fx-font-size: 14px; -fx-font-weight: bold;");
        updateTime();

        VBox list = new VBox(4);
        list.setPadding(new Insets(10));
        list.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        for (int i = 0; i < APPS.length; i++) {
            Label app = new Label(APPS[i]);
            app.setPrefWidth(150);
            app.setStyle("-fx-text-fill: #111; -fx-font-size: 14px; -fx-font-weight: bold;");
            Label perm = new Label(PERMS[i]);
            perm.setStyle("-fx-text-fill: #444; -fx-font-size: 14px;");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            ToggleButton toggle = new ToggleButton();
            toggle.setSelected(true);   // selected = ON
            toggle.setPrefWidth(70);
            styleToggle(toggle);
            toggle.setOnAction(e -> {
                styleToggle(toggle);
                Feedback.clear(feedback);
            });
            toggles[i] = toggle;

            HBox row = new HBox(10, app, perm, spacer, toggle);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(3, 4, 3, 4));
            list.getChildren().add(row);
        }

        Button send = new Button("Send to Lana");
        send.setStyle("-fx-background-color: #8a5cff; -fx-text-fill: white; -fx-font-size: 15px;"
                + "-fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 8 26 8 26; -fx-cursor: hand;");
        send.setOnAction(e -> checkPartOne());

        Feedback.clear(feedback);
        feedback.setWrapText(true);
        feedback.setStyle("-fx-text-fill: #b3261e; -fx-font-size: 13px;");

        HBox bottom = new HBox(14, send, timeLabel);
        bottom.setAlignment(Pos.CENTER_LEFT);
        view.getChildren().addAll(title, ask, list, bottom, feedback);
    }

    /**
     * Shows a switch as a green ON or grey OFF.
     * @param toggle the switch
     */
    private void styleToggle(ToggleButton toggle) {
        if (toggle.isSelected()) {
            toggle.setText("ON");
            toggle.setStyle("-fx-background-color: #2e9e6a; -fx-text-fill: white; -fx-font-weight: bold;"
                    + "-fx-background-radius: 14; -fx-cursor: hand;");
        } else {
            toggle.setText("OFF");
            toggle.setStyle("-fx-background-color: #c9ccd8; -fx-text-fill: #333; -fx-font-weight: bold;"
                    + "-fx-background-radius: 14; -fx-cursor: hand;");
        }
    }

    /** Checks the switches when the player presses "Send to Lana". */
    private void checkPartOne() {
        int stillOn = 0;      // dangerous permissions the player left ON
        int turnedOff = 0;    // normal permissions the player turned OFF by mistake
        for (int i = 0; i < toggles.length; i++) {
            boolean isOn = toggles[i].isSelected();
            if (isOn && !SHOULD_STAY_ON[i]) {
                stillOn = stillOn + 1;
            } else if (!isOn && SHOULD_STAY_ON[i]) {
                turnedOff = turnedOff + 1;
            }
        }

        if (stillOn == 0 && turnedOff == 0) {
            inPartOne = false;
            showPartTwo();
            return;
        }

        secondsLeft = secondsLeft - WRONG_PENALTY;
        updateTime();
        String message = "Not yet (-" + WRONG_PENALTY + "s). ";
        if (stillOn > 0) {
            message = message + stillOn + " permission(s) are still ON that the app doesn't need. ";
        }
        if (turnedOff > 0) {
            message = message + turnedOff + " app(s) lost something they really need (would Maps work without location?).";
        }
        Feedback.error(feedback, message);
        if (secondsLeft <= 0) {
            finish(false, "Time's up. The spyware kept recording.");
        }
    }

    /** Part 2: what should Lana do with Phone Cleaner now? */
    private void showPartTwo() {
        view.getChildren().clear();
        Label good = new Label("Permissions fixed! It can't see her screen anymore.");
        good.setStyle("-fx-text-fill: #2e9e6a; -fx-font-size: 15px; -fx-font-weight: bold;");
        Label ask = new Label("But Phone Cleaner is still on her phone. What should Lana do now?");
        ask.setWrapText(true);
        ask.setStyle("-fx-text-fill: #222; -fx-font-size: 15px;");
        Feedback.clear(feedback);

        String[] options = {
            "Keep it, the permissions are off now",
            "Uninstall Phone Cleaner and never install apps from random links",
            "Just restart her phone"
        };
        String[] replies = {
            "It could ask for the permissions again in an update. Spyware shouldn't stay on her phone. (-5s)",
            "",
            "Restarting doesn't remove the app. It would start spying again. (-5s)"
        };
        VBox buttons = new VBox(8);
        for (int i = 0; i < options.length; i++) {
            Button option = new Button(options[i]);
            option.setWrapText(true);
            option.setMaxWidth(Double.MAX_VALUE);
            option.setStyle("-fx-background-color: white; -fx-text-fill: #222; -fx-font-size: 14px;"
                    + "-fx-border-color: #8a5cff; -fx-border-radius: 10; -fx-background-radius: 10;"
                    + "-fx-padding: 8 12 8 12; -fx-cursor: hand; -fx-alignment: center-left;");
            int index = i;
            option.setOnAction(e -> {
                if (index == 1) {
                    finish(true, "Phone Cleaner uninstalled.");
                } else {
                    secondsLeft = secondsLeft - 5;
                    updateTime();
                    Feedback.error(feedback, replies[index]);
                    if (secondsLeft <= 0) {
                        finish(false, "Time's up. The spyware kept recording.");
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
        if (playerWon) {
            won = true;
            onWin.run();
        } else {
            lost = true;
            view.getChildren().clear();
            Label end = new Label(message);
            end.setStyle("-fx-text-fill: #b3261e; -fx-font-size: 16px; -fx-font-weight: bold;");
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
