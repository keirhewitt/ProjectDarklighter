package com.company;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules of the event log:
 *  1. A turn is one step by the player, or one round of a fight
 *  2. Things worth remembering are written down, with when and where they happened
 *  3. The story is told when the player dies
 *  4. The story belongs to one run, and is saved with it
 */
class EventLogTest extends GameTest {

    private static final String FLEE = "4";             // Does nothing yet, so the player just misses their turn
    private static final int PLENTY_OF_HEALTH = 10_000;
    private static final int UNBEATABLE_STRENGTH = 100;
    private static final int MORE_ROUNDS_THAN_ANY_FIGHT_NEEDS = 500;

    // ---------------------------------------------------------------- 1. What a turn is

    @Test
    void a_run_starts_before_the_first_turn() {
        assertEquals(0, Darklighter.event_log.getTurn());
    }

    @Test
    void each_step_is_one_turn() throws Exception {
        make_room_empty();

        step_north();
        step_north();

        assertEquals(2, Darklighter.event_log.getTurn());
    }

    @Test
    void walking_into_a_wall_is_not_a_turn() throws Exception {
        make_room_empty();

        step_south();                                   // The player starts by the south wall

        assertEquals(0, Darklighter.event_log.getTurn());
    }

    @Test
    void each_round_of_a_fight_is_one_turn() {
        Darklighter.fire_burns_fighters(player, rat());

        assertEquals(1, Darklighter.event_log.getTurn());
    }

    // ---------------------------------------------------------------- 2. What is written down

    @Test
    void entering_the_dungeon_starts_the_story() {
        assertEquals(List.of("Bob entered the dungeon"), story());
    }

    @Test
    void events_remember_when_and_where_they_happened() throws Exception {
        make_room_empty();
        step_north();
        Darklighter.next_room();

        WorldEvent reached_room_2 = last_event();

        assertEquals("Turn 1, room 2 - Bob reached room 2", reached_room_2.toString());
    }

    @Test
    void only_the_first_visit_to_a_room_is_remembered_and_counted() {
        Darklighter.next_room();
        Darklighter.previous_room();
        Darklighter.next_room();

        assertEquals(1, Collections.frequency(story(), "Bob reached room 2"));
        int first_and_second_room = 2;
        assertEquals(first_and_second_room, Darklighter.rooms_encountered);
    }

    @Test
    void killing_an_enemy_is_remembered_with_the_weapon_used() throws Exception {
        Enemy rat = rat();
        set_full_health(rat, 1);
        set_full_health(player, PLENTY_OF_HEALTH);
        player.setStrength(UNBEATABLE_STRENGTH);
        player.unequip_weapon();                        // Leaves the player with their fists
        String attack = "1";
        type_every_round(attack, number_of_ability("Punch"));

        Darklighter.fight(player, rat);

        assertStoryIncludes("Bob killed Rat with Fists");
    }

    @Test
    void being_killed_by_an_enemy_is_remembered() throws Exception {
        Enemy rat = rat();
        String rats_weapon = rat.getEquipped_weapon().getName();
        set_full_health(rat, PLENTY_OF_HEALTH);
        rat.setStrength(UNBEATABLE_STRENGTH);
        set_full_health(player, 1);
        type_every_round(FLEE);

        Darklighter.fight(player, rat);

        assertStoryIncludes("Rat killed Bob with " + rats_weapon);
    }

    @Test
    void an_enemy_that_runs_away_is_remembered() throws Exception {
        Enemy rat = rat();
        set_full_health(rat, PLENTY_OF_HEALTH);
        rat.getHealth().setStat_level(PLENTY_OF_HEALTH / 2);        // Wounded enough to sometimes run away
        rat.getInventory().return_inventory().clear();              // Nothing to heal with
        set_full_health(player, PLENTY_OF_HEALTH);
        type_every_round(FLEE);

        Darklighter.fight(player, rat);

        assertStoryIncludes("Rat fled from Bob");
    }

    @Test
    void burning_to_death_is_remembered_instead_of_a_kill() throws Exception {
        make_room_empty();
        place_fire(players_tile().north());
        player.getHealth().setStat_level(Room.FIRE_DAMAGE);

        step_north();

        assertStoryIncludes("Bob burned to death");
    }

    @Test
    void nothing_is_remembered_after_the_player_dies() throws Exception {
        make_room_empty();
        Tile tile_ahead = players_tile().north();
        place_fire(tile_ahead);
        for (int turn = 1; turn < Item.TURNS_TO_BURN; turn++) { player.getCurrent_room().tick(); }
        player.getHealth().setStat_level(Room.FIRE_DAMAGE);

        step_north();                                   // The fire would burn out on the same turn

        assertEquals("Bob burned to death", last_event().what());
    }

