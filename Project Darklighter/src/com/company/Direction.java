package com.company;

/**
 * The ways to move around a room, the sides its doors can be on, and the ways from one room to another
 * x goes down the map and y goes across it
 */
public enum Direction {
    NORTH("North", -1, 0),
    SOUTH("South", 1, 0),
    WEST("West", 0, -1),
    EAST("East", 0, 1);

    final String label;
    final int move_x;
    final int move_y;

    Direction(String label, int move_x, int move_y) {
        this.label = label;
        this.move_x = move_x;
        this.move_y = move_y;
    }

    Direction opposite() {
        return switch (this) {
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            case EAST -> WEST;
        };
    }

    boolean is_north_or_south() { return move_y == 0; }
}
