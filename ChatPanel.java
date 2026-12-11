package midnightloop;

import java.util.ArrayList;
import java.util.HashMap;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The phone chat with Lana, with reply choices.
 * A level adds ChatNodes, then calls start("firstNodeId").
 * Messages arrive one by one, then the choice buttons appear.
 */
public class ChatPanel extends VBox {

    public static final int LANA = 0;
    public static final int PLAYER = 1;
    public static final int SYSTEM = 2;
    public static final int RANIA = 3;

    private static final double SECONDS_BETWEEN_MESSAGES = 1.2;
    private static final String MEMORY_MARK = "\u21BA "; // \u21BA shown on choices you already know the answer to

    private final Level level;
    private final HashMap<String, ChatNode> nodes = new HashMap<>();
    private String startNodeId;
    private int playId = 0; // changes on reset, so old message timers stop

    private final VBox messages = new VBox(8);
    private final ScrollPane scroll = new ScrollPane(messages);
    private final VBox choiceBox = new VBox(6);
    private final Label status = new Label("online");

    /**
     * Builds the chat screen.
     * @param level the level this chat belongs to (used for clues and time penalties)
     */
    public ChatPanel(Level level) {
        this.level = level;
        setSpacing(0);
        setPrefSize(420, 600);
        setMaxSize(420, 600);
        setStyle("-fx-background-color: #0d0f1c; -fx-background-radius: 24;"
                + "-fx-border-color: #8a5cff; -fx-border-width: 2; -fx-border-radius: 24;");

        // header
        Label name = new Label("Lana \uD83C\uDF19");
        name.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        status.setStyle("-fx-text-fill: #3ddc84; -fx-font-size: 11px;");
        VBox header = new VBox(1, name, status);
        header.setPadding(new Insets(12, 16, 10, 16));
        header.setStyle("-fx-border-color: transparent transparent #22253a transparent;");

        // messages
        messages.setPadding(new Insets(10));
        messages.setStyle("-fx-background-color: #0d0f1c;");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #0d0f1c; -fx-background-color: #0d0f1c;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        messages.heightProperty().addListener((obs, oldH, newH) -> scroll.setVvalue(1.0));

        // choices
        choiceBox.setPadding(new Insets(8, 10, 12, 10));
        choiceBox.setStyle("-fx-background-color: #14162a; -fx-background-radius: 0 0 24 24;");

        getChildren().addAll(header, scroll, choiceBox);
    }

    /**
     * Adds a chat node so choices can point to it.
     * @param node the node
     */
    public void addNode(ChatNode node) {
        nodes.put(node.getId(), node);
    }

    /**
     * Starts the chat from a node.
     * @param nodeId the first node
     */
    public void start(String nodeId) {
        startNodeId = nodeId;
        reset();
    }

    /** Clears the chat and plays it again from the first node (used after a rewind). */
    public void reset() {
        playId = playId + 1;
        messages.getChildren().clear();
        choiceBox.getChildren().clear();
        showNode(startNodeId, playId);
    }

    /**
     * Continues the chat from a node without clearing it (used after a mini-game,
     * so the story goes on in the same conversation).
     * @param nodeId the node to continue from
     */
    public void continueFrom(String nodeId) {
        showNode(nodeId, playId);
    }

    /**
     * Plays a node: its messages one by one, then its clue, then its choices.
     * @param nodeId the node to play
     * @param myPlayId the play id when this started (if it changed, stop)
     */
    private void showNode(String nodeId, int myPlayId) {
        ChatNode node = nodes.get(nodeId);
        if (node == null) {
            System.out.println("Chat node not found: " + nodeId);
            return;
        }
        choiceBox.getChildren().clear();
        status.setText("typing...");
        playLine(node, 0, myPlayId);
    }