    @Test
    void setting_something_alight_is_remembered() throws Exception {
        Item torch = item("Torch", ItemType.FLAME);
        Item cloth = item("Cloth", ItemType.FUEL);
        type(YES);

        IO.combine_items(torch, cloth);

        assertStoryIncludes("Bob set Cloth alight");
    }

    @Test
    void deciding_not_to_set_something_alight_is_not_remembered() throws Exception {
        Item torch = item("Torch", ItemType.FLAME);
        Item cloth = item("Cloth", ItemType.FUEL);
        type(NO);

        IO.combine_items(torch, cloth);

        assertFalse(story().contains("Bob set Cloth alight"));
    }

    @Test
    void everything_a_fire_destroys_in_one_turn_is_a_single_event() {
        Room room = player.getCurrent_room();
        place_burning(item("Cloth", ItemType.FUEL), CENTRE_TILE);
        place_burning(item("Basket", ItemType.FUEL), CENTRE_TILE);

        for (int turn = 0; turn < Item.TURNS_TO_BURN; turn++) { room.tick(); }

        assertStoryIncludes("Fire destroyed Cloth, Basket");
    }

    @Test
    void levelling_up_is_remembered() {
        int lowest_starting_level = 3;
        int xp_for_level_4 = 50;
        player.setLevel(lowest_starting_level);         // Otherwise it depends on the player's random stats

        player.add_xp(xp_for_level_4);

        assertStoryIncludes("Bob reached level 4");
    }

    // ---------------------------------------------------------------- 3. Telling the story

    @Test
    void the_story_is_told_in_order_when_the_player_dies() throws Exception {
        Darklighter.next_room();
        player.loseHealth(health_of(player));
        type(ENTER, NO);                                // Enter after the story, then no to the main menu

        Darklighter.game_loop(false);

        int title = printed().indexOf("The story of your run");
        int first_event = printed().indexOf("Turn 0, room 1 - Bob entered the dungeon");
        int second_event = printed().indexOf("Turn 0, room 2 - Bob reached room 2");
        assertTrue(title >= 0, "The story should have a title");
        assertTrue(title < first_event, "The title should come first");
        assertTrue(first_event < second_event, "Events should be in the order they happened");
    }

    // ---------------------------------------------------------------- 4. One story for each run

    @Test
    void a_new_run_starts_a_new_story() throws Exception {
        make_room_empty();
        step_north();
        Darklighter.next_room();

        Darklighter.start_run("Alice");

        assertEquals(List.of("Alice entered the dungeon"), story());
        assertEquals(0, Darklighter.event_log.getTurn());
    }

    @Test
    void the_story_carries_on_after_loading_a_save() throws Exception {
        make_room_empty();
        step_north();
        SaveGame.save();
        Darklighter.start_run("Alice");

        SaveGame.load();
        Darklighter.move(Darklighter.player::move_north);
        Darklighter.next_room();

        assertEquals(List.of("Bob entered the dungeon", "Bob reached room 2"), story());
        int one_turn_before_saving_and_one_after = 2;
        assertEquals(one_turn_before_saving_and_one_after, last_event().turn());
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * What happened, without when and where
     */
    private static List<String> story() {
        return Darklighter.event_log.getEvents().stream().map(WorldEvent::what).toList();
    }

    private static WorldEvent last_event() {
        List<WorldEvent> events = Darklighter.event_log.getEvents();
        return events.get(events.size() - 1);
    }

    private static void assertStoryIncludes(String event) {
        assertTrue(story().contains(event), "'" + event + "' should be in the story, which was " + story());
    }

    private void place_fire(Tile tile) {
        place_burning(item("Cloth", ItemType.FUEL), tile);
    }

    private void place_burning(Item item, Tile tile) {
        item.set_alight();
        player.getCurrent_room().place_item(item, tile.x(), tile.y());
    }

    /**
     * Types the same answers for every round. Fights have random rolls, so there's no telling how many rounds it takes
     */
    private static void type_every_round(String... answers) {
        type(Collections.nCopies(MORE_ROUNDS_THAN_ANY_FIGHT_NEEDS, String.join("\n", answers)).toArray(new String[0]));
    }

    private String number_of_ability(String name) {
        for (Map.Entry<Integer, Ability> ability : player.compile_active_abilities_and_return().entrySet()) {
            if (ability.getValue().getName().equals(name)) {
                return String.valueOf(ability.getKey());
            }
        }
        throw new AssertionError("The player can't use " + name);
    }
}
