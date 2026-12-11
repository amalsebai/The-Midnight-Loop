package midnightloop;

import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

/**
 * The Evidence Board. Shows every CYBER clue found in this level as a card.
 * The player clicks the cards that answer the level's question (a red string connects them
 * in the order they were clicked), picks what happened, and presses "Connect".
 */
public class EvidenceBoard extends VBox {

    private static final double CARD_W = 165;
    private static final double CARD_H = 92;
    private static final double GAP = 14;
    private static final int COLUMNS = 4;

    private final Level level;
    private final String[] requiredClueIds;
    private final int correctAnswer;
    private final Runnable onSolved;
    private boolean solved = false;

    private final ArrayList<String> selected = new ArrayList<>();
    private final ArrayList<Clue> shownClues = new ArrayList<>();
    private final ArrayList<VBox> cards = new ArrayList<>();
    private final ArrayList<String> layoutOrder = new ArrayList<>();   // where each card sits on the board
    private final java.util.Random random = new java.util.Random();

    private final Pane boardPane = new Pane();
    private final Pane stringLayer = new Pane();
    private final ToggleGroup answerGroup = new ToggleGroup();
    private final Label feedback = new Label("");
    private final Label countLabel = new Label("");

    /**
     * Builds the board.
     * @param level the level (gives the clues found and handles time penalties)
     * @param question the question this level's board asks
     * @param requiredClueIds the clues that must be connected
     * @param answers the possible explanations
     * @param correctAnswer index of the right explanation
     * @param onSolved what to run when the board is solved
     */
    public EvidenceBoard(Level level, String question, String[] requiredClueIds,
                         String[] answers, int correctAnswer, Runnable onSolved) {
        this.level = level;
        this.requiredClueIds = requiredClueIds;
        this.correctAnswer = correctAnswer;
        this.onSolved = onSolved;

        setSpacing(10);
        setPadding(new Insets(18));
        setPrefWidth(760);
        setStyle("-fx-background-color: #1b1730; -fx-background-radius: 18;"
                + "-fx-border-color: #8a5cff; -fx-border-width: 2; -fx-border-radius: 18;");

        Label title = new Label(question);
        title.setWrapText(true);
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label help = new Label("Connect ALL the clues in the order you found them, from the first to the last "
                + "(click them one by one), choose what happened, then press Connect.");
        help.setWrapText(true);
        help.setStyle("-fx-text-fill: #b9b3d9; -fx-font-size: 13px;");
        countLabel.setStyle("-fx-text-fill: #8b8fa8; -fx-font-size: 12px;");

        boardPane.setPrefSize(COLUMNS * (CARD_W + GAP), 2 * (CARD_H + GAP));
        boardPane.setStyle("-fx-background-color: #2b2233; -fx-background-radius: 10;");
        stringLayer.setMouseTransparent(true);

        VBox answerBox = new VBox(6);
        Label answerTitle = new Label("What happened?");
        answerTitle.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        answerBox.getChildren().add(answerTitle);
        for (int i = 0; i < answers.length; i++) {
            RadioButton option = new RadioButton(answers[i]);
            option.setToggleGroup(answerGroup);
            option.setUserData(i);
            option.setWrapText(true);
            option.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");
            answerBox.getChildren().add(option);
        }

        Button clear = new Button("Clear string");
        clear.setStyle("-fx-background-color: transparent; -fx-text-fill: #b9b3d9; -fx-border-color: #b9b3d9;"
                + "-fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
        clear.setOnAction(e -> {
            selected.clear();
            redraw();
        });
        Button connect = new Button("Connect");
        connect.setStyle("-fx-background-color: #8a5cff; -fx-text-fill: white; -fx-font-size: 15px;"
                + "-fx-font-weight: bold; -fx-background-radius: 14; -fx-padding: 7 26 7 26; -fx-cursor: hand;");
        connect.setOnAction(e -> check());
        javafx.scene.layout.HBox buttons = new javafx.scene.layout.HBox(10, clear, connect);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        feedback.setWrapText(true);
        feedback.setStyle("-fx-text-fill: #f3d36b; -fx-font-size: 13px;");

        getChildren().addAll(title, help, countLabel, boardPane, answerBox, buttons, feedback);
        refresh();
    }

    /** Rebuilds the cards from the clues found so far. Called whenever the board is opened. */
    public void refresh() {
        shownClues.clear();
        cards.clear();
        boardPane.getChildren().clear();
        boardPane.getChildren().add(stringLayer);

        // each new clue goes to a RANDOM spot on the board, so the cards are mixed up
        // and the player has to work out the order of events themselves
        ArrayList<Clue> found = level.getFoundClues();
        for (int i = 0; i < found.size(); i++) {
            String id = found.get(i).getId();
            if (found.get(i).getType() == Clue.Type.CYBER && isRequired(id) && !layoutOrder.contains(id)) {
                layoutOrder.add(random.nextInt(layoutOrder.size() + 1), id);
            }
        }
        // never show them already in the right order
        if (layoutOrder.size() >= 2 && isInStoryOrder(layoutOrder)) {
            String first = layoutOrder.get(0);
            layoutOrder.set(0, layoutOrder.get(layoutOrder.size() - 1));
            layoutOrder.set(layoutOrder.size() - 1, first);
        }
        for (int k = 0; k < layoutOrder.size(); k++) {
            for (int i = 0; i < found.size(); i++) {
                if (found.get(i).getId().equals(layoutOrder.get(k))) {
                    shownClues.add(found.get(i));
                }
            }
        }
        for (int i = 0; i < shownClues.size(); i++) {
            VBox card = makeCard(shownClues.get(i));
            card.setLayoutX(GAP / 2 + (i % COLUMNS) * (CARD_W + GAP));
            card.setLayoutY(GAP / 2 + (i / COLUMNS) * (CARD_H + GAP));
            cards.add(card);
            boardPane.getChildren().add(card);
        }
        int rows = Math.max(1, (shownClues.size() + COLUMNS - 1) / COLUMNS);
        boardPane.setPrefHeight(rows * (CARD_H + GAP));

        if (shownClues.isEmpty()) {
            Label empty = new Label("No clues yet. Talk to Lana on the phone and check the laptop.");
            empty.setStyle("-fx-text-fill: #8b8fa8; -fx-font-size: 13px;");
            empty.setLayoutX(14);
            empty.setLayoutY(14);
            boardPane.getChildren().add(empty);
        }
        countLabel.setText("Clues found: " + shownClues.size() + " of " + requiredClueIds.length);
        if (solved) {
            Feedback.success(feedback, "Solved! Open the laptop to help Lana.");
        }
        redraw();
    }

    /**
     * Makes one clue card (looks like a note pinned to the board).
     * @param clue the clue
     * @return the card
     */
    private VBox makeCard(Clue clue) {
        Label t = new Label(clue.getTitle());
        t.setWrapText(true);
        t.setStyle("-fx-text-fill: #1b1730; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label d = new Label(clue.getText());
        d.setWrapText(true);
        d.setStyle("-fx-text-fill: #3a3550; -fx-font-size: 10px;");
        VBox card = new VBox(3, t, d);
        card.setPadding(new Insets(7));
        card.setPrefSize(CARD_W, CARD_H);
        card.setMaxSize(CARD_W, CARD_H);
        card.setStyle(cardStyle(false));
        card.setOnMouseClicked(e -> toggle(clue.getId()));
        return card;
    }

    /**
     * Returns the card style.
     * @param picked true if the card is selected
     * @return CSS text
     */
    private String cardStyle(boolean picked) {
        String border;
        if (picked) {
            border = "#ff4d6d";
        } else {
            border = "#d9d2b8";
        }
        return "-fx-background-color: #f3ecd2; -fx-background-radius: 4; -fx-border-color: " + border
                + "; -fx-border-width: 3; -fx-border-radius: 4; -fx-cursor: hand;";
    }

    /**
     * Selects or unselects a clue.
     * @param clueId the clue clicked
     */
    private void toggle(String clueId) {
        if (solved) {
            return;
        }
        if (selected.contains(clueId)) {
            selected.remove(clueId);
        } else {
            selected.add(clueId);
            SoundManager.play("message_out", 0.4);
        }
        Feedback.clear(feedback);
        redraw();
    }

    /** Redraws card borders and the red string between selected cards. */
    private void redraw() {
        for (int i = 0; i < cards.size(); i++) {
            boolean picked = selected.contains(shownClues.get(i).getId());
            cards.get(i).setStyle(cardStyle(picked));
        }
        stringLayer.getChildren().clear();
        for (int i = 1; i < selected.size(); i++) {
            int a = indexOfShown(selected.get(i - 1));
            int b = indexOfShown(selected.get(i));
            if (a >= 0 && b >= 0) {
                Line string = new Line(centerX(a), centerY(a), centerX(b), centerY(b));
                string.setStroke(Color.web("#d63a4a"));
                string.setStrokeWidth(3);
                stringLayer.getChildren().add(string);
            }
        }
        // the string must be drawn on top of the cards
        stringLayer.toFront();
    }

    /**
     * Finds where a clue is in the shown list.
     * @param clueId the clue id
     * @return its index, or -1
     */
    private int indexOfShown(String clueId) {
        for (int i = 0; i < shownClues.size(); i++) {
            if (shownClues.get(i).getId().equals(clueId)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * @param index card index
     * @return x of the card's center
     */
    private double centerX(int index) {
        return GAP / 2 + (index % COLUMNS) * (CARD_W + GAP) + CARD_W / 2;
    }

    /**
     * @param index card index
     * @return y of the card's center
     */
    private double centerY(int index) {
        return GAP / 2 + (index / COLUMNS) * (CARD_H + GAP) + CARD_H / 2;
    }

    /**
     * Checks if a clue belongs on this board.
     * @param id the clue id
     * @return true if it is one of the required clues
     */
    private boolean isRequired(String id) {
        for (int i = 0; i < requiredClueIds.length; i++) {
            if (requiredClueIds[i].equals(id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a list of clue ids is in the same order as the story.
     * @param ids the clue ids
     * @return true if they are in story order
     */
    private boolean isInStoryOrder(ArrayList<String> ids) {
        int last = -1;
        for (int k = 0; k < ids.size(); k++) {
            int pos = -1;
            for (int i = 0; i < requiredClueIds.length; i++) {
                if (requiredClueIds[i].equals(ids.get(k))) {
                    pos = i;
                }
            }
            if (pos < last) {
                return false;
            }
            last = pos;
        }
        return true;
    }

    /** Checks the player's answer when they press Connect. */
    private void check() {
        if (solved) {
            return;
        }
        if (answerGroup.getSelectedToggle() == null) {
            Feedback.error(feedback, "Choose what happened first.");
            return;
        }
        // 1) has the player found every clue yet?
        int notFound = 0;
        for (int i = 0; i < requiredClueIds.length; i++) {
            if (!level.hasClue(requiredClueIds[i])) {
                notFound = notFound + 1;
            }
        }
        if (notFound > 0) {
            Feedback.error(feedback, "You haven't found every clue yet (" + notFound + " still missing). "
                    + "Keep talking to Lana and check everything on the laptop.");
            return;
        }
        // 2) is every clue on the string?
        int missing = 0;
        for (int i = 0; i < requiredClueIds.length; i++) {
            if (!selected.contains(requiredClueIds[i])) {
                missing = missing + 1;
            }
        }
        int picked = (Integer) answerGroup.getSelectedToggle().getUserData();
        if (picked != correctAnswer) {
            Feedback.error(feedback, "That doesn't explain it. Look at the clues again. (+5 min)");
            level.addPenalty(5);
            return;
        }
        if (missing > 0) {
            Feedback.error(feedback, "You're on the right track, but " + missing
                    + " clue(s) are not on the string. Connect all of them. (+5 min)");
            level.addPenalty(5);
            return;
        }
        // 3) are they connected in the order the player found them?
        boolean inOrder = true;
        for (int i = 0; i < requiredClueIds.length; i++) {
            if (!selected.get(i).equals(requiredClueIds[i])) {
                inOrder = false;
            }
        }
        if (!inOrder) {
            Feedback.error(feedback, "All the right clues, but not in the order you found them. "
                    + "Press Clear string and connect them from the first clue you found to the last.");
            return;
        }
        solved = true;
        Feedback.success(feedback, "That's it. Now you know how they got in.");
        SoundManager.play("message_in");
        onSolved.run();
    }

    /** @return true once the board is solved */
    public boolean isSolved() {
        return solved;
    }
}
