package com.company;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for the sandbox, which is for trying things out by hand:
 *  1. A scenario is exactly the same every time it starts
 *  2. The player can see the whole room, and nothing in it is random
 *  3. The player chooses a scenario from a menu, can restart it at any time, and is always told it's a sandbox
 *  4. The throwing scenario has an enemy in the middle, and something to throw every distance
 */
class SandboxTest extends GameTest {

    private Room room;

    @BeforeEach
    void start_the_throwing_scenario() {
        start_again();
    }

    @AfterEach
    void leave_the_sandbox() {
        Dice.use_seed(System.nanoTime());
        Darklighter.extra_commands = Map.of();
    }

    // ---------------------------------------------------------------- 1. The same every time

    @Test
    void starting_again_gives_the_same_player_enemy_and_items() {
        String player_before = player.toString();
        String enemy_before = enemy_in_the_middle().toString();
        List<String> items_before = names_of_items();

        start_again();

        assertEquals(player_before, player.toString());
        assertEquals(enemy_before, enemy_in_the_middle().toString());
        assertEquals(items_before, names_of_items());
    }

    @Test
    void restarting_a_scenario_makes_the_dice_roll_the_same_numbers_again() {
        int enough_sides_to_never_match_by_luck = 1_000_000;
        int roll_before = new Dice().manualDiceRoll(enough_sides_to_never_match_by_luck);

        start_again();

        assertEquals(roll_before, new Dice().manualDiceRoll(enough_sides_to_never_match_by_luck));
    }

    // ---------------------------------------------------------------- 2. The room

    @Test
    void the_player_can_see_every_tile() {
        String hidden_tile = StyleHelper.BLACK + "#";

        room.print_grid();

        assertFalse(printed_in_colour().contains(hidden_tile));
    }

    @Test
    void there_are_no_doors_or_encounters() {
        int empty = 0;
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) {
                assertEquals(empty, room.check_tile(x, y), "At " + new Tile(x, y));
            }
        }
    }

    // ---------------------------------------------------------------- 3. Choosing, restarting and quitting

    @Test
    void the_menu_starts_the_scenario_the_player_chooses() {
        String first_in_the_list = "1";
        type(first_in_the_list);

        assertEquals(Sandbox.THROWING, Sandbox.choose_scenario());
        assertTrue(printed().contains("1. " + Sandbox.THROWING.name()));
    }

    @Test
    void the_restart_command_puts_everything_back_to_how_it_started() {
        Tile start = players_tile();
        Enemy enemy_before = enemy_in_the_middle();
        String west = "a";

        play(west);
        assertNotEquals(start, players_tile());

        play(Sandbox.RESTART);
        assertEquals(start, players_tile());
        assertNotSame(enemy_before, enemy_in_the_middle());
        assertEquals(enemy_before.toString(), enemy_in_the_middle().toString());
    }

    @Test
    void the_map_says_that_this_is_a_sandbox_and_how_to_restart() {
        room.print_grid();

        assertTrue(printed().contains("SANDBOX: Throwing"));
        assertTrue(printed().contains("'" + Sandbox.RESTART + "' - restart"));
    }

    // ---------------------------------------------------------------- 4. Throwing

    @Test
    void there_is_an_enemy_in_the_middle_of_the_room() {
        assertNotNull(enemy_in_the_middle());
    }

    @Test
    void the_player_has_something_for_every_distance_an_item_can_be_thrown() {
        Set<Integer> distances = items().stream().map(IO::throw_range).collect(Collectors.toSet());

        assertEquals(Set.of(1, 2, 3), distances);
    }

    // ---------------------------------------------------------------- Helpers

    private void start_again() {
        Sandbox.start(Sandbox.THROWING);
        find_player();
    }

    /**
     * Enters one command, and stops when the game asks for another
     */
    private void play(String command) {
        type(command);
        assertThrows(NoSuchElementException.class, Darklighter::take_turns_until_death);
        find_player();
    }

    private void find_player() {
        player = Darklighter.player;
        room = player.getCurrent_room();
    }

    private Enemy enemy_in_the_middle() { return room.enemy_at(Sandbox.MIDDLE, Sandbox.MIDDLE); }

    private List<Item> items() { return player.getInventory().return_inventory(); }

    private List<String> names_of_items() { return items().stream().map(Item::getName).toList(); }
}
