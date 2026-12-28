package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for rooms the player has left:
 *  1. Status effects and fire carry on there every turn, whether the player is exploring or fighting
 *  2. Enemies there stay where they are. Rooms the player hasn't been to yet don't change at all
 *  3. If an enemy dies there, it drops what it carried. The player is told and rewarded the next time they see the map,
 *     so never in the middle of a fight or an event
 */
class LeavingRoomsTest extends GameTest {

    private static final int FIRST_ROOM_NUMBER = 1;

    private Room first_room;
    private Enemy rat;
    private Tile rats_tile;

    @BeforeEach
    void start_with_a_healthy_rat_in_the_first_room() {
        make_room_empty();
        leave_nothing_to_chance();
        set_full_health(player, PLENTY_OF_HEALTH);
        first_room = player.getCurrent_room();
        rat = rat();
        rats_tile = players_tile().north();
        set_full_health(rat, PLENTY_OF_HEALTH);
        first_room.place_enemy(rat, rats_tile.x(), rats_tile.y());
    }

    // ---------------------------------------------------------------- 1. What carries on

    @Test
    void poison_keeps_hurting_an_enemy_after_the_player_leaves_the_room() throws Exception {
        rat.add_status_effect(rat.menial_p);
        leave_for_the_next_room();

        Darklighter.wait_a_turn();

        assertEquals(PLENTY_OF_HEALTH - rat.poison_damage_per_turn(rat.menial_p), health_of(rat));
    }

    @Test
    void poison_keeps_hurting_an_enemy_while_the_player_fights_in_another_room() {
        rat.add_status_effect(rat.menial_p);
        leave_for_the_next_room();

        Darklighter.fire_burns_fighters(player, rat());         // The end of every round

        assertEquals(PLENTY_OF_HEALTH - rat.poison_damage_per_turn(rat.menial_p), health_of(rat));
    }

    @Test
    void fire_keeps_spreading_after_the_player_leaves_the_room() throws Exception {
        Item torch = new Item(DB_.NORMAL_ITEM.get("Torch"));
        Item cloth = new Item(DB_.NORMAL_ITEM.get("Cloth"));
        torch.set_alight();
        first_room.place_item(torch, rats_tile.x(), rats_tile.y());
        first_room.place_item(cloth, rats_tile.x(), rats_tile.y());
        leave_for_the_next_room();

        Darklighter.wait_a_turn();

        assertTrue(cloth.alight);
    }

    // ---------------------------------------------------------------- 2. What doesn't

    @Test
    void enemies_do_not_move_after_the_player_leaves_the_room() throws Exception {
        make_happen(Gamble.ENEMY_WANDERS);
        leave_for_the_next_room();

        Darklighter.wait_a_turn();

        assertSame(rat, first_room.enemy_at(rats_tile.x(), rats_tile.y()));
    }

    @Test
    void nothing_happens_in_a_room_before_the_player_has_been_there() throws Exception {
        first_room.remove_enemy(rats_tile.x(), rats_tile.y());
        Room unvisited_room = Darklighter.dungeon.get_room(Darklighter.room_number + 1);
        unvisited_room.place_enemy(rat, rats_tile.x(), rats_tile.y());
        rat.add_status_effect(rat.menial_p);

        Darklighter.wait_a_turn();

        assertEquals(PLENTY_OF_HEALTH, health_of(rat));
    }

    // ---------------------------------------------------------------- 3. Deaths

    @Test
    void the_player_is_rewarded_for_a_death_in_another_room_the_next_time_they_see_the_map() throws Exception {
        poison_rat_enough_to_kill_it_next_turn();
        leave_for_the_next_room();

        String wait = "z";
        play(wait);

        assertRewardedForRat();
        assertTrue(printed().contains("Rat died in room " + FIRST_ROOM_NUMBER + "!"));
    }

    @Test
    void a_death_in_another_room_during_a_fight_is_not_rewarded_until_the_player_is_back_on_the_map() {
        poison_rat_enough_to_kill_it_next_turn();
        leave_for_the_next_room();

        Darklighter.fire_burns_fighters(player, rat());         // The end of every round
        assertTrue(rat.hasDied());
        assertEquals(0, Darklighter.enemies_killed);
        assertFalse(printed().contains("Rat died"));

        Darklighter.show_map();
        assertRewardedForRat();
    }

    @Test
    void a_death_in_another_room_is_only_rewarded_once() throws Exception {
        poison_rat_enough_to_kill_it_next_turn();
        leave_for_the_next_room();
        Darklighter.wait_a_turn();

        Darklighter.show_map();
        Darklighter.show_map();
        Darklighter.previous_room();
        Darklighter.show_map();

        assertEquals(1, Darklighter.enemies_killed);
    }

    @Test
    void an_enemy_that_dies_while_the_player_is_away_leaves_its_loot_where_it_died() throws Exception {
        Item cheese = item("Cheese");
        rat.getInventory().return_inventory().add(cheese);
        poison_rat_enough_to_kill_it_next_turn();
        leave_for_the_next_room();

        Darklighter.wait_a_turn();

        assertNull(first_room.enemy_at(rats_tile.x(), rats_tile.y()));
        assertTrue(first_room.items_at(rats_tile.x(), rats_tile.y()).contains(cheese));
    }

    // ---------------------------------------------------------------- Helpers

    private void assertRewardedForRat() {
        assertEquals(1, Darklighter.enemies_killed);
        assertTrue(printed().contains(PLAYER_NAME + " gains " + rat.getXpReward() + " xp"));
    }

    private void leave_for_the_next_room() {
        Darklighter.next_room();
        make_room_empty();
    }

    private void poison_rat_enough_to_kill_it_next_turn() {
        rat.getHealth().setStat_level(1);
        rat.add_status_effect(rat.menial_p);
    }
}
