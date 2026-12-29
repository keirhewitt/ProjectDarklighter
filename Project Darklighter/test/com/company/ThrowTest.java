package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for throwing things at enemies:
 *  1. An item stops at the first enemy in its way, and lands on their tile
 *  2. An enemy further away than the item can be thrown isn't reached
 *  3. The item isn't used up, so throwing something that burns can set fire to what the enemy is standing on
 *
 *  4. Afterwards the player goes straight back to the map, which says what happened and shows items under enemies
 *  5. Potions, oil and fire do the same to an enemy they hit as they would in a fight, and can miss just as easily.
 *     Oil is used up if it hits, and lands at the enemy's feet if it misses. Potions always break, and are wasted
 *     unless they hit
 *
 *  6. Something that hits a wall falls at the player's feet, or breaks. Anything that lands in the river is lost
 *
 * The player always throws north here, from the middle of the bottom row. Nothing misses unless the test says so.
 */
class ThrowTest extends GameTest {

    private static final String THROW_FROM_INVENTORY = "4";                // In the menu for an ordinary item
    private static final String THROW_POTION_FROM_INVENTORY = "5";
    private static final String NORTH = "w";
    private static final double TOO_HEAVY_TO_THROW_FAR = 5;               // Only one tile

    private Room room;

    @BeforeEach
    void start_in_an_empty_room() {
        room = new Room(player);
        room.enter_room();
        make_room_empty();
        leave_nothing_to_chance();
    }

    // ---------------------------------------------------------------- 1. Stopping at an enemy

    @Test
    void a_thrown_item_lands_on_the_tile_of_an_enemy_in_its_way() throws Exception {
        Item cheese = item("Cheese");
        Tile rats_tile = tiles_north_of_player(IO.throw_range(cheese) - 1);
        place(rat(), rats_tile);

        throw_north(cheese);

        assertItemIsOnTile(cheese, rats_tile);
        assertTrue(shown_with_map().contains("hits Rat and falls at their feet."));
    }

    @Test
    void a_thrown_item_does_not_fly_past_one_enemy_to_reach_another() throws Exception {
        Item cheese = item("Cheese");
        Tile nearest_enemy = tiles_north_of_player(IO.throw_range(cheese) - 1);
        Tile furthest_enemy = tiles_north_of_player(IO.throw_range(cheese));
        place(rat(), nearest_enemy);
        place(rat(), furthest_enemy);

        throw_north(cheese);

        assertItemIsOnTile(cheese, nearest_enemy);
    }

    // ---------------------------------------------------------------- 2. Out of reach

    @Test
    void an_enemy_at_the_very_end_of_a_throw_is_hit() throws Exception {
        Item cheese = item("Cheese");
        place(rat(), tiles_north_of_player(IO.throw_range(cheese)));

        throw_north(cheese);

        assertTrue(shown_with_map().contains("hits Rat"));
    }

    @Test
    void a_thrown_item_falls_short_of_an_enemy_that_is_too_far_away() throws Exception {
        Item cheese = item("Cheese");
        place(rat(), tiles_north_of_player(IO.throw_range(cheese) + 1));

        throw_north(cheese);

        assertItemIsOnTile(cheese, tiles_north_of_player(IO.throw_range(cheese)));
        assertFalse(shown_with_map().contains("hits Rat"));
    }

    // ---------------------------------------------------------------- 3. Throwing fire

    @Test
    void a_lit_torch_that_misses_an_enemy_standing_on_cloth_still_burns_them() throws Exception {
        make_happen(Gamble.MISS);
        Item torch = item("Torch", ItemType.FLAME, ItemType.FUEL);
        torch.set_alight();
        Enemy rat = rat();
        Tile rats_tile = tiles_north_of_player(1);
        place(rat, rats_tile);
        room.place_item(item("Cloth", ItemType.FUEL), rats_tile.x(), rats_tile.y());
        int health_before = health_of(rat);

        throw_north(torch);
        room.tick();                                        // The cloth catches fire
        room.tick();                                        // Then it burns the rat

        assertEquals(health_before - Room.FIRE_DAMAGE, health_of(rat));
    }

    // ---------------------------------------------------------------- 4. Seeing what happened

