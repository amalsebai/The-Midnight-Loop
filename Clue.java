package midnightloop;

/**
 * One clue the player can find.
 * CYBER clues explain HOW the attack works (they go on the Evidence Board, one level only).
 * KILLER clues point to WHO did it (they go in the Case File and carry to the next level).
 */
public class Clue {

    /** The two kinds of clues. */
    public enum Type { CYBER, KILLER }

    private final String id;
    private final String title;
    private final String text;
    private final Type type;

    /**
     * Creates a clue.
     * @param id short unique name used in the code, for example "LOGIN_ALERT"
     * @param title short title shown on the clue card
     * @param text one or two sentences shown under the title
     * @param type CYBER or KILLER
     */
    public Clue(String id, String title, String text, Type type) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.type = type;
    }

    /** @return the clue's id */
    public String getId() {
        return id;
    }

    /** @return the clue's title */
    public String getTitle() {
        return title;
    }

    /** @return the clue's text */
    public String getText() {
        return text;
    }

    /** @return CYBER or KILLER */
    public Type getType() {
        return type;
    }
}
