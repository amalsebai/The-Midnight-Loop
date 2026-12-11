package midnightloop;

import java.util.ArrayList;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Shared parts of every level: the background picture, clickable objects, the clock,
 * the 3 rewinds, opening panels (phone, laptop, Evidence Board, Case File), pause,
 * and the win / lose screens.
 *
 * Each level (Level1, Level2, Level3) extends this and fills in its own story.
 *
 * The background is 1450 x 794 pixels. All positions below are in that picture's pixels,
 * and the whole picture is scaled to fit the window.
 */
public abstract class Level {

    // ---------- size of the background picture ----------
    private static final double WORLD_W = 1450;
    private static final double WORLD_H = 794;

    /** Real seconds per game minute. 4.0 = one game hour takes 4 real minutes. */
    protected static final double SECONDS_PER_GAME_MINUTE = 4.0;   // (now set on the Settings screen: GameSettings)

    // ---------- level info ----------
    protected final int levelNumber;
    protected final String playerName;
    private final int startHour;
    private final Runnable onLevelWon;
    private final Runnable onBackToMap;
    private ScoreListener scoreListener;
    private int score = 0;
    private int rewindsLeft = 3;
    private boolean usedRetry = false;   // true after "Retry level" (no rewind bonus then)
    private boolean paused = false;
    private boolean levelOver = false;

    // ---------- clues ----------
    private final ArrayList<Clue> foundClues = new ArrayList<>();

    // ---------- parts every level uses ----------
    protected GameClock clock;
    protected ChatPanel chat;
    protected EvidenceBoard board;
    protected MiniGame miniGame;

    // ---------- screen ----------
    private final StackPane root = new StackPane();
    private final Pane world = new Pane();
    private final Label clockLabel = new Label();
    private final Label livesLabel = new Label();   // shows the rewinds (lives) left
    private final StackPane panelLayer = new StackPane();
    private final VBox panelBox = new VBox(10);
    private final Label panelTitle = new Label();
    private final StackPane panelContent = new StackPane();
    private final StackPane screenLayer = new StackPane();
    private final VBox pauseBox = new VBox(16);
    private final VBox toastBox = new VBox(6);
    private String openPanelName = "";

    /**
     * Creates a level. Call start() after creating it.
     * @param levelNumber 1, 2 or 3
     * @param startHour start time in 24h (20 = 8 PM)
     * @param playerName the player's name
     * @param onLevelWon what to run when the player presses "Next level"
     * @param onBackToMap what to run when the player goes back to the levels map
     */
    public Level(int levelNumber, int startHour, String playerName, Runnable onLevelWon, Runnable onBackToMap) {
        this.levelNumber = levelNumber;
        this.startHour = startHour;
        this.playerName = playerName;
        this.onLevelWon = onLevelWon;
        this.onBackToMap = onBackToMap;
    }

    /**
     * Sets who gets told the score when the level is won (the main app saves it to the file).
     * @param listener the listener
     */
    public void setScoreListener(ScoreListener listener) {
        this.scoreListener = listener;
    }

    /** @return the score of this level (0 until it is won) */
    public int getScore() {
        return score;
    }

    // =====================================================================
    //  WHAT EACH LEVEL MUST PROVIDE
    // =====================================================================

    /** Adds this level's chat nodes to the chat and starts it (chat.start("...")). */
    protected abstract void buildChat();

    /** @return a new Evidence Board for this level */
    protected abstract EvidenceBoard createBoard();

    /**
     * Creates this level's mini-game.
     * @param onWin run when won
     * @param onLose run when lost
     * @return the mini-game
     */
    protected abstract MiniGame createMiniGame(Runnable onWin, Runnable onLose);

    /** @return the laptop screen. Called every time the laptop is opened, so it can show new clues. */
    protected abstract Node createLaptopView();

    /** @return the two intro lines: {title line, goal line} */
    protected abstract String[] getIntroText();

