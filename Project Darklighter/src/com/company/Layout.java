package com.company;

import java.io.Serializable;
import java.util.*;

/**
 * Where each room of a dungeon is. Every room has its own square on a grid, next to the room before it, so walking
 * east through a door always leads to the room to the east
 */
class Layout implements Serializable {

    record Square(int x, int y) implements Serializable {
        Square next(Direction way) { return new Square(x + way.move_x, y + way.move_y); }
    }

    static final Direction WAY_INTO_DUNGEON = Direction.SOUTH;
    private static final int FIRST_ROOM = 1;

    private final Dice dice = new Dice();
    private final List<RoomType> types;                                 // Of each room, in order
    private final Map<Integer, Square> squares = new HashMap<>();       // Of each room number
    private final Map<Integer, Direction> ways_on = new HashMap<>();    // From each room number to the next, except the last

    Layout(List<RoomType> types) {
        this.types = List.copyOf(types);
        place_room(FIRST_ROOM, new Square(0, 0));
    }

    Square square_of(int room_number) { return squares.get(room_number); }

    Direction way_on_from(int room_number) { return ways_on.get(room_number); }

    Direction way_into(int room_number) {
        return room_number == FIRST_ROOM ? WAY_INTO_DUNGEON : way_on_from(room_number - 1).opposite();
    }

    /**
     * Places this room and every one after it. If they end up surrounded, it goes back and tries another way
     * @return - false if they don't fit here
     */
    private boolean place_room(int room_number, Square square) {
        if (squares.containsValue(square)) { return false; }
        squares.put(room_number, square);
        if (room_number == types.size()) { return true; }

        for (Direction way_on : in_random_order(types.get(room_number - 1).possible_ways_on(way_into(room_number)))) {
            ways_on.put(room_number, way_on);
            if (place_room(room_number + 1, square.next(way_on))) { return true; }
        }
        squares.remove(room_number);
        return false;
    }

    private List<Direction> in_random_order(List<Direction> ways) {
        List<Direction> left = new ArrayList<>(ways);
        List<Direction> ordered = new ArrayList<>();
        while (!left.isEmpty()) { ordered.add(left.remove(dice.manualDiceRoll(left.size()) - 1)); }
        return ordered;
    }
}
