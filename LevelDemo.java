package midnightloop;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Test app that skips the opening and starts a level straight away.
 * Change START_LEVEL to choose what to test:
 *   1 = Level 1, 2 = Level 2, 3 = Level 3, 4 = the ending scene only.
 * Right-click this file in NetBeans -> Run File.
 */
public class LevelDemo extends Application {

    /** What to test: 1, 2, 3 or 4 (ending). */
    private static final int START_LEVEL = 3;

    private Stage stage;

    /**
     * Opens the window and starts the chosen level.
     * @param primaryStage the main window
     */
    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("The Midnight Loop - level test");
        stage.setScene(new Scene(new VBox(), 1280, 760));
        stage.show();
        CaseFile.clear();
        if (START_LEVEL == 1) {
            startLevel1();
        } else if (START_LEVEL == 2) {
            addEarlierClues(1);
            startLevel2();
        } else if (START_LEVEL == 3) {
            addEarlierClues(2);
            startLevel3();
        } else {
            showEnding();
        }
    }

    /**
     * When testing a later level directly, puts the Case File clues from earlier levels in,
     * so the final accusation can still be tested.
     * @param upToLevel add clues from level 1 up to this level
     */
    private void addEarlierClues(int upToLevel) {
        CaseFile.add(new Clue("ONLY_THREE", "Only 3 people knew",
                "Lana only told Dana, Noor and Rania she applied.", Clue.Type.KILLER));
        CaseFile.add(new Clue("DANA_TEXT", "Dana's message",
                "Dana to Lana: \"You'll regret dropping me like this.\"", Clue.Type.KILLER));
        CaseFile.add(new Clue("RANIA_HEART_1", "Rania checks in",
                "Rania texted you: \"is Lana ok? she seemed stressed today \uD83D\uDC9B\"", Clue.Type.KILLER));
        if (upToLevel >= 2) {
            CaseFile.add(new Clue("LINK_HEART", "The deleted link",
                    "The Phone Cleaner link preview said: \"this fixed my phone sm \uD83D\uDC9B\"", Clue.Type.KILLER));
            CaseFile.add(new Clue("NOT_DANA", "Dana isn't in the group",
                    "Dana left the study group. She couldn't have sent the link.", Clue.Type.KILLER));
            CaseFile.add(new Clue("NOOR_PHOTOS", "Noor taking photos",
                    "Noor keeps taking photos of Lana, then hiding her phone.", Clue.Type.KILLER));
        }
    }

    /** Creates a fresh Level 1. Winning it goes to Level 2. */
    private void startLevel1() {
        Level1 level1 = new Level1("Player", () -> startLevel2(), () -> startLevel1());
        stage.getScene().setRoot(level1.getRoot());
        level1.start();
        level1.getRoot().requestFocus();
    }

    /** Creates a fresh Level 2. Winning it goes to Level 3. */
    private void startLevel2() {
        Level2 level2 = new Level2("Player", () -> startLevel3(), () -> startLevel2());
        stage.getScene().setRoot(level2.getRoot());
        level2.start();
        level2.getRoot().requestFocus();
    }

    /** Creates a fresh Level 3. Winning it plays the ending. */
    private void startLevel3() {
        Level3 level3 = new Level3("Player", () -> showEnding(), () -> startLevel3());
        stage.getScene().setRoot(level3.getRoot());
        level3.start();
        level3.getRoot().requestFocus();
    }

    /** Plays the ending scene. */
    private void showEnding() {
        EndingScene ending = new EndingScene("Player", () -> stage.close());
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
