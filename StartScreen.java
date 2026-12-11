package midnightloop;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Start screen: logo, welcome, and buttons for everything
 * (start game, scores history, profile, levels map, settings, tutorial, trailer, exit).
 */
public class StartScreen {

    private final BorderPane root = new BorderPane();

    /**
     * Builds the start screen.
     * @param app the main app
     */
    public StartScreen(MidnightLoopApp app) {
        User user = app.getUser();

        Logo logo = new Logo(70, true);

        HBox who = new HBox(12, ScreenHelper.avatar(user.getImagePath(), user.getUsername(), 20),
                new Label("Welcome, " + user.getUsername() + "   \u2022   High score: " + user.getHighScore()));
        who.setAlignment(Pos.CENTER);
        who.setId("welcome");

        String[] names = {"Start game", "Levels map", "Score history", "Profile",
                          "Settings", "How to play", "Watch trailer", "Exit game"};
        Runnable[] actions = {
            () -> app.startGame(), () -> app.showMap(), () -> app.showScores(), () -> app.showProfile(),
            () -> app.showSettings(), () -> app.showTutorial(), () -> app.showTrailer(), () -> app.exitGame()
        };
        VBox buttons = new VBox(10);
        buttons.setAlignment(Pos.CENTER);
        for (int i = 0; i < names.length; i++) {
            Button b;
            if (i == 0) {
                b = ScreenHelper.mainButton(names[i]);
            } else {
                b = ScreenHelper.secondButton(names[i]);
            }
            b.setPrefWidth(280);
            Runnable action = actions[i];
            b.setOnAction(e -> action.run());
            buttons.getChildren().add(b);
        }

        VBox center = new VBox(22, logo, who, buttons);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(20));

        root.getStyleClass().add("screen");
        root.setTop(AppMenu.create(app));
        root.setCenter(center);

        // the buttons slide up and fade in together (ParallelTransition, Chapter 31)
        buttons.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(700), buttons);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(700), buttons);
        slide.setFromY(30);
        slide.setToY(0);
        new ParallelTransition(fade, slide).play();
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
