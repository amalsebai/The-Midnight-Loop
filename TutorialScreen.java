package midnightloop;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * "How to play": a few pages the player flips through with Back / Next (also the arrow keys).
 */
public class TutorialScreen {

    private static final String[] TITLES = {
        "The story",
        "The loop",
        "1  Phone: talk to Lana",
        "2  Laptop: check things",
        "3  Evidence Board: connect the clues",
        "4  Case File: who is doing this?",
        "Controls"
    };
    private static final String[] TEXTS = {
        "Your best friend Lana dies at midnight. You wake up at 8:00 PM the same night, and you're the only "
            + "one who remembers. Find out how the killer keeps finding her, and stop them.",
        "Each level is one hour of the night and one real online danger. If time runs out or you fail the "
            + "mini-game, the night rewinds to the start of the level. You have 3 rewinds per level. "
            + "Clues you found stay with you.",
        "Most clues come from Lana. Pick your replies carefully: good questions get answers, useless "
            + "replies cost 5 minutes. A \u21BA mark means you already know where that question leads.",
        "When Lana sends you something, open the laptop. Click anything suspicious, hover over links "
            + "to see where they really go, and search for things.",
        "Click the clue cards that explain what happened (a red string connects them), choose what "
            + "happened, and press Connect. Right answer = the mini-game opens on the laptop.",
        "Clues about WHO are kept here across all levels. In the last level, name the person "
            + "and pick the clues that prove it.",
        "Mouse: click the glowing objects.\nKeys: 1 phone, 2 laptop, 3 Evidence Board, 4 Case File, "
            + "Esc pause.\nMenu shortcuts: Ctrl+N start game, Ctrl+M map, Ctrl+P profile, Ctrl+G settings, F1 help."
    };

    private final BorderPane root;
    private final Label title = new Label();
    private final Label text = new Label();
    private final Label page = new Label();
    private int index = 0;

    /**
     * Builds the tutorial.
     * @param app the main app
     */
    public TutorialScreen(MidnightLoopApp app) {
        title.setId("tutorialTitle");
        text.setId("tutorialText");
        text.setWrapText(true);
        text.setMaxWidth(620);
        page.getStyleClass().add("hint");

        Button prev = ScreenHelper.secondButton("< Back");
        prev.setOnAction(e -> show(index - 1));
        Button next = ScreenHelper.mainButton("Next >");
        next.setOnAction(e -> show(index + 1));
        Button done = ScreenHelper.secondButton("Done");
        done.setOnAction(e -> app.showStart());
        HBox buttons = new HBox(14, prev, next, done);
        buttons.setAlignment(Pos.CENTER);

        VBox card = new VBox(20, title, text, page, buttons);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("card");
        card.setMaxWidth(700);
        card.setMinHeight(360);

        root = ScreenHelper.screen(app, "How to play", card);
        // arrow keys flip pages too (key events)
        root.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case RIGHT:
                    show(index + 1);
                    break;
                case LEFT:
                    show(index - 1);
                    break;
                default:
                    break;
            }
        });
        show(0);
    }

    /**
     * Shows one page (with a fade).
     * @param i the page number
     */
    private void show(int i) {
        if (i < 0 || i >= TITLES.length) {
            return;
        }
        index = i;
        title.setText(TITLES[i]);
        text.setText(TEXTS[i]);
        page.setText("Page " + (i + 1) + " of " + TITLES.length + "   (arrow keys work too)");
        FadeTransition fade = new FadeTransition(Duration.millis(300), text);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
