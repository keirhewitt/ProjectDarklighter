package com.company;

import java.util.List;

import static com.company.StyleHelper.*;

/**
 * Every kind of thing the game tells the player, and how each one looks
 *
 * Each kind has its own symbol, so the player can tell them apart at a glance. Results have no symbol, and are
 * indented under whatever caused them.
 *
 * Green always means the player, and red means an enemy: both their names (see Character.shown_name) and the symbol
 * before what they do. The rest of what they do is plain, so it's easy to see who does something to whom.
 *
 * Messages of the same kind stay together. There is a gap before a different kind, and before anything new after the
 * player has answered. Each one waits for a moment first, so they can be followed as they happen, and for longer
 * before a different kind. The player never waits for the first message after they answer.
 */
public enum Message {

    PLAYER_ACTION(style("> ", GREEN, BOLD)),
    ENEMY_ACTION(style("< ", RED, BOLD)),
    RESULT("    "),                         // Of either of those
    INTENT("! ", YELLOW, BOLD),             // What an enemy is about to do
    WORLD("~ ", BLUE),                      // Things nobody does directly, like fire spreading and poison
    NOTICE("* ", BOLD),                     // Something the player should know about the fight
    REWARD("+ ", GREEN, BOLD),
    MISTAKE("? ", ITALIC);                  // The player entered something they can't do

    // How long to wait, in milliseconds. Turn these up or down to change the pace of the game
    static final int BETWEEN_MESSAGES = 500;
    static final int BETWEEN_KINDS = 1000;

    private static Message previous = null;             // Since the player last answered, or a new section started

    private final String symbol;
    private final String[] style;

    Message(String symbol, String... style) {
        this.symbol = symbol;
        this.style = style;
    }

    public void show(String text) {
        boolean belongs_with_previous = this == previous || this == RESULT && previous != null;
        if (previous != null) {
            Darklighter.pause(belongs_with_previous ? BETWEEN_MESSAGES : BETWEEN_KINDS);
        }
        if (!belongs_with_previous) { System.out.println(); }

        System.out.println(styled(text));
        if (this != RESULT || previous == null) { previous = this; }     // Results never separate two of the same kind
    }

    /**
     * For things that stay on the screen until the player answers, so there's no need to wait between them
     */
    public void show_together(List<String> texts) {
        if (texts.isEmpty()) { return; }
        System.out.println();
        texts.forEach(text -> System.out.println(styled(text)));
        previous = this;
    }

    /**
     * Anything inside the text with its own style, like the name of an item, goes back to this one afterwards
     */
    String styled(String text) {
        String codes = String.join("", style);
        return codes + (symbol + text).replace(RESET, RESET + codes) + RESET;
    }

    public static Message action_by(Character character) {
        return character instanceof Player ? PLAYER_ACTION : ENEMY_ACTION;
    }

    /**
     * Leaves a gap before something that isn't a message, like the start of a new turn
     */
    public static void start_section() {
        if (previous != null) { Darklighter.pause(BETWEEN_KINDS); }
        System.out.println();
        previous = null;
    }

    /**
     * Leaves a gap before a list of choices, and time to read what came before it
     */
    public static void before_menu() {
        System.out.println();
        if (previous != null) { Darklighter.pause(BETWEEN_MESSAGES); }
        previous = null;
    }

    /**
     * They have read everything so far, so whatever comes next doesn't need to wait
     */
    public static void player_answered() { previous = null; }
}