    /** @return the success texts: {tip card text, cliffhanger text} */
    protected abstract String[] getSuccessText();

    /** @return how many game minutes this level lasts (60 = one hour). Level 3 overrides this. */
    protected int getLevelLengthMinutes() {
        return 60;
    }

    /**
     * Makes this level's clock run slower (more than 1.0) or faster (less than 1.0) than the
     * speed in Settings, without changing the in-game hours. Levels override this.
     * @return the factor (1.0 = normal)
     */
    protected double getTimeFactor() {
        return 1.0;
    }

    /** @return the big line on the win screen */
    protected String getWinTitle() {
        return "She's safe\u2026 for now.";
    }

    /** @return the small heading above the tip card on the win screen */
    protected String getWinHeading() {
        return "What saved her:\n";
    }

    /** @return the text of the button that goes on after winning */
    protected String getNextButtonText() {
        return "Next level";
    }

    // =====================================================================
    //  STARTING THE LEVEL
    // =====================================================================

    /**
     * Returns the root node to put in the Scene.
     * @return the level's root
     */
    public Parent getRoot() {
        return root;
    }

    /** Builds the screen and shows the intro. */
    public void start() {
        buildScreen();
        clock = new GameClock(startHour, getLevelLengthMinutes(), GameSettings.getSecondsPerMinute() * getTimeFactor());
        clock.setOnTick(() -> onClockTick());
        clock.setOnTimeUp(() -> fail("Time ran out."));
        clockLabel.setText(clock.getTimeText());
        chat = new ChatPanel(this);
        board = createBoard();
        buildChat();
        showIntro();
    }

    /** Shows the black intro screen with a Begin button. */
    private void showIntro() {
        String[] intro = getIntroText();
        Label t1 = bigText("LEVEL " + levelNumber + "  \u2022  " + clock.getTimeText(), 30, "#ffffff");
        Label t2 = bigText(intro[0], 20, "#b9b3d9");
        Label t3 = bigText(intro[1], 18, "#a98bff");
        Button begin = mainButton("Begin");
        begin.setOnAction(e -> {
            hideScreen();
            clock.start();
            openPanel("phone");
        });
        showScreen(t1, t2, t3, begin);
    }

    // =====================================================================
    //  BUILDING THE SCREEN
    // =====================================================================

