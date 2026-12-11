package midnightloop;

import java.util.ArrayList;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Level 1 mini-game.
 * Part 1: Lana forwards 8 emails. Mark each one Real or Phishing in 90 seconds (6 or more correct to pass).
 *         Hovering the link shows where it really goes, like a browser's status bar.
 * Part 2: Tell Lana the 3 steps to lock the attacker out, in the right order.
 */
public class InboxInspector implements MiniGame {

    private static final int TIME_LIMIT = 90;
    private static final int NEEDED_CORRECT = 6;

    /** One email in Lana's inbox. */
    private static class Email {
        String from;
        String subject;
        String body;
        String linkText;  // what the link says (empty = no link)
        String realUrl;   // where the link really goes
        boolean phishing;
        String reason;    // shown after answering

        /**
         * Creates an email.
         * @param from sender address
         * @param subject subject line
         * @param body short body
         * @param linkText link text, or "" for none
         * @param realUrl where the link really goes
         * @param phishing true if it is a phishing email
         * @param reason why it is real or fake
         */
        Email(String from, String subject, String body, String linkText, String realUrl,
              boolean phishing, String reason) {
            this.from = from;
            this.subject = subject;
            this.body = body;
            this.linkText = linkText;
            this.realUrl = realUrl;
            this.phishing = phishing;
            this.reason = reason;
        }
    }

    private final Runnable onWin;
    private final Runnable onLose;
    private final ArrayList<Email> emails = new ArrayList<>();
    private int current = 0;
    private int correct = 0;
    private int secondsLeft = TIME_LIMIT;
    private int stepsDone = 0;
    private boolean won = false;
    private boolean lost = false;
    private Timeline timer;

    private final VBox view = new VBox(12);
    private Label topLabel;

    /**
     * Creates the mini-game.
     * @param onWin runs when the player wins
     * @param onLose runs when the player loses
     */
    public InboxInspector(Runnable onWin, Runnable onLose) {
        this.onWin = onWin;
        this.onLose = onLose;
        view.setPadding(new Insets(20));
        view.setPrefWidth(640);
        view.setStyle("-fx-background-color: #f4f5fa; -fx-background-radius: 14;");
        fillEmails();
    }

    /** Fills the inbox with the 8 emails (4 real, 4 phishing). */
    private void fillEmails() {
        emails.add(new Email("scholarships@uni-verlfy.com", "Congradulations!! Confirm your scholarship",
                "You have been selected! Confirm within 2 hours or lose your place.",
                "Confirm now", "http://uni-portal-login.xyz/confirm", true,
                "The one that started it: fake sender (verlfy), fake link, rushing you, spelling mistakes."));
        emails.add(new Email("registrar@university.edu.sa", "Final exam timetable - Fall 2026",
                "The final exam timetable is now available on the student portal.",
                "View timetable", "https://portal.university.edu.sa/exams", false,
                "Real university address (.edu.sa) and the link goes to the real portal."));
        emails.add(new Email("security@instagrarn.com", "Your account will be deleted in 24h",
                "We detected unusual activity. Verify your password now to keep your account.",
                "Verify account", "http://instagrarn-verify.com/login", true,
                "\"instagrarn\" uses r+n to look like m. Real apps never ask for your password by email."));
        emails.add(new Email("library@university.edu.sa", "Reminder: book due Thursday",
                "\"Calculus II\" is due on Thursday. You can renew it once online.",
                "", "", false,
                "Real university address and it doesn't ask for anything."));
        emails.add(new Email("it-support@university.edu.sa.mail-check.net", "Mailbox full - log in to keep your email",
                "Your mailbox is 99% full. Log in within 1 hour or new emails will be deleted.",
                "Log in", "http://mail-check.net/uni-login", true,
                "The real domain is the LAST part: mail-check.net, not edu.sa. Plus a 1-hour deadline."));
        emails.add(new Email("noor.studies@gmail.com", "ch 4 notes for tomorrow",
                "hey! here are my notes for chapter 4, good luck on the exam \uD83D\uDCDA",
                "", "", false,
                "A friend from her study group, no link, nothing asked. Real."));
        emails.add(new Email("delivery-update@gmail.com", "Your package is on hold",
                "Pay a 5 SAR fee to release your package today.",
                "Pay fee", "http://parcel-fee-pay.top/pay", true,
                "Delivery companies don't email from gmail or ask for small fees through strange links."));
        emails.add(new Email("rewards@moonbean.cafe", "You have 120 points!",
                "Thanks for visiting Moonbean. Your next drink is on us.",
                "See my rewards", "https://moonbean.cafe/rewards", false,
                "The link matches the sender's website and asks for nothing."));
    }

