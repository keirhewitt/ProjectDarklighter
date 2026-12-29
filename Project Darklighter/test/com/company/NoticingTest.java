package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for enemies noticing the player. They hunt them once they do, see EnemyMovementTest:
 *  1. What matters is whether the player is in the light, not whether the enemy is
 *  2. In the dark, an enemy only notices the player from the next tile. In the light, it does from much further away
 *  3. An enemy that is already hunting the player keeps track of them a little further into the dark
 *  4. The player is told when they are noticed, and when an enemy loses track of them
 *  5. Somebody who is on fire lights up the tiles around them
 *  6. An enemy hit by something thrown from the dark goes to where the player threw it from, even if they have moved since
 */
class NoticingTest extends GameTest {

    private Room room;
    private Enemy rat;

    @BeforeEach
    void stand_at_the_south_side_of_a_dark_empty_room() {
        room = new Room(player);
        room.enter_room();
        make_room_empty();
        rat = rat();
        leave_nothing_to_chance();
    }

    // ---------------------------------------------------------------- 1. Whose light matters

    @Test
    void an_enemy_in_the_dark_notices_a_player_standing_in_the_light() {
        light_up(players_tile());
        place_rat(Room.NOTICE_DISTANCE_IN_LIGHT);

        room.tick_and_move_enemies();

        assertTrue(rat.is_hunting());
    }

    @Test
    void an_enemy_in_the_light_does_not_notice_a_player_standing_in_the_dark() {
        light_up(tiles_north_of_player(Room.NOTICE_DISTANCE_IN_LIGHT));
        place_rat(Room.NOTICE_DISTANCE_IN_LIGHT);

        room.tick_and_move_enemies();

        assertFalse(rat.is_hunting());
    }

    // ---------------------------------------------------------------- 2. How far away

    @Test
    void an_enemy_does_not_notice_a_player_in_the_dark_from_further_than_the_next_tile() {
        place_rat(Room.NOTICE_DISTANCE_IN_DARK + 1);

        room.tick_and_move_enemies();

        assertFalse(rat.is_hunting());
    }

    @Test
    void an_enemy_notices_a_player_in_the_dark_from_the_next_tile_even_diagonally() {
        Tile diagonal = players_tile().north().east();
        room.place_enemy(rat, diagonal.x(), diagonal.y());

        room.tick_and_move_enemies();

        assertTrue(rat.is_hunting());
    }

    @Test
    void an_enemy_does_not_notice_a_player_in_the_light_from_beyond_the_maximum_distance() {
        light_up(players_tile());
        place_rat(Room.NOTICE_DISTANCE_IN_LIGHT + 1);

        room.tick_and_move_enemies();

        assertFalse(rat.is_hunting());
    }

    @Test
    void an_enemy_notices_the_player_from_a_distance_in_a_moonlit_river_room() {
        room = new RoomRiver(player, Direction.SOUTH);
        room.enter_room();
        make_room_empty();
        place_rat(Room.NOTICE_DISTANCE_IN_LIGHT);

        room.tick_and_move_enemies();

        assertTrue(rat.is_hunting());
    }

    // ---------------------------------------------------------------- 3. Keeping track

    @Test
    void an_enemy_hunting_the_player_keeps_track_of_them_when_they_step_out_of_the_light() {
        rat.set_hunting(true);
        place_rat(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK);

        room.tick_and_move_enemies();

        assertTrue(rat.is_hunting());
    }

    @Test
    void an_enemy_hunting_the_player_loses_track_of_them_beyond_the_distance_to_keep_track_in_the_dark() {
        rat.set_hunting(true);
        place_rat(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK + 1);

        room.tick_and_move_enemies();

        assertFalse(rat.is_hunting());
    }

    @Test
    void an_enemy_forgets_the_player_once_they_leave_the_room_and_come_back() {
        rat.set_hunting(true);
        place_rat(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK);

        new Room(player).enter_room();
        room.enter_room();

        assertFalse(rat.is_hunting());
    }

    // ---------------------------------------------------------------- 4. Telling the player

    @Test
    void the_player_is_told_once_when_an_enemy_they_can_see_notices_them() {
        light_up(players_tile());
        light_up(tiles_north_of_player(Room.NOTICE_DISTANCE_IN_LIGHT));
        place_rat(Room.NOTICE_DISTANCE_IN_LIGHT);

        room.tick_and_move_enemies();
        room.tick_and_move_enemies();
        room.print_grid();

        assertEquals(1, times_printed("Rat has noticed " + PLAYER_NAME + "!"));
    }

    @Test
    void the_player_is_not_told_which_enemy_noticed_them_if_fog_of_war_hides_it() {
        light_up(players_tile());
        place_rat(Room.NOTICE_DISTANCE_IN_LIGHT);

        room.tick_and_move_enemies();
        room.print_grid();

        assertEquals(1, times_printed("Something in the dark has noticed " + PLAYER_NAME + "!"));
        assertEquals(0, times_printed("Rat"));
    }

    @Test
    void the_player_is_told_when_an_enemy_loses_track_of_them() {
        rat.set_hunting(true);
        place_rat(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK + 1);

        room.tick_and_move_enemies();
        room.print_grid();

        assertEquals(1, times_printed("Something in the dark has lost track of " + PLAYER_NAME + "."));
    }

