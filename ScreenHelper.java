package midnightloop;

import java.io.File;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Small helpers the menu screens share: the standard screen layout, buttons, and the profile avatar.
 */
public class ScreenHelper {

    /**
     * Builds the standard screen: menu bar on top, a title, and the content in the center.
     * @param app the main app (for the menu bar)
     * @param title the screen title
     * @param content the screen's content
     * @return the screen
     */
    public static BorderPane screen(MidnightLoopApp app, String title, Node content) {
        Label t = new Label(title);
        t.getStyleClass().add("screen-title");
        VBox center = new VBox(18, t, content);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(30, 40, 30, 40));

        BorderPane pane = new BorderPane();
        pane.getStyleClass().add("screen");
        pane.setTop(AppMenu.create(app));
        pane.setCenter(center);
        return pane;
    }

    /**
     * Makes a big purple button.
     * @param text the text
     * @return the button
     */
    public static Button mainButton(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("main-button");
        return b;
    }

    /**
     * Makes an outlined button.
     * @param text the text
     * @return the button
     */
    public static Button secondButton(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("second-button");
        return b;
    }

    /**
     * Makes a small red label for error messages.
     * @return the label
     */
    public static Label errorLabel() {
        Label l = new Label("");
        l.getStyleClass().add("error");
        l.setWrapText(true);
        return l;
    }

    /**
     * Makes a round profile picture. If the user has no picture (or the file is gone),
     * shows a purple circle with their first letter.
     * @param imagePath path to the picture ("" for none)
     * @param name the username (for the letter)
     * @param radius size of the circle
     * @return the avatar
     */
    public static Node avatar(String imagePath, String name, double radius) {
        if (imagePath != null && !imagePath.isEmpty() && new File(imagePath).exists()) {
            ImageView view = new ImageView(new Image(new File(imagePath).toURI().toString(),
                    radius * 2, radius * 2, false, true));
            view.setClip(new Circle(radius, radius, radius));
            Circle ring = new Circle(radius + 3, Color.TRANSPARENT);
            ring.setStroke(Color.web("#8a5cff"));
            ring.setStrokeWidth(3);
            return new StackPane(ring, view);
        }
        Circle c = new Circle(radius, Color.web("#8a5cff"));
        Label letter = new Label(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        letter.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: " + (int) (radius * 0.9) + "px;");
        return new StackPane(c, letter);
    }
}
