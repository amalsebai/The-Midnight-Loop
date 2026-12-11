package midnightloop;

import java.io.File;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/**
 * Edit profile: change phone, password and picture (the username stays the same).
 */
public class EditProfileScreen {

    private final MidnightLoopApp app;
    private final User user;
    private final BorderPane root;
    private final TextField phone = new TextField();
    private final PasswordField newPassword = new PasswordField();
    private final PasswordField confirm = new PasswordField();
    private final Label error = ScreenHelper.errorLabel();
    private final HBox avatarBox = new HBox();
    private String imagePath;

    /**
     * Builds the edit-profile screen.
     * @param app the main app
     */
    public EditProfileScreen(MidnightLoopApp app) {
        this.app = app;
        this.user = app.getUser();
        imagePath = user.getImagePath();

        Label name = new Label("Username: " + user.getUsername() + "  (can't be changed)");
        name.getStyleClass().add("info-label");

        phone.setText(user.getPhone());
        phone.setPromptText("Phone number");
        newPassword.setPromptText("New password (leave empty to keep the old one)");
        confirm.setPromptText("Confirm new password");
        phone.getStyleClass().add("field");
        newPassword.getStyleClass().add("field");
        confirm.getStyleClass().add("field");

        avatarBox.setAlignment(Pos.CENTER);
        avatarBox.getChildren().add(ScreenHelper.avatar(imagePath, user.getUsername(), 40));
        Button choose = ScreenHelper.secondButton("Change picture");
        choose.setOnAction(e -> choosePicture());
        Button remove = ScreenHelper.secondButton("Remove picture");
        remove.setOnAction(e -> {
            imagePath = "";
            avatarBox.getChildren().setAll(ScreenHelper.avatar(imagePath, user.getUsername(), 40));
        });
        HBox pictureRow = new HBox(12, avatarBox, choose, remove);
        pictureRow.setAlignment(Pos.CENTER_LEFT);

        Button save = ScreenHelper.mainButton("Save");
        save.setDefaultButton(true);
        save.setOnAction(e -> save());
        Button cancel = ScreenHelper.secondButton("Cancel");
        cancel.setOnAction(e -> app.showProfile());
        HBox buttons = new HBox(14, save, cancel);
        buttons.setAlignment(Pos.CENTER);

        VBox card = new VBox(12, name, pictureRow, new Label("Phone"), phone,
                new Label("Change password"), newPassword, confirm, error, buttons);
        card.getStyleClass().add("card");
        card.setMaxWidth(480);
        root = ScreenHelper.screen(app, "Edit profile", card);
    }

    /** Opens a file chooser for a new picture. */
    private void choosePicture() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a profile picture");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = chooser.showOpenDialog(app.getStage());
        if (file != null && file.getAbsolutePath().contains(";")) {
            error.setText("Pick a picture whose folder or name has no ; in it.");
        } else if (file != null) {
            imagePath = file.getAbsolutePath();
            avatarBox.getChildren().setAll(ScreenHelper.avatar(imagePath, user.getUsername(), 40));
        }
    }

    /** Checks the fields and saves the changes to users.txt. */
    private void save() {
        String ph = phone.getText().trim();
        if (!ph.matches("[0-9]{9,15}")) {
            error.setText("Phone number must be 9-15 digits.");
            return;
        }
        String p = newPassword.getText();
        if (!p.isEmpty()) {
            if (p.length() < 4 || p.contains(";")) {
                error.setText("Password must be at least 4 characters (no ;).");
                return;
            }
            if (!p.equals(confirm.getText())) {
                error.setText("The two passwords don't match.");
                return;
            }
            user.setPassword(p);
        }
        user.setPhone(ph);
        user.setImagePath(imagePath);
        UserManager.updateUser(user);
        app.showProfile();
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
