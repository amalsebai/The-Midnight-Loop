package midnightloop;

/**
 * The game settings (changed on the Settings screen, saved in settings.txt).
 */
public class GameSettings {

    public static final int SLOW = 0;
    public static final int NORMAL = 1;
    public static final int FAST = 2;

    private static boolean soundOn = true;
    private static double volume = 0.8;
    private static int speed = NORMAL;
    private static boolean skipOpening = false;

    /** @return true if sound is on */
    public static boolean isSoundOn() {
        return soundOn;
    }

    /** @param on true to turn sound on */
    public static void setSoundOn(boolean on) {
        soundOn = on;
        SoundManager.setSoundOn(on);
    }

    /** @return the volume, 0.0 to 1.0 */
    public static double getVolume() {
        return volume;
    }

    /** @param v the volume, 0.0 to 1.0 */
    public static void setVolume(double v) {
        volume = Math.max(0, Math.min(1, v));
        SoundManager.setVolume(volume);
    }

    /** @return SLOW, NORMAL or FAST */
    public static int getSpeed() {
        return speed;
    }

    /** @param s SLOW, NORMAL or FAST */
    public static void setSpeed(int s) {
        speed = s;
    }

    /** @return true if the opening cutscene should be skipped */
    public static boolean isSkipOpening() {
        return skipOpening;
    }

    /** @param skip true to skip the opening */
    public static void setSkipOpening(boolean skip) {
        skipOpening = skip;
    }

    /** @return real seconds for one game minute, from the speed setting */
    public static double getSecondsPerMinute() {
        if (speed == SLOW) {
            return 5.0;
        } else if (speed == FAST) {
            return 2.5;
        }
        return 3.5;
    }
}
