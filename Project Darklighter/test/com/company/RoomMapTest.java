package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for how the tiles of a room are drawn. LightTest has the ones for light and fog of war:
 *  1. The player, free tiles, encounters and doors each have a symbol, the same one as in the legend
 *  2. Anything on a free tile is drawn instead of that tile's symbol
 *  3. An enemy is the first letter of its name, so the player can tell which one a message is about
 *  4. The controls are only in the help, and every type of room says how to open it
 */
class RoomMapTest extends GameTest {

    private static final double CERTAIN = 1;

    private Room room;

    @BeforeEach
    void start_in_an_empty_room() {
        room = new Room(player);
        room.enter_room();
        make_room_empty();
    }

    // ---------------------------------------------------------------- 1. Symbols in the legend

    @Test
    void the_player_is_drawn_with_the_symbol_in_the_legend() {
        assertEquals("[ " + Room.PLAYER_SYMBOL + " ]", drawn(players_tile()));
        assertInLegend(Room.PLAYER_SYMBOL, "PLAYER");
    }

    @Test
    void a_free_tile_is_drawn_with_the_symbol_in_the_legend() {
        assertEquals("[ " + Room.FREE_TILE_SYMBOL + " ]", drawn(beside_player()));
        assertInLegend(Room.FREE_TILE_SYMBOL, "FREE TILE");
    }

    @Test
    void an_encounter_is_drawn_with_the_symbol_in_the_legend() {
        room = new Room(player) {
            @Override
            protected double encounter_chance(int x, int y) { return CERTAIN; }
        };
        room.enter_room();

        assertEquals("[ " + Room.ENCOUNTER_SYMBOL + " ]", drawn(beside_player()));
        assertInLegend(Room.ENCOUNTER_SYMBOL, "ENCOUNTER");
    }

    @Test
    void a_door_is_drawn_with_the_symbol_in_the_legend() {
        room.add_door(Direction.NORTH, Dungeon.OUTSIDE);
        Tile door = doorway(Direction.NORTH);
        player.set_current_position(door.south().x(), door.south().y());

        assertEquals("[ " + Room.DOOR_SYMBOL + " ]", drawn(door));
        assertInLegend(Room.DOOR_SYMBOL, "DOOR");
    }

    // ---------------------------------------------------------------- 2. On a free tile

    @Test
    void an_item_is_drawn_instead_of_the_free_tile_it_lies_on() {
        place_beside_player(item("Cheese"));

        assertEquals("[ * ]", drawn(beside_player()));
    }

    @Test
    void a_fire_is_drawn_instead_of_the_free_tile_it_burns_on() {
        Item cloth = item("Cloth", ItemType.FUEL);
        cloth.set_alight();
        place_beside_player(cloth);

        assertEquals("[ ^ ]", drawn(beside_player()));
    }

    // ---------------------------------------------------------------- 3. Enemies

    @Test
    void an_enemy_is_drawn_as_the_first_letter_of_its_name() {
        room.place_enemy(enemy_called("Vance Grave"), beside_player().x(), beside_player().y());

        assertEquals("[ V ]", drawn(beside_player()));
        assertInLegend("A-Z", "ENEMY");
    }

    @Test
    void an_enemy_whose_name_starts_with_a_quote_mark_is_drawn_as_the_letter_after_it() {
        assertEquals("S", enemy_called("'Smiley' Grave").map_symbol());
    }

    @Test
    void every_name_an_enemy_can_have_starts_with_a_single_capital_letter_on_the_map() {
        int enough_to_see_every_kind_of_name = 2000;

        for (int i = 0; i < enough_to_see_every_kind_of_name; i++) {
            String name = Darklighter.db_.generate_enemy_name();
            assertTrue(enemy_called(name).map_symbol().matches("\\p{Lu}"), name);
        }
    }

    // ---------------------------------------------------------------- 4. Controls

    @Test
    void every_type_of_room_says_how_to_open_the_help_and_leaves_the_controls_to_it() {
        for (RoomType type : RoomType.values()) {
            int already_printed = printed().length();
            Room room_of_this_type = type.create(player, Direction.SOUTH);
            room_of_this_type.enter_room();

            room_of_this_type.print_grid();

            String map = printed().substring(already_printed);
            assertTrue(map.contains("Type 'help'"), type.name());
            assertFalse(map.contains("INVENTORY") || map.contains("Inventory"), type.name());
        }
    }

    @Test
    void the_help_lists_every_command_on_the_map() {
        String help = "help";
        List<String> commands = List.of("w", "a", "s", "d", "z", "p", "i", "c", "m", "e", "f", "q");

        play(help, ENTER);

        for (String command : commands) { assertTrue(printed().contains("    " + command + " - "), command); }
    }

    // ---------------------------------------------------------------- Helpers

    private Enemy enemy_called(String name) {
        int first_room = 1;
        return new Enemy(name, "human", player, first_room);
    }

    private Tile beside_player() { return players_tile().north(); }

    private void place_beside_player(Item item) { room.place_item(item, beside_player().x(), beside_player().y()); }

    /**
     * Without its colours
     */
    private String drawn(Tile tile) {
        int already_printed = printed().length();
        room.print_tile(tile.x(), tile.y(), tile.equals(players_tile()));
        return printed().substring(already_printed).strip();
    }

    private void assertInLegend(String symbol, String meaning) {
        room.print_grid();
        assertTrue(printed().contains(symbol + " → " + meaning));
    }
}
