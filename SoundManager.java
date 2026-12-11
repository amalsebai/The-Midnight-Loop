package midnightloop;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import javafx.scene.media.AudioClip;

/**
 * Plays the game's sound effects. Files are in src/midnightloop/sounds/ as .wav.
 * A missing file is skipped silently, so the game never crashes because of sound.
 */
public class SoundManager {

    private static final HashMap<String, AudioClip> clips = new HashMap<>();
    private static boolean soundOn = true;
    private static double volume = 1.0;

    /**
     * Gets a sound, loading it the first time.
     * @param name file name without ".wav"
     * @return the clip, or null if the file is missing
     */
    private static AudioClip get(String name) {
        if (clips.containsKey(name)) {
            return clips.get(name);
        }
        AudioClip clip = null;
        URL url = SoundManager.class.getResource("sounds/" + name + ".wav");
        if (url != null) {
            try {
                clip = new AudioClip(url.toExternalForm());
            } catch (Exception ex) {
                System.out.println("Could not load sound: " + name);
            }
        } else {
            System.out.println("Sound file missing: sounds/" + name + ".wav");
        }
        clips.put(name, clip);
        return clip;
    }

    /**
     * Plays a sound once.
     * @param name file name without ".wav"
     */
    public static void play(String name) {
        play(name, 1.0);
    }

    /**
     * Plays a sound once at a given loudness.
     * @param name file name without ".wav"
     * @param loudness 0.0 to 1.0 (multiplied by the settings volume)
     */
    public static void play(String name, double loudness) {
        AudioClip clip = get(name);
        if (clip != null && soundOn) {
            clip.play(loudness * volume);
        }
    }

    /**
     * Plays a sound on repeat until stop() is called. Does nothing if it is already looping.
     * @param name file name without ".wav"
     */
    public static void loop(String name) {
        AudioClip clip = get(name);
        if (clip != null && soundOn && !clip.isPlaying()) {
            clip.setCycleCount(AudioClip.INDEFINITE);
            clip.setVolume(volume);
            clip.play();
        }
    }

    /**
     * Stops a sound.
     * @param name file name without ".wav"
     */
    public static void stop(String name) {
        AudioClip clip = get(name);
        if (clip != null) {
            clip.stop();
        }
    }

    /** Stops every sound that was loaded. */
    public static void stopAll() {
        ArrayList<AudioClip> all = new ArrayList<>(clips.values());
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i) != null) {
                all.get(i).stop();
            }
        }
    }

    /**
     * Turns all sound on or off (for the Settings screen).
     * @param on true = sound on
     */
    public static void setSoundOn(boolean on) {
        soundOn = on;
        if (!on) {
            stopAll();
        }
    }

    /**
     * Sets the main volume (for the Settings screen).
     * @param newVolume 0.0 to 1.0
     */
    public static void setVolume(double newVolume) {
        volume = newVolume;
    }
}
