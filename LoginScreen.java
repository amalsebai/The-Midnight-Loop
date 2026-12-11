package midnightloop;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Login screen: username + password. Link to create a new account.
 */
public class LoginScreen {

    private final MidnightLoopApp app;
    private final StackPane root = new StackPane();
    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final Label error = ScreenHelper.errorLabel();

    /**
     * Builds the login screen.
     * @param app the main app
     */
    public LoginScreen(MidnightLoopApp app) {
        this.app = app;

        Logo logo = new Logo(60, true);

        Label title = new Label("Log in");
        title.getStyleClass().add("form-title");

        username.setPromptText("Username");
        username.getStyleClass().add("field");
        password.setPromptText("Password");
        password.getStyleClass().add("field");
        // typing again hides the error message
        username.textProperty().addListener((obs, oldText, newText) -> error.setText(""));
        password.textProperty().addListener((obs, oldText, newText) -> error.setText(""));
        // Enter in the password box = press Log in
        password.setOnAction(e -> tryLogin());

        Button login = ScreenHelper.mainButton("Log in");
        login.setDefaultButton(true);
        login.setOnAction(e -> tryLogin());

        Hyperlink register = new Hyperlink("No account? Create one");
        register.setId("link");
        register.setOnAction(e -> app.showRegister());

        VBox form = new VBox(12, title, username, password, error, login, register);
        form.setAlignment(Pos.CENTER);
        form.getStyleClass().add("card");
        form.setMaxWidth(380);

        VBox page = new VBox(30, logo, form);
        page.setAlignment(Pos.CENTER);
        page.setPadding(new Insets(30));

        root.getStyleClass().add("screen");
        root.getChildren().add(page);
    }

    /** Checks the fields and logs in, or shows what's wrong. */
    private void tryLogin() {
        String u = username.getText().trim();
        String p = password.getText();
        if (u.isEmpty() || p.isEmpty()) {
            error.setText("Enter your username and password.");
            return;
        }
        User user = UserManager.login(u, p);
        if (user == null) {
            error.setText("Wrong username or password.");
            password.clear();
            return;
        }
        app.onLogin(user);
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
