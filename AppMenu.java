package midnightloop;

import javafx.scene.control.Alert;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCombination;

/**
 * The menu bar at the top of the main screens (Chapter 31: Menus).
 * Shortcuts: the _ letter opens a menu with Alt (Alt+G = Game), and accelerators
 * like Ctrl+P open items directly.
 */
public class AppMenu {

    /**
     * Builds the menu bar.
     * @param app the main app (to switch screens)
     * @return the menu bar
     */
    public static MenuBar create(MidnightLoopApp app) {
        // ----- Game -----
        Menu game = new Menu("_Game");
        MenuItem start = new MenuItem("Start game");
        start.setAccelerator(KeyCombination.keyCombination("Ctrl+N"));
        start.setOnAction(e -> app.startGame());
        MenuItem map = new MenuItem("Levels map");
        map.setAccelerator(KeyCombination.keyCombination("Ctrl+M"));
        map.setOnAction(e -> app.showMap());
        MenuItem scores = new MenuItem("Score history");
        scores.setAccelerator(KeyCombination.keyCombination("Ctrl+H"));
        scores.setOnAction(e -> app.showScores());
        MenuItem home = new MenuItem("Start screen");
        home.setAccelerator(KeyCombination.keyCombination("Ctrl+B"));
        home.setOnAction(e -> app.showStart());
        MenuItem logout = new MenuItem("Log out");
        logout.setOnAction(e -> app.logout());
        MenuItem exit = new MenuItem("Exit");
        exit.setAccelerator(KeyCombination.keyCombination("Ctrl+Q"));
        exit.setOnAction(e -> app.exitGame());
        game.getItems().addAll(start, map, scores, home, new SeparatorMenuItem(), logout, exit);

        // ----- Profile -----
        Menu profile = new Menu("_Profile");
        MenuItem view = new MenuItem("View profile");
        view.setAccelerator(KeyCombination.keyCombination("Ctrl+P"));
        view.setOnAction(e -> app.showProfile());
        MenuItem edit = new MenuItem("Edit profile");
        edit.setAccelerator(KeyCombination.keyCombination("Ctrl+E"));
        edit.setOnAction(e -> app.showEditProfile());
        profile.getItems().addAll(view, edit);

        // ----- Settings -----
        Menu settings = new Menu("_Settings");
        MenuItem open = new MenuItem("Game settings");
        open.setAccelerator(KeyCombination.keyCombination("Ctrl+G"));
        open.setOnAction(e -> app.showSettings());
        CheckMenuItem sound = new CheckMenuItem("Sound on");
        sound.setSelected(GameSettings.isSoundOn());
        sound.setOnAction(e -> {
            GameSettings.setSoundOn(sound.isSelected());
            UserManager.saveSettings();
        });
        settings.getItems().addAll(open, new SeparatorMenuItem(), sound);

        // ----- Help -----
        Menu help = new Menu("_Help");
        MenuItem tutorial = new MenuItem("How to play");
        tutorial.setAccelerator(KeyCombination.keyCombination("F1"));
        tutorial.setOnAction(e -> app.showTutorial());
        MenuItem trailer = new MenuItem("Watch trailer");
        trailer.setAccelerator(KeyCombination.keyCombination("Ctrl+T"));
        trailer.setOnAction(e -> app.showTrailer());
        MenuItem about = new MenuItem("About");
        about.setOnAction(e -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("About");
            info.setHeaderText("The Midnight Loop");
            info.setContentText("A time-loop mystery about staying safe online.\nSE220 Java 2 project.");
            info.showAndWait();
        });
        help.getItems().addAll(tutorial, trailer, new SeparatorMenuItem(), about);

        MenuBar bar = new MenuBar();
        bar.setId("menuBar");
        bar.getMenus().addAll(game, profile, settings, help);
        return bar;
    }
}
