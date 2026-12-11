package midnightloop;

import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Level 3 - "They still know where she is" (Hidden Bluetooth tracker), 10:00 PM - 12:00 AM.
 *
 * Story path the player discovers:
 *   "Unknown tracker found moving with you" -> the player remembers this alert from last night
 *   -> it has been with her for a month, and her phone is clean, so it's something she carries
 *   -> photo of her bag -> laptop: how trackers work, the heavy keychain -> Evidence Board
 *   -> Tracker Scan mini-game -> the keychain was Rania's gift -> Noor is cleared
 *   -> final accusation in the Case File -> the twist -> ending scene.
 */
public class Level3 extends Level {

    // ---------- CYBER clues (how) ----------
    private final Clue trackerAlert = new Clue("TRACKER_ALERT", "Unknown tracker alert",
            "Her phone says: \"Unknown tracker found moving with you.\" Her phone is clean, so it isn't an app.",
            Clue.Type.CYBER);
    private final Clue seenTwice = new Clue("SEEN_TWICE", "She ignored it before",
            "The same alert came up at 6 PM and 9:30 PM. She swiped both away (like last night).", Clue.Type.CYBER);
    private final Clue withHerMonth = new Clue("WITH_HER_MONTH", "With her for a month",
            "The alert says the tracker has been moving with her since last month. Something she carries every day.",
            Clue.Type.CYBER);
    private final Clue bagItems = new Clue("BAG_ITEMS", "What's in her bag",
            "Keys, a keychain, earbuds, a notebook, a wallet and a gift bag from Noor.", Clue.Type.CYBER);
    private final Clue howTrackersWork = new Clue("HOW_TRACKERS_WORK", "How trackers work",
            "A Bluetooth tracker has no GPS. Strangers' phones nearby pick it up and send its location over the "
                + "internet to the owner.", Clue.Type.CYBER);
    private final Clue heavyKeychain = new Clue("HEAVY_KEYCHAIN", "The heavy keychain",
            "Her cute keychain is heavier than it looks and has a seam on the back.", Clue.Type.CYBER);

    // ---------- KILLER clues (who) ----------
    private final Clue noorGift = new Clue("NOOR_GIFT", "Noor's secret gift",
            "Noor gave Lana a gift bag today and said \"don't open it till you get home.\"", Clue.Type.KILLER);
    private final Clue giftCard = new Clue("GIFT_CARD", "The keychain's gift card",
            "Rania gave Lana the keychain last month. The card says: \"Keep it with you always \uD83D\uDC9B\"",
            Clue.Type.KILLER);
    private final Clue noorCleared = new Clue("NOOR_CLEARED", "Noor's scrapbook",
            "Noor's gift is a scrapbook of photos: \"Lana's farewell surprise, don't tell her!!\" "
                + "That's why she was taking photos.", Clue.Type.KILLER);

    // the three clues that prove it was Rania (one heart from each level)
    private static final String[] PROOF = {"RANIA_HEART_1", "LINK_HEART", "GIFT_CARD"};

    /**
     * Creates Level 3.
     * @param playerName the player's name
     * @param onLevelWon run after the twist (goes to the ending scene)
     * @param onBackToMap run when the player goes back to the map
     */
    public Level3(String playerName, Runnable onLevelWon, Runnable onBackToMap) {
        super(3, 22, playerName, onLevelWon, onBackToMap);
    }

    // =====================================================================
    //  TEXTS AND SETTINGS
    // =====================================================================

    /** @return 120: Level 3 runs from 10:00 PM to midnight */
    @Override
    protected int getLevelLengthMinutes() {
        return 120;
    }

    /**
     * Real-time length of this level. At Normal speed: 120 game minutes: 7 min -> 6 min 45 s (15 seconds shorter).
     * @return the time factor
     */
    @Override
    protected double getTimeFactor() {
        return 27.0 / 28.0;
    }

