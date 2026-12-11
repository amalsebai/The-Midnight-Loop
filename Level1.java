package midnightloop;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Level 1 - "Someone's reading her messages" (Phishing), 8:00 - 9:00 PM.
 *
 * Story path the player discovers:
 *   creepy story reply -> she only told you in DMs -> someone is reading her DMs
 *   -> "new login from unknown device" alert -> she uses one password for everything
 *   -> she logged in through a scholarship email this morning -> the email is fake (laptop)
 *   -> Evidence Board -> Inbox Inspector mini-game -> success.
 */
public class Level1 extends Level {

    // ---------- CYBER clues (how) ----------
    private final Clue storyReply = new Clue("STORY_REPLY", "Creepy story reply",
            "A stranger knew Lana was at Moonbean. She only said it to you in a private message.", Clue.Type.CYBER);
    private final Clue loginAlert = new Clue("LOGIN_ALERT", "Unknown login",
            "Her phone warned: \"New login from unknown device, 11:14 AM.\" She swiped it away.", Clue.Type.CYBER);
    private final Clue passwordReuse = new Clue("PASSWORD_REUSE", "One password for everything",
            "Lana uses the same password for all her accounts.", Clue.Type.CYBER);
    private final Clue scholarshipEmail = new Clue("SCHOLARSHIP_EMAIL", "The scholarship email",
            "This morning an email said she WON. She logged in through its link right away.", Clue.Type.CYBER);
    private final Clue fakeSender = new Clue("FAKE_SENDER", "Fake sender",
            "uni-verlfy.com: \"verlfy\" with an L. Real university emails end in .edu.sa.", Clue.Type.CYBER);
    private final Clue fakeLink = new Clue("FAKE_LINK", "Fake login page",
            "The link really goes to uni-portal-login.xyz, not the university website.", Clue.Type.CYBER);
    private final Clue tooEarly = new Clue("TOO_EARLY", "Results aren't out",
            "The university announces results on Friday. Today is Wednesday.", Clue.Type.CYBER);
    private final Clue rushing = new Clue("RUSHING", "Rushing + typos",
            "\"Congradulations\", \"univercity\", \"Confirm within 2 hours!\"", Clue.Type.CYBER);

    // ---------- KILLER clues (who) - these carry to the next levels ----------
    private final Clue onlyThree = new Clue("ONLY_THREE", "Only 3 people knew",
            "Lana only told Dana, Noor and Rania she applied. The fake email knew before results were out.",
            Clue.Type.KILLER);
    private final Clue danaText = new Clue("DANA_TEXT", "Dana's message",
            "Dana to Lana: \"You'll regret dropping me like this.\"", Clue.Type.KILLER);
    private final Clue raniaCheck = new Clue("RANIA_HEART_1", "Rania checks in",
            "Rania texted you: \"is Lana ok? she seemed stressed today \uD83D\uDC9B\"", Clue.Type.KILLER);

    /**
     * Creates Level 1.
     * @param playerName the player's name
     * @param onLevelWon run when the player presses "Next level"
     * @param onBackToMap run when the player goes back to the map
     */
    public Level1(String playerName, Runnable onLevelWon, Runnable onBackToMap) {
        super(1, 20, playerName, onLevelWon, onBackToMap);
    }

    // =====================================================================
    //  TEXTS
    // =====================================================================

    /**
     * Real-time length of this level. At Normal speed: 60 game minutes: 3.5 min -> 4.5 min (+1 real minute).
     * @return the time factor
     */
    @Override
    protected double getTimeFactor() {
        return 9.0 / 7.0;
    }

    /** @return intro lines */
    @Override
    protected String[] getIntroText() {
        return new String[]{
            "The same text from Lana. Last night, someone knew exactly where she was.",
            "Find out how they knew."
        };
    }

    /** @return {tip card, cliffhanger} */
    @Override
    protected String[] getSuccessText() {
        return new String[]{
            "Check the sender and hover over links before you click. Real organizations never rush you "
                + "or ask for your password by email. Use a different password for every account.",
            "8:59 PM. Her messages are safe\u2026 but they still see everything she does."
        };
    }

    // =====================================================================
    //  THE CHAT (the story)
    // =====================================================================

