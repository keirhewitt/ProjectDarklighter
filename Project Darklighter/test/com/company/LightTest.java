package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for light sources found around the dungeon:
 *  1. They are lit torches beside walls, and lit candlesticks anywhere else. Torches are likelier
 *  2. They only appear where there is nothing else, and never where they would set something on fire
 *  3. They are never close together
 *  4. They light up the tiles around them, and the player can take them
 *  5. The map shows what is in the light. Tiles the player can see in the dark are grey, and hidden ones are darker
 */
class LightTest extends GameTest {

    private static final Tile CORNER = new Tile(0, 0);

    private Room room;

    @BeforeEach
    void start_in_an_empty_room() {
        room = player.getCurrent_room();
        make_room_empty();
    }

    // ---------------------------------------------------------------- 1. What appears where

    @Test
    void a_light_source_beside_a_wall_is_a_lit_torch() {
        leave_space_only_at(CORNER);

        light_up_room();

        assertEquals("Torch", light_at(CORNER).real_name());
        assertEquals(Room.LIGHT_CHANCE_BESIDE_WALL, last_chance_of(Gamble.LIGHT_SOURCE_APPEARS));
    }

    @Test
    void a_light_source_away_from_the_walls_is_a_lit_candlestick_and_less_likely_to_appear() {
        leave_space_only_at(CENTRE_TILE);

        light_up_room();

        assertEquals("Candlestick", light_at(CENTRE_TILE).real_name());
        assertEquals(Room.LIGHT_CHANCE_ELSEWHERE, last_chance_of(Gamble.LIGHT_SOURCE_APPEARS));
        assertTrue(Room.LIGHT_CHANCE_ELSEWHERE < Room.LIGHT_CHANCE_BESIDE_WALL);
    }

    @Test
    void a_light_source_anywhere_in_a_hallway_is_a_torch_as_every_tile_is_beside_a_wall() {
        enter(new RoomHallway(player, Direction.SOUTH));
        leave_space_only_at(CENTRE_TILE);

        light_up_room();

        assertEquals("Torch", light_at(CENTRE_TILE).real_name());
    }

    // ---------------------------------------------------------------- 2. Where there is space

    @Test
    void light_sources_do_not_appear_on_loot_doors_enemies_or_encounters() {
        Room busy_room = room_full_of_encounters();
        enter(busy_room);
        Tile loot = CORNER;
        Tile enemy = CENTRE_TILE;
        for (Tile tile : List.of(loot, enemy)) { room.encounter_completed(tile.x(), tile.y()); }
        room.place_item(item("Pebble"), loot.x(), loot.y());
        room.place_enemy(rat(), enemy.x(), enemy.y());
        room.add_door(Direction.NORTH, Dungeon.OUTSIDE);

        light_up_room();

        assertEquals(List.of(), lights());
    }

    @Test
    void light_sources_do_not_appear_in_a_river_or_on_its_bridge() {
        enter(new RoomRiver(player, Direction.SOUTH));

        light_up_room();

        assertFalse(lights().isEmpty());
        for (Tile light : lights()) { assertNotEquals(CENTRE_TILE.x(), light.x()); }
    }

    @Test
    void light_sources_do_not_appear_beside_loot_that_would_catch_fire() {
        leave_space_only_at(CENTRE_TILE);
        Tile beside_it = CENTRE_TILE.north();
        room.place_item(new Item(DB_.NORMAL_ITEM.get("Cloth")), beside_it.x(), beside_it.y());

        light_up_room();

        assertEquals(List.of(), lights());
    }

    // ---------------------------------------------------------------- 3. How far apart

    @Test
    void two_light_sources_never_appear_within_the_minimum_distance_of_each_other() {
        light_up_room();

        List<Tile> lights = lights();
        assertTrue(lights.size() > 1);
        for (Tile light : lights) {
            for (Tile other : lights) {
                assertTrue(light.equals(other) || steps_between(light, other) > Room.DARK_STEPS_AROUND_LIGHT, light + " and " + other);
            }
        }
    }

    @Test
    void a_second_light_source_can_appear_just_beyond_the_minimum_distance() {
        light_up_room();

        Tile first = CORNER;
        Tile next_along_the_wall = new Tile(first.x(), first.y() + Room.DARK_STEPS_AROUND_LIGHT + 1);
        assertTrue(lights().containsAll(List.of(first, next_along_the_wall)));
    }

    // ---------------------------------------------------------------- 4. What they do

    @Test
    void a_light_source_shows_every_tile_around_it_through_fog_of_war() {
        stand_far_from(CORNER);
        assertFalse(can_see(CORNER));

        place_light(CORNER);

        assertTrue(can_see(CORNER));
        assertTrue(can_see(CORNER.south().east()));
        assertFalse(can_see(CORNER.south().south()));
    }