    /** @return intro lines */
    @Override
    protected String[] getIntroText() {
        return new String[]{
            "Her accounts are safe. Her phone is clean. Last night she still never made it home.",
            "Find out how they still find her, and who is doing this."
        };
    }

    /** @return {the twist, what happens next} - shown on the win screen */
    @Override
    protected String[] getSuccessText() {
        return new String[]{
            "She knew about the scholarship before anyone. She was in the study group when the spyware link was "
                + "posted. She gave Lana the keychain with the tracker inside. Every message ended with \uD83D\uDC9B.\n\n"
                + "The scholarship was supposed to be hers.",
            "Lana stays at the caf\u00E9, calls her dad, and reports Rania to campus security with everything you found."
        };
    }

    /** @return the big line on the win screen */
    @Override
    protected String getWinTitle() {
        return "It was Rania.";
    }

    /** @return no heading above the twist text */
    @Override
    protected String getWinHeading() {
        return "";
    }

    /** @return the button that goes to the ending */
    @Override
    protected String getNextButtonText() {
        return "Continue";
    }

    // =====================================================================
    //  THE CHAT (the story)
    // =====================================================================

    /** Builds every chat node of Level 3 and starts the chat. */
    @Override
    protected void buildChat() {
        // 10:00 PM - the alert
        chat.addNode(new ChatNode("start")
                .lana("deleted that app. my phone feels normal again \uD83D\uDE4F")
                .lana("I'm leaving early. gonna take a different way home just in case")
                .lana("wait")
                .lana("my phone just said this")
                .system("Lana sent a screenshot: \"Unknown tracker found moving with you\"")
                .lana("is it the hacker thing again?? my phone is CLEAN")
                .gives(trackerAlert)
                .choice("Don't swipe it away! Last time you ignored it", "memory")
                .choice("It's probably nothing", "nothing", 5)
                .choice("Stay inside the caf\u00E9 for now", "stay"));

        chat.addNode(new ChatNode("nothing")
                .lana("ok...")
                .lana("it just came up again")
                .system("(Last night she ignored this alert too. Then she never made it home.)")
                .choice("Don't swipe it away this time!", "memory"));

        chat.addNode(new ChatNode("stay")
                .lana("ok I'll stay a bit longer")
                .system("(That buys time. But whatever is following her is still with her.)")
                .choice("Has your phone shown that alert before?", "memory"));

        chat.addNode(new ChatNode("memory")
                .lana("how did you know I ignored it??")
                .lana("ok yes... it came up at 6 PM and 9:30 too")
                .lana("I swiped them away \uD83D\uDE2C")
                .gives(seenTwice)
                .choice("Tap the alert. What does it say?", "tap"));

        chat.addNode(new ChatNode("tap")
                .lana("it says an unknown tracker has been moving with me")
                .lana("since... last month??")
                .lana("but my phone is clean, so it's not an app")
                .gives(withHerMonth)
                .system("(Something physical she carries every day.)")
                .choice("What do you carry with you every day?", "carry")
                .choice("Empty your bag on the table and send me a photo", "bag"));

        chat.addNode(new ChatNode("carry")
                .lana("my bag, keys, wallet... the usual")
                .choice("Empty your bag on the table and send me a photo", "bag"));

        chat.addNode(new ChatNode("bag")
                .lana("ok everyone is looking at me now \uD83D\uDE2D")
                .system("Lana sent a photo of her bag. Check it on your laptop (press 2).")
                .lana("keys, keychain, earbuds, notebook, wallet, and the gift bag Noor gave me today")
                .gives(bagItems)
                .choice("Noor gave you a gift today?", "noorGift")
                .choice("Give me a sec, I'm looking", "wait"));

        chat.addNode(new ChatNode("noorGift")
                .lana("yeah she was acting all secretive \uD83D\uDE2C")
                .lana("she said \"don't open it till you get home\"")
                .gives(noorGift)
                .choice("Give me a sec, I'm looking", "wait"));

        chat.addNode(new ChatNode("wait")
                .lana("hurry pls"));

        // ----- after the Tracker Scan mini-game (started with chat.continueFrom("found")) -----
        chat.addNode(new ChatNode("found")
                .lana("IT WAS IN THE KEYCHAIN")
                .lana("there's a tiny round thing inside \uD83D\uDE28")
                .lana("I took the battery out like you said")
                .choice("Where did you get that keychain?", "gift"));

        chat.addNode(new ChatNode("gift")
                .lana("...")
                .lana("Rania gave it to me last month. for good luck abroad")
                .system("Lana sent a photo of the gift card.")
                .lana("\"Keep it with you always \uD83D\uDC9B\"")
                .gives(giftCard)
                .choice("And Noor's gift bag?", "scrapbook"));

        chat.addNode(new ChatNode("scrapbook")
                .lana("I opened it")
                .lana("it's a scrapbook of photos of me... \"Lana's farewell surprise, don't tell her!!\"")
                .lana("that's why she kept taking photos \uD83D\uDE2D")
                .gives(noorCleared)
                .choice("Lana, stay at the caf\u00E9. I think I know who it is.", "accuse"));

        chat.addNode(new ChatNode("accuse")
                .lana("who??")
                .system("Open the Case File (press 4) and name who did this."));

        chat.start("start");
    }

