package midnightloop;

import java.util.ArrayList;

/**
 * The Case File: the suspects and every KILLER clue found so far.
 * It is static so it does NOT reset between levels.
 * Later, Ayah's FileManager should save it with the player's progress.
 */
public class CaseFile {

    /** The three suspects. */
    public static final String[] SUSPECTS = {"Dana", "Noor", "Rania"};

    private static final ArrayList<Clue> clues = new ArrayList<>();

    /**
     * Adds a killer clue (ignored if it is already in the file).
     * @param clue the clue to add
     */
    public static void add(Clue clue) {
        if (!contains(clue.getId())) {
            clues.add(clue);
        }
    }

    /**
     * Checks if a clue is already in the Case File.
     * @param id the clue id
     * @return true if it is there
     */
    public static boolean contains(String id) {
        for (int i = 0; i < clues.size(); i++) {
            if (clues.get(i).getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    /** @return all killer clues found so far */
    public static ArrayList<Clue> getClues() {
        return clues;
    }

    /**
     * When a level is started from the levels map, adds the "who" clues of the levels before it,
     * so the final accusation still works.
     * @param lastDoneLevel add clues from level 1 up to this level (0 = none)
     */
    public static void fillUpToLevel(int lastDoneLevel) {
        if (lastDoneLevel >= 1) {
            add(new Clue("ONLY_THREE", "Only 3 people knew",
                    "Lana only told Dana, Noor and Rania she applied. The fake email knew before results were out.",
                    Clue.Type.KILLER));
            add(new Clue("DANA_TEXT", "Dana's message",
                    "Dana to Lana: \"You'll regret dropping me like this.\"", Clue.Type.KILLER));
            add(new Clue("RANIA_HEART_1", "Rania checks in",
                    "Rania texted you: \"is Lana ok? she seemed stressed today \uD83D\uDC9B\"", Clue.Type.KILLER));
        }
        if (lastDoneLevel >= 2) {
            add(new Clue("LINK_HEART", "The deleted link",
                    "Whoever posted Phone Cleaner in the study group deleted it. The preview still says: "
                        + "\"this fixed my phone sm \uD83D\uDC9B\"", Clue.Type.KILLER));
            add(new Clue("NOT_DANA", "Dana isn't in the group",
                    "The study group is Lana, Noor, Rania and two girls from class. Dana left it.", Clue.Type.KILLER));
            add(new Clue("NOOR_PHOTOS", "Noor taking photos",
                    "Noor is at the caf\u00e9 too and keeps taking photos of Lana, then hiding her phone.",
                    Clue.Type.KILLER));
        }
    }

    /** Empties the Case File (used when starting a brand new game). */
    public static void clear() {
        clues.clear();
    }
}
