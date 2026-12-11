package midnightloop;

import java.net.URL;
import java.util.ArrayList;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * The Midnight Loop - opening cutscene.
 *
 * 1. The player types their name.
 * 2. A phone screen shows the text conversation between Lana and the player
 *    on the night she dies. Messages appear one by one like a screen recording.
 * 3. At midnight the clock ticks over, the screen goes black:
 *    "Lana never made it home." Then the loop restarts at 8:00 PM.
 *
 * How to use it from SceneManager later:
 *   OpeningScene opening = new OpeningScene(() -> showLevel1());
 *   stage.getScene().setRoot(opening.getRoot());
 *   opening.play();
 *   ... later: opening.getPlayerName() gives the name the player typed.
 */
public class OpeningScene {

    /** All the kinds of things that can happen during the opening. */
    private enum Kind {
        CAPTION,      // black screen with white text
        SHOW_PHONE,   // fade the black screen away so the phone shows
        TIME,         // time divider in the chat + update the phone clock
        LANA,         // message from Lana (left, grey bubble)
        PLAYER,       // message from the player (right, purple bubble)
        TYPING,       // show "Lana is typing..."
        HIDE_TYPING,  // remove "Lana is typing..."
        CALL,         // "Calling Lana..." card
        NO_ANSWER,    // call card changes to "No answer"
        DELIVERED,    // small "Delivered" under the player's last message
        START_TICK,   // ticking sound starts
        HEARTBEAT,    // heartbeat starts faint and slow, gets louder and faster until midnight
        BIG_CLOCK,    // big 11:59 PM that ticks over to 12:00 AM
        SHAKE,        // phone shakes once at midnight (no red)
        BLACK_TEXT,   // black screen: "Lana never made it home."
        RESET_PHONE,  // phone back at 8:00 PM with only Lana's first text
        FINAL_TEXT,   // "...It's 8:00 PM. Same night..." lines
        END           // show the "Start Level 1" button
    }

    /** One step of the opening: what happens, its text, and how long to wait after it. */
    private static class Step {
        Kind kind;
        String text;
        double waitAfter; // seconds

        /**
         * Creates one step.
         * @param kind what happens
         * @param text the text to show (can be null)
         * @param waitAfter seconds to wait before the next step
         */
        Step(Kind kind, String text, double waitAfter) {
            this.kind = kind;
            this.text = text;
            this.waitAfter = waitAfter;
        }
    }

    // ---------- colors (move these into the CSS theme later) ----------
    private static final String BG_DARK = "#05060f";
    private static final String PHONE_BG = "#0d0f1c";
    private static final String NEON = "#8a5cff";
    private static final String LANA_BUBBLE = "#2a2d3e";
    private static final String PLAYER_BUBBLE = "#6c3cff";
    private static final String GREY_TEXT = "#8b8fa8";
    private static final int MAX_NAME_LENGTH = 15;

    // ---------- heartbeat settings ----------
    private static final double HEARTBEAT_RAMP_SECONDS = 24.0; // time from "someone's behind me" to midnight
    private static final double HEARTBEAT_SLOWEST = 1.3;       // seconds between beats at the start
    private static final double HEARTBEAT_FASTEST = 0.38;      // seconds between beats at midnight
    private static final double HEARTBEAT_QUIETEST = 0.08;     // volume at the start (very faint)
    private static final double HEARTBEAT_LOUDEST = 1.0;       // volume at midnight

    // ---------- data ----------
    private String playerName = "";
    private String presetName = null;   // set when the player already logged in
    private final Runnable onFinished;
    private final ArrayList<Step> steps = new ArrayList<>();
    private boolean skipped = false;
    private PauseTransition currentPause;

    // ---------- screen parts ----------
    private final StackPane root = new StackPane();
    private VBox nameScreen;
    private TextField nameField;
    private Label nameError;
    private VBox phone;
    private Label statusClock;
    private VBox messages;
    private ScrollPane scroll;
    private HBox typingRow;
    private Timeline typingDots;
    private Label callCard;
    private StackPane blackOverlay;
    private Label blackText;
    private Label bigClock;
    private VBox finalBox;
    private Button startButton;
    private Button skipButton;

