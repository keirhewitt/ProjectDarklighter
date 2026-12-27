package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules of fire:
 *  1. It spreads to flammable things, one tile each turn
 *  2. It burns them away
 *  3. Water stops it
 *  4. Oil makes anything that absorbs it burn
 *  5. A turn is one step by the player
 *  6. It hurts whoever is standing in it
 */
class FireTest extends GameTest {

    private static final int LONG_ENOUGH_TO_BURN_ANYTHING = Item.TURNS_TO_BURN * 5;

    private Room room;

    @BeforeEach
    void start_in_an_empty_room() {
        room = player.getCurrent_room();
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) {
                room.encounter_completed(x, y);         // Turns doors and encounters into free tiles
            }
        }
    }

    // ---------------------------------------------------------------- 1. Fire spreads to flammable things

    @Test
    void fire_spreads_to_its_own_tile_and_the_four_next_to_it() {
        place(lit(torch()), CENTRE_TILE);
        Item on_same_tile = place(cloth(), CENTRE_TILE);
        Item to_the_north = place(cloth(), CENTRE_TILE.north());
        Item to_the_south = place(cloth(), CENTRE_TILE.south());
        Item to_the_west = place(cloth(), CENTRE_TILE.west());
        Item to_the_east = place(cloth(), CENTRE_TILE.east());

        pass_one_turn();

        assertOnFire(on_same_tile);
        assertOnFire(to_the_north);
        assertOnFire(to_the_south);
        assertOnFire(to_the_west);
        assertOnFire(to_the_east);
    }

    @Test
    void fire_does_not_spread_diagonally() {
        place(lit(torch()), CENTRE_TILE);
        Item diagonal = place(cloth(), CENTRE_TILE.north().west());

        pass_one_turn();

        assertNotOnFire(diagonal);
    }

    @Test
    void fire_travels_one_tile_each_turn() {
        place(lit(torch()), CENTRE_TILE);
        Item one_tile_away = place(cloth(), CENTRE_TILE.east());
        Item two_tiles_away = place(cloth(), CENTRE_TILE.east().east());

        pass_one_turn();
        assertOnFire(one_tile_away);
        assertNotOnFire(two_tiles_away);

        pass_one_turn();
        assertOnFire(two_tiles_away);
    }

    @Test
    void fire_does_not_spread_through_the_wall_to_the_other_side_of_the_room() {
        int first = 0;
        int last = Room.SIZE - 1;
        Tile end_of_a_row = new Tile(CENTRE_TILE.x(), last);
        Tile start_of_the_next_row = new Tile(CENTRE_TILE.x() + 1, first);
        place(lit(torch()), end_of_a_row);
        Item cloth = place(cloth(), start_of_the_next_row);

        pass_one_turn();

        assertNotOnFire(cloth);
    }

    @Test
    void an_unlit_torch_does_not_start_a_fire() {
        place(torch(), CENTRE_TILE);
        Item cloth = place(cloth(), CENTRE_TILE);

        pass_one_turn();

        assertNotOnFire(cloth);
    }

    @Test
    void cloth_paper_and_wood_in_the_game_are_flammable_but_metal_is_not() {
        assertTrue(game_item("Cloth").can_catch_fire());
        assertTrue(game_item("Scrap of Paper").can_catch_fire());
        assertTrue(game_item("Wooden Bowl").can_catch_fire());
        assertTrue(game_item("Basket").can_catch_fire());
        assertTrue(game_item("Quill").can_catch_fire());

        assertFalse(game_item("Hammer").can_catch_fire());
    }

    // ---------------------------------------------------------------- 2. Fire burns things away

    @Test
    void burning_things_last_until_their_time_is_up_and_are_then_gone() {
        Item cloth = place(lit(cloth()), CENTRE_TILE);

        pass_turns(Item.TURNS_TO_BURN - 1);
        assertItemIsStillOnTile(cloth, CENTRE_TILE);

        pass_one_turn();
        assertItemIsNoLongerOnTile(cloth, CENTRE_TILE);
    }

    @Test
    void torches_keep_burning() {
        Item torch = place(lit(torch()), CENTRE_TILE);

        pass_turns(LONG_ENOUGH_TO_BURN_ANYTHING);

        assertItemIsStillOnTile(torch, CENTRE_TILE);
        assertOnFire(torch);
    }

    @Test
    void things_that_are_not_flammable_survive() {
        place(lit(torch()), CENTRE_TILE);
        Item pebble = place(item("Pebble"), CENTRE_TILE);

        pass_turns(LONG_ENOUGH_TO_BURN_ANYTHING);

        assertNotOnFire(pebble);
        assertItemIsStillOnTile(pebble, CENTRE_TILE);
    }

    @Test
    void fire_carries_on_burning_after_loading_a_save() throws Exception {
        place(lit(cloth()), CENTRE_TILE);
        pass_one_turn();

        SaveGame.save();
        SaveGame.load();
        room = Darklighter.player.getCurrent_room();

        assertTrue(room.is_burning(CENTRE_TILE.x(), CENTRE_TILE.y()));
        pass_turns(Item.TURNS_TO_BURN - 1);             // One turn had already passed before saving
        assertTrue(room.items_at(CENTRE_TILE.x(), CENTRE_TILE.y()).isEmpty());
    }

    // ---------------------------------------------------------------- 3. Water stops fire

    @Test
    void wet_things_do_not_catch_fire() {
        place(lit(torch()), CENTRE_TILE);
        Item wet_cloth = place(cloth(), CENTRE_TILE);
        wet_cloth.soak(tea());

        pass_turns(LONG_ENOUGH_TO_BURN_ANYTHING);

        assertNotOnFire(wet_cloth);
        assertItemIsStillOnTile(wet_cloth, CENTRE_TILE);
    }

    @Test
    void soaking_something_puts_it_out() {
        Item cloth = lit(cloth());

        cloth.soak(tea());

        assertNotOnFire(cloth);
    }

    // ---------------------------------------------------------------- 4. Oil makes anything that absorbs it burn

    @Test
    void cloth_soaked_in_oil_can_still_catch_fire() {
        Item cloth = cloth();

        cloth.soak(oil());

        assertTrue(cloth.can_catch_fire());
    }

    @Test
    void something_absorbent_that_does_not_normally_burn_can_catch_fire_once_soaked_in_oil() {
        Item bread = bread();
        assertFalse(bread.can_catch_fire());

        bread.soak(oil());

        assertTrue(bread.can_catch_fire());
    }

    @Test
    void something_that_does_not_absorb_cannot_be_made_flammable_with_oil() {
        Item pebble = item("Pebble");

        pebble.soak(oil());

        assertFalse(pebble.can_catch_fire());
    }

    @Test
    void only_the_last_liquid_something_was_soaked_in_matters() {
        Item bread = bread();

        bread.soak(oil());
        bread.soak(tea());
        assertFalse(bread.can_catch_fire());

        bread.soak(oil());
        assertTrue(bread.can_catch_fire());
    }

    @Test
    void a_lit_torch_sets_fire_to_oil_soaked_bread_and_burns_it_away() {
        Item bread = place(bread(), CENTRE_TILE);
        bread.soak(oil());
        place(lit(torch()), CENTRE_TILE);

        pass_one_turn();
        assertOnFire(bread);

        pass_turns(Item.TURNS_TO_BURN);
        assertItemIsNoLongerOnTile(bread, CENTRE_TILE);
    }

    @Test
    void player_can_tell_from_the_name_if_something_is_oily_damp_or_lit() {
        Item cloth = cloth();

        cloth.soak(tea());
        assertEquals("Cloth (damp)", cloth.getName());

        cloth.soak(oil());
        assertEquals("Cloth (oil)", cloth.getName());

        cloth.set_alight();
        assertEquals("Cloth (lit)", cloth.getName());
    }

    // ---------------------------------------------------------------- 5. A turn is one step by the player

    @Test
    void a_turn_passes_when_the_player_takes_a_step() throws Exception {
        place(lit(torch()), CENTRE_TILE);
        Item cloth = place(cloth(), CENTRE_TILE);
        Tile tile_ahead = players_tile().north();

        step_north();

        assertEquals(tile_ahead, players_tile());
        assertOnFire(cloth);
    }

    @Test
    void walking_into_a_wall_does_not_take_a_turn() throws Exception {
        place(lit(torch()), CENTRE_TILE);
        Item cloth = place(cloth(), CENTRE_TILE);
        Tile tile_by_the_south_wall = players_tile();   // Where the player enters every room

        step_south();

        assertEquals(tile_by_the_south_wall, players_tile());
        assertNotOnFire(cloth);
    }

    @Test
    void player_can_see_a_fire_across_the_dark_room() {
        place(lit(cloth()), CENTRE_TILE.north());

        room.print_grid();

        String dangerous_fire = StyleHelper.RED + "^";
        assertTrue(printed().contains(dangerous_fire));
    }

    @Test
    void player_is_told_only_once_what_the_fire_did() {
        place(lit(torch()), CENTRE_TILE);
        place(cloth(), CENTRE_TILE);
        pass_one_turn();

        room.print_grid();
        String first_look = printed();
        room.print_grid();
        String second_look = printed().substring(first_look.length());

        assertTrue(first_look.contains("catches fire!"));
        assertFalse(second_look.contains("catches fire!"));
    }

    // ---------------------------------------------------------------- 6. Fire hurts whoever is standing in it

    @Test
    void stepping_into_a_fire_hurts_the_player_and_tells_them() throws Exception {
        place(lit(cloth()), players_tile().north());
        int health_before = health_of(player);

        step_north();
        room.print_grid();

        assertEquals(health_before - Room.FIRE_DAMAGE, health_of(player));
        assertTrue(printed().contains("The fire burns Bob"));
    }

    @Test
    void something_catching_fire_as_the_player_arrives_does_not_hurt_them() throws Exception {
        Tile tile_ahead = players_tile().north();
        Item cloth_ahead = place(cloth(), tile_ahead);
        place(lit(cloth()), tile_ahead.west());
        int health_before = health_of(player);

        step_north();

        assertOnFire(cloth_ahead);
        assertEquals(health_before, health_of(player));
    }

    @Test
    void stepping_over_a_lit_torch_is_safe() throws Exception {
        place(lit(torch()), players_tile().north());
        int health_before = health_of(player);

        step_north();

        assertEquals(health_before, health_of(player));
    }

    @Test
    void player_can_die_in_a_fire_and_is_told_why_first() throws Exception {
        player.getHealth().setStat_level(Room.FIRE_DAMAGE);
        place(lit(cloth()), players_tile().north());

        step_north();

        assertTrue(player.hasDied());
        int told_about_the_fire = printed().indexOf("The fire burns Bob");
        int told_they_died = printed().indexOf("Bob has died!");
        assertTrue(told_about_the_fire >= 0, "The player should be told about the fire");
        assertTrue(told_about_the_fire < told_they_died, "The cause should come before the death");
    }

    @Test
    void a_round_of_fighting_in_a_fire_hurts_both_sides() {
        Enemy rat = rat();
        int more_than_the_fire_takes = Room.FIRE_DAMAGE + 1;
        set_full_health(rat, more_than_the_fire_takes);
        place(lit(cloth()), players_tile());
        int player_health_before = health_of(player);
        int rat_health_before = health_of(rat);

        Darklighter.fire_burns_fighters(player, rat);

        assertEquals(player_health_before - Room.FIRE_DAMAGE, health_of(player));
        assertEquals(rat_health_before - Room.FIRE_DAMAGE, health_of(rat));
    }

    /**
     * Plays a whole fight, so it takes several seconds because of the pauses in combat
     */
    @Test
    void an_enemy_killed_by_fire_ends_the_fight_and_counts_as_a_kill() throws Exception {
        String flee = "4";                              // Does nothing yet, so only the fire can hurt the rat
        int enough_to_survive_the_rat = 100;
        Enemy rat = rat();
        set_full_health(rat, Room.FIRE_DAMAGE);
        set_full_health(player, enough_to_survive_the_rat);
        place(lit(cloth()), players_tile());
        type(flee);                                     // Only asked for if the player gets the first turn

        Darklighter.fight(player, rat);

        assertTrue(rat.hasDied());
        assertFalse(player.hasDied());
        assertEquals(1, Darklighter.enemies_killed);
    }

    // ---------------------------------------------------------------- Helpers

    private static Item cloth()                 { return item("Cloth", ItemType.FUEL, ItemType.ABSORBS); }

    private static Item torch()                 { return item("Torch", ItemType.FLAME, ItemType.FUEL); }

    private static Item tea()                   { return item("Tea", ItemType.SOAKS); }

    private static Item oil()                   { return game_item("Oil"); }

    private static Item bread()                 { return item("Bread", ItemType.ABSORBS); }

    private static Item game_item(String name)  { return DB_.NORMAL_ITEM.get(name); }

    private Enemy rat() {
        int first_room = 1;                             // Enemies are weakest here
        return new Enemy("Rat", "Rat", player, first_room);
    }

    private static Item lit(Item item) {
        item.set_alight();
        return item;
    }

    private Item place(Item item, Tile tile) {
        room.place_item(item, tile.x(), tile.y());
        return item;
    }

    private void pass_one_turn()                { room.tick(); }

    private void pass_turns(int turns) {
        for (int turn = 0; turn < turns; turn++) { pass_one_turn(); }
    }

    private void step_north() throws Exception  { Darklighter.move(player::move_north); }

    private void step_south() throws Exception  { Darklighter.move(player::move_south); }

    private static void assertOnFire(Item item) {
        assertTrue(item.alight, item.real_name() + " should be on fire");
    }

    private static void assertNotOnFire(Item item) {
        assertFalse(item.alight, item.real_name() + " should not be on fire");
    }

    private void assertItemIsStillOnTile(Item item, Tile tile) {
        assertTrue(room.items_at(tile.x(), tile.y()).contains(item), item.real_name() + " should still be on the tile");
    }

    private void assertItemIsNoLongerOnTile(Item item, Tile tile) {
        assertFalse(room.items_at(tile.x(), tile.y()).contains(item), item.real_name() + " should no longer be on the tile");
    }
}