    /** Starts (or restarts) the mini-game. */
    @Override
    public void start() {
        current = 0;
        correct = 0;
        stepsDone = 0;
        secondsLeft = TIME_LIMIT;
        won = false;
        lost = false;
        if (timer != null) {
            timer.stop();
        }
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> countDown()));
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
        showEmail(null);
    }

    /** Takes one second off the timer. */
    private void countDown() {
        secondsLeft = secondsLeft - 1;
        if (secondsLeft <= 0) {
            finish(false, "Time's up.");
        } else if (topLabel != null && current < emails.size()) {
            topLabel.setText(topText());
        }
    }

    /**
     * Shows the current email.
     * @param lastFeedback text about the previous answer (or null)
     */
    private void showEmail(String lastFeedback) {
        view.getChildren().clear();
        Email email = emails.get(current);

        Label top = new Label(topText());
        topLabel = top;
        top.setStyle("-fx-text-fill: #555a75; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label from = new Label("From:  " + email.from);
        from.setStyle("-fx-text-fill: #222; -fx-font-size: 14px;");
        Label subject = new Label(email.subject);
        subject.setWrapText(true);
        subject.setStyle("-fx-text-fill: #111; -fx-font-size: 18px; -fx-font-weight: bold;");
        Label body = new Label(email.body);
        body.setWrapText(true);
        body.setStyle("-fx-text-fill: #333; -fx-font-size: 14px;");

        // status bar at the bottom that shows the real link on hover (like a browser)
        Label statusBar = new Label("Hover over a link to see where it really goes.");
        statusBar.setStyle("-fx-text-fill: #777; -fx-font-size: 12px; -fx-background-color: #e6e8f0;"
                + "-fx-padding: 4 8 4 8;");

        VBox mail = new VBox(8, from, subject, body);
        if (!email.linkText.isEmpty()) {
            Label link = new Label(email.linkText);
            link.setStyle("-fx-text-fill: #2c5bd8; -fx-underline: true; -fx-font-size: 14px; -fx-cursor: hand;");
            link.setOnMouseEntered(e -> statusBar.setText(email.realUrl));
            link.setOnMouseExited(e -> statusBar.setText("Hover over a link to see where it really goes."));
            mail.getChildren().add(link);
        }
        mail.setPadding(new Insets(14));
        mail.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #dde;"
                + "-fx-border-radius: 10;");

        Button real = new Button("\u2713  Real");
        real.setStyle("-fx-background-color: #2e9e6a; -fx-text-fill: white; -fx-font-size: 15px;"
                + "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 8 24 8 24; -fx-cursor: hand;");
        real.setOnAction(e -> answer(false));
        Button fake = new Button("\u26A0  Phishing");
        fake.setStyle("-fx-background-color: #c9472b; -fx-text-fill: white; -fx-font-size: 15px;"
                + "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 8 24 8 24; -fx-cursor: hand;");
        fake.setOnAction(e -> answer(true));
        HBox buttons = new HBox(14, real, fake);
        buttons.setAlignment(Pos.CENTER);

        view.getChildren().addAll(top, mail, statusBar, buttons);

        if (lastFeedback != null) {
            Label fb = new Label();
            if (lastFeedback.startsWith("Not quite")) {
                Feedback.error(fb, lastFeedback);
            } else {
                Feedback.success(fb, lastFeedback);
            }
            view.getChildren().add(fb);
        }
    }

    /** @return the text for the top bar: email number, score and time left */
    private String topText() {
        return "Lana's inbox  \u2022  Email " + (current + 1) + " of " + emails.size()
                + "  \u2022  Correct: " + correct + "  \u2022  " + secondsLeft + "s";
    }

    /**
     * Checks the player's answer for the current email.
     * @param saidPhishing true if the player pressed Phishing
     */
    private void answer(boolean saidPhishing) {
        Email email = emails.get(current);
        String feedback;
        if (saidPhishing == email.phishing) {
            correct = correct + 1;
            feedback = "Right. " + email.reason;
            SoundManager.play("message_in", 0.4);
        } else {
            feedback = "Not quite. " + email.reason;
        }
        current = current + 1;

        if (current >= emails.size()) {
            if (correct >= NEEDED_CORRECT) {
                timer.stop();
                showSteps("You got " + correct + " of " + emails.size() + " right!", "Your message so far: (nothing yet)");
            } else {
                finish(false, "Only " + correct + " of " + emails.size() + " right. She'll fall for the next one.");
            }
        } else {
            showEmail(feedback);
        }
    }

    /**
     * Part 2: put the 3 steps in the right order.
     * @param message text shown at the top
     * @param progressText text shown under the buttons
     */
    private void showSteps(String message, String progressText) {
        view.getChildren().clear();
        Label top = new Label(message);
        top.setStyle("-fx-text-fill: #2e9e6a; -fx-font-size: 15px; -fx-font-weight: bold;");
        Label ask = new Label("Now text Lana what to do, in the right order. They're still logged in right now.");
        ask.setWrapText(true);
        ask.setStyle("-fx-text-fill: #222; -fx-font-size: 15px;");
        Label progress = new Label(progressText);
        progress.setWrapText(true);
        progress.setStyle("-fx-text-fill: #555; -fx-font-size: 13px;");

        // shown in a mixed-up order on purpose
        String[] shownSteps = {
            "Report the fake email as phishing",
            "Change her password to a NEW one she doesn't use anywhere else",
            "Log out all other devices"
        };
        int[] correctPosition = {2, 0, 1}; // which step number each button is (0 = first)

        VBox stepButtons = new VBox(8);
        for (int i = 0; i < shownSteps.length; i++) {
            Button step = new Button(shownSteps[i]);
            step.setWrapText(true);
            step.setMaxWidth(Double.MAX_VALUE);
            step.setStyle("-fx-background-color: white; -fx-text-fill: #222; -fx-font-size: 14px;"
                    + "-fx-border-color: #8a5cff; -fx-border-radius: 10; -fx-background-radius: 10;"
                    + "-fx-padding: 8 12 8 12; -fx-cursor: hand;");
            int position = correctPosition[i];
            String text = shownSteps[i];
            step.setOnAction(e -> {
                if (position == stepsDone) {
                    stepsDone = stepsDone + 1;
                    step.setDisable(true);
                    step.setText(stepsDone + ". " + text);
                    if (stepsDone == 1) {
                        progress.setText("Your message so far: " + text);
                    } else {
                        progress.setText(progress.getText() + "  \u2192  " + text);
                    }
                    if (stepsDone == shownSteps.length) {
                        finish(true, "Sent. Her account is locked again.");
                    }
                } else {
                    stepsDone = 0;
                    showSteps(message, "Not that one yet. Think: what stops them from getting back in first? Start again.");
                }
            });
            stepButtons.getChildren().add(step);
        }
        view.getChildren().addAll(top, ask, stepButtons, progress);
    }

    /**
     * Ends the mini-game.
     * @param playerWon true if the player won
     * @param message text to show
     */
    private void finish(boolean playerWon, String message) {
        if (won || lost) {
            return;
        }
        if (timer != null) {
            timer.stop();
        }
        if (playerWon) {
            won = true;
            onWin.run();
        } else {
            lost = true;
            view.getChildren().clear();
            Label end = new Label(message);
            end.setStyle("-fx-text-fill: #c9472b; -fx-font-size: 16px; -fx-font-weight: bold;");
            view.getChildren().add(end);
            onLose.run();
        }
    }

    /** @return true if the player won */
    @Override
    public boolean isWon() {
        return won;
    }

    /** @return true if the player lost */
    @Override
    public boolean isLost() {
        return lost;
    }

    /** @return the mini-game screen */
    @Override
    public Node getView() {
        return view;
    }

    /** Pauses the 90-second timer. */
    @Override
    public void pause() {
        if (timer != null) {
            timer.pause();
        }
    }

    /** Resumes the 90-second timer. */
    @Override
    public void resume() {
        if (timer != null && !won && !lost && current < emails.size()) {
            timer.play();
        }
    }
}
