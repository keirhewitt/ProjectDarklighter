package com.company;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for placing two panels side by side on the screen:
 *  1. Both start on the same line, with a gap between them
 *  2. The right panel stays straight, whatever the lines of the left one are like
 */
class ScreenPanelsTest {

    private static final String GAP = ScreenPanels.GAP;

    @Test
    void each_line_of_the_left_panel_is_followed_by_the_same_line_of_the_right_panel() {
        assertEquals(List.of("a" + GAP + "x", "b" + GAP + "y"), ScreenPanels.place_side_by_side(List.of("a", "b"), List.of("x", "y")));
    }

    @Test
    void the_right_panel_stays_straight_when_lines_of_the_left_panel_have_different_lengths() {
        assertEquals(List.of("long" + GAP + "x", "a   " + GAP + "y"), ScreenPanels.place_side_by_side(List.of("long", "a"), List.of("x", "y")));
    }

    @Test
    void the_right_panel_stays_straight_below_the_end_of_a_shorter_left_panel() {
        assertEquals(List.of("map" + GAP + "x", "   " + GAP + "y"), ScreenPanels.place_side_by_side(List.of("map"), List.of("x", "y")));
    }

    @Test
    void the_left_panel_carries_on_alone_below_the_end_of_a_shorter_right_panel() {
        assertEquals(List.of("a" + GAP + "x", "b"), ScreenPanels.place_side_by_side(List.of("a", "b"), List.of("x")));
    }

    @Test
    void colours_do_not_count_towards_the_width_of_the_left_panel() {
        String coloured = StyleHelper.style("a", StyleHelper.YELLOW);

        assertEquals(List.of(coloured + GAP + "x", "b" + GAP + "y"), ScreenPanels.place_side_by_side(List.of(coloured, "b"), List.of("x", "y")));
    }
}
