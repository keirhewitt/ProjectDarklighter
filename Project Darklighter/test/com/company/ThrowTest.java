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
 *
 * The player always throws north here, from the middle of the bottom row.
 */
class ThrowTest extends GameTest {

    private static final String THROW_FROM_INVENTORY = "4";                // In the menu for an ordinary item
    private static final String NORTH = "w";

    private Room room;

    @BeforeEach
    void start_in_an_empty_room() {
        room = new Room(player);
        room.enter_room();
        make_room_empty();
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
    void a_lit_torch_thrown_at_an_enemy_standing_on_cloth_burns_them() throws Exception {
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
        String keep_it = "e";
        String leave_inventory = "x";
        Item cheese = item("Cheese");
        player.add_to_inventory(cheese);
        type(THROW_FROM_INVENTORY, keep_it, leave_inventory);

        IO.item_options(cheese, player);

        assertTrue(printed().contains("Going back to inventory"));
    }

    @Test
    void the_map_marks_an_enemy_with_an_item_at_their_feet() throws Exception {
        String enemy = StyleHelper.PURPLE + "E" + StyleHelper.RESET;
        String item_mark = StyleHelper.GREEN + "*" + StyleHelper.RESET;
        place(rat(), tiles_north_of_player(1));
        assertFalse(map_in_colour().contains(enemy + item_mark));

        throw_north(item("Cheese"));

        assertTrue(map_in_colour().contains(enemy + item_mark));
    }

    // ---------------------------------------------------------------- Helpers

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
        type(THROW_FROM_INVENTORY, NORTH);
        IO.use_general_item(item);
    }

    private Tile tiles_north_of_player(int tiles) {
        return new Tile(players_tile().x() - tiles, players_tile().y());
    }

    private void place(Enemy enemy, Tile tile) { room.place_enemy(enemy, tile.x(), tile.y()); }

    private void assertItemIsOnTile(Item item, Tile tile) {
        assertTrue(room.items_at(tile.x(), tile.y()).contains(item), item.getName() + " should be on " + tile);
    }
}
