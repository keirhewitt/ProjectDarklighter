package com.company;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for the legend under a map:
 *  1. Entries fill one row at a time, and their columns line up
 *  2. A row that isn't full is still as wide as the others
 */
class LegendTest {

    @Test
    void entries_fill_each_row_in_order_with_every_column_as_wide_as_its_longest_entry() {
        int columns = 2;

        List<String> rows = Legend.in_columns(columns,
                Legend.entry("@", "PLAYER"), Legend.entry("+", "DOOR"),
                Legend.entry("*", "ITEM"), Legend.entry("A-Z", "ENEMY"));

        assertEquals(List.of(
                "@ → PLAYER  |  + → DOOR   ",
                "* → ITEM    |  A-Z → ENEMY"), rows);
    }

    @Test
    void the_last_row_is_as_wide_as_the_others_when_there_are_not_enough_entries_to_fill_it() {
        int columns = 2;

        List<String> rows = Legend.in_columns(columns,
                Legend.entry("@", "PLAYER"), Legend.entry("+", "DOOR"),
                Legend.entry("*", "ITEM"));

        assertEquals(List.of(
                "@ → PLAYER  |  + → DOOR",
                "* → ITEM    |          "), rows);
    }
}