    @Test
    void after_a_throw_the_player_goes_back_to_the_map_instead_of_the_inventory() throws Exception {
        Item cheese = item("Cheese");
        player.add_to_inventory(cheese);
        type(THROW_FROM_INVENTORY, NORTH);

        IO.item_options(cheese, player);

        assertFalse(printed().contains("Going back to inventory"));
    }

    @Test
    void deciding_not_to_throw_goes_back_to_the_inventory() throws Exception {
        Item cheese = item("Cheese");
        player.add_to_inventory(cheese);
        type(THROW_FROM_INVENTORY, CANCEL, CANCEL);

        IO.item_options(cheese, player);

        assertTrue(printed().contains("Choose an item"));
    }

    @Test
    void the_map_marks_an_enemy_with_an_item_at_their_feet() throws Exception {
        String enemy = StyleHelper.PURPLE + rat().map_symbol() + StyleHelper.RESET;
        String item_mark = StyleHelper.GREEN + "*" + StyleHelper.RESET;
        place(rat(), tiles_north_of_player(1));
        assertFalse(map_in_colour().contains(enemy + item_mark));

        throw_north(item("Cheese"));

        assertTrue(map_in_colour().contains(enemy + item_mark));
    }

    // ---------------------------------------------------------------- 5. Potions, oil and fire

    @Test
    void a_poison_thrown_from_a_distance_poisons_the_enemy_it_hits_and_is_used_up() throws Exception {
        Formula poison = player.get_alchemy().menial_poison;
        Enemy rat = healthy_rat_within_reach();

        throw_north(poison);

        assertTrue(rat.getActive_status_effects().containsKey(rat.menial_p));
        assertUsedUp(poison);
        assertTrue(shown_with_map().contains("Menial Poison shatters, and splashes all over Rat!"));
    }

    @Test
    void a_healing_potion_heals_the_enemy_it_hits() throws Exception {
        Formula elixir = player.get_alchemy().mini_health_elixir;
        Enemy rat = healthy_rat_within_reach();
        int full_health = elixir.getAmount_affected() + 1;
        set_full_health(rat, full_health);
        rat.loseHealth(elixir.getAmount_affected());

        throw_north(elixir);

        assertEquals(full_health, health_of(rat));
    }

    @Test
    void an_oil_for_weapons_does_nothing_to_an_enemy_and_is_not_used_up() throws Exception {
        Formula weapon_oil = player.get_alchemy().truer_strike_oil;
        Enemy rat = healthy_rat_within_reach();

        throw_north(weapon_oil);

        assertItemIsOnTile(weapon_oil, rats_tile());
        assertTrue(rat.getActive_status_effects().isEmpty());
    }

    @Test
    void lamp_oil_thrown_from_a_distance_covers_the_enemy_it_hits_and_is_used_up() throws Exception {
        Item oil = new Item(DB_.NORMAL_ITEM.get("Oil"));
        Enemy rat = healthy_rat_within_reach();

        throw_north(oil);

        assertTrue(rat.is_covered_in_oil());
        assertUsedUp(oil);
    }

    @Test
    void a_lit_torch_thrown_from_a_distance_sets_the_enemy_it_hits_on_fire() throws Exception {
        Item torch = new Item(DB_.NORMAL_ITEM.get("Torch"));
        torch.set_alight();
        Enemy rat = healthy_rat_within_reach();

        throw_north(torch);

        assertTrue(rat.is_on_fire());
        assertItemIsOnTile(torch, rats_tile());
    }

    @Test
    void a_potion_that_misses_breaks_on_the_ground_and_tells_the_player_it_is_wasted() throws Exception {
        make_happen(Gamble.MISS);
        Formula poison = player.get_alchemy().menial_poison;
        Enemy rat = healthy_rat_within_reach();

        throw_north(poison);

        assertTrue(rat.getActive_status_effects().isEmpty());
        assertUsedUp(poison);
        assertTrue(shown_with_map().contains("Menial Poison misses Rat, breaks on the ground and is wasted!"));
    }

