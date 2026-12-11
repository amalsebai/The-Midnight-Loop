package midnightloop;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * The in-game clock for one level. It counts game minutes from the level's start time
 * (for example 8:00 PM) until its deadline (for example 9:00 PM).
 */
public class GameClock {

    private final int startHour;          // 20 = 8 PM
    private final int lengthMinutes;      // 60 = one game hour
    private final double secondsPerMinute; // real seconds for one game minute
    private int minutesPassed = 0;
    private boolean finished = false;
    private Timeline timeline;
    private Runnable onTick;
    private Runnable onTimeUp;

    /**
     * Creates a clock.
     * @param startHour the hour the level starts, in 24h (20 = 8 PM)
     * @param lengthMinutes how many game minutes the level lasts
     * @param secondsPerMinute how many real seconds one game minute takes
     */
    public GameClock(int startHour, int lengthMinutes, double secondsPerMinute) {
        this.startHour = startHour;
        this.lengthMinutes = lengthMinutes;
        this.secondsPerMinute = secondsPerMinute;
    }

    /**
     * Sets what runs every time the time changes (used to update the clock label).
     * @param onTick the code to run
     */
    public void setOnTick(Runnable onTick) {
        this.onTick = onTick;
    }

    /**
     * Sets what runs when the deadline is reached.
     * @param onTimeUp the code to run
     */
    public void setOnTimeUp(Runnable onTimeUp) {
        this.onTimeUp = onTimeUp;
    }

    /** Starts counting. */
    public void start() {
        if (timeline != null) {
            timeline.stop();
        }
        timeline = new Timeline(new KeyFrame(Duration.seconds(secondsPerMinute), e -> advance(1)));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
        tick();
    }

    /** Pauses the clock. */
    public void pause() {
        if (timeline != null) {
            timeline.pause();
        }
    }

    /** Resumes the clock after a pause. */
    public void resume() {
        if (timeline != null && !finished) {
            timeline.play();
        }
    }

    /** Stops the clock completely. */
    public void stop() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    /** Puts the clock back to the level's start time. */
    public void reset() {
        stop();
        minutesPassed = 0;
        finished = false;
        tick();
    }

    /**
     * Jumps the clock forward (time penalty for a useless choice).
     * @param minutes how many game minutes to add
     */
    public void addMinutes(int minutes) {
        advance(minutes);
    }

    /**
     * Moves time forward and checks the deadline.
     * @param minutes game minutes to add
     */
    private void advance(int minutes) {
        if (finished) {
            return;
        }
        minutesPassed = minutesPassed + minutes;
        if (minutesPassed >= lengthMinutes) {
            minutesPassed = lengthMinutes;
            finished = true;
            stop();
            tick();
            if (onTimeUp != null) {
                onTimeUp.run();
            }
        } else {
            tick();
        }
    }

    /** Runs the onTick code if it is set. */
    private void tick() {
        if (onTick != null) {
            onTick.run();
        }
    }

    /** @return game minutes left before the deadline */
    public int getMinutesLeft() {
        return lengthMinutes - minutesPassed;
    }

    /** @return the time as text, for example "8:05 PM" */
    public String getTimeText() {
        int total = startHour * 60 + minutesPassed;
        int hour24 = (total / 60) % 24;
        int minute = total % 60;
        String amPm;
        if (hour24 >= 12) {
            amPm = "PM";
        } else {
            amPm = "AM";
        }
        int hour12 = hour24 % 12;
        if (hour12 == 0) {
            hour12 = 12;
        }
        return String.format("%d:%02d %s", hour12, minute, amPm);
    }
}
