package midnightloop;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;

/**
 * The game's logo / brand, drawn with shapes: a clock (Circle + Lines) whose minute hand
 * keeps spinning (RotateTransition), with the name "THE MIDNIGHT LOOP" under it.
 */
public class Logo extends VBox {

    /**
     * Builds the logo.
     * @param radius size of the clock
     * @param showName true to show the game name under the clock
     */
    public Logo(double radius, boolean showName) {
        setAlignment(Pos.CENTER);
        setSpacing(radius * 0.25);

        Group clock = new Group();

        // clock face
        Circle face = new Circle(0, 0, radius);
        face.setFill(Color.web("#14162a"));
        face.setStroke(Color.web("#8a5cff"));
        face.setStrokeWidth(radius * 0.08);
        clock.getChildren().add(face);

        // 12 tick marks
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30);
            double inner = radius * (i % 3 == 0 ? 0.70 : 0.80);
            Line tick = new Line(Math.sin(angle) * inner, -Math.cos(angle) * inner,
                    Math.sin(angle) * radius * 0.88, -Math.cos(angle) * radius * 0.88);
            tick.setStroke(Color.web("#b9b3d9"));
            tick.setStrokeWidth(i % 3 == 0 ? radius * 0.06 : radius * 0.03);
            clock.getChildren().add(tick);
        }

        // hour hand pointing at 12 (midnight)
        Line hour = new Line(0, 0, 0, -radius * 0.45);
        hour.setStroke(Color.WHITE);
        hour.setStrokeWidth(radius * 0.08);
        clock.getChildren().add(hour);

        // minute hand inside its own group, centered on the clock, so it spins around the center
        Circle spinCenter = new Circle(0, 0, radius * 0.7, Color.TRANSPARENT);
        Line minute = new Line(0, 0, 0, -radius * 0.68);
        minute.setStroke(Color.web("#ff8fa3"));
        minute.setStrokeWidth(radius * 0.05);
        Group minuteGroup = new Group(spinCenter, minute);
        clock.getChildren().add(minuteGroup);

        Circle pin = new Circle(0, 0, radius * 0.07, Color.WHITE);
        clock.getChildren().add(pin);

        // the minute hand goes round and round (the loop)
        RotateTransition spin = new RotateTransition(Duration.seconds(4), minuteGroup);
        spin.setByAngle(360);
        spin.setCycleCount(Animation.INDEFINITE);
        spin.setInterpolator(javafx.animation.Interpolator.LINEAR);
        spin.play();

        getChildren().add(clock);

        if (showName) {
            Label name = new Label("THE MIDNIGHT LOOP");
            name.setId("logoText");
            Label tagline = new Label("Save her before midnight.");
            tagline.setId("tagline");
            getChildren().addAll(name, tagline);

            FadeTransition glow = new FadeTransition(Duration.seconds(1.6), name);
            glow.setFromValue(1.0);
            glow.setToValue(0.65);
            glow.setAutoReverse(true);
            glow.setCycleCount(Animation.INDEFINITE);
            glow.play();
        }
    }
}