    @Test
    void a_potion_thrown_where_there_is_no_enemy_breaks_on_the_ground_and_is_wasted() throws Exception {
        Formula poison = player.get_alchemy().menial_poison;

        throw_north(poison);

        Tile where_it_landed = tiles_north_of_player(IO.throw_range(poison));
        assertTrue(room.items_at(where_it_landed.x(), where_it_landed.y()).isEmpty());
        assertTrue(shown_with_map().contains("Menial Poison breaks on the ground and is wasted!"));
    }

    @Test
    void lamp_oil_that_misses_lands_at_the_enemys_feet_where_it_can_still_burn() throws Exception {
        make_happen(Gamble.MISS);
        Item oil = new Item(DB_.NORMAL_ITEM.get("Oil"));
        Enemy rat = healthy_rat_within_reach();

        throw_north(oil);

        assertFalse(rat.is_covered_in_oil());
        assertItemIsOnTile(oil, rats_tile());
    }

    @Test
    void a_throw_from_a_distance_is_as_likely_to_miss_as_an_attack() throws Exception {
        Enemy rat = healthy_rat_within_reach();

        throw_north(item("Cheese"));

        boolean critical = false;
        assertEquals(Fight.miss_chance(player, rat, critical), last_chance_of(Gamble.MISS));
    }

    // ---------------------------------------------------------------- 6. Walls and the river

    @Test
    void something_thrown_at_a_wall_falls_at_the_players_feet() throws Exception {
        stand_against_the_north_wall();
        Item cheese = item("Cheese");

        throw_north(cheese);

        assertItemIsOnTile(cheese, players_tile());
        assertTrue(shown_with_map().contains("Cheese hits the wall and falls at " + PLAYER_NAME + "'s feet."));
    }

    @Test
    void a_potion_thrown_at_a_wall_breaks_and_is_wasted() throws Exception {
        stand_against_the_north_wall();
        Formula poison = player.get_alchemy().menial_poison;

        throw_north(poison);

        assertTrue(room.items_at(players_tile().x(), players_tile().y()).isEmpty());
        assertTrue(shown_with_map().contains("Menial Poison breaks against the wall and is wasted!"));
    }

    @Test
    void something_that_lands_in_the_river_is_swept_away() throws Exception {
        Tile river = new Tile(Room.SIZE / 2, 0);
        room = new RoomRiver(player, Direction.SOUTH);
        room.enter_room();
        stand_on(river.south());
        Item stone = item("Stone");
        stone.setWeight(TOO_HEAVY_TO_THROW_FAR);

        throw_north(stone);

        assertTrue(room.items_at(river.x(), river.y()).isEmpty());
        assertTrue(shown_with_map().contains("Stone splashes into the river and is swept away."));
    }

    // ---------------------------------------------------------------- Helpers

    private void stand_against_the_north_wall() { stand_on(new Tile(0, players_tile().y())); }

    private void stand_on(Tile tile) { player.set_current_position(tile.x(), tile.y()); }

    private Tile rats_tile() { return tiles_north_of_player(1); }

    private Enemy healthy_rat_within_reach() {
        Enemy rat = rat();
        set_full_health(rat, PLENTY_OF_HEALTH);
        place(rat, rats_tile());
        return rat;
    }

    private void assertUsedUp(Item item) {
        assertFalse(room.items_at(rats_tile().x(), rats_tile().y()).contains(item));
        assertFalse(player.getInventory().return_inventory().contains(item));
    }

    /**
     * Everything printed so far, including the map as it is now
     */
    private String shown_with_map() {
        room.print_grid();
        return printed();
    }

    private String map_in_colour() {
        room.print_grid();
        return printed_in_colour();
    }

    private void throw_north(Item item) throws Exception {
        player.add_to_inventory(item);
        if (item instanceof Formula) {
            type(THROW_POTION_FROM_INVENTORY, NORTH);
            IO.use_formula_ingredient(item);
        } else {
            type(THROW_FROM_INVENTORY, NORTH);
            IO.use_general_item(item);
        }
    }

    private Tile tiles_north_of_player(int tiles) {
        return new Tile(players_tile().x() - tiles, players_tile().y());
    }

    private void place(Enemy enemy, Tile tile) { room.place_enemy(enemy, tile.x(), tile.y()); }

    private void assertItemIsOnTile(Item item, Tile tile) {
        assertTrue(room.items_at(tile.x(), tile.y()).contains(item), item.getName() + " should be on " + tile);
    }
}
