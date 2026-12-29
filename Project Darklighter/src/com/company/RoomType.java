package com.company;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

/**
 * The kinds of room a dungeon is made of
 */
enum RoomType {
    ORDINARY(false, Room::new),
    HALLWAY(true, RoomHallway::new),
    RIVER(true, RoomRiver::new);

    private final boolean is_straight;                  // The way on is always opposite the way in
    private final BiFunction<Player, Direction, Room> maker;

    RoomType(boolean is_straight, BiFunction<Player, Direction, Room> maker) {
        this.is_straight = is_straight;
        this.maker = maker;
    }

    Room create(Player player, Direction way_in) { return maker.apply(player, way_in); }

    /**
     * The sides that the door to the next room can be on
     */
    List<Direction> possible_ways_on(Direction way_in) {
        return is_straight ? List.of(way_in.opposite())
                : Arrays.stream(Direction.values()).filter(way -> way != way_in).toList();
    }
}
