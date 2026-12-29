package com.company;

public class StyleHelper {

    // =========================
    // RESET
    // =========================
    public static final String RESET = "\u001B[0m";


    // =========================
    // COLORS
    // =========================
    public static final String BLACK   = "\u001B[30m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String PURPLE  = "\u001B[35m";
    public static final String CYAN    = "\u001B[36m";
    public static final String WHITE   = "\u001B[37m";


    // =========================
    // MORE COLORS (from the 256 colour set, numbered as in any "ANSI 256 colours" chart)
    // =========================
    public static final String LIGHT_BLUE = "\u001B[38;5;117m";
    public static final String DARK_BLUE  = "\u001B[38;5;27m";
    public static final String TEAL       = "\u001B[38;5;37m";
    public static final String PINK       = "\u001B[38;5;212m";
    public static final String TAN        = "\u001B[38;5;180m";
    public static final String VIOLET     = "\u001B[38;5;135m";
    public static final String GOLD       = "\u001B[38;5;220m";
    public static final String ORANGE     = "\u001B[38;5;208m";
    public static final String GREY       = "\u001B[38;5;244m";
    public static final String DARK_GREY  = "\u001B[38;5;239m";


    // =========================
    // BACKGROUND COLORS
    // =========================
    public static final String BG_BLACK   = "\u001B[40m";
    public static final String BG_RED     = "\u001B[41m";
    public static final String BG_GREEN   = "\u001B[42m";
    public static final String BG_YELLOW  = "\u001B[43m";
    public static final String BG_BLUE    = "\u001B[44m";
    public static final String BG_PURPLE  = "\u001B[45m";
    public static final String BG_CYAN    = "\u001B[46m";
    public static final String BG_WHITE   = "\u001B[47m";


    // =========================
    // TEXT EFFECTS
    // =========================
    public static final String ITALIC = "\033[3m";
    public static final String BOLD   = "\033[1m";
    public static final String UNDER  = "\033[4m";


    // =========================
    // BASIC HELPERS
    // =========================

    /** Wraps text with one or more ANSI codes and resets after. */
    public static String style(String text, String... ansiCodes) {
        StringBuilder sb = new StringBuilder();
        for (String code : ansiCodes) sb.append(code);
        sb.append(text).append(RESET);
        return sb.toString();
    }

    /** Another easy method for parsing any numbers */
    public static String style(int text, String... ansiCodes) {
        StringBuilder sb = new StringBuilder();
        for (String code : ansiCodes) sb.append(code);
        sb.append(text).append(RESET);
        return sb.toString();
    }


    // =========================
    // POPULAR STYLES
    // =========================
    /** How much damage was done or deflected, so it stands out in a message */
    public static String damage(int amount) { return style(amount, BOLD); }

    public static String dialogue_message(String message) {
        return style(message, ITALIC, BG_WHITE, BLACK);
    }

    public static String without_colour(String text) { return text.replaceAll("\u001B\\[[0-9;]*m", ""); }

    /**
     * How wide the text is on the screen, as colours take up no space
     */
    public static int visible_length(String text) { return without_colour(text).length(); }
}
