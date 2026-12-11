package midnightloop;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Saves and loads everything with files (I/O streams):
 *   users.txt    - one line per account
 *   scores.txt   - score history, one line per level won (appended with a FileOutputStream)
 *   settings.txt - the game settings
 * The files are in a folder called "MidnightLoopData" in the user's home folder.
 */
public class UserManager {

    private static final File DATA_DIR = new File(System.getProperty("user.home"), "MidnightLoopData");
    private static final File USERS_FILE = new File(DATA_DIR, "users.txt");
    private static final File SCORES_FILE = new File(DATA_DIR, "scores.txt");
    private static final File SETTINGS_FILE = new File(DATA_DIR, "settings.txt");

    /** Makes the data folder if it doesn't exist yet. */
    private static void makeFolder() {
        if (!DATA_DIR.exists()) {
            DATA_DIR.mkdirs();
        }
    }

    // =====================================================================
    //  USERS
    // =====================================================================

    /**
     * Reads every account from users.txt.
     * @return the list of users (empty if the file doesn't exist yet)
     */
    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        if (!USERS_FILE.exists()) {
            return users;
        }
        try (Scanner input = new Scanner(USERS_FILE)) {
            while (input.hasNextLine()) {
                User u = User.fromFileLine(input.nextLine());
                if (u != null) {
                    users.add(u);
                }
            }
        } catch (FileNotFoundException ex) {
            System.out.println("Could not read users: " + ex.getMessage());
        }
        return users;
    }

    /**
     * Writes every account to users.txt (replaces the old file).
     * @param users the list of users
     */
    public static void saveUsers(ArrayList<User> users) {
        makeFolder();
        try (PrintWriter output = new PrintWriter(USERS_FILE)) {
            for (int i = 0; i < users.size(); i++) {
                output.println(users.get(i).toFileLine());
            }
        } catch (FileNotFoundException ex) {
            System.out.println("Could not save users: " + ex.getMessage());
        }
    }

    /**
     * Finds a user by username.
     * @param username the username
     * @return the user, or null if there is none
     */
    public static User findUser(String username) {
        ArrayList<User> users = loadUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equalsIgnoreCase(username)) {
                return users.get(i);
            }
        }
        return null;
    }

    /**
     * Checks a username and password.
     * @param username the username typed
     * @param password the password typed
     * @return the user if correct, or null
     */
    public static User login(String username, String password) {
        User u = findUser(username);
        if (u != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }

    /**
     * Adds a new account.
     * @param user the new user
     * @return an error message, or null if it worked
     */
    public static String register(User user) {
        if (findUser(user.getUsername()) != null) {
            return "That username is already taken.";
        }
        ArrayList<User> users = loadUsers();
        users.add(user);
        saveUsers(users);
        return null;
    }

    /**
     * Saves changes to one user (profile edits, scores, unlocked levels).
     * @param user the changed user
     */
    public static void updateUser(User user) {
        ArrayList<User> users = loadUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equalsIgnoreCase(user.getUsername())) {
                users.set(i, user);
            }
        }
        saveUsers(users);
    }

    // =====================================================================
    //  SCORES
    // =====================================================================

    /**
     * Saves a won level: appends a line to scores.txt, updates the user's totals
     * and unlocks the next level.
     * @param user the player
     * @param level the level won (1-3)
     * @param score the score for that level
     */
    public static void saveScore(User user, int level, int score) {
        makeFolder();
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        // true = append to the end of the file instead of replacing it
        try (PrintWriter output = new PrintWriter(new FileOutputStream(SCORES_FILE, true))) {
            output.println(user.getUsername() + ";" + level + ";" + score + ";" + date);
        } catch (FileNotFoundException ex) {
            System.out.println("Could not save score: " + ex.getMessage());
        }
        user.setTotalScore(user.getTotalScore() + score);
        user.setHighScore(readHighScore(user.getUsername()));
        if (level + 1 > user.getLevelsUnlocked() && level < 3) {
            user.setLevelsUnlocked(level + 1);
        }
        updateUser(user);
    }

    /**
     * Reads one player's score history from scores.txt.
     * @param username the player
     * @return each entry as {level, score, date}
     */
    public static ArrayList<String[]> loadHistory(String username) {
        ArrayList<String[]> history = new ArrayList<>();
        if (!SCORES_FILE.exists()) {
            return history;
        }
        try (Scanner input = new Scanner(SCORES_FILE)) {
            while (input.hasNextLine()) {
                String[] parts = input.nextLine().split(";");
                if (parts.length == 4 && parts[0].equalsIgnoreCase(username)) {
                    history.add(new String[]{parts[1], parts[2], parts[3]});
                }
            }
        } catch (FileNotFoundException ex) {
            System.out.println("Could not read scores: " + ex.getMessage());
        }
        return history;
    }

    /**
     * Retrieves the highest score of a player from the scores file.
     * @param username the player
     * @return the highest score (0 if none yet)
     */
    public static int readHighScore(String username) {
        ArrayList<String[]> history = loadHistory(username);
        int best = 0;
        for (int i = 0; i < history.size(); i++) {
            int s = Integer.parseInt(history.get(i)[1]);
            if (s > best) {
                best = s;
            }
        }
        return best;
    }

    /**
     * Best score of a player in one level.
     * @param username the player
     * @param level the level (1-3)
     * @return the best score in that level (0 if never won)
     */
    public static int bestForLevel(String username, int level) {
        ArrayList<String[]> history = loadHistory(username);
        int best = 0;
        for (int i = 0; i < history.size(); i++) {
            if (Integer.parseInt(history.get(i)[0]) == level) {
                best = Math.max(best, Integer.parseInt(history.get(i)[1]));
            }
        }
        return best;
    }

    // =====================================================================
    //  SETTINGS
    // =====================================================================

    /** Saves the game settings to settings.txt. */
    public static void saveSettings() {
        makeFolder();
        try (PrintWriter output = new PrintWriter(SETTINGS_FILE)) {
            output.println(GameSettings.isSoundOn());
            output.println(GameSettings.getVolume());
            output.println(GameSettings.getSpeed());
            output.println(GameSettings.isSkipOpening());
        } catch (FileNotFoundException ex) {
            System.out.println("Could not save settings: " + ex.getMessage());
        }
    }

    /** Loads the game settings from settings.txt (keeps the defaults if there is no file). */
    public static void loadSettings() {
        if (!SETTINGS_FILE.exists()) {
            return;
        }
        try (Scanner input = new Scanner(SETTINGS_FILE)) {
            GameSettings.setSoundOn(Boolean.parseBoolean(input.nextLine().trim()));
            GameSettings.setVolume(Double.parseDouble(input.nextLine().trim()));
            GameSettings.setSpeed(Integer.parseInt(input.nextLine().trim()));
            GameSettings.setSkipOpening(Boolean.parseBoolean(input.nextLine().trim()));
        } catch (Exception ex) {
            System.out.println("Settings file is broken, using defaults.");
        }
    }
}
