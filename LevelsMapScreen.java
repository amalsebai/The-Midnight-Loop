package midnightloop;

import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * Levels map, drawn as a clock face: Level 1 at 8, Level 2 at 9, Level 3 at 10, midnight at 12.
 * Locked levels are grey and open when the level before is passed.
 * The clock hand turns to the newest open level.
 */
public class LevelsMapScreen {

    private static final double R = 230;   // clock radius
    private final MidnightLoopApp app;
    private final BorderPane root;

    /**
     * Builds the map.
     * @param app the main app
     */
    public LevelsMapScreen(MidnightLoopApp app) {
        this.app = app;
        User user = app.getUser();
        int unlocked = user.getLevelsUnlocked();

        Group clock = new Group();
        Circle face = new Circle(0, 0, R);
        face.setFill(Color.web("#14162a"));
        face.setStroke(Color.web("#8a5cff"));
        face.setStrokeWidth(6);
        clock.getChildren().add(face);

        // hour numbers
        for (int h = 1; h <= 12; h++) {
            double a = Math.toRadians(h * 30);
            Text t = new Text(Math.sin(a) * (R - 30) - 8, -Math.cos(a) * (R - 30) + 6, String.valueOf(h));
            t.setFill(Color.web("#5d5f7a"));
            t.setFont(Font.font(16));
            clock.getChildren().add(t);
        }

        // midnight goal at 12
        clock.getChildren().add(levelStop(0, "Midnight", "Save her", false, false, 0));

        // the three levels at 8, 9 and 10
        String[] titles = {"Level 1", "Level 2", "Level 3"};
        String[] subs = {"8 PM \u2022 Phishing", "9 PM \u2022 Spyware", "10 PM \u2022 Tracker"};
        int[] hours = {8, 9, 10};
        for (int i = 0; i < 3; i++) {
            boolean open = (i + 1) <= unlocked;
            int best = UserManager.bestForLevel(user.getUsername(), i + 1);
            clock.getChildren().add(levelStop(hours[i], titles[i], subs[i], open, true, i + 1));
            if (open && best > 0) {
                double a = Math.toRadians(hours[i] * 30);
                Text bestText = new Text(Math.sin(a) * (R - 95) - 32, -Math.cos(a) * (R - 95) + 56, "Best: " + best);
                bestText.setFill(Color.web("#f3d36b"));
                clock.getChildren().add(bestText);
            }
        }

        // clock hand that turns to the newest open level
        Circle spinCenter = new Circle(0, 0, R * 0.55, Color.TRANSPARENT);
        Line hand = new Line(0, 0, 0, -R * 0.55);
        hand.setStroke(Color.web("#ff8fa3"));
        hand.setStrokeWidth(6);
        Group handGroup = new Group(spinCenter, hand);
        clock.getChildren().addAll(handGroup, new Circle(0, 0, 9, Color.WHITE));
        RotateTransition turn = new RotateTransition(Duration.seconds(1.2), handGroup);
        turn.setFromAngle(0);
        turn.setToAngle(240 + (Math.min(unlocked, 3) - 1) * 30);   // 8 o'clock = 240 degrees
        turn.play();

        Label hint = new Label("Click an open level to play it. Locked levels open when you pass the one before.");
        hint.getStyleClass().add("hint");

        Button back = ScreenHelper.secondButton("Back to start screen");
        back.setOnAction(e -> app.showStart());

        VBox content = new VBox(16, new StackPane(clock), hint, back);
        content.setAlignment(Pos.CENTER);
        root = ScreenHelper.screen(app, "Levels map", content);
    }

    /**
     * Makes one stop on the clock (a level or the midnight goal).
     * @param hour the hour position (0 = 12 o'clock)
     * @param title big text
     * @param sub small text
     * @param open true if it can be played
     * @param isLevel false for the midnight goal (not clickable)
     * @param number the level number
     * @return the stop
     */
    private Group levelStop(int hour, String title, String sub, boolean open, boolean isLevel, int number) {
        double a = Math.toRadians(hour * 30);
        double x = Math.sin(a) * (R - 95);
        double y = -Math.cos(a) * (R - 95);

        Circle c = new Circle(x, y, 48);
        Text t = new Text(title);
        Text s = new Text(isLevel && !open ? "LOCKED" : sub);
        t.setFont(Font.font("System", FontWeight.BOLD, 15));
        s.setFont(Font.font("System", 10));
        t.setX(x - t.getLayoutBounds().getWidth() / 2);
        t.setY(y - 2);
        s.setX(x - s.getLayoutBounds().getWidth() / 2);
        s.setY(y + 16);

        if (!isLevel) {
            c.setFill(Color.web("#3a2c48"));
            c.setStroke(Color.web("#e05cc0"));
            t.setFill(Color.WHITE);
            s.setFill(Color.web("#f1e6ff"));
        } else if (open) {
            c.setFill(Color.web("#8a5cff"));
            c.setStroke(Color.WHITE);
            t.setFill(Color.WHITE);
            s.setFill(Color.web("#efe8ff"));
        } else {
            c.setFill(Color.web("#2a2d3e"));
            c.setStroke(Color.web("#5d5f7a"));
            t.setFill(Color.web("#8b8fa8"));
            s.setFill(Color.web("#8b8fa8"));
        }
        c.setStrokeWidth(3);

        Group g = new Group(c, t, s);
        if (isLevel && open) {
            g.setStyle("-fx-cursor: hand;");
            g.setOnMouseEntered(e -> c.setStroke(Color.web("#f3d36b")));
            g.setOnMouseExited(e -> c.setStroke(Color.WHITE));
            g.setOnMouseClicked(e -> app.startLevelFromMap(number));
        }
        return g;
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