    /** Builds every chat node of Level 1 and starts the chat. */
    @Override
    protected void buildChat() {
        // 8:00 PM - same text as the opening
        chat.addNode(new ChatNode("start")
                .lana("heading to moonbean to study \u2615")
                .choice("Please be careful tonight", "careful")
                .choice("Have fun studying!", "fun"));

        // both first replies lead to the creepy story reply
        chat.addNode(creepy(new ChatNode("careful").lana("lol ok mom \uD83D\uDE02 why")));
        chat.addNode(creepy(new ChatNode("fun").lana("thanks!! exam tomorrow \uD83D\uDE2D")));

        chat.addNode(new ChatNode("onlyYou")
                .lana("no!! only you, in DMs")
                .lana("so how does a random account know??")
                .system("(Someone else can read her private messages. How?)")
                .choice("Does anyone else use your phone or accounts?", "noOne")
                .choice("Has anything weird happened with your accounts lately?", "alert"));

        chat.addNode(new ChatNode("guess")
                .lana("they guessed the exact caf\u00E9? \uD83D\uDC80")
                .choice("Did you tell anyone else where you are?", "onlyYou")
                .choice("Has anything weird happened with your accounts lately?", "alert"));

        chat.addNode(new ChatNode("noOne")
                .lana("no?? just me")
                .choice("Has anything weird happened with your accounts lately?", "alert")
                .choice("Never mind", "nvm", 5));

        chat.addNode(new ChatNode("nvm")
                .lana("ok you're being weird today \uD83D\uDE02")
                .choice("Has anything weird happened with your accounts lately?", "alert"));

        // the bridge: someone else logged in
        chat.addNode(new ChatNode("alert")
                .lana("omg actually yes")
                .lana("this morning my phone said \"new login from unknown device\" at 11:14 AM")
                .system("Lana sent a screenshot.")
                .lana("I thought it was a bug so I swiped it away")
                .gives(loginAlert)
                .choice("Did you change your password after that?", "noChange")
                .choice("Do you use the same password for everything?", "reuse")
                .choice("Probably a bug, don't worry", "bug", 5));

        chat.addNode(new ChatNode("bug")
                .lana("yeah probably lol")
                .system("(Someone logged into her account. That's not a bug.)")
                .choice("Did you change your password after that?", "noChange")
                .choice("Do you use the same password for everything?", "reuse"));

        chat.addNode(new ChatNode("noChange")
                .lana("no \uD83D\uDE05 should I??")
                .choice("Do you use the same password for everything?", "reuse"));

        chat.addNode(new ChatNode("reuse")
                .lana("...maybe")
                .lana("it's easier to remember \uD83D\uDE2D why")
                .gives(passwordReuse)
                .choice("Did you log in anywhere new in the last few days?", "portal")
                .choice("That's fine, don't worry", "fine", 5));

        chat.addNode(new ChatNode("fine")
                .lana("ok good lol")
                .system("(One stolen password would open all her accounts.)")
                .choice("Did you log in anywhere new in the last few days?", "portal"));

        // where she typed it
        chat.addNode(new ChatNode("portal")
                .lana("just the scholarship portal this morning!")
                .lana("they emailed me saying I WON \uD83D\uDE2D\uD83D\uDE2D")
                .lana("it said confirm within 2 hours so I logged in right away")
                .gives(scholarshipEmail)
                .choice("Can you forward me that email?", "forward")
                .choice("Congrats!!", "congrats", 5));

        chat.addNode(new ChatNode("congrats")
                .lana("THANK YOU \uD83D\uDE2D still can't believe it")
                .choice("Can you forward me that email?", "forward"));

        chat.addNode(new ChatNode("forward")
                .lana("sure, sending it now")
                .system("Lana forwarded the email. Open it on your laptop (press 2).")
                .choice("Who knew you applied for the scholarship? The email knew about it.", "who"));

        // who could have sent it (Case File)
        chat.addNode(new ChatNode("who")
                .lana("only Dana, Noor and Rania")
                .lana("results aren't even out yet so I didn't tell anyone else")
                .gives(onlyThree)
                .choice("Is Dana still upset with you?", "dana")
                .choice("I'll check the email, give me a sec", "wait"));

        chat.addNode(new ChatNode("dana")
                .lana("ugh yes. she sent me this earlier")
                .lana("\"You'll regret dropping me like this.\"")
                .lana("she's just angry... right?")
                .gives(danaText)
                .choice("I'll check the email, give me a sec", "wait"));

        chat.addNode(new ChatNode("wait")
                .lana("ok lmk \uD83D\uDC40")
                .rania("is Lana ok? she seemed stressed today \uD83D\uDC9B")
                .gives(raniaCheck));

        chat.start("start");
    }

