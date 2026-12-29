package com.company;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for finding the way around a dungeon:
 *  1. Every room has its own place on a grid. The room through an east door really is to the east, and rooms never overlap
 *  2. Going through a door leads to the opposite side of the next room, and going back leads to where the player started
 *  3. The first door never opens again, and the last room has no way on
 *  4. Any room can be entered from any side. Hallways and rivers turn, so they always lead straight on
 *  5. The player is told which way they came in, and where each door leads once they have been there
 */
class DungeonTest extends GameTest {

    private static final int FIRST_ROOM = 1;
    private static final int SECOND_ROOM = 2;
    private static final int PLENTY_OF_DUNGEONS = 300;

    @AfterEach
    void stop_using_the_same_seeds() { Dice.use_seed(System.nanoTime()); }

    // ---------------------------------------------------------------- 1. The grid

    @Test
    void no_two_rooms_are_in_the_same_place() {
        for (Dungeon dungeon : different_dungeons()) {
            Set<Layout.Square> squares = new HashSet<>();
            for (int room_number : room_numbers(dungeon)) { squares.add(dungeon.layout.square_of(room_number)); }

            assertEquals(dungeon.get_size(), squares.size());
        }
    }

    @Test
    void every_door_leads_to_the_room_on_that_side() {
        for (Dungeon dungeon : different_dungeons()) {
            for (int room_number : room_numbers(dungeon)) {
                Room room = dungeon.get_room(room_number);
                for (Direction door : doors_to_other_rooms(room)) {
                    assertEquals(dungeon.layout.square_of(room_number).next(door), dungeon.layout.square_of(room.room_through(door)));
                }
            }
        }
    }

    @Test
    void rooms_that_end_up_surrounded_are_moved_so_that_they_all_fit() {
        // The ways left to choose from are always in the order north, south, west, east
        Iterator<Integer> spiral_inwards = List.of(
                1,              // Room 1 leads north
                3, 3,           // then east twice
                2, 1,           // south twice
                2,              // west
                1               // and north, which leaves room 8 with a room on every side
        ).iterator();
        Dice.number_roller = (lowest, number_of_ways) -> {
            boolean is_first_choice = number_of_ways == 3;
            if (!is_first_choice || !spiral_inwards.hasNext()) { return lowest; }
            return spiral_inwards.next();
        };
        int rooms = 9;

        Layout layout = new Layout(Collections.nCopies(rooms, RoomType.ORDINARY));

        assertFalse(spiral_inwards.hasNext(), "Room 8 should have been surrounded");
        assertEquals(rooms, IntStream.rangeClosed(1, rooms).mapToObj(layout::square_of).filter(Objects::nonNull).distinct().count());
    }

    // ---------------------------------------------------------------- 2. Going through doors

    @Test
    void the_player_comes_out_of_the_opposite_side_of_the_next_room() {
        Direction way_on = Darklighter.dungeon.layout.way_on_from(FIRST_ROOM);

        Darklighter.go_through(way_on);

        assertEquals(SECOND_ROOM, Darklighter.room_number);
        assertEquals(doorway(way_on.opposite()), players_tile());
    }

    @Test
    void going_back_leads_to_the_door_the_player_left_by() {
        Room first_room = player.getCurrent_room();
        Direction way_on = Darklighter.dungeon.layout.way_on_from(FIRST_ROOM);

        Darklighter.go_through(way_on);
        Darklighter.go_through(way_on.opposite());

        assertSame(first_room, player.getCurrent_room());
        assertEquals(doorway(way_on), players_tile());
    }

    @Test
    void walking_through_every_door_and_back_ends_where_the_player_started() {
        for (Dungeon dungeon : different_dungeons()) {
            start_in(dungeon);
            Deque<Direction> doors_taken = new ArrayDeque<>();

            while (Darklighter.room_number < dungeon.get_size()) {
                Direction way_on = dungeon.layout.way_on_from(Darklighter.room_number);
                Darklighter.go_through(way_on);
                doors_taken.push(way_on);
            }
            while (!doors_taken.isEmpty()) {
                Direction door_taken = doors_taken.pop();
                Darklighter.go_through(door_taken.opposite());
                assertEquals(doorway(door_taken), players_tile());
            }

            assertEquals(FIRST_ROOM, Darklighter.room_number);
            assertSame(dungeon.get_room(FIRST_ROOM), player.getCurrent_room());
        }
    }

    @Test
    void the_player_can_walk_from_one_door_to_the_other_in_every_type_of_room_whichever_way_it_faces() {
        for (RoomType type : RoomType.values()) {
            for (Direction way_in : Direction.values()) {
                Room room = empty_room(type, way_in);
                room.enter_room();

                for (int step = 1; step < Room.SIZE; step++) { move(way_in.opposite()); }

                assertEquals(doorway(way_in.opposite()), players_tile(), type + " from the " + way_in);
            }
        }
    }

    // ---------------------------------------------------------------- 3. The first and last rooms

    @Test
    void the_way_into_the_dungeon_never_opens_again() throws Exception {
        make_room_empty();
        Room first_room = player.getCurrent_room();
        first_room.add_door(Layout.WAY_INTO_DUNGEON, Dungeon.OUTSIDE);

        step_north();
        step_south();                                       // Would fail if it asked for an answer
        Darklighter.show_map();

        assertSame(first_room, player.getCurrent_room());
        assertTrue(printed().contains(PLAYER_NAME + " cannot leave this place!"));
    }

