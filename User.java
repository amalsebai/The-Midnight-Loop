package midnightloop;

/**
 * One player account: the profile shown on the Profile screen and saved in users.txt.
 */
public class User {

    private String username;
    private String password;
    private String phone;
    private String imagePath;     // full path to the profile picture, or "" for the default avatar
    private int highScore;
    private int totalScore;
    private int levelsUnlocked;   // 1 = only Level 1 open, 3 = all levels open

    /**
     * Creates a user.
     * @param username the username (can't be changed later)
     * @param password the password
     * @param phone the phone number
     * @param imagePath path to the profile picture ("" for none)
     * @param highScore best score in one level
     * @param totalScore all scores added together
     * @param levelsUnlocked how many levels are open on the map (1 to 3)
     */
    public User(String username, String password, String phone, String imagePath,
                int highScore, int totalScore, int levelsUnlocked) {
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.imagePath = imagePath;
        this.highScore = highScore;
        this.totalScore = totalScore;
        this.levelsUnlocked = levelsUnlocked;
    }

    /**
     * Turns the user into one line for users.txt (fields separated by ;).
     * @return the line
     */
    public String toFileLine() {
        return username + ";" + password + ";" + phone + ";" + imagePath + ";"
                + highScore + ";" + totalScore + ";" + levelsUnlocked;
    }

    /**
     * Reads a user back from one line of users.txt.
     * @param line the line
     * @return the user, or null if the line is broken
     */
    public static User fromFileLine(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length < 7) {
            return null;
        }
        try {
            return new User(parts[0], parts[1], parts[2], parts[3],
                    Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), Integer.parseInt(parts[6]));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** @return the username */
    public String getUsername() {
        return username;
    }

    /** @return the password */
    public String getPassword() {
        return password;
    }

    /** @param password the new password */
    public void setPassword(String password) {
        this.password = password;
    }

    /** @return the phone number */
    public String getPhone() {
        return phone;
    }

    /** @param phone the new phone number */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** @return path to the profile picture, or "" */
    public String getImagePath() {
        return imagePath;
    }

    /** @param imagePath the new picture path */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /** @return the best score in one level */
    public int getHighScore() {
        return highScore;
    }

    /** @param highScore the new best score */
    public void setHighScore(int highScore) {
        this.highScore = highScore;
    }

    /** @return all scores added together */
    public int getTotalScore() {
        return totalScore;
    }

    /** @param totalScore the new total */
    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    /** @return how many levels are open (1 to 3) */
    public int getLevelsUnlocked() {
        return levelsUnlocked;
    }

    /** @param levelsUnlocked how many levels are open (1 to 3) */
    public void setLevelsUnlocked(int levelsUnlocked) {
        this.levelsUnlocked = levelsUnlocked;
    }
}
