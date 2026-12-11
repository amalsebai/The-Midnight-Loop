package midnightloop;

import java.util.ArrayList;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * The Midnight Loop - ending cutscene.
 * Same phone look as the opening, but this time midnight passes and nothing happens.
 * Lana texts "home. safe." and the message shows "Read" (in the opening it only said "Delivered").
 * Then the final screen with the 3 safety tips.
 *
 * Use it like the opening:
 *   EndingScene ending = new EndingScene(playerName, () -> backToStart());
 *   stage.getScene().setRoot(ending.getRoot());
 *   ending.play();
 */
public class EndingScene {

    // the kinds of steps in the script
    private static final int CAPTION = 0;     // black screen with white text
    private static final int SHOW_PHONE = 1;  // fade the black screen away
    private static final int TIME = 2;        // time divider + phone clock
    private static final int LANA = 3;        // message from Lana
    private static final int PLAYER = 4;      // message from the player
    private static final int TICK = 5;        // ticking starts
    private static final int BIG_CLOCK = 6;   // 11:59 -> 12:00, nothing happens
    private static final int HIDE_CLOCK = 7;  // big clock fades away
    private static final int READ = 8;        // "Read 12:03 AM" under the player's message
    private static final int FINAL = 9;       // the final screen with the tips

    private static final String PHONE_BG = "#0d0f1c";
    private static final String NEON = "#8a5cff";

    private final String playerName;
    private final Runnable onFinished;
    private final ArrayList<Integer> kinds = new ArrayList<>();
    private final ArrayList<String> texts = new ArrayList<>();
    private final ArrayList<Double> waits = new ArrayList<>();
    private boolean skipped = false;
    private PauseTransition currentPause;

    private final StackPane root = new StackPane();
    private VBox phone;
    private Label statusClock;
    private final VBox messages = new VBox(8);
    private final StackPane blackOverlay = new StackPane();
    private final Label blackText = new Label();
    private final Label bigClock = new Label("11:59 PM");
    private final StackPane finalLayer = new StackPane();
    private final Button skipButton = new Button("Skip \u25B6\u25B6");

    /**
     * Builds the ending.
     * @param playerName the player's name (Lana thanks them by name)
     * @param onFinished what runs when the player presses the last button
     */
    public EndingScene(String playerName, Runnable onFinished) {
        this.playerName = playerName;
        this.onFinished = onFinished;
        buildScreen();
        buildScript();
    }

    /** @return the root node to put in the Scene */
    public Parent getRoot() {
        return root;
    }

    /** Starts the ending from the first step. */
    public void play() {
        runStep(0);
    }

    // =====================================================================
    //  THE SCRIPT - edit texts and timings here
    // =====================================================================

    /** Fills the script, one line per step. */
    private void buildScript() {
        add(CAPTION, "11:58 PM. Same night. But this time, you know who.", 3.2);
        add(SHOW_PHONE, null, 1.0);
        add(TIME, "11:58 PM", 0.8);
        add(LANA, "my dad's here, we're driving home", 1.8);
        add(LANA, "campus security has everything. the screenshots, the keychain, all of it", 2.2);
        add(LANA, "I still can't believe it was Rania", 2.0);
        add(PLAYER, "text me when you're home \uD83D\uDE42", 1.6);
        add(LANA, "I will \u2764\uFE0F", 2.2);
        add(TICK, null, 1.5);
        add(BIG_CLOCK, null, 4.2);
        add(HIDE_CLOCK, null, 1.5);
        add(TIME, "12:03 AM", 1.0);
        add(LANA, "home.", 1.4);
        add(LANA, "safe.", 1.6);
        add(LANA, "thank you " + playerName + " \u2764\uFE0F", 1.6);
        add(PLAYER, "\u2764\uFE0F", 1.2);
        add(READ, null, 3.0);
        add(CAPTION, "For the first time in a long time, it's tomorrow.", 4.0);
        add(FINAL, null, 0);
    }

    /**
     * Adds one step to the script.
     * @param kind what happens
     * @param text the text (or null)
     * @param waitAfter seconds to wait before the next step
     */
    private void add(int kind, String text, double waitAfter) {
        kinds.add(kind);
        texts.add(text);
        waits.add(waitAfter);
    }

    /**
     * Runs one step, then waits and runs the next.
     * @param index the step number
     */
    private void runStep(int index) {
        if (skipped || index >= kinds.size()) {
            return;
        }
        doStep(kinds.get(index), texts.get(index));
        currentPause = new PauseTransition(Duration.seconds(waits.get(index)));
        currentPause.setOnFinished(e -> runStep(index + 1));
        currentPause.play();
    }

