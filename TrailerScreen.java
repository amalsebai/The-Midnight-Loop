package midnightloop;

import java.net.URL;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;

/**
 * Plays the game trailer (Chapter 15-16 Part II: Media, MediaPlayer, MediaView),
 * with play/pause, restart, and a volume slider bound to the player.
 */
public class TrailerScreen {

    private final BorderPane root;
    private MediaPlayer mediaPlayer;

    /**
     * Builds the trailer screen.
     * @param app the main app
     */
    public TrailerScreen(MidnightLoopApp app) {
        VBox content = new VBox(14);
        content.setAlignment(Pos.TOP_CENTER);

        Button back = ScreenHelper.secondButton("Back");

        URL url = getClass().getResource("media/teaser.mp4");
        Media media = null;
        if (url != null) {
            try {
                media = new Media(url.toExternalForm());
            } catch (Exception ex) {
                System.out.println("Trailer can't be played: " + ex.getMessage());
            }
        }
        if (media == null) {
            content.getChildren().addAll(new Label("The trailer can't be played (media/teaser.mp4 missing or not H.264 MP4)."), back);
        } else {
            mediaPlayer = new MediaPlayer(media);
            MediaView mediaView = new MediaView(mediaPlayer);
            mediaView.setFitWidth(900);
            mediaView.setPreserveRatio(true);

            Button play = ScreenHelper.mainButton("||");
            play.setOnAction(e -> {
                if (play.getText().equals(">")) {
                    mediaPlayer.play();
                    play.setText("||");
                } else {
                    mediaPlayer.pause();
                    play.setText(">");
                }
            });
            Button restart = ScreenHelper.secondButton("Restart");
            restart.setOnAction(e -> {
                mediaPlayer.seek(Duration.ZERO);
                mediaPlayer.play();
                play.setText("||");
            });

            Slider volume = new Slider(0, 1, GameSettings.isSoundOn() ? GameSettings.getVolume() : 0);
            volume.setPrefWidth(160);
            mediaPlayer.volumeProperty().bind(volume.valueProperty());
            mediaPlayer.setOnEndOfMedia(() -> play.setText(">"));

            HBox controls = new HBox(14, play, restart, new Label("Volume"), volume, back);
            controls.setAlignment(Pos.CENTER);
            content.getChildren().addAll(mediaView, controls);
            mediaPlayer.play();
        }

        back.setOnAction(e -> {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
            }
            app.showStart();
        });
        root = ScreenHelper.screen(app, "Trailer", content);
        // if the player leaves with the menu instead of Back, stop the video too
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && mediaPlayer != null) {
                mediaPlayer.stop();
            }
        });
    }

    /** @return the screen */
    public Parent getRoot() {
        return root;
    }
}
