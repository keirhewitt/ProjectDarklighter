package com.company;

import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What takes a turn outside a fight. When a turn passes enemies move, and fire spreads and burns:
 *  1. Moving does (see EnemyMovementTest), and so does waiting
 *  2. Throwing something does, but only looking through the inventory doesn't
 *  3. An enemy can reach a player who is standing still. They are told what happened first, and can run away from it
 *
 * The enemies here are close enough to hunt the player, so they move closer every turn.
 */
class TurnTest extends GameTest {

    private static final String WAIT = "z";
    private static final String OPEN_INVENTORY = "i";
    private static final String CLOSE_INVENTORY = "x";
    private static final String FIRST_ITEM = "1";
    private static final String THROW_FROM_INVENTORY = "4";                // In the menu for an ordinary item
    private static final String NORTH = "w";

    private Room room;
    private Enemy rat;

    @BeforeEach
    void stand_in_the_middle_of_an_empty_room() {
        room = new Room(player);
        room.enter_room();
        make_room_empty();
        stand_on(CENTRE_TILE);
        rat = rat();
        player.getInventory().return_inventory().clear();
        leave_nothing_to_chance();
    }

    // ---------------------------------------------------------------- 1. Waiting

    @Test
    void waiting_lets_an_enemy_come_closer_while_the_player_stays_where_they_are() {
        place(rat, CENTRE_TILE.north().north());

        play(WAIT);

        assertIsOn(CENTRE_TILE.north(), rat);
        assertEquals(CENTRE_TILE, players_tile());
        assertTrue(printed().contains("Bob waits."));
    }

    @Test
    void fire_spreads_while_the_player_waits() {
        Tile fire = CENTRE_TILE.north().north();
        Item cloth_beside_the_fire = cloth();
        Item burning_cloth = cloth();
        burning_cloth.set_alight();
        place(burning_cloth, fire);
        place(cloth_beside_the_fire, fire.north());

        play(WAIT);

        assertTrue(cloth_beside_the_fire.alight);
    }

    @Test
    void waiting_in_a_doorway_does_not_ask_about_the_door_again() {
        Tile doorway = new Tile(Room.SIZE - 1, Room.SIZE / 2);
        room.create_standard_grid();                        // Puts the door back
        stand_on(doorway);

        play(WAIT);

        assertTrue(player.at_previous_door());
        assertTrue(printed().trim().endsWith("Enter a command >"), "The game should only ask for the next command");
    }

    // ---------------------------------------------------------------- 2. Throwing

    @Test
    void enemies_move_after_the_player_throws_something() {
        place(rat, CENTRE_TILE.north().north());
        player.add_to_inventory(item("Cheese"));

        play(OPEN_INVENTORY, FIRST_ITEM, THROW_FROM_INVENTORY, NORTH);

        assertIsOn(CENTRE_TILE.north(), rat);
    }

    @Test
    void enemies_do_not_move_while_the_player_looks_through_their_inventory() {
        Tile rats_tile = CENTRE_TILE.north().north();
        place(rat, rats_tile);

        play(OPEN_INVENTORY, CLOSE_INVENTORY);

        assertIsOn(rats_tile, rat);
    }

    // ---------------------------------------------------------------- 3. Being reached

    @Test
    void an_enemy_that_reaches_a_waiting_player_fights_them() {
        place(rat, CENTRE_TILE.north());

        play(WAIT);                                         // Then the game asks for their move in the fight

        assertTrue(printed().contains("Rat catches Bob!"));
        assertTrue(printed().contains(PlayerMove.values().length + ". Flee"));
    }

    @Test
    void the_player_is_told_what_their_throw_did_before_the_fight_it_leads_to() {
        place(rat, CENTRE_TILE.north());
        player.add_to_inventory(item("Cheese"));

        play(OPEN_INVENTORY, FIRST_ITEM, THROW_FROM_INVENTORY, NORTH);

        int throw_result = printed().indexOf("hits Rat and falls at their feet.");
        assertTrue(throw_result >= 0);
        assertTrue(printed().indexOf("Rat catches Bob!") > throw_result);
    }

    @Test
    void a_player_who_was_standing_still_runs_to_the_next_tile_when_they_flee() {
        place(rat, CENTRE_TILE.north());
        make_happen(Gamble.ESCAPE);

        play(WAIT, FLEE);

        assertIsOn(CENTRE_TILE, rat);
        assertTrue(List.of(CENTRE_TILE.north(), CENTRE_TILE.south(), CENTRE_TILE.west(), CENTRE_TILE.east())
                .contains(players_tile()));
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * Enters these commands, and stops when the game asks for another
     */
    private void play(String... commands) {
        type(commands);
        assertThrows(NoSuchElementException.class, Darklighter::take_turns_until_death);
    }

    private void stand_on(Tile tile) { player.set_current_position(tile.x(), tile.y()); }

    private static Item cloth() { return item("Cloth", ItemType.FUEL); }

    private void place(Enemy enemy, Tile tile) { room.place_enemy(enemy, tile.x(), tile.y()); }

    private void place(Item item, Tile tile) { room.place_item(item, tile.x(), tile.y()); }

    private void assertIsOn(Tile tile, Enemy enemy) {
        assertSame(enemy, room.enemy_at(tile.x(), tile.y()), enemy.getName() + " should be on " + tile);
    }
}
