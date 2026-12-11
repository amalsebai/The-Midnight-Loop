package midnightloop;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Level 2 - "They can see her screen" (Spyware), 9:00 - 10:00 PM.
 *
 * Story path the player discovers:
 *   someone sends Lana a screenshot of her own screen -> nobody is behind her, and her password
 *   is new, so it's the phone itself -> hot phone, 9% battery -> a recording dot -> she installed
 *   a "Phone Cleaner" app from a study group link and allowed everything -> laptop: battery use,
 *   reviews, permissions -> Evidence Board -> Permission Check mini-game -> success.
 */
public class Level2 extends Level {

    // ---------- CYBER clues (how) ----------
    private final Clue screenPhoto = new Clue("SCREEN_PHOTO", "Screenshot of her screen",
            "An unknown number sent Lana a screenshot of the notes open on her phone right now.", Clue.Type.CYBER);
    private final Clue notShoulder = new Clue("NOT_SHOULDER", "Nobody behind her",
            "Lana is sitting against a wall. Nobody could see her screen. And her password is new.", Clue.Type.CYBER);
    private final Clue phoneWeird = new Clue("PHONE_WEIRD", "Hot phone, 9% battery",
            "Her phone is hot and the battery dropped to 9% in one hour.", Clue.Type.CYBER);
    private final Clue recordDot = new Clue("RECORD_DOT", "Recording dot",
            "A tiny dot is always in the corner of her screen.", Clue.Type.CYBER);
    private final Clue cleanerApp = new Clue("CLEANER_APP", "Phone Cleaner app",
            "She installed \"Phone Cleaner\" from a study group link and pressed Allow on everything.", Clue.Type.CYBER);
    private final Clue dataHog = new Clue("DATA_HOG", "Battery and data use",
            "Phone Cleaner used 68% of her battery and 1.2 GB of data today. It's sending something somewhere.",
            Clue.Type.CYBER);
    private final Clue badReviews = new Clue("BAD_REVIEWS", "1-star reviews",
            "\"This app is spying on people!!\" \"It recorded my screen and sent it somewhere.\"", Clue.Type.CYBER);
    private final Clue permissions = new Clue("PERMISSIONS", "Too many permissions",
            "A cleaner app asks for screen recording, accessibility and your messages. Why?", Clue.Type.CYBER);
    private final Clue dotMeaning = new Clue("DOT_MEANING", "What the dot means",
            "A dot in the corner of the screen means an app is using the camera, the microphone or recording the screen.",
            Clue.Type.CYBER);

    // ---------- KILLER clues (who) ----------
    private final Clue linkHeart = new Clue("LINK_HEART", "The deleted link",
            "Whoever posted Phone Cleaner in the study group deleted it. The preview still says: "
                + "\"this fixed my phone sm \uD83D\uDC9B\"", Clue.Type.KILLER);
    private final Clue notDana = new Clue("NOT_DANA", "Dana isn't in the group",
            "The study group is Lana, Noor, Rania and two girls from class. Dana left it. She couldn't have sent the link.",
            Clue.Type.KILLER);
    private final Clue noorPhotos = new Clue("NOOR_PHOTOS", "Noor taking photos",
            "Noor is at the caf\u00E9 too and keeps taking photos of Lana, then hiding her phone.", Clue.Type.KILLER);

