package midnightloop;

import java.util.ArrayList;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Score history, read from scores.txt. A ComboBox filters by level.
 */
public class ScoresScreen {

    private final BorderPane root;
    private final ListView<String> list = new ListView<>();
    private final ArrayList<String[]> history;

    /**
     * Builds the score history screen.
     * @param app the main app
     */
    public ScoresScreen(MidnightLoopApp app) {
        User user = app.getUser();
        history = UserManager.loadHistory(user.getUsername());

        Label high = new Label("Highest score: " + UserManager.readHighScore(user.getUsername())
                + "     \u2022     Total: " + user.getTotalScore());
        high.setId("bigStat");

        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("All levels", "Level 1", "Level 2", "Level 3");
        filter.setValue("All levels");
        filter.setOnAction(e -> fill(filter.getSelectionModel().getSelectedIndex()));

        list.setId("scoreList");
        list.setPrefSize(620, 380);
        list.setMaxWidth(620);
        fill(0);

        Button back = ScreenHelper.secondButton("Back");
        back.setOnAction(e -> app.showStart());

        HBox top = new HBox(20, high, filter);
        top.setAlignment(Pos.CENTER);
        VBox content = new VBox(16, top, list, back);
        content.setAlignment(Pos.TOP_CENTER);
        root = ScreenHelper.screen(app, "Score history", content);
    }

    /**
     * Fills the list, newest first.
     * @param levelFilter 0 = all, 1-3 = only that level
     */
    private void fill(int levelFilter) {
        list.getItems().clear();
        for (int i = history.size() - 1; i >= 0; i--) {
            String[] h = history.get(i);
            if (levelFilter == 0 || Integer.parseInt(h[0]) == levelFilter) {
                list.getItems().add("Level " + h[0] + "      " + h[1] + " points      " + h[2]);
            }
        }
        if (list.getItems().isEmpty()) {
            list.getItems().add("No scores yet. Win a level to see it here!");
        }
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