    /** Builds the background, clock, rewinds, clickable objects and overlay layers. */
    private void buildScreen() {
        root.setStyle("-fx-background-color: #05060f;");

        // background picture
        world.setPrefSize(WORLD_W, WORLD_H);
        world.setMinSize(WORLD_W, WORLD_H);
        world.setMaxSize(WORLD_W, WORLD_H);
        try {
            Image bg = new Image(getClass().getResource("images/level_bg.png").toExternalForm());
            world.getChildren().add(new ImageView(bg));
        } catch (Exception ex) {
            System.out.println("Background missing: images/level_bg.png");
            world.setStyle("-fx-background-color: #1b1730;");
        }

        // live clock covers the clock drawn in the picture
        clockLabel.setLayoutX(586);
        clockLabel.setLayoutY(38);
        clockLabel.setPrefSize(253, 77);
        clockLabel.setAlignment(Pos.CENTER);
        clockLabel.setStyle("-fx-background-color: #151a33; -fx-background-radius: 6;"
                + "-fx-text-fill: #9fe7ff; -fx-font-size: 46px; -fx-font-weight: bold;"
                + "-fx-font-family: 'Consolas', 'Courier New', monospace;");
        world.getChildren().add(clockLabel);

        // rewinds left (the 3 lives of the level), shown under the clock
        livesLabel.setLayoutX(586);
        livesLabel.setLayoutY(120);
        livesLabel.setPrefWidth(253);
        livesLabel.setAlignment(Pos.CENTER);
        livesLabel.setMouseTransparent(true);
        livesLabel.setStyle("-fx-background-color: #151a33; -fx-background-radius: 6;"
                + "-fx-text-fill: #c9b6ff; -fx-font-size: 18px; -fx-font-weight: bold; -fx-padding: 4;");
        world.getChildren().add(livesLabel);
        updateRewindIcons();

        // clickable objects (x, y, width, height in picture pixels)
        addHotspot(195, 240, 115, 100, "1  Phone", () -> openPanel("phone"));
        addHotspot(205, 525, 105, 85, "2  Laptop", () -> openPanel("laptop"));
        addHotspot(1170, 548, 238, 230, "3  Evidence Board", () -> openPanel("board"));
        addHotspot(915, 515, 85, 90, "4  Case File", () -> openPanel("case"));
        addHotspot(1322, 40, 72, 72, "Pause (Esc)", () -> togglePause());

        // the picture is scaled to fit the window (Group keeps the scaled size for centering)
        Group scaled = new Group(world);
        root.getChildren().add(scaled);
        root.widthProperty().addListener((obs, o, n) -> fitToWindow());
        root.heightProperty().addListener((obs, o, n) -> fitToWindow());

        buildPanelLayer();
        buildScreenLayer();
        buildPauseBox();

        toastBox.setAlignment(Pos.TOP_CENTER);
        toastBox.setPadding(new Insets(20));
        toastBox.setMouseTransparent(true);
        toastBox.setPickOnBounds(false);

        root.getChildren().addAll(panelLayer, toastBox, pauseBox, screenLayer);

        // keyboard: 1-4 open objects, Esc pauses (rubric: key events)
        root.setFocusTraversable(true);
        root.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                togglePause();
            } else if (!paused && !levelOver && !screenLayer.isVisible()) {
                if (e.getCode() == KeyCode.DIGIT1) {
                    openPanel("phone");
                } else if (e.getCode() == KeyCode.DIGIT2) {
                    openPanel("laptop");
                } else if (e.getCode() == KeyCode.DIGIT3) {
                    openPanel("board");
                } else if (e.getCode() == KeyCode.DIGIT4) {
                    openPanel("case");
                }
            }
        });
    }

    /** Scales the picture so it fits the window. */
    private void fitToWindow() {
        double scale = Math.min(root.getWidth() / WORLD_W, root.getHeight() / WORLD_H);
        if (scale > 0) {
            world.setScaleX(scale);
            world.setScaleY(scale);
        }
    }

    /**
     * Adds an invisible clickable area over an object in the picture.
     * It glows and shows its name when the mouse is over it.
     * @param x left, in picture pixels
     * @param y top, in picture pixels
     * @param w width
     * @param h height
     * @param name label shown on hover
     * @param action what happens on click
     */
    private void addHotspot(double x, double y, double w, double h, String name, Runnable action) {
        Rectangle area = new Rectangle(x, y, w, h);
        area.setFill(Color.TRANSPARENT);
        area.setStroke(Color.TRANSPARENT);
        area.setStrokeWidth(3);
        area.setArcWidth(12);
        area.setArcHeight(12);
        area.setStyle("-fx-cursor: hand;");

        Label tag = new Label(name);
        tag.setStyle("-fx-background-color: #8a5cff; -fx-text-fill: white; -fx-font-size: 16px;"
                + "-fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 8;");
        tag.setLayoutX(x);
        tag.setLayoutY(y + h + 4);
        tag.setVisible(false);
        tag.setMouseTransparent(true);

        area.setOnMouseEntered(e -> {
            area.setStroke(Color.web("#c9b6ff"));
            area.setFill(Color.rgb(138, 92, 255, 0.15));
            tag.setVisible(true);
        });
        area.setOnMouseExited(e -> {
            area.setStroke(Color.TRANSPARENT);
            area.setFill(Color.TRANSPARENT);
            tag.setVisible(false);
        });
        area.setOnMouseClicked(e -> {
            if (!paused && !levelOver) {
                action.run();
            }
        });
        world.getChildren().addAll(area, tag);
    }

    /** Builds the dark layer that shows one panel at a time (phone, laptop, board, case file). */
    private void buildPanelLayer() {
        panelTitle.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        Button close = new Button("\u2715");
        close.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 18px; -fx-cursor: hand;");
        close.setOnAction(e -> closePanel());
        Pane spacer = new Pane();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        HBox top = new HBox(panelTitle, spacer, close);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setMaxWidth(800);

        panelBox.getChildren().addAll(top, panelContent);
        panelBox.setAlignment(Pos.CENTER);
        panelBox.setMaxSize(820, 700);

        panelLayer.getChildren().add(panelBox);
        panelLayer.setStyle("-fx-background-color: rgba(5,6,15,0.70);");
        panelLayer.setVisible(false);
        // clicking the dark area outside the panel closes it
        panelLayer.setOnMouseClicked(e -> {
            if (e.getTarget() == panelLayer) {
                closePanel();
            }
        });
    }

    /** Builds the full-screen layer used for intro, rewind, game over and success screens. */
    private void buildScreenLayer() {
        screenLayer.setStyle("-fx-background-color: black;");
        screenLayer.setVisible(false);
    }

    /** Builds the pause screen. */
    private void buildPauseBox() {
        Label t = bigText("Paused", 34, "#ffffff");
        Label hint = bigText("Press Esc or Resume to continue", 16, "#b9b3d9");
        Button resume = mainButton("Resume");
        resume.setOnAction(e -> togglePause());
        Button map = secondButton("Stop level (back to map)");
        map.setOnAction(e -> {
            togglePause();
            endLevel();
            onBackToMap.run();
        });
        pauseBox.getChildren().addAll(t, hint, resume, map);
        pauseBox.setAlignment(Pos.CENTER);
        pauseBox.setStyle("-fx-background-color: rgba(5,6,15,0.88);");
        pauseBox.setVisible(false);
    }

    // =====================================================================
    //  PANELS
    // =====================================================================

    /**
     * Opens one of the panels.
     * @param name "phone", "laptop", "board", "case" or "minigame"
     */
    protected void openPanel(String name) {
        Node content;
        if (name.equals("phone")) {
            panelTitle.setText("Your phone");
            content = chat;
        } else if (name.equals("laptop")) {
            panelTitle.setText("Your laptop");
            content = wrapScroll(createLaptopView());
        } else if (name.equals("board")) {
            panelTitle.setText("Evidence Board");
            board.refresh();
            content = wrapScroll(board);
        } else if (name.equals("case")) {
            panelTitle.setText("Case File");
            content = wrapScroll(createCaseFileView());
        } else if (name.equals("minigame")) {
            panelTitle.setText("Help Lana");
            content = miniGame.getView();
        } else {
            return;
        }
        // leaving the mini-game in the middle pauses it
        if (openPanelName.equals("minigame") && !name.equals("minigame") && miniGame != null) {
            miniGame.pause();
        }
        openPanelName = name;
        panelContent.getChildren().setAll(content);
        panelLayer.setVisible(true);
        root.requestFocus();
    }

    /** Closes the open panel. */
    protected void closePanel() {
        if (openPanelName.equals("minigame") && miniGame != null) {
            miniGame.pause();
        }
        openPanelName = "";
        panelLayer.setVisible(false);
        panelContent.getChildren().clear();
        root.requestFocus();
    }

    /**
     * Puts a view inside a scroll pane so tall content fits.
     * @param view the content
     * @return the scroll pane
     */
    private ScrollPane wrapScroll(Node view) {
        ScrollPane sp = new ScrollPane(view);
        sp.setFitToWidth(true);
        sp.setMaxHeight(680);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return sp;
    }

    /**
     * Builds the Case File view: suspects and killer clues found so far (all levels).
     * @return the view
     */
    protected Node createCaseFileView() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(18));
        box.setPrefWidth(640);
        box.setStyle("-fx-background-color: #241a2e; -fx-background-radius: 14;"
                + "-fx-border-color: #e05cc0; -fx-border-width: 2; -fx-border-radius: 14;");

        Label title = bigText("Who is doing this?", 20, "#ffffff");
        title.setAlignment(Pos.CENTER_LEFT);
        HBox suspects = new HBox(14);
        for (int i = 0; i < CaseFile.SUSPECTS.length; i++) {
            Label s = new Label(CaseFile.SUSPECTS[i]);
            s.setStyle("-fx-background-color: #3a2c48; -fx-text-fill: white; -fx-font-size: 15px;"
                    + "-fx-padding: 14 26 14 26; -fx-background-radius: 10;");
            suspects.getChildren().add(s);
        }
        box.getChildren().addAll(title, suspects);

        ArrayList<Clue> clues = CaseFile.getClues();
        if (clues.isEmpty()) {
            Label none = new Label("No clues about who yet.");
            none.setStyle("-fx-text-fill: #b9b3d9; -fx-font-size: 13px;");
            box.getChildren().add(none);
        }
        for (int i = 0; i < clues.size(); i++) {
            Label c = new Label("\u2022 " + clues.get(i).getTitle() + ": " + clues.get(i).getText());
            c.setWrapText(true);
            c.setStyle("-fx-text-fill: #f1e6ff; -fx-font-size: 13px;");
            box.getChildren().add(c);
        }
        return box;
    }

    // =====================================================================
    //  CLUES AND TIME
    // =====================================================================

    /**
     * Gives the player a clue (does nothing if they already have it).
     * @param clue the clue found
     */
    public void findClue(Clue clue) {
        if (hasClue(clue.getId())) {
            return;
        }
        foundClues.add(clue);
        if (clue.getType() == Clue.Type.KILLER) {
            CaseFile.add(clue);
            toast("New Case File clue: " + clue.getTitle());
        } else {
            toast("New clue on the Evidence Board: " + clue.getTitle());
        }
    }

    /**
     * Checks if the player already has a clue.
     * @param id the clue id
     * @return true if found
     */
    public boolean hasClue(String id) {
        for (int i = 0; i < foundClues.size(); i++) {
            if (foundClues.get(i).getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    /** @return every clue found in this level */
    public ArrayList<Clue> getFoundClues() {
        return foundClues;
    }

    /**
     * Costs the player game time (for useless choices or wrong board answers).
     * @param minutes game minutes lost
     */
    public void addPenalty(int minutes) {
        errorToast("\u2716  Wrong move: +" + minutes + " min");
        clock.addMinutes(minutes);
    }

    /**
     * Shows a red message at the top for mistakes (it shakes, then fades away).
     * @param text the message
     */
    protected void errorToast(String text) {
        Label t = new Label(text);
        t.setStyle("-fx-background-color: #3a0d16; -fx-text-fill: #ff5c6c; -fx-font-size: 17px;"
                + "-fx-font-weight: bold; -fx-padding: 9 18 9 18; -fx-background-radius: 12;"
                + "-fx-border-color: #ff2e4d; -fx-border-width: 2; -fx-border-radius: 12;");
        toastBox.getChildren().add(t);
        Feedback.shake(t);
        PauseTransition stay = new PauseTransition(Duration.seconds(3));
        stay.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.millis(500), t);
            fade.setToValue(0);
            fade.setOnFinished(ev -> toastBox.getChildren().remove(t));
            fade.play();
        });
        stay.play();
    }

    /** Updates the clock label and the scary sounds near the deadline. */
    private void onClockTick() {
        clockLabel.setText(clock.getTimeText());
        int left = clock.getMinutesLeft();
        if (left <= 10 && left > 0 && !levelOver) {
            SoundManager.loop("tick");
            clockLabel.setStyle(clockLabel.getStyle().replace("#9fe7ff", "#ff8fa3"));
        }
        if (left <= 5 && left > 0 && !levelOver) {
            SoundManager.loop("heartbeat");
        }
    }

    /**
     * Shows a short message at the top that fades away.
     * @param text the message
     */
    protected void toast(String text) {
        Label t = new Label(text);
        t.setStyle("-fx-background-color: #8a5cff; -fx-text-fill: white; -fx-font-size: 15px;"
                + "-fx-font-weight: bold; -fx-padding: 8 16 8 16; -fx-background-radius: 12;");
        toastBox.getChildren().add(t);
        PauseTransition stay = new PauseTransition(Duration.seconds(2.5));
        stay.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.millis(500), t);
            fade.setToValue(0);
            fade.setOnFinished(ev -> toastBox.getChildren().remove(t));
            fade.play();
        });
        stay.play();
    }

    // =====================================================================
    //  MINI-GAME
    // =====================================================================

    /** Opens this level's mini-game (called by the level once the board is solved). */
    protected void openMiniGame() {
        if (miniGame == null || miniGame.isLost()) {
            miniGame = createMiniGame(() -> win(), () -> {
                PauseTransition wait = new PauseTransition(Duration.seconds(2));
                wait.setOnFinished(e -> fail("Lana fell for the next trick."));
                wait.play();
            });
            miniGame.start();
        } else {
            miniGame.resume();
        }
        openPanel("minigame");
    }

    // =====================================================================
    //  PAUSE, WIN, LOSE
    // =====================================================================

    /** Pauses or resumes the level (button or Esc). */
    private void togglePause() {
        if (levelOver || screenLayer.isVisible()) {
            return;
        }
        paused = !paused;
        pauseBox.setVisible(paused);
        if (paused) {
            clock.pause();
            if (miniGame != null) {
                miniGame.pause();
            }
            SoundManager.stop("tick");
            SoundManager.stop("heartbeat");
        } else {
            clock.resume();
            if (miniGame != null && openPanelName.equals("minigame")) {
                miniGame.resume();
            }
            onClockTick();
        }
        root.requestFocus();
    }

    /**
     * The player failed: lose a rewind, show "Not again.", and restart this level.
     * @param reason a short reason (shown small)
     */
    protected void fail(String reason) {
        if (levelOver) {
            return;
        }
        endLevel();
        rewindsLeft = rewindsLeft - 1;
        updateRewindIcons();
        SoundManager.play("midnight");

        if (rewindsLeft > 0) {
            Label t1 = bigText("12:00 AM", 54, "#ffffff");
            Label t2 = bigText("Not again.", 30, "#ffffff");
            Label t3 = bigText("Rewinds left: " + rewindsLeft, 18, "#a98bff");
            Label t4 = bigText(reason, 14, "#8b8fa8");
            Button again = mainButton("Rewind");
            again.setOnAction(e -> restartLevel());
            showScreen(t1, t2, t3, t4, again);
        } else {
            Label t1 = bigText("Lana didn't make it.", 34, "#ffffff");
            Button retry = mainButton("Retry level");
            retry.setOnAction(e -> {
                usedRetry = true;
                rewindsLeft = 3;
                updateRewindIcons();
                restartLevel();
            });
            Button map = secondButton("Back to map");
            map.setOnAction(e -> onBackToMap.run());
            showScreen(t1, retry, map);
        }
    }

    /** Restarts this level at its start time. Clues the player found are kept (they remember). */
    private void restartLevel() {
        hideScreen();
        levelOver = false;
        clockLabel.setStyle(clockLabel.getStyle().replace("#ff8fa3", "#9fe7ff"));
        miniGame = null;
        clock.reset();
        chat.reset();
        toast("You remember everything from the last loop.");
        clock.start();
        openPanel("phone");
    }

    /** The player won the level: show the success screen. */
    protected void win() {
        if (levelOver) {
            return;
        }
        // score: 200 for winning + 5 per game minute left + 100 per rewind left
        int rewindBonus = usedRetry ? 0 : rewindsLeft * 100;
        score = 200 + clock.getMinutesLeft() * 5 + rewindBonus;
        endLevel();
        if (scoreListener != null) {
            scoreListener.levelWon(levelNumber, score);
        }
        String[] text = getSuccessText();
        Label t1 = bigText(getWinTitle(), 32, "#ffffff");
        Label tip = new Label(getWinHeading() + text[0]);
        tip.setWrapText(true);
        tip.setMaxWidth(520);
        tip.setStyle("-fx-background-color: #1b1730; -fx-text-fill: #e8e2ff; -fx-font-size: 16px;"
                + "-fx-padding: 16; -fx-background-radius: 14; -fx-border-color: #8a5cff;"
                + "-fx-border-radius: 14; -fx-border-width: 2;");
        Label t2 = bigText(text[1], 18, "#a98bff");
        Label scoreText = bigText("Score: " + score, 26, "#f3d36b");
        Button next = mainButton(getNextButtonText());
        next.setOnAction(e -> onLevelWon.run());
        Button map = secondButton("Back to map");
        map.setOnAction(e -> onBackToMap.run());
        showScreen(t1, tip, t2, scoreText, next, map);
    }

    /** Stops the clock, sounds and panels when the level ends. */
    private void endLevel() {
        levelOver = true;
        paused = false;
        pauseBox.setVisible(false);
        clock.stop();
        if (miniGame != null) {
            miniGame.pause();
        }
        SoundManager.stop("tick");
        SoundManager.stop("heartbeat");
        closePanel();
    }

    /** Updates the "Rewinds left" text under the clock. */
    private void updateRewindIcons() {
        String hearts = "";
        for (int i = 0; i < 3; i++) {
            if (i < rewindsLeft) {
                hearts = hearts + "\u25CF ";   // full circle = rewind left
            } else {
                hearts = hearts + "\u25CB ";   // empty circle = used
            }
        }
        livesLabel.setText("Rewinds left: " + hearts.trim());
    }

    // =====================================================================
    //  SMALL HELPERS
    // =====================================================================

    /**
     * Shows the full-screen black layer with the given items centered.
     * @param items labels and buttons to show
     */
    private void showScreen(Node... items) {
        VBox box = new VBox(18);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        for (int i = 0; i < items.length; i++) {
            box.getChildren().add(items[i]);
        }
        screenLayer.getChildren().setAll(box);
        screenLayer.setOpacity(0);
        screenLayer.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.millis(600), screenLayer);
        fade.setToValue(1);
        fade.play();
    }

    /** Hides the full-screen layer. */
    private void hideScreen() {
        screenLayer.setVisible(false);
        root.requestFocus();
    }

    /**
     * Makes a centered text label.
     * @param text the text
     * @param size font size
     * @param color text color
     * @return the label
     */
    protected Label bigText(String text, int size, String color) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMaxWidth(700);
        l.setAlignment(Pos.CENTER);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px; -fx-text-alignment: center;");
        return l;
    }

    /**
     * Makes a purple main button.
     * @param text button text
     * @return the button
     */
    protected Button mainButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #8a5cff; -fx-text-fill: white; -fx-font-size: 17px;"
                + "-fx-font-weight: bold; -fx-background-radius: 22; -fx-padding: 9 30 9 30; -fx-cursor: hand;");
        return b;
    }

    /**
     * Makes an outlined second button.
     * @param text button text
     * @return the button
     */
    protected Button secondButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: #b9b3d9; -fx-font-size: 14px;"
                + "-fx-border-color: #b9b3d9; -fx-border-radius: 18; -fx-background-radius: 18;"
                + "-fx-padding: 6 22 6 22; -fx-cursor: hand;");
        return b;
    }
}
