package midnightloop;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Small test app that only plays the opening.
 * Right-click this file in NetBeans -> Run File.
 * Later, Main/SceneManager will create OpeningScene instead of this class.
 */
public class OpeningDemo extends Application {

    private Stage stage;
    private OpeningScene opening;

    /**
     * Opens the window and starts the opening.
     * @param primaryStage the main window
     */
    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("The Midnight Loop");
        stage.setScene(new Scene(new VBox(), 1280, 760));
        stage.show();
        playOpening();
    }

    /** Creates a new opening and plays it from the start (name screen first). */
    private void playOpening() {
        CaseFile.clear();
        opening = new OpeningScene(() -> showLevel1Placeholder());
        stage.getScene().setRoot(opening.getRoot());
        opening.play();
    }

    /** Starts Level 1 with the name the player typed in the opening. */
    private void showLevel1Placeholder() {
        String name = opening.getPlayerName();
        Level1 level1 = new Level1(name, () -> startLevel2(name), () -> playOpening());
        stage.getScene().setRoot(level1.getRoot());
        level1.start();
        level1.getRoot().requestFocus();
    }

    /**
     * Starts Level 2 (after Level 1 is won).
     * @param name the player's name
     */
    private void startLevel2(String name) {
        Level2 level2 = new Level2(name, () -> startLevel3(name), () -> playOpening());
        stage.getScene().setRoot(level2.getRoot());
        level2.start();
        level2.getRoot().requestFocus();
    }

    /**
     * Starts Level 3 (after Level 2 is won).
     * @param name the player's name
     */
    private void startLevel3(String name) {
        Level3 level3 = new Level3(name, () -> showEnding(name), () -> playOpening());
        stage.getScene().setRoot(level3.getRoot());
        level3.start();
        level3.getRoot().requestFocus();
    }

    /**
     * Plays the ending scene (after the correct accusation).
     * @param name the player's name
     */
    private void showEnding(String name) {
        EndingScene ending = new EndingScene(name, () -> playOpening());
        stage.getScene().setRoot(ending.getRoot());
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