    @Test
    void the_last_room_only_has_the_door_the_player_comes_in_by() {
        for (Dungeon dungeon : different_dungeons()) {
            Room last_room = dungeon.get_room(dungeon.get_size());

            assertEquals(List.of(last_room.way_in), doors_to_other_rooms(last_room));
        }
    }

    // ---------------------------------------------------------------- 4. Turning rooms

    @Test
    void the_way_on_is_straight_ahead_in_a_hallway_or_across_a_river() {
        for (Dungeon dungeon : different_dungeons()) {
            for (int room_number : room_numbers(dungeon)) {
                Room room = dungeon.get_room(room_number);
                if (room instanceof RoomHallway || room instanceof RoomRiver) {
                    assertEquals(room.way_in.opposite(), dungeon.layout.way_on_from(room_number));
                }
            }
        }
    }

    @Test
    void a_hallway_entered_from_the_west_has_walls_to_the_north_and_south() {
        RoomType.HALLWAY.create(player, Direction.WEST).enter_room();
        Tile start = players_tile();

        move(Direction.NORTH);
        assertEquals(start, players_tile());
        assertTrue(printed().contains("can move neither North nor South"));

        move(Direction.EAST);
        assertEquals(start.east(), players_tile());
    }

    @Test
    void a_river_entered_from_the_west_can_only_be_crossed_at_the_bridge() {
        Room room = empty_room(RoomType.RIVER, Direction.WEST);
        room.enter_room();
        Tile bank_away_from_bridge = CENTRE_TILE.west().north();
        stand_on(bank_away_from_bridge);

        move(Direction.EAST);
        assertEquals(bank_away_from_bridge, players_tile());
        assertTrue(printed().contains("cannot cross the river, except at the bridge!"));

        stand_on(CENTRE_TILE);
        move(Direction.NORTH);
        assertEquals(CENTRE_TILE, players_tile());
        assertTrue(printed().contains("is on a bridge, with a flowing river on either side!"));

        Tile river = CENTRE_TILE.north();
        assertFalse(room.place_item(item("Pebble"), river.x(), river.y()));
    }

    // ---------------------------------------------------------------- 5. Telling the player

    @Test
    void the_player_is_told_which_way_they_came_in() throws Exception {
        Direction way_on = Darklighter.dungeon.layout.way_on_from(FIRST_ROOM);
        type(YES, ENTER);

        IO.at_door(way_on);

        assertTrue(printed().contains("You encounter a door to the " + way_on.label));
        assertTrue(printed().contains(PLAYER_NAME + " came in by the " + way_on.opposite().label + " door."));
    }

    @Test
    void a_door_says_which_room_it_leads_back_to() {
        go_to_the_next_room();
        type(NO);

        IO.at_door(player.getCurrent_room().way_in);

        assertTrue(printed().contains("door leads back to room " + FIRST_ROOM));
    }

    @Test
    void examining_a_room_says_where_each_door_leads() {
        Direction way_on = Darklighter.dungeon.layout.way_on_from(FIRST_ROOM);
        String examine = "e";

        play(examine, ENTER);
        assertTrue(printed().contains(Layout.WAY_INTO_DUNGEON.label + " - the way into the dungeon, now shut, where " + PLAYER_NAME + " came in"));
        assertTrue(printed().contains(way_on.label + " - not explored yet"));

        go_to_the_next_room();
        go_back_a_room();
        play(examine, ENTER);
        assertTrue(printed().contains(way_on.label + " - leads back to room " + SECOND_ROOM + ", where " + PLAYER_NAME + " came in"));
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * Every size, with different types of room in different places. The same ones each time
     */
    private List<Dungeon> different_dungeons() {
        return IntStream.rangeClosed(1, PLENTY_OF_DUNGEONS).mapToObj(seed -> {
            Dice.use_seed(seed);
            return new Dungeon(player);
        }).toList();
    }

    private static List<Integer> room_numbers(Dungeon dungeon) {
        return IntStream.rangeClosed(FIRST_ROOM, dungeon.get_size()).boxed().toList();
    }

    private static List<Direction> doors_to_other_rooms(Room room) {
        return Arrays.stream(Direction.values()).filter(side -> room.has_door(side) && room.room_through(side) != Dungeon.OUTSIDE).toList();
    }

    private void start_in(Dungeon dungeon) {
        Darklighter.dungeon = dungeon;
        Darklighter.room_number = FIRST_ROOM;
        dungeon.get_room(FIRST_ROOM).enter_room();
    }

    private Room empty_room(RoomType type, Direction way_in) {
        Room room = type.create(player, way_in);
        room.encounter_completed(CENTRE_TILE.x(), CENTRE_TILE.y());
        return room;
    }

    private void move(Direction way) {
        switch (way) {
            case NORTH -> player.move_north();
            case SOUTH -> player.move_south();
            case WEST -> player.move_west();
            case EAST -> player.move_east();
        }
    }

    private void stand_on(Tile tile) { player.set_current_position(tile.x(), tile.y()); }
}