    /**
     * Shows message number "index" of a node, then waits and shows the next one.
     * @param node the node
     * @param index which message
     * @param myPlayId stops if the chat was reset
     */
    private void playLine(ChatNode node, int index, int myPlayId) {
        if (myPlayId != playId) {
            return;
        }
        ArrayList<ChatNode.ChatLine> lines = node.getLines();
        if (index >= lines.size()) {
            // all messages shown
            status.setText("online");
            if (node.getClue() != null) {
                level.findClue(node.getClue());
            }
            showChoices(node);
            return;
        }
        ChatNode.ChatLine line = lines.get(index);
        addMessage(line.getSender(), line.getText());

        PauseTransition wait = new PauseTransition(Duration.seconds(SECONDS_BETWEEN_MESSAGES));
        wait.setOnFinished(e -> playLine(node, index + 1, myPlayId));
        wait.play();
    }

    /**
     * Shows the reply buttons of a node.
     * @param node the node
     */
    private void showChoices(ChatNode node) {
        choiceBox.getChildren().clear();
        ArrayList<Choice> choices = node.getChoices();
        for (int i = 0; i < choices.size(); i++) {
            Choice choice = choices.get(i);
            String text = choice.getText();

            // \u21BA = you already found what this question leads to (memory from an earlier loop)
            ChatNode next = nodes.get(choice.getNextNodeId());
            if (next != null && next.getClue() != null && level.hasClue(next.getClue().getId())) {
                text = MEMORY_MARK + text;
            }

            Button button = new Button(text);
            button.setWrapText(true);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setStyle("-fx-background-color: #24264a; -fx-text-fill: white; -fx-font-size: 13px;"
                    + "-fx-background-radius: 12; -fx-border-color: #8a5cff; -fx-border-radius: 12;"
                    + "-fx-padding: 7 10 7 10; -fx-cursor: hand; -fx-alignment: center-left;");
            button.setOnAction(e -> pick(choice));
            choiceBox.getChildren().add(button);
        }
    }

    /**
     * Runs when the player picks a reply.
     * @param choice the picked reply
     */
    private void pick(Choice choice) {
        choiceBox.getChildren().clear();
        addMessage(PLAYER, choice.getText());
        if (choice.getPenaltyMinutes() > 0) {
            level.addPenalty(choice.getPenaltyMinutes());
        }
        int myPlayId = playId;
        PauseTransition wait = new PauseTransition(Duration.seconds(0.8));
        wait.setOnFinished(e -> {
            if (myPlayId == playId) {
                showNode(choice.getNextNodeId(), myPlayId);
            }
        });
        wait.play();
    }

    /**
     * Adds one message bubble.
     * @param sender LANA, PLAYER, SYSTEM or RANIA
     * @param text the message
     */
    private void addMessage(int sender, String text) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(280);
        bubble.setMinHeight(Region.USE_PREF_SIZE);
        HBox row = new HBox(bubble);

        if (sender == PLAYER) {
            bubble.setStyle("-fx-background-color: #6c3cff; -fx-text-fill: white; -fx-font-size: 13px;"
                    + "-fx-padding: 8 12 8 12; -fx-background-radius: 16 16 4 16;");
            row.setAlignment(Pos.CENTER_RIGHT);
            SoundManager.play("message_out", 0.5);
        } else if (sender == LANA) {
            bubble.setStyle("-fx-background-color: #2a2d3e; -fx-text-fill: white; -fx-font-size: 13px;"
                    + "-fx-padding: 8 12 8 12; -fx-background-radius: 16 16 16 4;");
            row.setAlignment(Pos.CENTER_LEFT);
            SoundManager.play("message_in", 0.6);
        } else if (sender == RANIA) {
            bubble.setText("New message from Rania:\n" + text);
            bubble.setStyle("-fx-background-color: #1b1e2e; -fx-text-fill: #f3d36b; -fx-font-size: 12px;"
                    + "-fx-padding: 8 12 8 12; -fx-background-radius: 12; -fx-border-color: #f3d36b;"
                    + "-fx-border-radius: 12;");
            row.setAlignment(Pos.CENTER);
            SoundManager.play("message_in", 0.6);
        } else {
            bubble.setStyle("-fx-text-fill: #8b8fa8; -fx-font-size: 11px; -fx-font-style: italic;");
            row.setAlignment(Pos.CENTER);
        }

        row.setOpacity(0);
        messages.getChildren().add(row);
        FadeTransition fade = new FadeTransition(Duration.millis(250), row);
        fade.setToValue(1.0);
        fade.play();
    }
}
