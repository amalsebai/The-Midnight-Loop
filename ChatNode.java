package midnightloop;

import java.util.ArrayList;

/**
 * One moment in the chat: the messages that arrive, the clue they reveal (optional),
 * and the replies the player can pick next.
 *
 * Written so a level can build its chat like this:
 *   new ChatNode("alert")
 *       .lana("omg yes actually")
 *       .gives(loginAlertClue)
 *       .choice("Did you change your password?", "pwChange")
 *       .choice("Probably a bug", "bug", 10);
 */
public class ChatNode {

    /** One message line: who sent it and the text. */
    public static class ChatLine {
        private final int sender;
        private final String text;

        /**
         * Creates a line.
         * @param sender ChatPanel.LANA, ChatPanel.RANIA or ChatPanel.SYSTEM
         * @param text the message
         */
        public ChatLine(int sender, String text) {
            this.sender = sender;
            this.text = text;
        }

        /** @return who sent it */
        public int getSender() {
            return sender;
        }

        /** @return the message */
        public String getText() {
            return text;
        }
    }

    private final String id;
    private final ArrayList<ChatLine> lines = new ArrayList<>();
    private final ArrayList<Choice> choices = new ArrayList<>();
    private Clue clue;

    /**
     * Creates an empty node.
     * @param id unique name of this node, used by choices to point here
     */
    public ChatNode(String id) {
        this.id = id;
    }

    /**
     * Adds a message from Lana.
     * @param text the message
     * @return this node (so calls can be chained)
     */
    public ChatNode lana(String text) {
        lines.add(new ChatLine(ChatPanel.LANA, text));
        return this;
    }

    /**
     * Adds a message from Rania (shown as a separate notification).
     * @param text the message
     * @return this node
     */
    public ChatNode rania(String text) {
        lines.add(new ChatLine(ChatPanel.RANIA, text));
        return this;
    }

    /**
     * Adds a small grey system line, for example "Lana sent a screenshot".
     * @param text the line
     * @return this node
     */
    public ChatNode system(String text) {
        lines.add(new ChatLine(ChatPanel.SYSTEM, text));
        return this;
    }

    /**
     * Sets the clue the player gets when this node's messages arrive.
     * @param clue the clue
     * @return this node
     */
    public ChatNode gives(Clue clue) {
        this.clue = clue;
        return this;
    }

    /**
     * Adds a reply choice with no time penalty.
     * @param text what the player sends
     * @param nextNodeId the node that comes after
     * @return this node
     */
    public ChatNode choice(String text, String nextNodeId) {
        choices.add(new Choice(text, nextNodeId, 0));
        return this;
    }

    /**
     * Adds a reply choice that costs game time.
     * @param text what the player sends
     * @param nextNodeId the node that comes after
     * @param penaltyMinutes minutes lost
     * @return this node
     */
    public ChatNode choice(String text, String nextNodeId, int penaltyMinutes) {
        choices.add(new Choice(text, nextNodeId, penaltyMinutes));
        return this;
    }

    /** @return the node id */
    public String getId() {
        return id;
    }

    /** @return the message lines */
    public ArrayList<ChatLine> getLines() {
        return lines;
    }

    /** @return the reply choices */
    public ArrayList<Choice> getChoices() {
        return choices;
    }

    /** @return the clue this node gives, or null */
    public Clue getClue() {
        return clue;
    }
}