    // ---------------------------------------------------------------- 5. People on fire

    @Test
    void a_player_who_is_on_fire_is_noticed_from_as_far_away_as_one_standing_in_the_light() {
        set_full_health(player, PLENTY_OF_HEALTH);
        player.set_on_fire();
        place_rat(Room.NOTICE_DISTANCE_IN_LIGHT);

        room.tick_and_move_enemies();

        assertTrue(rat.is_hunting());
    }

    @Test
    void an_enemy_who_is_on_fire_can_be_seen_through_fog_of_war() {
        Tile rats_tile = tiles_north_of_player(Room.NOTICE_DISTANCE_IN_LIGHT);
        place_rat(Room.NOTICE_DISTANCE_IN_LIGHT);
        assertFalse(room.can_see(rats_tile.x(), rats_tile.y()));

        rat.set_on_fire();

        assertTrue(room.can_see(rats_tile.x(), rats_tile.y()));
    }

    // ---------------------------------------------------------------- 6. Being hit from the dark

    @Test
    void an_enemy_hit_by_a_thrown_item_moves_towards_where_the_player_threw_it_from() {
        place_rat(IO.throw_range(pebble()));

        throw_at_rat(pebble());
        room.tick_and_move_enemies();

        assertFalse(rat.is_hunting());
        assertSame(rat, enemy_at(tiles_north_of_player(IO.throw_range(pebble()) - 1)));
        assertTrue(shown_with_map().contains("Rat is coming to see who threw that!"));
    }

    @Test
    void an_enemy_that_a_thrown_item_misses_does_not_come_looking() {
        make_happen(Gamble.MISS);
        place_rat(IO.throw_range(pebble()));

        throw_at_rat(pebble());
        room.tick_and_move_enemies();

        assertSame(rat, enemy_at(tiles_north_of_player(IO.throw_range(pebble()))));
    }

    @Test
    void a_player_who_throws_an_item_and_moves_away_in_the_dark_is_not_found() {
        Tile thrown_from = CENTRE_TILE;
        Tile out_of_reach = new Tile(Room.SIZE - 1, Room.SIZE - 1);
        stand_on(thrown_from);
        place_rat(IO.throw_range(pebble()));
        throw_at_rat(pebble());
        stand_on(out_of_reach);

        for (int turn = 1; turn <= IO.throw_range(pebble()); turn++) { room.tick_and_move_enemies(); }

        assertSame(rat, enemy_at(thrown_from));
        assertNull(rat.getTile_to_search());
        assertFalse(rat.is_hunting());
    }

    @Test
    void an_enemy_searching_for_the_player_hunts_them_if_it_notices_them_on_the_way() {
        stand_on(CENTRE_TILE);
        place_rat(IO.throw_range(pebble()));
        throw_at_rat(pebble());

        int turns_until_it_is_on_the_next_tile = IO.throw_range(pebble()) - Room.NOTICE_DISTANCE_IN_DARK;
        for (int turn = 1; turn <= turns_until_it_is_on_the_next_tile; turn++) { room.tick_and_move_enemies(); }
        assertFalse(rat.is_hunting());
        room.tick_and_move_enemies();

        assertTrue(rat.is_hunting());
        assertNull(rat.getTile_to_search());
        assertEquals(players_tile(), CENTRE_TILE);
        assertSame(rat, enemy_at(CENTRE_TILE));
    }

    @Test
    void an_enemy_stops_searching_if_a_fire_is_in_its_way() {
        Tile rats_tile = tiles_north_of_player(IO.throw_range(pebble()));
        place_rat(IO.throw_range(pebble()));
        throw_at_rat(pebble());
        Item burning_cloth = item("Cloth", ItemType.FUEL);
        burning_cloth.set_alight();
        room.place_item(burning_cloth, rats_tile.south().x(), rats_tile.south().y());

        room.tick_and_move_enemies();

        assertSame(rat, enemy_at(rats_tile));
        assertNull(rat.getTile_to_search());
    }

    // ---------------------------------------------------------------- Helpers

    private static Item pebble() { return item("Pebble"); }

    private void throw_at_rat(Item item) { new DistantThrow(player, item, "w").resolve(); }

    private void stand_on(Tile tile) { player.set_current_position(tile.x(), tile.y()); }

    private Enemy enemy_at(Tile tile) { return room.enemy_at(tile.x(), tile.y()); }

    private String shown_with_map() {
        room.print_grid();
        return printed();
    }

    private void light_up(Tile tile) { room.place_item(Darklighter.encounter.generate_lit("Torch"), tile.x(), tile.y()); }

    private void place_rat(int tiles_north_of_player) {
        Tile tile = tiles_north_of_player(tiles_north_of_player);
        room.place_enemy(rat, tile.x(), tile.y());
    }

    private Tile tiles_north_of_player(int tiles) { return new Tile(players_tile().x() - tiles, players_tile().y()); }

    private int times_printed(String text) { return printed().split(java.util.regex.Pattern.quote(text), -1).length - 1; }
}
