package com.company;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for the sandbox, which is for trying things out by hand:
 *  1. A scenario is exactly the same every time it starts
 *  2. The player can see the whole room, and nothing in it is random. Fog of war can be turned on and off anywhere
 *  3. The player chooses a scenario from a menu, can restart it at any time, and is always told it's a sandbox
 *  4. The throwing scenario has an enemy in the middle, and something to throw every distance
 *  5. Each type of room has a scenario, where it is the same as in the real game except that its doors never open
 *  6. Another scenario is a whole dungeon without enemies or encounters, and its doors all work
 *  7. Another is a dark room with lights in it, something to burn, and lit things to throw
 *  8. The combat scenario has a still enemy of every level, and a player with every ability and piece of equipment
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
        for (Tile tile : every_tile()) { assertTrue(room.can_see(tile.x(), tile.y())); }
    }

    @Test
    void fog_of_war_can_be_turned_on_and_off_in_every_scenario() {
        for (Sandbox.Scenario scenario : Sandbox.SCENARIOS) {
            start(scenario);
            boolean fog_at_first = is_far_side_hidden();

            play(Sandbox.TOGGLE_FOG);
            assertEquals(!fog_at_first, is_far_side_hidden(), scenario.name());

            play(Sandbox.TOGGLE_FOG);
            assertEquals(fog_at_first, is_far_side_hidden(), scenario.name());
        }
    }

    @Test
    void only_the_ordinary_room_and_light_sources_scenarios_start_with_fog_of_war() {
        for (Sandbox.Scenario scenario : Sandbox.SCENARIOS) {
            start(scenario);
            boolean starts_dark = scenario == Sandbox.ORDINARY_ROOM || scenario == Sandbox.LIGHT_SOURCES;
            assertEquals(starts_dark, is_far_side_hidden(), scenario.name());
        }
    }

    @Test
    void restarting_keeps_fog_of_war_the_way_the_player_left_it() {
        play(Sandbox.TOGGLE_FOG);

        play_and_find_player(Sandbox.RESTART);

        assertTrue(is_far_side_hidden());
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

        play_and_find_player(west);
        assertNotEquals(start, players_tile());

        play_and_find_player(Sandbox.RESTART);
        assertEquals(start, players_tile());
        assertNotSame(enemy_before, enemy_in_the_middle());
        assertEquals(enemy_before.toString(), enemy_in_the_middle().toString());
    }

    @Test
    void the_player_can_go_back_and_choose_another_scenario_without_quitting() {
        int moving_enemies = Sandbox.SCENARIOS.indexOf(Sandbox.MOVING_ENEMIES) + 1;

        play(Sandbox.CHOOSE_SCENARIO, String.valueOf(moving_enemies));

        assertTrue(printed().contains("Choose a scenario"));
        assertTrue(printed().contains("SANDBOX: " + Sandbox.MOVING_ENEMIES.name()));
        assertFalse(printed().contains("Would you like to save"));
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

    @Test
    void an_enemy_in_a_scenario_where_enemies_stay_still_does_not_search_for_a_player_who_hits_it() {
        Sandbox.start(Sandbox.THROWING);
        Room room = Darklighter.player.getCurrent_room();
        Enemy rat = room.enemy_at(CENTRE_TILE.x(), CENTRE_TILE.y());

        room.search_for_player(rat);

        assertNull(rat.getTile_to_search());
    }

    // ---------------------------------------------------------------- 5. Types of room

    @Test
    void each_type_of_room_has_a_scenario() {
        assertScenarioStartsIn(Room.class, Sandbox.ORDINARY_ROOM);
        assertScenarioStartsIn(RoomHallway.class, Sandbox.HALLWAY);
        assertScenarioStartsIn(RoomRiver.class, Sandbox.RIVER_ROOM);
    }

    @Test
    void walking_through_a_door_does_nothing_whatever_the_player_answers() {
        for (Sandbox.Scenario scenario : List.of(Sandbox.ORDINARY_ROOM, Sandbox.HALLWAY, Sandbox.RIVER_ROOM)) {
            for (String answer : List.of(YES, NO)) {
                start(scenario);
                clear_the_way();
                Tile way_back = players_tile();
                Tile way_on = way_on();

                assertDoorDoesNothing(way_back, answer);
                assertDoorDoesNothing(way_on, answer);
            }
        }
        assertFalse(printed().contains("walks through the door"));
    }

    @Test
    void doors_open_again_in_a_real_run() {
        start(Sandbox.HALLWAY);

        Darklighter.start_run(PLAYER_NAME);

        assertTrue(Darklighter.doors_open);
    }

    @Test
    void the_player_can_ask_for_a_different_room_and_restart_that_one() {
        start(Sandbox.ORDINARY_ROOM);
        String first_room = layout();

        play_and_find_player(Sandbox.NEW_ROOM);
        String second_room = layout();
        assertNotEquals(first_room, second_room);

        play_and_find_player(Sandbox.RESTART);
        assertEquals(second_room, layout());
    }

    @Test
    void the_map_of_each_room_says_that_this_is_a_sandbox() {
        for (Sandbox.Scenario scenario : List.of(Sandbox.ORDINARY_ROOM, Sandbox.HALLWAY, Sandbox.RIVER_ROOM)) {
            start(scenario);
            room.print_grid();

            assertTrue(printed().contains("SANDBOX: " + scenario.name()));
        }
    }

    // ---------------------------------------------------------------- 6. Connected rooms

    @Test
    void the_connected_rooms_have_no_enemies_or_encounters_and_their_doors_open() {
        start(Sandbox.CONNECTED_ROOMS);

        for (int room_number = 1; room_number <= Darklighter.dungeon.get_size(); room_number++) {
            room = Darklighter.dungeon.get_room(room_number);
            for (Tile tile : every_tile()) {
                assertFalse(room.is_encounter(tile.x(), tile.y()));
                assertNull(room.enemy_at(tile.x(), tile.y()));
            }
        }
        go_to_the_next_room();
        assertEquals(2, Darklighter.room_number);
    }

    @Test
    void only_the_connected_rooms_scenario_has_a_dungeon_map() {
        String open_map = "m";

        start(Sandbox.CONNECTED_ROOMS);
        play(open_map);
        assertTrue(printed().contains("NOT EXPLORED"));

        start(Sandbox.HALLWAY);
        play(open_map);
        assertTrue(printed().contains("there is no map"));
    }

    // ---------------------------------------------------------------- 7. Light sources

    @Test
    void one_enemy_starts_in_the_light_and_the_other_is_hidden_by_fog_of_war() {
        start(Sandbox.LIGHT_SOURCES);

        List<Boolean> visible = every_tile().stream()
                .filter(tile -> room.enemy_at(tile.x(), tile.y()) != null)
                .map(tile -> room.can_see(tile.x(), tile.y())).toList();

        assertEquals(List.of(false, true), visible.stream().sorted().toList());
    }

    @Test
    void the_player_carries_lit_and_unlit_torches_candlesticks_cloth_and_oil() {
        start(Sandbox.LIGHT_SOURCES);

        Set<String> lit = names_of(items().stream().filter(item -> item.alight).toList());
        Set<String> unlit = names_of(items().stream().filter(item -> !item.alight).toList());

        assertEquals(Set.of("Torch", "Candlestick", "Cloth", "Oil"), lit);
        assertTrue(unlit.containsAll(lit));
    }

    @Test
    void throwing_a_lit_torch_north_sets_the_nearest_cloth_alight() {
        start(Sandbox.LIGHT_SOURCES);
        Item lit_torch = items().stream().filter(item -> item.alight && item.real_name().equals("Torch")).findFirst().orElseThrow();
        Tile nearest_cloth = CENTRE_TILE;
        Item cloth = room.items_at(nearest_cloth.x(), nearest_cloth.y()).get(0);
        String open_inventory = "i";
        String lit_torch_in_inventory = String.valueOf(items().indexOf(lit_torch) + 1);
        String throw_it = "4";
        String north = "w";
        assertFalse(cloth.alight);

        play(open_inventory, lit_torch_in_inventory, throw_it, north);

        assertTrue(cloth.alight);
    }

    // ---------------------------------------------------------------- 8. Combat

    @Test
    void the_special_abilities_scenario_has_an_enemy_with_two_weapons_and_a_weapon_master_on_either_side() {
        start(Sandbox.SPECIAL_ABILITIES);

        Enemy to_the_right = room.enemy_at(player.getCurrent_pos_x(), player.getCurrent_pos_y() + 1);
        Enemy to_the_left = room.enemy_at(player.getCurrent_pos_x(), player.getCurrent_pos_y() - 1);

        assertTrue(to_the_right.is_holding_two_weapons());
        assertTrue(to_the_left.is_weapon_master());
    }

    @Test
    void the_combat_scenario_has_one_enemy_of_every_level() {
        start(Sandbox.COMBAT);

        List<Integer> levels = tiles_with_enemies().stream().map(this::level_of_enemy_at).sorted().toList();

        assertEquals(IntStream.rangeClosed(Sandbox.WEAKEST_ENEMY_LEVEL, Sandbox.STRONGEST_ENEMY_LEVEL).boxed().toList(), levels);
    }

    @Test
    void the_letter_of_a_combat_enemy_says_what_level_it_is() {
        start(Sandbox.COMBAT);

        for (Tile tile : tiles_with_enemies()) {
            assertEquals(Sandbox.letter_for(level_of_enemy_at(tile)), room.enemy_at(tile.x(), tile.y()).map_symbol());
        }
        assertEquals("A", Sandbox.letter_for(Sandbox.WEAKEST_ENEMY_LEVEL));
    }

    @Test
    void every_combat_enemy_can_be_reached_without_fighting_another() {
        start(Sandbox.COMBAT);
        Set<Tile> reachable = new HashSet<>(Set.of(players_tile()));
        List<Tile> to_explore = new ArrayList<>(reachable);
        while (!to_explore.isEmpty()) {
            Tile tile = to_explore.remove(0);
            for (Tile next : List.of(tile.north(), tile.south(), tile.east(), tile.west())) {
                boolean is_new = every_tile().contains(next) && reachable.add(next);
                if (is_new && room.enemy_at(next.x(), next.y()) == null) { to_explore.add(next); }
            }
        }

        assertTrue(reachable.containsAll(tiles_with_enemies()));
    }

    @Test
    void combat_enemies_do_not_move() {
        start(Sandbox.COMBAT);
        List<Tile> before = tiles_with_enemies();
        String wait = "z";

        play(wait, ENTER, wait, ENTER);

        assertEquals(before, tiles_with_enemies());
    }

    @Test
    void the_combat_player_carries_every_weapon_armour_and_shield_and_wears_one_of_each() {
        start(Sandbox.COMBAT);

        Set<String> carried = names_of(items());
        assertTrue(carried.containsAll(names_of(DB_.WEAPON.values())));
        assertTrue(carried.containsAll(names_of(DB_.ARMOUR.values())));
        assertTrue(carried.containsAll(names_of(DB_.SHIELD.values())));
        for (Item worn : new Item[]{player.getEquipped_weapon(), player.getHeadArmour(), player.getChestArmour(), player.getOff_hand()}) {
            assertTrue(items().contains(worn));
        }
    }

    @Test
    void the_combat_player_can_use_every_ability_with_the_right_weapon() {
        start(Sandbox.COMBAT);
        Set<Ability> usable = new HashSet<>(player.special_abilities());
        player.unequip_weapon();
        usable.addAll(player.special_abilities());
        for (Weapon weapon : DB_.WEAPON.values()) {
            player.setEquipped_weapon(weapon);
            usable.addAll(player.special_abilities());
        }
        player.set_off_hand(DB_.getWeapon("Steel Dagger"));
        usable.addAll(player.special_abilities());

        assertEquals(Set.of(player.lunging_stab, player.pirouette_strike, player.shield_bash, player.spinning_kick, player.maul,
                player.haymaker, player.upward_slash, player.hermes_rush, player.smite, player.crossed_blades, player.akimbo_rush), usable);
    }

    @Test
    void the_recover_command_heals_the_player_and_makes_every_ability_ready() {
        start(Sandbox.COMBAT);
        player.getHealth().setStat_level(1);
        player.use_up(player.smite);

        play(Sandbox.RECOVER);

        assertEquals(player.getMaxHealth().getStat_level(), health_of(player));
        assertTrue(player.is_ready(player.smite));
    }

    // ---------------------------------------------------------------- Helpers

    private static Set<String> names_of(Collection<? extends Item> items) { return items.stream().map(Item::real_name).collect(Collectors.toSet()); }

    private void start(Sandbox.Scenario scenario) {
        Sandbox.start(scenario);
        find_player();
    }

    private void assertScenarioStartsIn(Class<? extends Room> type, Sandbox.Scenario scenario) {
        start(scenario);
        assertEquals(type, room.getClass());
    }

    /**
     * Removes the enemies and encounters, but not the doors
     */
    private void clear_the_way() {
        for (Tile tile : every_tile()) {
            room.remove_enemy(tile.x(), tile.y());
            if (room.is_open(tile.x(), tile.y()) && room.is_encounter(tile.x(), tile.y())) { room.encounter_completed(tile.x(), tile.y()); }
        }
    }

    /**
     * Whether the map hides the middle of the side opposite the player, which is part of every type of room
     */
    private boolean is_far_side_hidden() {
        Tile far_side = new Tile(Room.SIZE - 1 - players_tile().x(), Room.SIZE - 1 - players_tile().y());
        boolean player_here = false;
        String hidden_tile = StyleHelper.BLACK + "#";

        return room.drawn_tile(far_side.x(), far_side.y(), player_here).contains(hidden_tile);
    }

    private Tile way_on() {
        int door = 2;
        Tile way_back = players_tile();
        return every_tile().stream()
                .filter(tile -> !tile.equals(way_back) && describe(tile).equals(String.valueOf(door)))
                .findFirst().orElseThrow();
    }

    /**
     * Steps off the door and back onto it, as a door only asks when the player arrives
     */
    private void assertDoorDoesNothing(Tile door, String answer) {
        player.set_current_position(door.x(), door.y());
        String[] step_off_and_back = door.x() == 0 ? new String[]{"s", "w"} : door.y() == 0 ? new String[]{"d", "a"}
                : door.y() == Room.SIZE - 1 ? new String[]{"a", "d"} : new String[]{"w", "s"};

        int times_asked_before = times_asked_about_a_door();
        play(step_off_and_back[0], step_off_and_back[1], answer);

        assertEquals(times_asked_before + 1, times_asked_about_a_door());

        assertEquals(door, players_tile());
        assertSame(room, player.getCurrent_room());
        assertEquals(1, Darklighter.room_number);
    }

    private int times_asked_about_a_door() { return printed().split("walk through it\\?", -1).length - 1; }

    private String layout() {
        return String.join("", every_tile().stream().map(tile -> describe(tile) + room.enemy_at(tile.x(), tile.y())).toList());
    }

    /**
     * What is on a tile, or a wall if nothing can be there
     */
    private String describe(Tile tile) {
        return room.is_open(tile.x(), tile.y()) ? String.valueOf(room.check_tile(tile.x(), tile.y())) : "wall";
    }

    private static List<Tile> every_tile() {
        List<Tile> tiles = new ArrayList<>();
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) { tiles.add(new Tile(x, y)); }
        }
        return tiles;
    }

    private void start_again() {
        Sandbox.start(Sandbox.THROWING);
        find_player();
    }

    private void play_and_find_player(String command) {
        play(command);
        find_player();
    }

    private void find_player() {
        player = Darklighter.player;
        room = player.getCurrent_room();
    }

    private Enemy enemy_in_the_middle() { return room.enemy_at(Sandbox.MIDDLE, Sandbox.MIDDLE); }

    private List<Tile> tiles_with_enemies() {
        return every_tile().stream().filter(tile -> room.enemy_at(tile.x(), tile.y()) != null).toList();
    }

    private int level_of_enemy_at(Tile tile) { return room.enemy_at(tile.x(), tile.y()).getLevel().getStat_level(); }

    private List<Item> items() { return player.getInventory().in_order(); }

    private List<String> names_of_items() { return items().stream().map(Item::getName).toList(); }
}