    @Test
    void the_player_can_pick_up_a_light_source_and_it_stays_lit() {
        place_light(CORNER);
        player.set_current_position(CORNER.x(), CORNER.y());
        assertFalse(player.carries_a_light());

        IO.pick_up_items();

        assertTrue(player.carries_a_light());
        assertEquals(List.of(), lights());
    }

    // ---------------------------------------------------------------- 5. Colours on the map

    @Test
    void a_tile_beside_the_player_is_grey_on_the_map_until_a_light_source_reaches_it() {
        player.set_current_position(CENTRE_TILE.x(), CENTRE_TILE.y());
        Tile beside_player = CENTRE_TILE.west();
        assertTrue(is_grey(beside_player));

        Tile light = beside_player.west();
        place_light(light);

        assertFalse(is_grey(beside_player));
        assertTrue(is_grey(CENTRE_TILE.east()));
    }

    @Test
    void the_players_own_tile_is_grey_on_the_map_unless_they_stand_in_the_light() {
        player.set_current_position(CENTRE_TILE.x(), CENTRE_TILE.y());
        assertTrue(is_grey(players_tile()));

        place_light(players_tile().north());

        assertFalse(is_grey(players_tile()));
    }

    @Test
    void a_tile_hidden_by_fog_of_war_is_darker_than_one_the_player_can_see_in_the_dark() {
        stand_far_from(CORNER);

        assertFalse(is_grey(CORNER));
        assertTrue(map_of(CORNER).startsWith(StyleHelper.DARK_GREY));
    }

    @Test
    void an_enemy_beside_the_player_in_the_dark_is_not_drawn_in_grey() {
        player.set_current_position(CENTRE_TILE.x(), CENTRE_TILE.y());
        Tile beside_player = CENTRE_TILE.north();
        room.place_enemy(rat(), beside_player.x(), beside_player.y());

        assertTrue(is_grey(beside_player));
        assertTrue(map_of(beside_player).contains(StyleHelper.PURPLE + rat().map_symbol()));
    }

    @Test
    void a_hallway_without_a_light_source_is_dark_but_every_tile_of_a_river_room_is_lit() {
        enter(new RoomHallway(player, Direction.SOUTH));
        assertTrue(is_grey(CENTRE_TILE));

        enter(new RoomRiver(player, Direction.SOUTH));
        for (Tile tile : every_tile()) { assertFalse(is_grey(tile)); }
    }

    // ---------------------------------------------------------------- Helpers

    private boolean is_grey(Tile tile) { return map_of(tile).startsWith(StyleHelper.GREY); }

    /**
     * How the map shows this tile, including its colours
     */
    private String map_of(Tile tile) {
        int length_before = printed_in_colour().length();
        room.print_tile(tile.x(), tile.y(), tile.equals(players_tile()));
        return printed_in_colour().substring(length_before);
    }

    /**
     * A light appears everywhere that one can
     */
    private void light_up_room() {
        make_happen(Gamble.LIGHT_SOURCE_APPEARS);
        room.place_light_sources();
    }

    private void enter(Room room) {
        this.room = room;
        room.enter_room();
    }

    /**
     * Something that can't burn lies on every other tile
     */
    private void leave_space_only_at(Tile space) {
        for (Tile tile : every_tile()) {
            if (!tile.equals(space)) { room.place_item(item("Pebble"), tile.x(), tile.y()); }
        }
    }

    private Room room_full_of_encounters() {
        return new Room(player) {
            @Override
            protected double encounter_chance(int x, int y) { return CERTAIN; }
        };
    }

    private void place_light(Tile tile) { room.place_item(Darklighter.encounter.generate_lit("Torch"), tile.x(), tile.y()); }

    private Item light_at(Tile tile) {
        return room.items_at(tile.x(), tile.y()).stream().filter(item -> item.alight).findFirst().orElseThrow();
    }

    private List<Tile> lights() { return every_tile().stream().filter(tile -> room.is_burning(tile.x(), tile.y())).toList(); }

    private static List<Tile> every_tile() {
        List<Tile> tiles = new ArrayList<>();
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) { tiles.add(new Tile(x, y)); }
        }
        return tiles;
    }

    private static int steps_between(Tile tile, Tile other) { return Math.abs(tile.x() - other.x()) + Math.abs(tile.y() - other.y()); }

    private void stand_far_from(Tile tile) {
        player.set_current_position(Room.SIZE - 1 - tile.x(), Room.SIZE - 1 - tile.y());
    }

    private boolean can_see(Tile tile) { return room.can_see(tile.x(), tile.y()); }
}
