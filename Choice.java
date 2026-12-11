package midnightloop;

/**
 * One reply the player can pick in the chat.
 */
public class Choice {

    private final String text;
    private final String nextNodeId;
    private final int penaltyMinutes;

    /**
     * Creates a choice.
     * @param text what the player sends
     * @param nextNodeId the chat node that comes after this choice
     * @param penaltyMinutes game minutes lost for a useless choice (0 = none)
     */
    public Choice(String text, String nextNodeId, int penaltyMinutes) {
        this.text = text;
        this.nextNodeId = nextNodeId;
        this.penaltyMinutes = penaltyMinutes;
    }

    /** @return the text the player sends */
    public String getText() {
        return text;
    }

    /** @return the id of the next chat node */
    public String getNextNodeId() {
        return nextNodeId;
    }

    /** @return minutes lost when picking this choice */
    public int getPenaltyMinutes() {
        return penaltyMinutes;
    }
}
