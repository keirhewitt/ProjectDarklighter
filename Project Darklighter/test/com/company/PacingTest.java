package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Fights pause between actions, so the player can follow what happens:
 *  1. Between the player's action and the enemy's
 *  2. Between an attack and its result, for suspense
 *  3. Before the player chooses, after status effects, and before each thing fire does
 *  4. But not when there is nothing to wait for, and never for long
 *
 * These tests don't really wait. Every pause is printed instead, so they can check where it comes
 */
class PacingTest extends GameTest {

    private static final String PAUSE = "<pause>";

    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_a_fight_and_print_every_pause() {
        make_room_empty();
        Darklighter.pauser = milliseconds -> System.out.println(PAUSE);
        leave_nothing_to_chance();
        rat = rat();
        set_full_health(rat, PLENTY_OF_HEALTH);
        rat.setStrength(UNBEATABLE_STRENGTH);           // So its attacks always hurt
        set_full_health(player, PLENTY_OF_HEALTH);
        player.unequip_chest_armour();                  // As armour that deflects damage adds a message, and a pause
        player.equipHeadArmour(null);
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. Between actions

    @Test
    void there_is_a_pause_between_the_players_action_and_the_enemys() {
        String round = shown_during_round(PlayerMove.BLOCK, EnemyMove.FEINT);

        assertPauseBetween("Bob raises their guard.", "was only feinting!", round);
    }

    @Test
    void there_is_a_pause_before_an_enemy_lashes_out() {
        make_happen(Gamble.LASH_OUT);
        String round = shown_during_round(PlayerMove.BLOCK, EnemyMove.WIND_UP);

        assertPauseBetween("Bob raises their guard.", "suddenly lashes out!", round);
    }

    // ---------------------------------------------------------------- 2. Suspense

    @Test
    void there_is_a_pause_between_an_attack_and_its_damage() {
        String round = shown_during_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        int pauses_before_the_attack_and_its_damage = 2;
        assertEquals(pauses_before_the_attack_and_its_damage, pauses_in(round.substring(0, round.indexOf("damage to Bob"))));
    }

    @Test
    void there_is_a_pause_before_the_player_learns_if_their_guard_held() {
        make_happen(Gamble.GUARD_HOLDS);
        String round = shown_during_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        assertPauseBetween("damage to Bob", "Bob's guard holds", round);
    }

    @Test
    void there_is_a_pause_before_the_player_learns_if_they_escaped() {
        make_happen(Gamble.ESCAPE);
        String round = shown_during_round(PlayerMove.FLEE, EnemyMove.GUARD);

        assertPauseBetween("Bob makes a run for it..", "Bob gets away", round);
    }

    @Test
    void there_is_a_pause_before_combat_profile_gives_its_answer() throws Exception {
        player.getIntelligence().setStat_level(player.combat_profile.getStat_requirement());
        make_happen(Gamble.READ_ENEMY);
        fight.enemy_move = EnemyMove.FEINT;
        type(COMBAT_PROFILE, BLOCK);

        fight.choose_player_move();

        String after_studying = printed().substring(printed().indexOf("Bob studies"));
        assertPauseBetween("closely..", "it's a feint!", after_studying);
    }

    // ---------------------------------------------------------------- 3. Other pauses

    @Test
    void there_is_a_pause_between_the_enemys_warning_and_the_players_choice() {
        start_fight_until_first_move();

        String menu = "1. Attack";
        assertTrue(printed().contains(PAUSE + System.lineSeparator() + menu));
    }

    @Test
    void there_is_a_pause_after_status_effects_do_something() {
        int turns_left = 3;
        player.getActive_status_effects().put(player.menial_p, turns_left);

        start_fight_until_first_move();

        assertPauseBetween("damage due to Menial Poison", "Status effects:", printed());
    }

    @Test
    void there_is_a_pause_before_fire_burns_the_fighters() {
        drop_burning_cloth_under_player();

        String round = shown_during_round(PlayerMove.BLOCK, EnemyMove.FEINT);

        assertPauseBetween("was only feinting!", "The fire burns", round);
    }

    @Test
    void there_is_a_pause_between_the_fire_burning_each_fighter() {
        drop_burning_cloth_under_player();

        String round = shown_during_round(PlayerMove.BLOCK, EnemyMove.FEINT);

        assertPauseBetween("The fire burns Rat", "The fire burns Bob", round);
    }

    // ---------------------------------------------------------------- 4. Not too slow

    @Test
    void there_is_no_pause_for_an_enemy_that_does_nothing() {
        String round = shown_during_round(PlayerMove.BLOCK, EnemyMove.GUARD);

        assertEquals(0, pauses_in(round));
    }

    @Test
    void every_pause_in_a_fight_is_short() {
        int two_seconds = 2000;
        Darklighter.pauser = milliseconds -> assertTrue(milliseconds <= two_seconds, milliseconds + " milliseconds is too long");
        let_player_win_against(rat);

        assertDoesNotThrow(() -> new Fight(player, rat).run());
    }

    // ---------------------------------------------------------------- Helpers

    private String shown_during_round(PlayerMove player_move, EnemyMove enemy_move) {
        int already_printed = printed().length();
        fight.play_round(player_move, enemy_move);
        return printed().substring(already_printed);
    }

    private void drop_burning_cloth_under_player() {
        Item cloth = item("Cloth", ItemType.ABSORBS);
        cloth.set_alight();
        player.getCurrent_room().place_item(cloth, players_tile().x(), players_tile().y());
    }

    private void start_fight_until_first_move() {
        type();
        assertThrows(NoSuchElementException.class, () -> new Fight(player, rat).run());
    }

    private static void assertPauseBetween(String first, String second, String shown) {
        int start = shown.indexOf(first);
        int end = shown.indexOf(second, start);
        assertTrue(start >= 0 && end > start, "Should show \"" + first + "\" then \"" + second + "\" but was:\n" + shown);
        assertTrue(shown.substring(start, end).contains(PAUSE), "Should pause before \"" + second + "\" but was:\n" + shown);
    }

    private static int pauses_in(String shown) { return shown.split(PAUSE, -1).length - 1; }
}