    /**
     * Creates Level 2.
     * @param playerName the player's name
     * @param onLevelWon run when the player presses "Next level"
     * @param onBackToMap run when the player goes back to the map
     */
    public Level2(String playerName, Runnable onLevelWon, Runnable onBackToMap) {
        super(2, 21, playerName, onLevelWon, onBackToMap);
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
            "Her messages are safe now. Then, at 9:00 PM, her phone buzzes again.",
            "Find out how they can still see her."
        };
    }

    /** @return {tip card, cliffhanger} */
    @Override
    protected String[] getSuccessText() {
        return new String[]{
            "Check what an app asks for before you press Allow. A simple app should never need to see your screen, "
                + "read your messages or control your phone. Only install apps from the official store and check the reviews.",
            "9:59 PM. Her phone is clean. She leaves the caf\u00E9 and takes a different way home\u2026 "
                + "but they're still waiting for her."
        };
    }

    // =====================================================================
    //  THE CHAT (the story)
    // =====================================================================

    /** Builds every chat node of Level 2 and starts the chat. */
    @Override
    protected void buildChat() {
        // 9:00 PM - she feels safe, then the screenshot arrives
        chat.addNode(new ChatNode("start")
                .lana("I changed my password and logged out everything like you said")
                .lana("I feel so much better, thank you!!")
                .lana("wait")
                .lana("someone just sent me this from an unknown number")
                .system("Lana sent a photo.")
                .lana("it's a screenshot of MY phone. the notes I'm reading RIGHT NOW")
                .lana("with a message: \"working hard? \uD83D\uDCD6\"")
                .gives(screenPhoto)
                .choice("Did you send anyone a screenshot?", "noSend")
                .choice("Is anyone sitting behind you?", "behind")
                .choice("Just ignore it, it's probably spam", "ignore", 5));

        chat.addNode(new ChatNode("ignore")
                .lana("how can I ignore this??")
                .lana("they can see what I'm doing")
                .choice("Did you send anyone a screenshot?", "noSend")
                .choice("Is anyone sitting behind you?", "behind"));

        chat.addNode(new ChatNode("noSend")
                .lana("NO. I didn't even take one")
                .lana("how do they have it??")
                .choice("Is anyone sitting behind you?", "behind")
                .choice("Maybe your account got hacked again?", "again"));

        chat.addNode(new ChatNode("again")
                .lana("I JUST changed my password tho")
                .lana("and this is my screen, not my messages")
                .system("(It's not her account this time. Could someone be looking at her screen?)")
                .choice("Is anyone sitting behind you?", "behind"));

        chat.addNode(new ChatNode("behind")
                .lana("no, I'm sitting against the wall")
                .lana("nobody can see my screen")
                .gives(notShoulder)
                .system("(So it's coming from the phone itself.)")
                .choice("Is your phone acting weird lately?", "weird"));

        // clues from the phone
        chat.addNode(new ChatNode("weird")
                .lana("now that you say it...")
                .lana("it's SO hot and my battery is at 9%??")
                .lana("I charged it before I left")
                .system("Lana sent a battery screenshot. Check it on your laptop (press 2).")
                .gives(phoneWeird)
                .choice("Do you see anything strange on your screen?", "dot")
                .choice("Phones get hot, don't worry", "hot", 5));

        chat.addNode(new ChatNode("hot")
                .lana("ok but 9% in one hour??")
                .choice("Do you see anything strange on your screen?", "dot"));

        chat.addNode(new ChatNode("dot")
                .lana("hmm")
                .lana("there's this tiny dot in the corner")
                .lana("it's always there. I thought it was normal")
                .gives(recordDot)
                .choice("Did you install anything new lately?", "app")
                .choice("That's normal, ignore it", "normalDot", 5));

        chat.addNode(new ChatNode("normalDot")
                .lana("ok...")
                .system("(Is it, though? Search what that dot means on your laptop.)")
                .choice("Did you install anything new lately?", "app"));

        chat.addNode(new ChatNode("app")
                .lana("just a Phone Cleaner app")
                .lana("someone sent it in our study group last week, said it makes your phone faster")
                .lana("it asked for a bunch of permissions and I just pressed allow on everything \uD83D\uDE05")
                .gives(cleanerApp)
                .choice("Can you send me the app's store page?", "send"));

        chat.addNode(new ChatNode("send")
                .lana("sending")
                .system("Lana sent the app's store page. Open it on your laptop (press 2).")
                .choice("Who sent the link in the group?", "who"));

        // who could have sent it (Case File)
        chat.addNode(new ChatNode("who")
                .lana("let me check")
                .lana("it was deleted... but the preview is still there")
                .lana("\"this fixed my phone sm \uD83D\uDC9B\"")
                .gives(linkHeart)
                .choice("Who's in that group?", "group"));

        chat.addNode(new ChatNode("group")
                .lana("me, Noor, Rania and two girls from class")
                .lana("Dana's not in it. she left when we fell out")
                .gives(notDana)
                .choice("Is anything else weird at the caf\u00E9?", "noor")
                .choice("I'll check the app, give me a sec", "wait"));

        chat.addNode(new ChatNode("noor")
                .lana("ok don't think I'm crazy")
                .lana("but Noor is here too and she keeps taking photos of me \uD83D\uDE2C")
                .lana("every time I look up she hides her phone")
                .gives(noorPhotos)
                .choice("I'll check the app, give me a sec", "wait"));

        chat.addNode(new ChatNode("wait")
                .lana("ok hurry \uD83D\uDE2D"));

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

        if (!hasClue("PHONE_WEIRD") && !hasClue("RECORD_DOT")) {
            Label nothing = new Label("Nothing to check yet.\nTalk to Lana first (press 1) and find out what's going on.");
            nothing.setStyle("-fx-text-fill: #444; -fx-font-size: 15px;");
            box.getChildren().add(nothing);
            return box;
        }
        box.getChildren().add(feedback);

        // ----- battery screenshot -----
        if (hasClue("PHONE_WEIRD")) {
            box.getChildren().add(sectionTitle("Lana's battery screenshot  (Settings \u2192 Battery)"));
            VBox battery = new VBox(6);
            battery.setPadding(new Insets(12));
            battery.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
            String[] apps = {"Phone Cleaner", "Instagram", "Notes", "Music"};
            String[] use = {"68%   \u2022   1.2 GB data", "9%", "6%", "4%"};
            for (int i = 0; i < apps.length; i++) {
                Label name = new Label(apps[i]);
                name.setStyle("-fx-text-fill: #222; -fx-font-size: 14px;");
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                Label amount = new Label(use[i]);
                amount.setStyle("-fx-text-fill: #555; -fx-font-size: 14px;");
                HBox row = new HBox(name, spacer, amount);
                row.setAlignment(Pos.CENTER_LEFT);
                if (i == 0) {
                    row.setStyle("-fx-cursor: hand;");
                    row.setOnMouseClicked(e -> {
                        findClue(dataHog);
                        feedback.setText("A \"cleaner\" using 68% of her battery and 1.2 GB of data? It's sending something.");
                    });
                }
                battery.getChildren().add(row);
            }
            box.getChildren().add(battery);
        }

        // ----- search -----
        box.getChildren().add(sectionTitle("Search"));
        Button search = new Button("\uD83D\uDD0D  what does a dot in the corner of my phone screen mean");
        search.setWrapText(true);
        search.setStyle(searchStyle());
        Label result = new Label("");
        result.setWrapText(true);
        result.setStyle("-fx-text-fill: #222; -fx-font-size: 14px;");
        if (hasClue("DOT_MEANING")) {
            result.setText(dotMeaning.getText());
        }
        search.setOnAction(e -> {
            result.setText(dotMeaning.getText());
            findClue(dotMeaning);
            feedback.setText("So something on her phone is recording her screen.");
        });
        box.getChildren().addAll(search, result);

        // ----- app store page -----
        if (hasClue("CLEANER_APP")) {
            box.getChildren().add(sectionTitle("App store page Lana sent"));

            Label appName = new Label("Phone Cleaner \u2013 Speed Booster");
            appName.setStyle("-fx-text-fill: #111; -fx-font-size: 18px; -fx-font-weight: bold;");
            Label info = new Label("by FastTools Ltd   \u2022   \u2605 2.1   \u2022   5K downloads");
            info.setStyle("-fx-text-fill: #555; -fx-font-size: 13px;");

            Label reviews = new Label("\u2605\u2606\u2606\u2606\u2606  \"This app is spying on people!!\"\n"
                    + "\u2605\u2606\u2606\u2606\u2606  \"It recorded my screen and sent it somewhere.\"\n"
                    + "\u2605\u2605\u2605\u2605\u2605  \"best app ever\"");
            reviews.setStyle("-fx-text-fill: #333; -fx-font-size: 13px; -fx-cursor: hand;");
            reviews.setOnMouseClicked(e -> {
                findClue(badReviews);
                feedback.setText("The 1-star reviews all say the same thing: it spies on your screen.");
            });

            Label permsList = new Label("");
            permsList.setStyle("-fx-text-fill: #b3261e; -fx-font-size: 13px;");
            Button perms = new Button("See what this app asks for");
            perms.setStyle(searchStyle());
            if (hasClue("PERMISSIONS")) {
                permsList.setText(permissionText());
            }
            perms.setOnAction(e -> {
                permsList.setText(permissionText());
                findClue(permissions);
                feedback.setText("Why would a cleaning app need to record your screen or read your messages?");
            });

            VBox store = new VBox(8, appName, info, reviews, perms, permsList);
            store.setPadding(new Insets(14));
            store.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
            box.getChildren().add(store);
        }

        // ----- mini-game button once the board is solved -----
        if (board.isSolved() && !hasClue("LINK_HEART")) {
            Label phoneHint = new Label("Ask Lana who sent the link first (press 1).");
            phoneHint.setWrapText(true);
            phoneHint.setStyle("-fx-text-fill: #b3261e; -fx-font-size: 13px; -fx-font-weight: bold;");
            box.getChildren().add(phoneHint);
        } else if (board.isSolved()) {
            Button help = mainButton("Help Lana clean her phone");
            help.setOnAction(e -> openMiniGame());
            box.getChildren().add(help);
        } else {
            Label hint = new Label("When you think you know how they see her screen, open the Evidence Board (press 3).");
            hint.setWrapText(true);
            hint.setStyle("-fx-text-fill: #666; -fx-font-size: 13px; -fx-font-style: italic;");
            box.getChildren().add(hint);
        }
        return box;
    }

    /** @return the list of permissions shown on the app page */
    private String permissionText() {
        return "This app can:\n"
                + "\u2022 Record your screen\n"
                + "\u2022 Use accessibility (see and control everything on your screen)\n"
                + "\u2022 Read your messages\n"
                + "\u2022 Run in the background all the time";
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

    /** @return the style for the search-bar style buttons */
    private String searchStyle() {
        return "-fx-background-color: white; -fx-text-fill: #222; -fx-font-size: 14px;"
                + "-fx-border-color: #b9bdd0; -fx-border-radius: 18; -fx-background-radius: 18;"
                + "-fx-padding: 7 16 7 16; -fx-cursor: hand;";
    }

    // =====================================================================
    //  EVIDENCE BOARD AND MINI-GAME
    // =====================================================================

    /** @return Level 2's Evidence Board */
    @Override
    protected EvidenceBoard createBoard() {
        String[] required = {"SCREEN_PHOTO", "NOT_SHOULDER", "PHONE_WEIRD", "RECORD_DOT", "DOT_MEANING",
            "CLEANER_APP", "DATA_HOG", "BAD_REVIEWS", "PERMISSIONS"};
        String[] answers = {
            "Someone hacked her account again",
            "Someone is sitting behind her, watching her screen",
            "The \"Phone Cleaner\" app is spyware that records her screen",
            "Her phone's camera was hacked"
        };
        return new EvidenceBoard(this, "How can they see everything she does?", required, answers, 2,
                () -> toast("Mini-game unlocked on the laptop (press 2)"));
    }

    /**
     * @param onWin run when won
     * @param onLose run when lost
     * @return the Permission Check mini-game
     */
    @Override
    protected MiniGame createMiniGame(Runnable onWin, Runnable onLose) {
        return new PermissionCheck(onWin, onLose);
    }
}
