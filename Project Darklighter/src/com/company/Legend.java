package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * Explains the symbols on a map, in columns that line up
 */
class Legend {

    private static final String BETWEEN_COLUMNS = "  |  ";

    private Legend() {}

    /**
     * i.e. "@ → PLAYER"
     */
    static String entry(String symbol, String meaning) { return symbol + " → " + meaning; }

    /**
     * The rows to print. Each column is as wide as its longest entry, and the last row is filled with empty ones
     */
    static List<String> in_columns(int columns, String... entries) {
        List<String> rows = new ArrayList<>();
        for (int first = 0; first < entries.length; first += columns) {
            List<String> row = new ArrayList<>();
            for (int column = 0; column < columns; column++) {
                String entry = first + column < entries.length ? entries[first + column] : "";
                row.add(pad(entry, width_of(column, columns, entries)));
            }
            rows.add(String.join(BETWEEN_COLUMNS, row));
        }
        return rows;
    }

    private static int width_of(int column, int columns, String... entries) {
        int widest = 0;
        for (int i = column; i < entries.length; i += columns) { widest = Math.max(widest, entries[i].length()); }
        return widest;
    }

    private static String pad(String entry, int width) { return entry + " ".repeat(width - entry.length()); }
}