    /**
     * Does one step.
     * @param kind what happens
     * @param text the text (or null)
     */
    private void doStep(int kind, String text) {
        if (kind == CAPTION) {
            showBlack(text);
        } else if (kind == SHOW_PHONE) {
            hideBlack();
        } else if (kind == TIME) {
            statusClock.setText(text);
            addRow(smallLabel(text, "#8b8fa8"), Pos.CENTER);
        } else if (kind == LANA) {
            addBubble(text, false);
            SoundManager.play("message_in", 0.6);
        } else if (kind == PLAYER) {
            addBubble(text, true);
            SoundManager.play("message_out", 0.5);
        } else if (kind == TICK) {
            SoundManager.loop("tick");
        } else if (kind == BIG_CLOCK) {
            showBigClock();
        } else if (kind == HIDE_CLOCK) {
            FadeTransition fade = new FadeTransition(Duration.seconds(1), bigClock);
            fade.setToValue(0);
            fade.setOnFinished(e -> bigClock.setVisible(false));
            fade.play();
        } else if (kind == READ) {
            addRow(smallLabel("Read 12:03 AM", "#3ddc84"), Pos.CENTER_RIGHT);
        } else if (kind == FINAL) {
            showFinal();
        }
    }

    // =====================================================================
    //  SCREEN
    // =====================================================================

    /** Builds the phone, the black layer, the big clock, the final screen and Skip. */
    private void buildScreen() {
        root.setStyle("-fx-background-color: #05060f;");

        // phone
        statusClock = new Label("11:58 PM");
        statusClock.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label signal = new Label("5G  \u25AE\u25AE\u25AE  12%");
        signal.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        HBox statusBar = new HBox(statusClock, spacer, signal);
        statusBar.setPadding(new Insets(10, 20, 6, 20));

        Label name = new Label("Lana \uD83C\uDF19");
        name.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label online = new Label("online");
        online.setStyle("-fx-text-fill: #3ddc84; -fx-font-size: 11px;");
        VBox header = new VBox(1, name, online);
        header.setPadding(new Insets(8, 16, 10, 16));
        header.setStyle("-fx-border-color: transparent transparent #22253a transparent;");

        messages.setPadding(new Insets(12));
        messages.setStyle("-fx-background-color: " + PHONE_BG + ";");
        ScrollPane scroll = new ScrollPane(messages);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: " + PHONE_BG + "; -fx-background-color: " + PHONE_BG + ";");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        messages.heightProperty().addListener((obs, o, n) -> scroll.setVvalue(1.0));

        phone = new VBox(statusBar, header, scroll);
        phone.setPrefSize(380, 720);
        phone.setMaxSize(380, 720);
        phone.setStyle("-fx-background-color: " + PHONE_BG + "; -fx-background-radius: 36;"
                + "-fx-border-color: " + NEON + "; -fx-border-width: 3; -fx-border-radius: 36;"
                + "-fx-effect: dropshadow(gaussian, " + NEON + ", 30, 0.25, 0, 0);");
        Rectangle clip = new Rectangle(380, 720);
        clip.setArcWidth(72);
        clip.setArcHeight(72);
        phone.setClip(clip);

        // big clock
        bigClock.setStyle("-fx-text-fill: white; -fx-font-size: 72px; -fx-font-weight: bold;"
                + "-fx-font-family: 'Consolas', 'Courier New', monospace;"
                + "-fx-background-color: rgba(5,6,15,0.85); -fx-padding: 20 40 20 40; -fx-background-radius: 16;");
        bigClock.setVisible(false);

        // black screen
        blackText.setWrapText(true);
        blackText.setMaxWidth(640);
        blackText.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-text-alignment: center;");
        blackOverlay.getChildren().add(blackText);
        blackOverlay.setStyle("-fx-background-color: black;");

        // final screen (hidden until the end)
        finalLayer.setStyle("-fx-background-color: black;");
        finalLayer.setVisible(false);

        skipButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #8b8fa8; -fx-font-size: 14px;"
                + "-fx-border-color: #8b8fa8; -fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;");
        skipButton.setOnAction(e -> skip());
        StackPane.setAlignment(skipButton, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(skipButton, new Insets(0, 20, 20, 0));

        root.getChildren().addAll(phone, bigClock, blackOverlay, finalLayer, skipButton);
    }

    /** Shows 11:59 PM, then 12:00 AM. No bell, no shake: nothing happens. */
    private void showBigClock() {
        bigClock.setText("11:59 PM");
        bigClock.setOpacity(0);
        bigClock.setVisible(true);
        FadeTransition in = new FadeTransition(Duration.millis(500), bigClock);
        in.setToValue(1);
        in.play();

        PauseTransition wait = new PauseTransition(Duration.seconds(2.4));
        wait.setOnFinished(e -> {
            if (!skipped) {
                bigClock.setText("12:00 AM");
                statusClock.setText("12:00 AM");
                SoundManager.stop("tick");   // silence: this time, nothing happens
            }
        });
        wait.play();
    }

