package com.company;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for the map of the dungeon, opened with 'm':
 *  1. It shows the rooms the player has explored where they really are, with north at the top
 *  2. A room behind a door they haven't been through is a question mark. Nothing further away is shown at all
 *  3. It says nothing about what is in the rooms
 */
class DungeonMapTest extends GameTest {

    private static final int FIRST_ROOM = 1;
    private static final String OPEN_MAP = "m";

    @BeforeEach
    void start_in_a_dungeon_where_the_first_room_leads_east() { start_where_the_first_room_leads(Direction.EAST); }

    @AfterEach
    void stop_using_the_same_seeds() { Dice.use_seed(System.nanoTime()); }

    // ---------------------------------------------------------------- 1. Where the rooms are

    @Test
    void a_room_to_the_east_is_drawn_on_the_right_with_a_path_to_it() {
        assertEquals(List.of("[ X ]-[ ? ]"), drawn_map());
    }

    @Test
    void a_room_to_the_west_is_drawn_on_the_left_with_a_path_to_it() {
        start_where_the_first_room_leads(Direction.WEST);

        assertEquals(List.of("[ ? ]-[ X ]"), drawn_map());
    }

    @Test
    void a_room_to_the_north_is_drawn_above_with_a_path_to_it() {
        start_where_the_first_room_leads(Direction.NORTH);

        assertEquals(List.of("[ ? ]", "|", "[ X ]"), drawn_map());
    }

    @Test
    void the_map_marks_the_room_the_player_is_in_and_numbers_the_others_they_have_explored() {
        go_to_the_next_room();

        String map = String.join("\n", drawn_map());

        assertTrue(map.contains(DungeonMap.explored(FIRST_ROOM) + "-" + DungeonMap.PLAYER_HERE), map);
        assertFalse(map.contains(DungeonMap.explored(Darklighter.room_number)), map);
    }

    @Test
    void a_fully_explored_dungeon_has_every_room_on_its_map_and_a_path_between_each_pair_that_connects() {
        Dungeon dungeon = Darklighter.dungeon;
        explore_every_room_of(dungeon);

        String map = String.join("\n", drawn_map());

        assertFalse(map.contains(DungeonMap.UNEXPLORED), map);
        for (int room_number = FIRST_ROOM + 1; room_number <= dungeon.get_size(); room_number++) {
            assertEquals(1, times_in(map, DungeonMap.explored(room_number)), map);
        }
        int paths = times_in(map, "-") + times_in(map, "|");
        int doors_between_rooms = dungeon.get_size() - 1;                   // Every room but the first has one way in
        assertEquals(doors_between_rooms, paths, map);
    }

    @Test
    void every_explored_room_is_drawn_without_a_colour_whatever_type_it_is() {
        Dungeon dungeon = Darklighter.dungeon;
        explore_every_room_of(dungeon);
        String end_of_colour_code = "m";

        String map = map().draw();

        for (int room_number = FIRST_ROOM + 1; room_number <= dungeon.get_size(); room_number++) {
            assertFalse(map.contains(end_of_colour_code + DungeonMap.explored(room_number)), map);
        }
    }

    // ---------------------------------------------------------------- 2. Unexplored rooms

    @Test
    void every_door_the_player_has_not_been_through_leads_to_a_question_mark() {
        go_to_the_next_room();
        int doors_not_used = Darklighter.dungeon.rooms_connected_to(Darklighter.room_number).size() - 1;

        String map = String.join("\n", drawn_map());

        assertEquals(doors_not_used, times_in(map, DungeonMap.UNEXPLORED), map);
    }

    // ---------------------------------------------------------------- 3. Only the map

    @Test
    void the_map_command_shows_the_map_and_legend_without_mentioning_items_left_in_the_room() {
        Tile beside_player = players_tile().north();
        first_room().place_item(item("Cheese"), beside_player.x(), beside_player.y());

        play(OPEN_MAP);

        assertTrue(printed().contains("[ X ]-[ ? ]"));
        assertTrue(printed().contains("X → PLAYER  |  ? → NOT EXPLORED"));
        assertFalse(printed().contains("Cheese"));
    }

    // ---------------------------------------------------------------- Helpers

    private void start_where_the_first_room_leads(Direction way_on) {
        int seed = 0;
        do {
            Dice.use_seed(++seed);
            Darklighter.dungeon = new Dungeon(player);
        } while (!first_room().has_door(way_on));
        Darklighter.room_number = FIRST_ROOM;
        first_room().enter_room();
        make_room_empty();
    }

    private static void explore_every_room_of(Dungeon dungeon) {
        for (int room_number = FIRST_ROOM; room_number <= dungeon.get_size(); room_number++) { dungeon.get_room(room_number).enter_room(); }
    }

    private static Room first_room() { return Darklighter.dungeon.get_room(FIRST_ROOM); }

    private static DungeonMap map() { return new DungeonMap(Darklighter.dungeon, Darklighter.room_number); }

    /**
     * Without colours, or the space around it
     */
    private static List<String> drawn_map() { return without_colours(map().draw()).lines().map(String::strip).toList(); }

    private static String without_colours(String text) { return text.replaceAll("\u001B\\[[0-9;]*m", ""); }

    private static int times_in(String text, String part) {
        return (int) IntStream.range(0, text.length()).filter(start -> text.startsWith(part, start)).count();
    }
}
