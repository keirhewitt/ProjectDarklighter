package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Fights pause between actions, so the player can follow what happens:
 *  1. Between the player's action and the enemy's
 *  2. Between an attack and its result, for suspense
 *  3. Before the player chooses, after status effects and before fire
 *  4. But not when there is nothing to wait for, and never for long
 *
 * These tests don't really wait. Every pause is printed instead, so they can check where it comes
 */
class PacingTest extends GameTest {

    private static final String PAUSE = "<pause>";
    private static final int MANY_TIMES = 2000;          // Lashing out is rare

    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_a_fight_and_print_every_pause() {
        make_room_empty();
        Darklighter.pauser = milliseconds -> System.out.println(PAUSE);
        rat = rat();
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. Between actions

    @Test
    void there_is_a_pause_between_the_players_action_and_the_enemys() {
        String round = round_where(shown -> true, PlayerMove.BLOCK, EnemyMove.FEINT);

        assertPauseBetween("You raise your guard.", "It was a feint!", round);
    }

    @Test
    void there_is_a_pause_before_an_enemy_lashes_out() {
        String round = round_where(shown -> shown.contains("lashes out"), PlayerMove.BLOCK, EnemyMove.WIND_UP);

        assertPauseBetween("You raise your guard.", "suddenly lashes out!", round);
    }

    // ---------------------------------------------------------------- 2. Suspense

    @Test
    void there_is_a_pause_between_an_attack_and_its_damage() {
        String round = round_where(shown -> shown.contains("damage to Bob"), PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        int pauses_before_the_attack_and_its_damage = 2;
        assertEquals(pauses_before_the_attack_and_its_damage, pauses_in(round.substring(0, round.indexOf("damage to Bob"))));
    }

    @Test
    void there_is_a_pause_before_the_player_learns_if_their_guard_held() {
        String round = round_where(shown -> shown.contains("Your guard holds"), PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        assertPauseBetween("damage to Bob", "Your guard holds", round);
    }

    @Test
    void there_is_a_pause_before_the_player_learns_if_they_escaped() {
        String round = round_where(shown -> shown.contains("You get away"), PlayerMove.FLEE, EnemyMove.GUARD);

        assertPauseBetween("You make a run for it..", "You get away", round);
    }

    @Test
    void there_is_a_pause_before_combat_profile_gives_its_answer() throws Exception {
        String study = "7";
        player.getIntelligence().setStat_level(player.combat_profile.getStat_requirement());
        fight.enemy_move = EnemyMove.FEINT;
        type(study, BLOCK);

        fight.choose_player_move();

        String after_studying = printed().substring(printed().indexOf("You study"));
        String answer = after_studying.contains("it's a feint!") ? "it's a feint!" : "you can't read them";
        assertPauseBetween("closely..", answer, after_studying);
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

        String round = round_where(shown -> true, PlayerMove.BLOCK, EnemyMove.FEINT);

        assertPauseBetween("It was a feint!", "The fire burns", round);
    }

    // ---------------------------------------------------------------- 4. Not too slow

    @Test
    void there_is_no_pause_for_an_enemy_that_does_nothing() {
        String round = round_where(shown -> !shown.contains("lashes out"), PlayerMove.BLOCK, EnemyMove.GUARD);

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

    /**
     * Plays the same round until it goes the way the test needs
     */
    private String round_where(Predicate<String> what_is_needed, PlayerMove player_move, EnemyMove enemy_move) {
        for (int i = 0; i < MANY_TIMES; i++) {
            set_full_health(player, PLENTY_OF_HEALTH);
            set_full_health(rat, PLENTY_OF_HEALTH);
            int already_printed = printed().length();
            new Fight(player, rat).play_round(player_move, enemy_move);
            String shown = printed().substring(already_printed);
            if (what_is_needed.test(shown)) { return shown; }
        }
        return fail("This never happened in " + MANY_TIMES + " rounds");
    }

    private void drop_burning_cloth_under_player() {
        Item cloth = item("Cloth", ItemType.ABSORBS);
        cloth.set_alight();
        player.getCurrent_room().place_item(cloth, players_tile().x(), players_tile().y());
    }

    private void start_fight_until_first_move() {
        set_full_health(player, PLENTY_OF_HEALTH);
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