    /**
     * Adds the creepy story-reply messages and their choices to a node.
     * @param node the node to fill
     * @return the same node
     */
    private ChatNode creepy(ChatNode node) {
        return node
                .lana("wait")
                .lana("ok this is creepy")
                .lana("a random account just replied to my story: \"enjoy moonbean tonight \uD83D\uDE09\"")
                .lana("I never posted where I am. I only told YOU")
                .gives(storyReply)
                .choice("Did you tell anyone else where you are?", "onlyYou")
                .choice("Maybe it was a lucky guess", "guess", 5)
                .choice("Has anything weird happened with your accounts lately?", "alert");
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

        if (!hasClue("SCHOLARSHIP_EMAIL")) {
            Label nothing = new Label("Nothing to check yet.\nTalk to Lana first (press 1) and find out what's going on.");
            nothing.setStyle("-fx-text-fill: #444; -fx-font-size: 15px;");
            box.getChildren().add(nothing);
            return box;
        }

        // ----- the forwarded email -----
        Label section1 = sectionTitle("Email forwarded by Lana");

        Label from = new Label("From:  scholarships@uni-verlfy.com");
        from.setStyle(clickable("#222"));
        from.setOnMouseClicked(e -> {
            findClue(fakeSender);
            feedback.setText("\"verlfy\"... that's an L, not an i. And it doesn't end in .edu.sa.");
        });

        Label subject = new Label("Congradulations!! You have been selected for the Global Excellence Scholarship");
        subject.setWrapText(true);
        subject.setStyle("-fx-text-fill: #111; -fx-font-size: 17px; -fx-font-weight: bold;");

        Label body = new Label("Dear student, you have been selected by the univercity. "
                + "You MUST confirm within 2 hours or your place will be given to another student.");
        body.setWrapText(true);
        body.setStyle(clickable("#333"));
        body.setOnMouseClicked(e -> {
            findClue(rushing);
            feedback.setText("Spelling mistakes and a 2-hour deadline. They wanted her to panic and not think.");
        });

        Label status = new Label("Hover over a link to see where it really goes.");
        status.setStyle("-fx-text-fill: #777; -fx-font-size: 12px; -fx-background-color: #dfe2ec; -fx-padding: 4 8 4 8;");

        Label link = new Label("Confirm my scholarship \u2192");
        link.setStyle("-fx-text-fill: #2c5bd8; -fx-underline: true; -fx-font-size: 15px; -fx-cursor: hand;");
        link.setOnMouseEntered(e -> {
            status.setText("http://uni-portal-login.xyz/confirm");
            findClue(fakeLink);
            feedback.setText("The link goes to uni-portal-login.xyz. That's not the university's website!");
        });
        link.setOnMouseExited(e -> status.setText("Hover over a link to see where it really goes."));

        VBox mail = new VBox(8, from, subject, body, link);
        mail.setPadding(new Insets(14));
        mail.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #d5d8e4; -fx-border-radius: 10;");

        // ----- search -----
        Label section2 = sectionTitle("Search");
        Button search = new Button("\uD83D\uDD0D  university scholarship results 2026");
        search.setStyle("-fx-background-color: white; -fx-text-fill: #222; -fx-font-size: 14px;"
                + "-fx-border-color: #b9bdd0; -fx-border-radius: 18; -fx-background-radius: 18;"
                + "-fx-padding: 7 16 7 16; -fx-cursor: hand;");
        Label result = new Label("");
        result.setWrapText(true);
        result.setStyle("-fx-text-fill: #222; -fx-font-size: 14px;");
        if (hasClue("TOO_EARLY")) {
            result.setText("university.edu.sa \u2014 \"Scholarship results will be announced on Friday.\" (Today is Wednesday.)");
        }
        search.setOnAction(e -> {
            result.setText("university.edu.sa \u2014 \"Scholarship results will be announced on Friday.\" (Today is Wednesday.)");
            findClue(tooEarly);
            feedback.setText("Results aren't even out yet. So who sent her that email?");
        });

        box.getChildren().addAll(section1, mail, status, feedback, section2, search, result);

        // ----- mini-game button once the board is solved -----
        if (board.isSolved() && !hasClue("RANIA_HEART_1")) {
            Label phoneHint = new Label("Lana is still texting you. Finish the chat first (press 1).");
            phoneHint.setWrapText(true);
            phoneHint.setStyle("-fx-text-fill: #b3261e; -fx-font-size: 13px; -fx-font-weight: bold;");
            box.getChildren().add(phoneHint);
        } else if (board.isSolved()) {
            Button help = mainButton("Help Lana lock them out");
            help.setOnAction(e -> openMiniGame());
            box.getChildren().add(help);
        } else {
            Label hint = new Label("When you think you know how they got in, open the Evidence Board (press 3).");
            hint.setWrapText(true);
            hint.setStyle("-fx-text-fill: #666; -fx-font-size: 13px; -fx-font-style: italic;");
            box.getChildren().add(hint);
        }
        return box;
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

    /**
     * Style for text the player can click to inspect.
     * @param color text color
     * @return CSS text
     */
    private String clickable(String color) {
        return "-fx-text-fill: " + color + "; -fx-font-size: 14px; -fx-cursor: hand;";
    }

    // =====================================================================
    //  EVIDENCE BOARD AND MINI-GAME
    // =====================================================================

    /** @return Level 1's Evidence Board */
    @Override
    protected EvidenceBoard createBoard() {
        String[] required = {"STORY_REPLY", "LOGIN_ALERT", "PASSWORD_REUSE", "SCHOLARSHIP_EMAIL",
            "FAKE_SENDER", "RUSHING", "FAKE_LINK", "TOO_EARLY"};
        String[] answers = {
            "Someone stole her phone",
            "She typed her password into a fake website, and that one password opens all her accounts",
            "Someone guessed her password",
            "A friend told someone her plans"
        };
        return new EvidenceBoard(this, "How are they reading her private messages?", required, answers, 1,
                () -> toast("Mini-game unlocked on the laptop (press 2)"));
    }

    /**
     * @param onWin run when won
     * @param onLose run when lost
     * @return the Inbox Inspector mini-game
     */
    @Override
    protected MiniGame createMiniGame(Runnable onWin, Runnable onLose) {
        return new InboxInspector(onWin, onLose);
    }
}