    // ---------- sounds (files are in src/midnightloop/sounds/) ----------
    private AudioClip messageInSound;
    private AudioClip messageOutSound;
    private AudioClip typingSound;
    private AudioClip ringSound;
    private AudioClip tickSound;
    private AudioClip heartbeatSound;
    private AudioClip midnightSound;
    private boolean heartbeatRunning = false;
    private long heartbeatStartTime;
    private PauseTransition heartbeatTimer;

    /**
     * Builds the opening scene. It starts on the "enter your name" screen.
     * @param onFinished what to run when the opening ends (for example: start Level 1)
     */
    public OpeningScene(Runnable onFinished) {
        this.onFinished = onFinished;
        loadSounds();
        buildScreen();
    }

    /**
     * Builds the opening for a player who is already logged in: no name screen,
     * Lana uses their username.
     * @param name the player's name
     * @param onFinished what to run when the opening ends
     */
    public OpeningScene(String name, Runnable onFinished) {
        this(onFinished);
        presetName = name;
    }

    /**
     * Returns the root node so SceneManager can put it in a Scene.
     * @return the root of the opening
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Returns the name the player typed (empty until they press Continue).
     * @return the player's name
     */
    public String getPlayerName() {
        return playerName;
    }

    /** Shows the name screen. The story starts after the player presses Continue. */
    public void play() {
        if (presetName != null) {
            // already logged in: skip the name screen
            playerName = presetName;
            nameScreen.setVisible(false);
            skipButton.setVisible(true);
            buildSteps();
            runStep(0);
            return;
        }
        nameScreen.setVisible(true);
        nameField.requestFocus();
    }

    // =====================================================================
    //  NAME SCREEN
    // =====================================================================

    /**
     * Builds the "What's your name?" screen.
     * @return the name screen
     */
    private VBox buildNameScreen() {
        Label question = new Label("What's your name?");
        question.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label hint = new Label("Lana is your best friend. She'll call you by this name.");
        hint.setStyle("-fx-text-fill: " + GREY_TEXT + "; -fx-font-size: 14px;");

        nameField = new TextField();
        nameField.setPromptText("Your name");
        nameField.setMaxWidth(300);
        nameField.setStyle("-fx-background-color: #1b1e2e; -fx-text-fill: white; -fx-font-size: 18px;"
                + "-fx-prompt-text-fill: " + GREY_TEXT + "; -fx-background-radius: 12;"
                + "-fx-border-color: " + NEON + "; -fx-border-radius: 12; -fx-padding: 10 14 10 14;");
        // pressing Enter works the same as the button
        nameField.setOnAction(e -> submitName());
        // hide the error as soon as the player types again
        nameField.textProperty().addListener((obs, oldText, newText) -> nameError.setText(""));

        nameError = new Label("");
        nameError.setStyle("-fx-text-fill: #ff4d6d; -fx-font-size: 13px;");

        Button continueButton = new Button("Continue");
        continueButton.setStyle("-fx-background-color: " + NEON + "; -fx-text-fill: white;"
                + "-fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 22;"
                + "-fx-padding: 9 30 9 30; -fx-cursor: hand;");
        continueButton.setOnAction(e -> submitName());

        VBox box = new VBox(14, question, hint, nameField, nameError, continueButton);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: black;");
        return box;
    }

