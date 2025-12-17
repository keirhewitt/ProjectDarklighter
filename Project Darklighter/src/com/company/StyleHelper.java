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

    /** Wraps text with a single ANSI code and resets after. */
    public static String style(String ansi, String text) {
        return ansi + text + RESET;
    }

    /** Easy method for parsing any numbers */
    public static String style(int ansi, String text) {
        return ansi + text + RESET;
    }

    /** Wraps text with multiple ANSI codes. */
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
    // CONVENIENCE HELPERS
    // =========================

    public static String red(String text)       { return style(RED, text); }
    public static String green(String text)     { return style(GREEN, text); }
    public static String blue(String text)      { return style(BLUE, text); }
    public static String yellow(String text)    { return style(YELLOW, text); }
    public static String purple(String text)    { return style(PURPLE, text); }
    public static String cyan(String text)      { return style(CYAN, text); }

    public static String bold(String text)      { return style(BOLD, text); }
    public static String italic(String text)    { return style(ITALIC, text); }
    public static String underline(String text) { return style(UNDER, text); }

    public static String bgRed(String text)     { return style(BG_RED, text); }
    public static String bgBlue(String text)    { return style(BG_BLUE, text); }
    public static String bgGreen(String text)   { return style(BG_GREEN, text); }
    public static String bgYellow(String text)  { return style(BG_YELLOW, text); }

    // =========================
    // POPULAR STYLES
    // =========================
    public static String attack_message(String message) {
        return style(message, ITALIC, PURPLE);
    }

    public static String damage_message(String message) {
        return style(message, RED, ITALIC, BOLD);
    }

    public static String attack_miss_message(String message) {
        return style(message, YELLOW, ITALIC, BOLD);
    }

    public static String dialogue_message(String message) {
        return style(message, ITALIC, BG_WHITE, BLACK);
    }
}