    // =====================================================================
    //  THE LAPTOP
    // =====================================================================

    /** @return the laptop screen (rebuilt each time it opens, so new clues show) */
    @Override
    protected Node createLaptopView() {
        VBox box = new VBox(14);
        box.setPadding(new Insets(18));
        box.setPrefWidth(680);
        box.setStyle("-fx-background-color: #eef0f7; -fx-background-radius: 14;");

        Label feedback = new Label("Click anything that looks suspicious.");
        feedback.setWrapText(true);
        feedback.setStyle("-fx-text-fill: #5b3cc4; -fx-font-size: 13px; -fx-font-weight: bold;");

        if (!hasClue("TRACKER_ALERT")) {
            Label nothing = new Label("Nothing to check yet.\nTalk to Lana first (press 1) and find out what's going on.");
            nothing.setStyle("-fx-text-fill: #444; -fx-font-size: 15px;");
            box.getChildren().add(nothing);
            return box;
        }
        box.getChildren().add(feedback);

        // ----- search -----
        box.getChildren().add(sectionTitle("Search"));
        Button search = new Button("\uD83D\uDD0D  \"unknown tracker found moving with you\"");
        search.setWrapText(true);
        search.setStyle(searchStyle());
        Label result = new Label("");
        result.setWrapText(true);
        result.setStyle("-fx-text-fill: #222; -fx-font-size: 14px;");
        if (hasClue("HOW_TRACKERS_WORK")) {
            result.setText(searchResult());
        }
        search.setOnAction(e -> {
            result.setText(searchResult());
            findClue(howTrackersWork);
            feedback.setText("So it could be hidden in anything she carries, even a gift.");
        });
        box.getChildren().addAll(search, result);

        // ----- photo of her bag -----
        if (hasClue("BAG_ITEMS")) {
            box.getChildren().add(sectionTitle("Photo of Lana's bag (click an item to look closer)"));
            String[] items = {"Keys", "Keychain", "Earbuds", "Notebook", "Wallet", "Noor's gift bag"};
            String[] looks = {
                "Her house keys. Nothing strange.",
                "A cute keychain... it's heavier than it looks, and there's a seam on the back.",
                "Normal earbuds in their case.",
                "Her chapter 4 notes.",
                "Her wallet and student card.",
                "Wrapped with a ribbon. \"Don't open till you get home.\" Suspicious... or just a surprise?"
            };
            HBox itemRow = new HBox(8);
            for (int i = 0; i < items.length; i++) {
                Button item = new Button(items[i]);
                item.setStyle("-fx-background-color: white; -fx-text-fill: #222; -fx-font-size: 13px;"
                        + "-fx-border-color: #b9bdd0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
                int index = i;
                item.setOnAction(e -> {
                    feedback.setText(looks[index]);
                    if (index == 1) {
                        findClue(heavyKeychain);
                    }
                });
                itemRow.getChildren().add(item);
            }
            box.getChildren().add(itemRow);
        }

        // ----- mini-game button once the board is solved -----
        if (miniGame != null && miniGame.isWon()) {
            Label done = new Label("\u2713 Tracker found and switched off.");
            done.setStyle("-fx-text-fill: #2e9e6a; -fx-font-size: 15px; -fx-font-weight: bold;");
            box.getChildren().add(done);
        } else if (board.isSolved()) {
            Button help = mainButton("Help Lana find the tracker");
            help.setOnAction(e -> openMiniGame());
            box.getChildren().add(help);
        } else {
            Label hint = new Label("When you think you know how they find her, open the Evidence Board (press 3).");
            hint.setWrapText(true);
            hint.setStyle("-fx-text-fill: #666; -fx-font-size: 13px; -fx-font-style: italic;");
            box.getChildren().add(hint);
        }
        return box;
    }

    /** @return the search result about unknown tracker alerts */
    private String searchResult() {
        return "Bluetooth trackers can be hidden in bags, keychains or gifts. They have no GPS: phones of "
                + "strangers nearby pick them up and send the location over the internet.\n"
                + "Your phone can make the tracker play a sound so you can find it. "
                + "Don't throw it away: take the battery out and report it.";
    }

    /**
     * Makes a small section heading for the laptop.
     * @param text heading text
     * @return the label
     */
    private Label sectionTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #555a75; -fx-font-size: 13px; -fx-font-weight: bold;");
        return l;
    }