    /** Checks the name, saves it, and starts the story. Shows an error if the name is not valid. */
    private void submitName() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            nameError.setText("Enter your name first");
            return;
        }
        if (name.length() > MAX_NAME_LENGTH) {
            nameError.setText("Name must be " + MAX_NAME_LENGTH + " letters or less");
            return;
        }
        playerName = name;
        nameScreen.setVisible(false);
        skipButton.setVisible(true);
        buildSteps();     // the script uses the player's name, so build it now
        runStep(0);
    }

    // =====================================================================
    //  THE SCRIPT - edit the texts and timings here
    // =====================================================================

    /** Fills the list of steps in order. This is the whole opening script. */
    private void buildSteps() {
        steps.clear();
        add(Kind.CAPTION, "This is the last conversation you had with Lana.", 3.0);
        add(Kind.SHOW_PHONE, null, 1.0);

        add(Kind.TIME, "7:52 PM", 0.8);
        add(Kind.LANA, "heading to moonbean to study \u2615", 1.6);
        add(Kind.LANA, "this exam is going to end me \uD83D\uDE2D", 1.8);
        add(Kind.PLAYER, "you'll be fine, you always say that", 1.8);
        add(Kind.LANA, "call me later?? I need a break at some point", 1.8);
        add(Kind.PLAYER, "deal \uD83E\uDD1D", 2.0);

        add(Kind.TIME, "9:14 PM", 0.8);
        add(Kind.LANA, "update: 3 chapters done, 2 left", 1.6);
        add(Kind.LANA, "the caf\u00E9 is so quiet tonight, kinda creepy lol", 1.8);
        add(Kind.PLAYER, "proud of you \uD83D\uDC4F don't stay too late", 2.0);

        add(Kind.TIME, "11:31 PM", 0.8);
        add(Kind.LANA, "okay I'm leaving now", 1.4);
        add(Kind.LANA, "only 1 chapter left, I'll finish it at home", 1.6);
        add(Kind.LANA, "walking back, it's like 15 min", 1.6);
        add(Kind.PLAYER, "text me when you're home", 1.6);
        add(Kind.LANA, "I will \u2764\uFE0F", 2.2);

        add(Kind.TIME, "11:42 PM", 0.8);
        add(Kind.LANA, "ok this is weird", 1.4);
        add(Kind.LANA, "my phone keeps saying \"unknown tracker moving with you\"", 1.8);
        add(Kind.LANA, "probably a glitch right", 1.6);
        add(Kind.PLAYER, "wait what?? that's not normal", 1.2);

        add(Kind.TYPING, null, 1.8);
        add(Kind.HIDE_TYPING, null, 1.2);
        add(Kind.TYPING, null, 2.0);
        add(Kind.LANA, "I took the long way just in case", 1.5);
        add(Kind.LANA, "I feel like someone's behind me", 0);
        add(Kind.HEARTBEAT, null, 1.5);
        add(Kind.LANA, "every time I stop I hear footsteps stop too", 1.6);
        add(Kind.PLAYER, "go somewhere with people NOW", 1.0);
        add(Kind.PLAYER, "I'm calling you", 1.0);

        add(Kind.CALL, null, 3.0);
        add(Kind.NO_ANSWER, null, 1.5);

        add(Kind.LANA, "cant talk. walking fast", 1.2);
        add(Kind.LANA, "almost home", 1.2);
        add(Kind.LANA, playerName + " there's someo", 3.0);   // cut off on purpose

        add(Kind.START_TICK, null, 1.5);
        add(Kind.PLAYER, "Lana??", 1.5);
        add(Kind.PLAYER, "LANA ANSWER ME", 1.0);
        add(Kind.DELIVERED, null, 3.0);

        add(Kind.BIG_CLOCK, null, 2.6);
        add(Kind.SHAKE, null, 1.4);
        add(Kind.BLACK_TEXT, "Lana never made it home.", 4.0);

        add(Kind.RESET_PHONE, null, 2.5);
        add(Kind.FINAL_TEXT, null, 3.5);
        add(Kind.END, null, 0);
    }

    /**
     * Adds one step to the script.
     * @param kind what happens
     * @param text the text (or null)
     * @param waitAfter seconds to wait before the next step
     */
    private void add(Kind kind, String text, double waitAfter) {
        steps.add(new Step(kind, text, waitAfter));
    }

    // =====================================================================
    //  RUNNING THE SCRIPT
    // =====================================================================

    /**
     * Runs one step, then waits and runs the next one.
     * @param index the position of the step in the list
     */
    private void runStep(int index) {
        if (skipped || index >= steps.size()) {
            return;
        }
        Step step = steps.get(index);
        doStep(step);

        currentPause = new PauseTransition(Duration.seconds(step.waitAfter));
        currentPause.setOnFinished(e -> runStep(index + 1));
        currentPause.play();
    }

    /**
     * Does the action for one step.
     * @param step the step to perform
     */
    private void doStep(Step step) {
        switch (step.kind) {
            case CAPTION:
                showBlack(step.text);
                break;
            case SHOW_PHONE:
                hideBlack();
                break;
            case TIME:
                addTimeDivider(step.text);
                break;
            case LANA:
                hideTyping();
                addBubble(step.text, false);
                playOnce(messageInSound);
                break;
            case PLAYER:
                addBubble(step.text, true);
                playOnce(messageOutSound);
                break;
            case TYPING:
                showTyping();
                playOnce(typingSound);
                break;
            case HIDE_TYPING:
                hideTyping();
                break;
            case CALL:
                showCallCard();
                playOnce(ringSound);
                break;
            case NO_ANSWER:
                setNoAnswer();
                break;
            case DELIVERED:
                addDelivered();
                break;
            case START_TICK:
                startLoop(tickSound);
                break;
            case HEARTBEAT:
                startHeartbeat();
                break;
            case BIG_CLOCK:
                showBigClock();
                break;
            case SHAKE:
                shakePhone();
                break;
            case BLACK_TEXT:
                bigClock.setVisible(false);
                showBlack(step.text);
                break;
            case RESET_PHONE:
                resetPhone();
                hideBlack();
                break;
            case FINAL_TEXT:
                showFinalText();
                break;
            case END:
                showStartButton();
                break;
            default:
                break;
        }
    }

    /** Skips straight to the end (the "8:00 PM, same night" screen). */
    private void skipToEnd() {
        skipped = true;
        if (currentPause != null) {
            currentPause.stop();
        }
        stopAllSounds();
        hideTyping();
        bigClock.setVisible(false);
        blackOverlay.setVisible(false);
        phone.setTranslateX(0);
        resetPhone();
        showFinalText();
        showStartButton();
    }

    // =====================================================================
    //  BUILDING THE SCREEN
    // =====================================================================

    /** Creates every part of the screen: name screen, phone, overlays, buttons. */
    private void buildScreen() {
        root.setStyle("-fx-background-color: " + BG_DARK + ";");

        phone = buildPhone();

        // big clock for 11:59 -> 12:00
        bigClock = new Label("11:59 PM");
        bigClock.setStyle("-fx-text-fill: white; -fx-font-size: 72px; -fx-font-weight: bold;"
                + "-fx-font-family: 'Consolas', 'Courier New', monospace;"
                + "-fx-background-color: rgba(5,6,15,0.85); -fx-padding: 20 40 20 40;"
                + "-fx-background-radius: 16;");
        bigClock.setVisible(false);

        // black screen with white text
        blackText = new Label();
        blackText.setWrapText(true);
        blackText.setMaxWidth(600);
        blackText.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-text-alignment: center;");
        blackOverlay = new StackPane(blackText);
        blackOverlay.setStyle("-fx-background-color: black;");

        // final lines + start button
        Label finalLine1 = new Label("...It's 8:00 PM. Same night. Same text.");
        Label finalLine2 = new Label("You have four hours. Find out how they found her.");
        finalLine1.setStyle("-fx-text-fill: white; -fx-font-size: 22px;");
        finalLine2.setStyle("-fx-text-fill: #a98bff; -fx-font-size: 22px; -fx-font-weight: bold;");
        startButton = new Button("Start Level 1");
        startButton.setStyle("-fx-background-color: " + NEON + "; -fx-text-fill: white;"
                + "-fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 24;"
                + "-fx-padding: 10 30 10 30; -fx-cursor: hand;");
        startButton.setOnAction(e -> {
            stopAllSounds();
            onFinished.run();
        });
        startButton.setVisible(false);

        finalBox = new VBox(14, finalLine1, finalLine2, startButton);
        finalBox.setAlignment(Pos.CENTER);
        finalBox.setPadding(new Insets(30));
        finalBox.setMaxSize(560, Region.USE_PREF_SIZE);
        finalBox.setStyle("-fx-background-color: rgba(5,6,15,0.92); -fx-background-radius: 20;"
                + "-fx-border-color: " + NEON + "; -fx-border-radius: 20; -fx-border-width: 2;");
        finalBox.setVisible(false);
        StackPane.setAlignment(finalBox, Pos.BOTTOM_CENTER);
        StackPane.setMargin(finalBox, new Insets(0, 0, 60, 0));

        // skip button (bottom right) - shown after the name is entered
        skipButton = new Button("Skip \u25B6\u25B6");
        skipButton.setStyle("-fx-background-color: transparent; -fx-text-fill: " + GREY_TEXT + ";"
                + "-fx-font-size: 14px; -fx-border-color: " + GREY_TEXT + "; -fx-border-radius: 14;"
                + "-fx-background-radius: 14; -fx-cursor: hand;");
        skipButton.setOnAction(e -> skipToEnd());
        skipButton.setVisible(false);
        StackPane.setAlignment(skipButton, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(skipButton, new Insets(0, 20, 20, 0));

        // name screen (on top of everything at the start)
        nameScreen = buildNameScreen();

        // start with the black screen hidden behind the name screen
        blackOverlay.setVisible(true);

        // order matters: later children are drawn on top
        root.getChildren().add(phone);
        root.getChildren().add(bigClock);
        root.getChildren().add(finalBox);
        root.getChildren().add(blackOverlay);
        root.getChildren().add(skipButton);
        root.getChildren().add(nameScreen);
    }

    /**
     * Builds the phone: status bar, chat header, message list, fake text box.
     * @return the phone node
     */
    private VBox buildPhone() {
        // status bar (time + signal)
        statusClock = new Label("7:52 PM");
        statusClock.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        Label signal = new Label("5G  \u25AE\u25AE\u25AE  27%");
        signal.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        HBox statusBar = new HBox(statusClock, spacer1, signal);
        statusBar.setPadding(new Insets(10, 20, 6, 20));

        // chat header (avatar + name)
        Circle avatarCircle = new Circle(20, Color.web(NEON));
        Label avatarLetter = new Label("L");
        avatarLetter.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        StackPane avatar = new StackPane(avatarCircle, avatarLetter);
        Label name = new Label("Lana \uD83C\uDF19");
        name.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label online = new Label("online");
        online.setStyle("-fx-text-fill: #3ddc84; -fx-font-size: 11px;");
        VBox nameBox = new VBox(1, name, online);
        HBox header = new HBox(12, avatar, nameBox);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(8, 16, 10, 16));
        header.setStyle("-fx-border-color: transparent transparent #22253a transparent;");

        // message list inside a scroll pane
        messages = new VBox(8);
        messages.setPadding(new Insets(12, 12, 12, 12));
        messages.setStyle("-fx-background-color: " + PHONE_BG + ";");
        scroll = new ScrollPane(messages);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: " + PHONE_BG + "; -fx-background-color: " + PHONE_BG + ";");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        // always scroll to the newest message
        messages.heightProperty().addListener((obs, oldH, newH) -> scroll.setVvalue(1.0));

        // fake text box at the bottom
        Label fakeInput = new Label("Message");
        fakeInput.setMaxWidth(Double.MAX_VALUE);
        fakeInput.setStyle("-fx-text-fill: " + GREY_TEXT + "; -fx-font-size: 13px;"
                + "-fx-background-color: #1b1e2e; -fx-background-radius: 18; -fx-padding: 9 14 9 14;");
        HBox.setHgrow(fakeInput, Priority.ALWAYS);
        HBox inputBar = new HBox(fakeInput);
        inputBar.setPadding(new Insets(8, 12, 16, 12));

        VBox phoneBox = new VBox(statusBar, header, scroll, inputBar);
        phoneBox.setPrefSize(380, 720);
        phoneBox.setMaxSize(380, 720);
        phoneBox.setStyle("-fx-background-color: " + PHONE_BG + "; -fx-background-radius: 36;"
                + "-fx-border-color: " + NEON + "; -fx-border-width: 3; -fx-border-radius: 36;"
                + "-fx-effect: dropshadow(gaussian, " + NEON + ", 30, 0.25, 0, 0);");

        // clip the corners so the messages don't stick out of the rounded phone
        Rectangle clip = new Rectangle(380, 720);
        clip.setArcWidth(72);
        clip.setArcHeight(72);
        phoneBox.setClip(clip);

        return phoneBox;
    }

    // =====================================================================
    //  CHAT HELPERS
    // =====================================================================

    /**
     * Adds a message bubble to the chat.
     * @param text the message
     * @param fromPlayer true = right side (player), false = left side (Lana)
     */
    private void addBubble(String text, boolean fromPlayer) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(250);
        bubble.setMinHeight(Region.USE_PREF_SIZE);
        String color = fromPlayer ? PLAYER_BUBBLE : LANA_BUBBLE;
        String corners = fromPlayer ? "18 18 4 18" : "18 18 18 4";
        bubble.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-size: 14px; -fx-padding: 9 13 9 13; -fx-background-radius: " + corners + ";");

        HBox row = new HBox(bubble);
        row.setAlignment(fromPlayer ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        addToChat(row);
    }

    /**
     * Adds a small centered time label to the chat and updates the phone clock.
     * @param time the time text, for example "9:14 PM"
     */
    private void addTimeDivider(String time) {
        statusClock.setText(time);
        Label divider = new Label(time);
        divider.setStyle("-fx-text-fill: " + GREY_TEXT + "; -fx-font-size: 11px; -fx-padding: 8 0 2 0;");
        HBox row = new HBox(divider);
        row.setAlignment(Pos.CENTER);
        addToChat(row);
    }

    /** Shows "Lana is typing" with animated dots. */
    private void showTyping() {
        hideTyping();
        Label dots = new Label("\u2022");
        dots.setStyle("-fx-background-color: " + LANA_BUBBLE + "; -fx-text-fill: " + GREY_TEXT + ";"
                + "-fx-font-size: 16px; -fx-padding: 4 14 4 14; -fx-background-radius: 18 18 18 4;");
        dots.setMinWidth(60);

        typingDots = new Timeline(
                new KeyFrame(Duration.seconds(0.0), e -> dots.setText("\u2022")),
                new KeyFrame(Duration.seconds(0.3), e -> dots.setText("\u2022 \u2022")),
                new KeyFrame(Duration.seconds(0.6), e -> dots.setText("\u2022 \u2022 \u2022")),
                new KeyFrame(Duration.seconds(0.9))
        );
        typingDots.setCycleCount(Animation.INDEFINITE);
        typingDots.play();

        typingRow = new HBox(dots);
        typingRow.setAlignment(Pos.CENTER_LEFT);
        addToChat(typingRow);
    }

    /** Removes the typing indicator if it is showing. */
    private void hideTyping() {
        if (typingDots != null) {
            typingDots.stop();
            typingDots = null;
        }
        if (typingRow != null) {
            messages.getChildren().remove(typingRow);
            typingRow = null;
        }
    }

    /** Shows the "Calling Lana..." card in the middle of the chat. */
    private void showCallCard() {
        callCard = new Label("\uD83D\uDCDE  Calling Lana...");
        callCard.setStyle("-fx-background-color: #1b1e2e; -fx-text-fill: white; -fx-font-size: 14px;"
                + "-fx-padding: 10 20 10 20; -fx-background-radius: 14;"
                + "-fx-border-color: " + NEON + "; -fx-border-radius: 14;");
        HBox row = new HBox(callCard);
        row.setAlignment(Pos.CENTER);
        addToChat(row);

        // make the card pulse while it rings
        FadeTransition pulse = new FadeTransition(Duration.seconds(0.6), callCard);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.4);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(4);
        pulse.play();
    }

    /** Changes the call card to "No answer". */
    private void setNoAnswer() {
        if (callCard == null) {
            return;
        }
        callCard.setOpacity(1.0);
        callCard.setText("\u2716  No answer");
        callCard.setStyle("-fx-background-color: #1b1e2e; -fx-text-fill: " + GREY_TEXT + "; -fx-font-size: 14px;"
                + "-fx-padding: 10 20 10 20; -fx-background-radius: 14;"
                + "-fx-border-color: " + GREY_TEXT + "; -fx-border-radius: 14;");
    }

    /** Adds a small grey "Delivered" under the player's last message (never "Read"). */
    private void addDelivered() {
        Label delivered = new Label("Delivered");
        delivered.setStyle("-fx-text-fill: " + GREY_TEXT + "; -fx-font-size: 11px;");
        HBox row = new HBox(delivered);
        row.setAlignment(Pos.CENTER_RIGHT);
        addToChat(row);
    }

    /**
     * Adds any node to the chat with a small fade + slide-up animation.
     * @param node the row to add
     */
    private void addToChat(Node node) {
        node.setOpacity(0);
        node.setTranslateY(10);
        messages.getChildren().add(node);

        FadeTransition fade = new FadeTransition(Duration.millis(300), node);
        fade.setToValue(1.0);
        fade.play();

        TranslateTransition slide = new TranslateTransition(Duration.millis(300), node);
        slide.setToY(0);
        slide.play();
    }

    // =====================================================================
    //  MIDNIGHT + LOOP EFFECTS
    // =====================================================================

    /** Shows the big clock at 11:59 PM, then ticks it over to 12:00 AM. */
    private void showBigClock() {
        bigClock.setText("11:59 PM");
        bigClock.setOpacity(0);
        bigClock.setVisible(true);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), bigClock);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        PauseTransition wait = new PauseTransition(Duration.seconds(2.2));
        wait.setOnFinished(e -> {
            if (!skipped) {
                bigClock.setText("12:00 AM");
                statusClock.setText("12:00 AM");
                stopLoop(tickSound);
                stopHeartbeat();
                playOnce(midnightSound);
            }
        });
        wait.play();
    }

    /** Shakes the phone once at midnight (no red). */
    private void shakePhone() {
        TranslateTransition shake = new TranslateTransition(Duration.millis(45), phone);
        shake.setFromX(-12);
        shake.setToX(12);
        shake.setAutoReverse(true);
        shake.setCycleCount(12);
        shake.setOnFinished(e -> phone.setTranslateX(0));
        shake.play();
    }

    /** Clears the chat and puts the phone back at 8:00 PM with only Lana's first text. */
    private void resetPhone() {
        hideTyping();
        callCard = null;
        messages.getChildren().clear();
        addTimeDivider("7:52 PM");
        statusClock.setText("8:00 PM");
        addBubble("heading to moonbean to study \u2615", false);
    }

    /** Shows the two final lines over the phone. */
    private void showFinalText() {
        finalBox.setOpacity(0);
        finalBox.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.seconds(1.2), finalBox);
        fade.setToValue(1.0);
        fade.play();
    }

    /** Shows the "Start Level 1" button and hides "Skip". */
    private void showStartButton() {
        skipButton.setVisible(false);
        startButton.setVisible(true);
    }

    // =====================================================================
    //  BLACK SCREEN HELPERS
    // =====================================================================

    /**
     * Shows a black screen with white text that fades in.
     * @param text the text to show
     */
    private void showBlack(String text) {
        blackText.setText(text);
        blackText.setOpacity(0);
        blackOverlay.setOpacity(1.0);
        blackOverlay.setVisible(true);

        FadeTransition fade = new FadeTransition(Duration.seconds(1.2), blackText);
        fade.setToValue(1.0);
        fade.play();
    }

    /** Fades the black screen away. */
    private void hideBlack() {
        FadeTransition fade = new FadeTransition(Duration.seconds(1.0), blackOverlay);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> blackOverlay.setVisible(false));
        fade.play();
    }

    // =====================================================================
    //  SOUNDS
    //  Files must be in src/midnightloop/sounds/ (same package as this class).
    // =====================================================================

    /** Loads every sound once at the start. */
    private void loadSounds() {
        messageInSound = loadClip("message_in", 0.6);
        messageOutSound = loadClip("message_out", 0.5);
        typingSound = loadClip("typing", 0.5);
        ringSound = loadClip("ring", 0.7);
        tickSound = loadClip("tick", 0.8);
        heartbeatSound = loadClip("heartbeat", 1.0);
        midnightSound = loadClip("midnight", 1.0);
    }

    /**
     * Loads one sound file from the sounds folder.
     * @param name the file name without ".wav"
     * @param volume from 0.0 (silent) to 1.0 (full)
     * @return the clip, or null if the file is missing
     */
    private AudioClip loadClip(String name, double volume) {
        URL url = getClass().getResource("sounds/" + name + ".wav");
        if (url == null) {
            System.out.println("Sound file missing: sounds/" + name + ".wav");
            return null;
        }
        try {
            AudioClip clip = new AudioClip(url.toExternalForm());
            clip.setVolume(volume);
            return clip;
        } catch (Exception ex) {
            System.out.println("Could not load sound: " + name + " (" + ex.getMessage() + ")");
            return null;
        }
    }

    /**
     * Plays a sound once.
     * @param clip the sound (does nothing if null)
     */
    private void playOnce(AudioClip clip) {
        if (clip != null && GameSettings.isSoundOn()) {
            clip.play(clip.getVolume() * GameSettings.getVolume());
        }
    }

    /**
     * Plays a sound on repeat until stopLoop is called.
     * @param clip the sound (does nothing if null)
     */
    private void startLoop(AudioClip clip) {
        if (clip != null && GameSettings.isSoundOn()) {
            clip.setCycleCount(AudioClip.INDEFINITE);
            clip.play(clip.getVolume() * GameSettings.getVolume());
        }
    }

    /**
     * Stops a sound.
     * @param clip the sound (does nothing if null)
     */
    private void stopLoop(AudioClip clip) {
        if (clip != null) {
            clip.stop();
        }
    }

    /** Starts the heartbeat: very faint and slow at first. */
    private void startHeartbeat() {
        if (heartbeatSound == null || heartbeatRunning) {
            return;
        }
        heartbeatRunning = true;
        heartbeatStartTime = System.currentTimeMillis();
        beatOnce();
    }

    /**
     * Plays one heartbeat, then schedules the next one.
     * The more time has passed, the louder the beat and the shorter the gap.
     */
    private void beatOnce() {
        if (!heartbeatRunning) {
            return;
        }
        double secondsPassed = (System.currentTimeMillis() - heartbeatStartTime) / 1000.0;
        double progress = Math.min(1.0, secondsPassed / HEARTBEAT_RAMP_SECONDS); // 0 = start, 1 = midnight

        double volume = HEARTBEAT_QUIETEST + (HEARTBEAT_LOUDEST - HEARTBEAT_QUIETEST) * progress;
        double gap = HEARTBEAT_SLOWEST - (HEARTBEAT_SLOWEST - HEARTBEAT_FASTEST) * progress;

        if (GameSettings.isSoundOn()) {
            heartbeatSound.play(volume * GameSettings.getVolume());
        }

        heartbeatTimer = new PauseTransition(Duration.seconds(gap));
        heartbeatTimer.setOnFinished(e -> beatOnce());
        heartbeatTimer.play();
    }

    /** Stops the heartbeat. */
    private void stopHeartbeat() {
        heartbeatRunning = false;
        if (heartbeatTimer != null) {
            heartbeatTimer.stop();
        }
        stopLoop(heartbeatSound);
    }

    /** Stops every sound (used by Skip and when the opening ends). */
    private void stopAllSounds() {
        stopLoop(tickSound);
        stopHeartbeat();
        stopLoop(ringSound);
        stopLoop(midnightSound);
    }
}