    /** Shows the final screen: the message and the 3 tips. */
    private void showFinal() {
        skipButton.setVisible(false);
        SoundManager.stopAll();

        Label title = new Label("Lana is fictional. These attacks aren't.");
        title.setWrapText(true);
        title.setStyle("-fx-text-fill: white; -fx-font-size: 30px; -fx-font-weight: bold; -fx-text-alignment: center;");

        VBox tips = new VBox(12,
                tip("1", "Check the sender and hover before you click. Never type your password from an email link, "
                        + "and use a different password for every account."),
                tip("2", "Check what an app asks for. A simple app should never need to see your screen or read "
                        + "your messages."),
                tip("3", "Never ignore an \"unknown tracker\" alert. Check gifts and your bag. Take the battery out "
                        + "and report it."));
        tips.setMaxWidth(640);

        Button done = new Button("Finish");
        done.setStyle("-fx-background-color: " + NEON + "; -fx-text-fill: white; -fx-font-size: 18px;"
                + "-fx-font-weight: bold; -fx-background-radius: 24; -fx-padding: 10 34 10 34; -fx-cursor: hand;");
        done.setOnAction(e -> onFinished.run());

        VBox box = new VBox(24, title, tips, done);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        finalLayer.getChildren().setAll(box);
        finalLayer.setOpacity(0);
        finalLayer.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.seconds(1.2), finalLayer);
        fade.setToValue(1);
        fade.play();
    }

    /**
     * Makes one tip row.
     * @param number the tip number
     * @param text the tip
     * @return the row
     */
    private HBox tip(String number, String text) {
        Label n = new Label(number);
        n.setMinWidth(36);
        n.setAlignment(Pos.CENTER);
        n.setStyle("-fx-background-color: " + NEON + "; -fx-text-fill: white; -fx-font-size: 18px;"
                + "-fx-font-weight: bold; -fx-background-radius: 18; -fx-padding: 4 0 4 0;");
        Label t = new Label(text);
        t.setWrapText(true);
        t.setStyle("-fx-text-fill: #e8e2ff; -fx-font-size: 16px;");
        HBox row = new HBox(14, n, t);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Skips straight to the final screen. */
    private void skip() {
        skipped = true;
        if (currentPause != null) {
            currentPause.stop();
        }
        blackOverlay.setVisible(false);
        bigClock.setVisible(false);
        showFinal();
    }

    // =====================================================================
    //  SMALL HELPERS
    // =====================================================================

    /**
     * Adds a message bubble.
     * @param text the message
     * @param fromPlayer true = right side (player), false = left side (Lana)
     */
    private void addBubble(String text, boolean fromPlayer) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(250);
        bubble.setMinHeight(Region.USE_PREF_SIZE);
        if (fromPlayer) {
            bubble.setStyle("-fx-background-color: #6c3cff; -fx-text-fill: white; -fx-font-size: 14px;"
                    + "-fx-padding: 9 13 9 13; -fx-background-radius: 18 18 4 18;");
            addRow(bubble, Pos.CENTER_RIGHT);
        } else {
            bubble.setStyle("-fx-background-color: #2a2d3e; -fx-text-fill: white; -fx-font-size: 14px;"
                    + "-fx-padding: 9 13 9 13; -fx-background-radius: 18 18 18 4;");
            addRow(bubble, Pos.CENTER_LEFT);
        }
    }

    /**
     * Makes a small grey label.
     * @param text the text
     * @param color text color
     * @return the label
     */
    private Label smallLabel(String text, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px; -fx-padding: 6 0 2 0;");
        return l;
    }

    /**
     * Adds a row to the chat with a fade and slide-up.
     * @param node what to add
     * @param alignment left, center or right
     */
    private void addRow(Node node, Pos alignment) {
        HBox row = new HBox(node);
        row.setAlignment(alignment);
        row.setOpacity(0);
        row.setTranslateY(10);
        messages.getChildren().add(row);
        FadeTransition fade = new FadeTransition(Duration.millis(300), row);
        fade.setToValue(1);
        fade.play();
        TranslateTransition slide = new TranslateTransition(Duration.millis(300), row);
        slide.setToY(0);
        slide.play();
    }

    /**
     * Shows the black screen with white text.
     * @param text the text
     */
    private void showBlack(String text) {
        blackText.setText(text);
        blackText.setOpacity(0);
        blackOverlay.setOpacity(1);
        blackOverlay.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.seconds(1.2), blackText);
        fade.setToValue(1);
        fade.play();
    }

    /** Fades the black screen away. */
    private void hideBlack() {
        FadeTransition fade = new FadeTransition(Duration.seconds(1), blackOverlay);
        fade.setToValue(0);
        fade.setOnFinished(e -> blackOverlay.setVisible(false));
        fade.play();
    }
}
