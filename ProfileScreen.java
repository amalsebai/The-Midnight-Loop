package midnightloop;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Player profile: picture, username, phone, high score (read from the scores file),
 * total score and levels unlocked.
 */
public class ProfileScreen {

    private final BorderPane root;

    /**
     * Builds the profile screen.
     * @param app the main app
     */
    public ProfileScreen(MidnightLoopApp app) {
        User user = app.getUser();
        user.setHighScore(UserManager.readHighScore(user.getUsername()));

        GridPane info = new GridPane();
        info.setHgap(30);
        info.setVgap(12);
        String[] labels = {"Username", "Phone", "Password", "High score", "Total score", "Levels open"};
        String stars = "";
        for (int i = 0; i < user.getPassword().length(); i++) {
            stars = stars + "\u2022";
        }
        String[] values = {user.getUsername(), user.getPhone(), stars,
            String.valueOf(user.getHighScore()), String.valueOf(user.getTotalScore()),
            user.getLevelsUnlocked() + " of 3"};
        for (int i = 0; i < labels.length; i++) {
            Label l = new Label(labels[i]);
            l.getStyleClass().add("info-label");
            Label v = new Label(values[i]);
            v.getStyleClass().add("info-value");
            info.add(l, 0, i);
            info.add(v, 1, i);
        }

        Button edit = ScreenHelper.mainButton("Edit profile");
        edit.setOnAction(e -> app.showEditProfile());
        Button back = ScreenHelper.secondButton("Back");
        back.setOnAction(e -> app.showStart());
        HBox buttons = new HBox(14, edit, back);
        buttons.setAlignment(Pos.CENTER);

        VBox card = new VBox(20, ScreenHelper.avatar(user.getImagePath(), user.getUsername(), 60), info, buttons);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("card");
        card.setMaxWidth(460);

        root = ScreenHelper.screen(app, "Profile", card);
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
