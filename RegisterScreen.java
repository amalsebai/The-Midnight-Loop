package midnightloop;

import java.io.File;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/**
 * Registration: username, password (twice), phone and a profile picture.
 */
public class RegisterScreen {

    private final MidnightLoopApp app;
    private final StackPane root = new StackPane();
    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final PasswordField confirm = new PasswordField();
    private final TextField phone = new TextField();
    private final Label error = ScreenHelper.errorLabel();
    private final HBox avatarBox = new HBox();
    private String imagePath = "";

    /**
     * Builds the registration screen.
     * @param app the main app
     */
    public RegisterScreen(MidnightLoopApp app) {
        this.app = app;

        Label title = new Label("Create an account");
        title.getStyleClass().add("form-title");

        username.setPromptText("Username (3-15 letters or numbers)");
        password.setPromptText("Password (at least 4 characters)");
        confirm.setPromptText("Confirm password");
        phone.setPromptText("Phone number (digits only)");
        username.getStyleClass().add("field");
        password.getStyleClass().add("field");
        confirm.getStyleClass().add("field");
        phone.getStyleClass().add("field");

        // profile picture
        avatarBox.setAlignment(Pos.CENTER);
        updateAvatar();
        Button choose = ScreenHelper.secondButton("Choose profile picture");
        choose.setOnAction(e -> choosePicture());
        HBox pictureRow = new HBox(14, avatarBox, choose);
        pictureRow.setAlignment(Pos.CENTER_LEFT);
        // the letter in the default avatar follows the username
        username.textProperty().addListener((obs, o, n) -> {
            error.setText("");
            updateAvatar();
        });

        Button create = ScreenHelper.mainButton("Create account");
        create.setDefaultButton(true);
        create.setOnAction(e -> tryRegister());

        Hyperlink back = new Hyperlink("Already have an account? Log in");
        back.setId("link");
        back.setOnAction(e -> app.showLogin());

        VBox form = new VBox(11, title, username, password, confirm, phone, pictureRow, error, create, back);
        form.setAlignment(Pos.CENTER);
        form.getStyleClass().add("card");
        form.setMaxWidth(420);

        VBox page = new VBox(20, new Logo(36, false), form);
        page.setAlignment(Pos.CENTER);
        page.setPadding(new Insets(20));
        root.getStyleClass().add("screen");
        root.getChildren().add(page);
    }

    /** Opens a file chooser for the profile picture. */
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
            updateAvatar();
        }
    }

    /** Shows the chosen picture (or the default letter avatar). */
    private void updateAvatar() {
        Node avatar = ScreenHelper.avatar(imagePath, username.getText().trim(), 28);
        avatarBox.getChildren().setAll(avatar);
    }

    /** Checks every field and creates the account. */
    private void tryRegister() {
        String u = username.getText().trim();
        String p = password.getText();
        String ph = phone.getText().trim();

        if (!u.matches("[A-Za-z0-9_]{3,15}")) {
            error.setText("Username must be 3-15 letters, numbers or _.");
            return;
        }
        if (p.length() < 4 || p.contains(";")) {
            error.setText("Password must be at least 4 characters (no ;).");
            return;
        }
        if (!p.equals(confirm.getText())) {
            error.setText("The two passwords don't match.");
            return;
        }
        if (!ph.matches("[0-9]{9,15}")) {
            error.setText("Phone number must be 9-15 digits.");
            return;
        }
        User user = new User(u, p, ph, imagePath, 0, 0, 1);
        String problem = UserManager.register(user);
        if (problem != null) {
            error.setText(problem);
            return;
        }
        app.onLogin(user);
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