    /** @return the style for search-bar style buttons */
    private String searchStyle() {
        return "-fx-background-color: white; -fx-text-fill: #222; -fx-font-size: 14px;"
                + "-fx-border-color: #b9bdd0; -fx-border-radius: 18; -fx-background-radius: 18;"
                + "-fx-padding: 7 16 7 16; -fx-cursor: hand;";
    }

    // =====================================================================
    //  EVIDENCE BOARD AND MINI-GAME
    // =====================================================================

    /** @return Level 3's Evidence Board */
    @Override
    protected EvidenceBoard createBoard() {
        String[] required = {"TRACKER_ALERT", "SEEN_TWICE", "WITH_HER_MONTH", "BAG_ITEMS",
            "HOW_TRACKERS_WORK", "HEAVY_KEYCHAIN"};
        String[] answers = {
            "Her phone still has spyware on it",
            "A tracker is hidden in something she carries every day",
            "Someone is following her on foot",
            "Her location sharing is turned on"
        };
        return new EvidenceBoard(this, "How do they find her wherever she goes?", required, answers, 1,
                () -> toast("Mini-game unlocked on the laptop (press 2)"));
    }

    /**
     * Level 3's mini-game. Winning it does NOT end the level: the story continues in the chat,
     * then the player has to name the killer.
     * @param onWin not used here (the level is won by the accusation)
     * @param onLose run when lost
     * @return the Tracker Scan mini-game
     */
    @Override
    protected MiniGame createMiniGame(Runnable onWin, Runnable onLose) {
        return new TrackerScan(() -> trackerFound(), onLose);
    }

    /** Runs when the tracker is found: back to the phone, where the story continues. */
    private void trackerFound() {
        toast("Tracker found!");
        closePanel();
        chat.continueFrom("found");
        openPanel("phone");
    }

    // =====================================================================
    //  CASE FILE WITH THE FINAL ACCUSATION
    // =====================================================================

