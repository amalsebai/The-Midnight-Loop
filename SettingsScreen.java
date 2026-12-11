package midnightloop;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Game settings: sound on/off (CheckBox), volume (Slider), game speed (RadioButtons),
 * skip the opening (CheckBox). Saved to settings.txt.
 */
public class SettingsScreen {

    private final BorderPane root;

    /**
     * Builds the settings screen.
     * @param app the main app
     */
    public SettingsScreen(MidnightLoopApp app) {
        CheckBox sound = new CheckBox("Sound effects on");
        sound.setSelected(GameSettings.isSoundOn());

        Label volumeText = new Label("Volume: " + Math.round(GameSettings.getVolume() * 100) + "%");
        Slider volume = new Slider(0, 1, GameSettings.getVolume());
        volume.setMaxWidth(320);
        volume.setShowTickMarks(true);
        volume.setMajorTickUnit(0.25);
        // the label follows the slider (listener on the value property)
        volume.valueProperty().addListener((obs, oldV, newV) ->
                volumeText.setText("Volume: " + Math.round(newV.doubleValue() * 100) + "%"));
        volume.disableProperty().bind(sound.selectedProperty().not());

        Label speedText = new Label("Game speed (how fast the in-game clock runs)");
        ToggleGroup speedGroup = new ToggleGroup();
        RadioButton slow = new RadioButton("Slow");
        RadioButton normal = new RadioButton("Normal");
        RadioButton fast = new RadioButton("Fast");
        slow.setToggleGroup(speedGroup);
        normal.setToggleGroup(speedGroup);
        fast.setToggleGroup(speedGroup);
        if (GameSettings.getSpeed() == GameSettings.SLOW) {
            slow.setSelected(true);
        } else if (GameSettings.getSpeed() == GameSettings.FAST) {
            fast.setSelected(true);
        } else {
            normal.setSelected(true);
        }
        HBox speedRow = new HBox(20, slow, normal, fast);
        speedRow.setAlignment(Pos.CENTER_LEFT);

        CheckBox skip = new CheckBox("Skip the opening cutscene when I start a game");
        skip.setSelected(GameSettings.isSkipOpening());

        Label saved = new Label("");
        saved.setId("savedText");

        Button save = ScreenHelper.mainButton("Save");
        save.setOnAction(e -> {
            GameSettings.setSoundOn(sound.isSelected());
            GameSettings.setVolume(volume.getValue());
            if (slow.isSelected()) {
                GameSettings.setSpeed(GameSettings.SLOW);
            } else if (fast.isSelected()) {
                GameSettings.setSpeed(GameSettings.FAST);
            } else {
                GameSettings.setSpeed(GameSettings.NORMAL);
            }
            GameSettings.setSkipOpening(skip.isSelected());
            UserManager.saveSettings();
            saved.setText("Settings saved.");
            SoundManager.play("message_in");
        });
        Button back = ScreenHelper.secondButton("Back");
        back.setOnAction(e -> app.showStart());
        HBox buttons = new HBox(14, save, back);
        buttons.setAlignment(Pos.CENTER);

        VBox card = new VBox(14, sound, volumeText, volume, speedText, speedRow, skip, buttons, saved);
        card.getStyleClass().add("card");
        card.setMaxWidth(480);
        root = ScreenHelper.screen(app, "Settings", card);
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
