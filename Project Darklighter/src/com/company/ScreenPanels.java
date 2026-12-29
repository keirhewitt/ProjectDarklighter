package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * Lays out panels on the screen. A panel is anything drawn over several lines of text, like the room map or the equipment
 * diagram, given as a list of its lines
 */
class ScreenPanels {

    static final String GAP = " ";

    private ScreenPanels() {}

    /**
     * For showing two panels next to each other, with their first lines level. Returns the lines to print.
     * The right panel stays straight, even if the left one has fewer or uneven lines
     */
    static List<String> place_side_by_side(List<String> left_panel, List<String> right_panel) {
        int left_width = width_of(left_panel);
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < Math.max(left_panel.size(), right_panel.size()); i++) {
            String left_line = line_or_empty(left_panel, i);
            lines.add(i < right_panel.size() ? pad(left_line, left_width) + GAP + right_panel.get(i) : left_line);
        }
        return lines;
    }

    private static int width_of(List<String> panel) { return panel.stream().mapToInt(StyleHelper::visible_length).max().orElse(0); }

    private static String line_or_empty(List<String> panel, int i) { return i < panel.size() ? panel.get(i) : ""; }

    private static String pad(String line, int width) { return line + " ".repeat(width - StyleHelper.visible_length(line)); }
}