    /** @return the Case File, plus the accusation once the player has the gift card clue */
    @Override
    protected Node createCaseFileView() {
        VBox normal = (VBox) super.createCaseFileView();
        if (!hasClue("GIFT_CARD")) {
            Label later = new Label("Keep investigating. You'll be able to name who did this once you have enough proof.");
            later.setWrapText(true);
            later.setStyle("-fx-text-fill: #b9b3d9; -fx-font-size: 13px; -fx-font-style: italic;");
            normal.getChildren().add(later);
            return normal;
        }

        Label title = new Label("Name who did this");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        ToggleGroup suspectGroup = new ToggleGroup();
        HBox suspects = new HBox(16);
        for (int i = 0; i < CaseFile.SUSPECTS.length; i++) {
            RadioButton r = new RadioButton(CaseFile.SUSPECTS[i]);
            r.setToggleGroup(suspectGroup);
            r.setUserData(CaseFile.SUSPECTS[i]);
            r.setStyle("-fx-text-fill: white; -fx-font-size: 15px;");
            suspects.getChildren().add(r);
        }

        Label proofTitle = new Label("Pick the clues that prove it:");
        proofTitle.setStyle("-fx-text-fill: #f1e6ff; -fx-font-size: 14px;");
        VBox proofBox = new VBox(4);
        ArrayList<Clue> clues = CaseFile.getClues();
        ArrayList<CheckBox> checks = new ArrayList<>();
        for (int i = 0; i < clues.size(); i++) {
            CheckBox c = new CheckBox(clues.get(i).getTitle());
            c.setUserData(clues.get(i).getId());
            c.setStyle("-fx-text-fill: #f1e6ff; -fx-font-size: 13px;");
            checks.add(c);
            proofBox.getChildren().add(c);
        }

        Label result = new Label("");
        result.setWrapText(true);
        result.setStyle("-fx-text-fill: #f3d36b; -fx-font-size: 13px;");

        Button accuse = mainButton("Accuse");
        accuse.setOnAction(e -> {
            if (suspectGroup.getSelectedToggle() == null) {
                Feedback.error(result, "Choose who first.");
                return;
            }
            String who = (String) suspectGroup.getSelectedToggle().getUserData();
            checkAccusation(who, checks, result);
        });

        VBox accuseBox = new VBox(10, title, suspects, proofTitle, proofBox, accuse, result);
        accuseBox.setPadding(new Insets(14, 0, 0, 0));
        accuseBox.setStyle("-fx-border-color: #e05cc0 transparent transparent transparent; -fx-border-width: 1;");
        normal.getChildren().add(accuseBox);
        return normal;
    }

    /**
     * Checks the player's accusation.
     * @param who the suspect picked
     * @param checks the proof checkboxes
     * @param result label for the answer
     */
    private void checkAccusation(String who, ArrayList<CheckBox> checks, Label result) {
        if (who.equals("Dana")) {
            Feedback.error(result, "Dana wasn't in the study group. She couldn't have sent the spyware link. (+10 min)");
            addPenalty(10);
            return;
        }
        if (who.equals("Noor")) {
            Feedback.error(result, "Noor's photos were for a farewell scrapbook. She's the one who loves Lana most. (+10 min)");
            addPenalty(10);
            return;
        }

        // Rania: the player must also show the proof (one heart from each level)
        int ticked = 0;
        for (int j = 0; j < checks.size(); j++) {
            if (checks.get(j).isSelected()) {
                ticked = ticked + 1;
            }
        }
        int found = 0;
        for (int i = 0; i < PROOF.length; i++) {
            for (int j = 0; j < checks.size(); j++) {
                if (checks.get(j).isSelected() && checks.get(j).getUserData().equals(PROOF[i])) {
                    found = found + 1;
                }
            }
        }
        if (found == PROOF.length && ticked == PROOF.length) {
            win();
        } else {
            Feedback.error(result, "You're right about who, but that isn't enough proof. "
                    + "What links her to all three nights? Look for what her messages have in common. (+5 min)");
            addPenalty(5);
        }
    }
}
