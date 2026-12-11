package midnightloop;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * THE MAIN CLASS of The Midnight Loop. Run this file.
 *
 * It owns the one window (Stage) and one Scene, and switches the Scene's root
 * to show each screen: login -> start screen -> levels -> ending, and so on.
 * The CSS file is linked once here, so every screen can use its #ids and .classes.
 */
public class MidnightLoopApp extends Application {

    private static final double WIDTH = 1280;
    private static final double HEIGHT = 760;

    private Stage stage;
    private Scene scene;
    private User user;          // the logged-in player
    private Level currentLevel; // the level being played

    /**
     * Opens the window and shows the login screen.
     * @param primaryStage the main window
     */
    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        UserManager.loadSettings();
        GameSettings.setSoundOn(GameSettings.isSoundOn());   // apply loaded settings to the sound
        GameSettings.setVolume(GameSettings.getVolume());

        scene = new Scene(new StackPane(), WIDTH, HEIGHT);
        // linked CSS file (Chapter 31): path is packagename/cssfile.css
        scene.getStylesheets().add("midnightloop/style.css");

        stage.setTitle("The Midnight Loop");
        try {
            stage.getIcons().add(new Image(getClass().getResource("images/logo.png").toExternalForm()));
        } catch (Exception ex) {
            System.out.println("Logo icon missing.");
        }
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> SoundManager.stopAll());
        stage.show();
        showLogin();
    }

    /**
     * Shows a screen in the window.
     * @param root the screen's root node
     */
    public void setRoot(Parent root) {
        SoundManager.stopAll();
        scene.setRoot(root);
        root.requestFocus();
    }

    /** @return the window */
    public Stage getStage() {
        return stage;
    }

    /** @return the logged-in player */
    public User getUser() {
        return user;
    }

    // =====================================================================
    //  SCREENS
    // =====================================================================

    /** Shows the login screen. */
    public void showLogin() {
        setRoot(new LoginScreen(this).getRoot());
    }

    /** Shows the registration screen. */
    public void showRegister() {
        setRoot(new RegisterScreen(this).getRoot());
    }

    /**
     * Called by the login screen when the username and password are correct.
     * @param loggedIn the player
     */
    public void onLogin(User loggedIn) {
        user = loggedIn;
        // bonus 2.1: the highest score is read from the scores file into the profile
        user.setHighScore(UserManager.readHighScore(user.getUsername()));
        showStart();
    }

    /** Logs out and goes back to the login screen. */
    public void logout() {
        user = null;
        showLogin();
    }

    /** Shows the start screen. */
    public void showStart() {
        setRoot(new StartScreen(this).getRoot());
    }

    /** Shows the levels map. */
    public void showMap() {
        setRoot(new LevelsMapScreen(this).getRoot());
    }

    /** Shows the score history. */
    public void showScores() {
        setRoot(new ScoresScreen(this).getRoot());
    }

    /** Shows the profile. */
    public void showProfile() {
        setRoot(new ProfileScreen(this).getRoot());
    }

    /** Shows the edit-profile form. */
    public void showEditProfile() {
        setRoot(new EditProfileScreen(this).getRoot());
    }

    /** Shows the settings. */
    public void showSettings() {
        setRoot(new SettingsScreen(this).getRoot());
    }

    /** Shows the tutorial. */
    public void showTutorial() {
        setRoot(new TutorialScreen(this).getRoot());
    }

    /** Shows the trailer video. */
    public void showTrailer() {
        setRoot(new TrailerScreen(this).getRoot());
    }

    /** Asks "are you sure?" and closes the game. */
    public void exitGame() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Leave The Midnight Loop?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Exit game");
        confirm.setHeaderText(null);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            SoundManager.stopAll();
            Platform.exit();
        }
    }

    // =====================================================================
    //  PLAYING
    // =====================================================================

    /** Start Game: the opening cutscene (unless skipped in settings), then Level 1. */
    public void startGame() {
        CaseFile.clear();
        if (GameSettings.isSkipOpening()) {
            playLevel(1);
        } else {
            OpeningScene opening = new OpeningScene(user.getUsername(), () -> playLevel(1));
            setRoot(opening.getRoot());
            opening.play();
        }
    }

    /**
     * Starts a level from the levels map. Clues about "who" from earlier levels are
     * added to the Case File so the story still makes sense.
     * @param number the level (1-3)
     */
    public void startLevelFromMap(int number) {
        CaseFile.clear();
        CaseFile.fillUpToLevel(number - 1);
        playLevel(number);
    }

    /**
     * Creates and shows a level. Winning goes to the next level (or the ending after Level 3).
     * @param number the level (1-3)
     */
    private void playLevel(int number) {
        String name = user.getUsername();
        if (number == 1) {
            currentLevel = new Level1(name, () -> playLevel(2), () -> showMap());
        } else if (number == 2) {
            currentLevel = new Level2(name, () -> playLevel(3), () -> showMap());
        } else {
            currentLevel = new Level3(name, () -> showEnding(), () -> showMap());
        }
        // save the score to the file when the level is won (ScoreListener interface, as a lambda)
        currentLevel.setScoreListener((level, score) -> UserManager.saveScore(user, level, score));
        setRoot(currentLevel.getRoot());
        currentLevel.start();
        currentLevel.getRoot().requestFocus();
    }

    /** Plays the ending, then goes back to the start screen. */
    private void showEnding() {
        EndingScene ending = new EndingScene(user.getUsername(), () -> showStart());
        setRoot(ending.getRoot());
        ending.play();
    }

    /**
     * Starts the JavaFX app.
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
