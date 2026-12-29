package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * A figure of the player with everything they have equipped, and the names underneath.
 * Each part has the colour of the item worn there, and is grey if there is nothing
 */
class EquipmentDiagram {

    static final String NOTHING = "-";
    static final String CUT_SHORT = "…";

    private static final int TEXT_WIDTH = 36;           // Between the borders and the space next to each of them
    private static final int LABEL_WIDTH = 9;
    private static final String BORDER = "+" + "-".repeat(TEXT_WIDTH + 2) + "+";

    // What is in their hands goes on either side of the body, level with the arms
    private static final List<String> HELD_WEAPON   = List.of("  |  ", "  |  ", " -+- ", "  '  ");
    private static final List<String> HELD_SHIELD   = List.of(" ___ ", "|   |", "|   |", " \\_/ ");
    private static final List<String> EMPTY_HAND    = List.of("     ", "     ", "     ", "     ");

    private final Player player;

    EquipmentDiagram(Player player) { this.player = player; }

    /**
     * The lines to print. Every one is as wide as the others
     */
    List<String> lines() {
        List<String> lines = new ArrayList<>();
        lines.add(BORDER);
        lines.add(centred("EQUIPPED"));
        lines.add(centred(""));
        figure().forEach(row -> lines.add(centred(row)));
        lines.add(centred(""));
        lines.add(line_for_armour("Head", player.getHeadArmour()));
        lines.add(line_for_armour("Chest", player.getChestArmour()));
        lines.add(line_for_held_item("Weapon", held_weapon()));
        lines.add(line_for_held_item("Off-hand", player.getOff_hand()));
        lines.add(BORDER);
        return lines;
    }

    // ---------------------------------------------------------------- The figure

    private List<String> figure() {
        List<String> rows = new ArrayList<>(head());
        rows.addAll(body_and_hands());
        rows.addAll(legs());
        return rows;
    }

    private List<String> head() {
        String colour = colour_of(player.getHeadArmour());
        return List.of(" ___ ", "(   )", " \\_/ ").stream().map(row -> StyleHelper.style(row, colour)).toList();
    }

    private List<String> body_and_hands() {
        List<String> left_arm  = List.of("  ", " /", "' ", "  ");
        List<String> chest     = List.of(".-----.", "|     |", "|     |", "|_____|");
        List<String> right_arm = List.of("  ", "\\ ", " '", "  ");
        Item weapon = held_weapon();
        Item off_hand = player.getOff_hand();

        List<String> rows = new ArrayList<>();
        for (int i = 0; i < chest.size(); i++) {
            rows.add(StyleHelper.style(shape_of(weapon).get(i), colour_of(weapon))
                    + bare(left_arm.get(i))
                    + StyleHelper.style(chest.get(i), colour_of(player.getChestArmour()))
                    + bare(right_arm.get(i))
                    + StyleHelper.style(shape_of(off_hand).get(i), colour_of(off_hand)));
        }
        return rows;
    }

    private static List<String> legs() { return List.of(bare(" |   | "), bare(" |   | "), bare(" |   | "), bare("_|   |_")); }

    /**
     * Null if they only have their fists
     */
    private Item held_weapon() { return player.is_unarmed() ? null : player.getEquipped_weapon(); }

    private static List<String> shape_of(Item held) {
        if (held == null) { return EMPTY_HAND; }
        return held instanceof Shield ? HELD_SHIELD : HELD_WEAPON;
    }

    private static String colour_of(Item worn) { return worn == null ? StyleHelper.GREY : worn.colour(); }

    private static String bare(String part) { return StyleHelper.style(part, StyleHelper.GREY); }

    // ---------------------------------------------------------------- The names

    /**
     * Only armour on the head and chest wears down, so shields don't say how worn they are
     */
    private static String line_for_armour(String label, Armour armour) {
        return armour == null ? line_for_empty_slot(label) : line_for_item(label, armour, " " + durability(armour));
    }

    private static String line_for_held_item(String label, Item held) { return held == null ? line_for_empty_slot(label) : line_for_item(label, held, ""); }

    /**
     * i.e. "12/20", in red once it's broken and no longer protects them
     */
    private static String durability(Armour armour) {
        String durability = armour.getArmour_durability() + "/" + armour.getMax_armour_durability();
        return armour.getArmour_durability() > 0 ? durability : StyleHelper.style(durability, StyleHelper.RED);
    }

    private static String line_for_item(String label, Item item, String after_name) {
        int space_for_name = TEXT_WIDTH - LABEL_WIDTH - StyleHelper.visible_length(after_name);
        return padded(label(label) + StyleHelper.style(shorten(item.getName(), space_for_name), item.colour()) + after_name);
    }

    private static String line_for_empty_slot(String label) { return padded(label(label) + bare(NOTHING)); }

    private static String label(String label) { return String.format("%-" + LABEL_WIDTH + "s", label); }

    static String shorten(String name, int width) {
        return name.length() <= width ? name : name.substring(0, width - CUT_SHORT.length()) + CUT_SHORT;
    }

    // ---------------------------------------------------------------- The box around it

    private static String centred(String text) { return padded(" ".repeat((TEXT_WIDTH - StyleHelper.visible_length(text)) / 2) + text); }

    private static String padded(String text) { return "| " + text + " ".repeat(TEXT_WIDTH - StyleHelper.visible_length(text)) + " |"; }
}
