package com.company;

import com.company.Layout.Square;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * The rooms the player has explored, and how they connect. It only shows what they could know, so a room behind a door
 * they haven't been through is a question mark
 */
class DungeonMap {

    static final String UNEXPLORED_SYMBOL = "?";
    static final String UNEXPLORED = "[ " + UNEXPLORED_SYMBOL + " ]";
    static final String PLAYER_HERE = "[ " + Room.PLAYER_SYMBOL + " ]";
    private static final String NOTHING_HERE = "     ";
    private static final String PATH_EAST = "-";                 // Short, so that even the widest dungeons fit in a terminal
    private static final String NO_PATH_EAST = " ";
    private static final String PATH_SOUTH = "  |  ";
    private static final String MARGIN = "    ";

    private final Dungeon dungeon;
    private final int players_room;
    private final Map<Square, Integer> known_rooms = new HashMap<>();       // By where they are, with their numbers

    DungeonMap(Dungeon dungeon, int players_room) {
        this.dungeon = dungeon;
        this.players_room = players_room;
        for (int room_number : explored_rooms()) {
            add(room_number);
            dungeon.rooms_connected_to(room_number).forEach(this::add);
        }
    }

    private void add(int room_number) { known_rooms.put(dungeon.layout.square_of(room_number), room_number); }

    private List<Integer> explored_rooms() {
        return IntStream.rangeClosed(1, dungeon.get_size()).filter(dungeon::has_visited).boxed().toList();
    }

    /**
     * North is at the top. Only as big as it needs to be, so it doesn't show how much of the dungeon is left
     */
    String draw() {
        int north = known_rooms.keySet().stream().mapToInt(Square::x).min().orElseThrow();
        int south = known_rooms.keySet().stream().mapToInt(Square::x).max().orElseThrow();
        List<String> lines = new ArrayList<>();
        for (int x = north; x <= south; x++) {
            lines.add(MARGIN + draw_rooms(x));
            if (x < south) { lines.add(MARGIN + draw_paths_south(x)); }
        }
        return String.join("\n", lines);
    }

    private String draw_rooms(int x) {
        StringBuilder line = new StringBuilder();
        for (int y = west(); y <= east(); y++) {
            Square square = new Square(x, y);
            line.append(draw_room(square));
            line.append(is_path(square, Direction.EAST) ? PATH_EAST : NO_PATH_EAST);
        }
        return line.toString();
    }

    private String draw_paths_south(int x) {
        StringBuilder line = new StringBuilder();
        for (int y = west(); y <= east(); y++) {
            line.append(is_path(new Square(x, y), Direction.SOUTH) ? PATH_SOUTH : NOTHING_HERE).append(NO_PATH_EAST);
        }
        return line.toString();
    }

    private int west() { return known_rooms.keySet().stream().mapToInt(Square::y).min().orElseThrow(); }

    private int east() { return known_rooms.keySet().stream().mapToInt(Square::y).max().orElseThrow(); }

    private String draw_room(Square square) {
        Integer room_number = known_rooms.get(square);
        if (room_number == null) { return NOTHING_HERE; }
        if (room_number == players_room) { return StyleHelper.style(PLAYER_HERE, StyleHelper.GREEN); }
        if (!dungeon.has_visited(room_number)) { return StyleHelper.style(UNEXPLORED, StyleHelper.GREY); }
        return explored(room_number);
    }

    static String explored(int room_number) { return String.format("[%2d ]", room_number); }

    /**
     * Two rooms can be side by side without a door between them
     */
    private boolean is_path(Square square, Direction way) {
        Integer room = known_rooms.get(square);
        Integer next_room = known_rooms.get(square.next(way));
        return room != null && next_room != null && dungeon.rooms_connected_to(room).contains(next_room);
    }
}
