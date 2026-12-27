package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for status effects:
 *  1. Ones that hurt, like bleeding and poison, do damage at the start of every round until they run out
 *  2. They can kill, and the player gets the credit for an enemy that dies from one
 *  3. Ones that change a stat put it back when they run out, however many times they were given
 */
class StatusEffectTest extends GameTest {

    private Enemy rat;

    @BeforeEach
    void meet_a_healthy_rat() {
        leave_nothing_to_chance();
        rat = rat();
        set_full_health(rat, PLENTY_OF_HEALTH);
    }

    // ---------------------------------------------------------------- 1. Damage each round

    @Test
    void an_upward_slash_can_make_an_enemy_bleed_for_1_damage_a_round_for_3_rounds() {
        make_happen(Gamble.STATUS_EFFECT);
        player.setStrength(UNBEATABLE_STRENGTH);
        double normal_power = 1;
        boolean ignores_defence = true;
        player.attack(rat, player.upward_slash, normal_power, ignores_defence);
        int health_after_the_slash = health_of(rat);

        rat.decrease_active_status_effects();
        assertEquals(health_after_the_slash - 1, health_of(rat));
        rat.decrease_active_status_effects();
        assertEquals(health_after_the_slash - 2, health_of(rat));
        rat.decrease_active_status_effects();
        assertEquals(health_after_the_slash - 3, health_of(rat));

        assertTrue(rat.getActive_status_effects().isEmpty(), "The bleeding should have stopped");
    }

    @Test
    void every_effect_that_hurts_does_some_damage() {
        for (StatusEffect effect : List.of(rat.bleed, rat.singe, rat.freeze, rat.contaminate, rat.menial_p, rat.vigorous_p)) {
            int health_before = health_of(rat);

            rat.process_status_effects(effect);

            assertTrue(health_of(rat) < health_before, effect.getName());
        }
    }

    // ---------------------------------------------------------------- 2. Dying from one

    @Test
    void an_enemy_that_bleeds_to_death_ends_the_fight_and_counts_as_a_kill() throws Exception {
        set_full_health(rat, 1);
        rat.add_status_effect(rat.bleed);
        make_quicker(player, rat);

        Darklighter.fight(player, rat);                 // Ends before the player has to choose anything

        assertTrue(rat.hasDied());
        assertEquals(1, Darklighter.enemies_killed);
    }

    // ---------------------------------------------------------------- 3. Changing a stat

    @Test
    void every_effect_that_changes_a_stat_puts_it_back_when_it_runs_out() {
        for (StatusEffect effect : List.of(rat.confuse, rat.cripple, rat.weed_brain, rat.c_foot_con, rat.d_frailty,
                rat.p_dim_size, rat.discernment_e, rat.f_foot_elixir, rat.p_thick_skin, rat.e_might)) {
            int normal_level = effect.getStat_affected().getStat_level();

            rat.add_status_effect(effect);
            assertNotEquals(normal_level, effect.getStat_affected().getStat_level(), effect.getName());

            wait_for_effects_to_run_out();
            assertEquals(normal_level, effect.getStat_affected().getStat_level(), effect.getName());
        }
    }

    @Test
    void being_crippled_twice_takes_5_dexterity_once_and_gives_it_all_back() {
        rat.getDexterity().setStat_level(20);

        rat.add_status_effect(rat.cripple);
        rat.add_status_effect(rat.cripple);
        assertEquals(20 - 5, rat.getDexterity().getStat_level());

        wait_for_effects_to_run_out();
        assertEquals(20, rat.getDexterity().getStat_level());
    }

    @Test
    void drinking_a_second_elixir_of_might_starts_its_3_rounds_again_without_adding_more_strength() {
        player.setStrength(10);
        player.add_status_effect(player.e_might);
        player.decrease_active_status_effects();

        player.add_status_effect(player.e_might);

        assertEquals(10 + 4, player.getStrength().getStat_level());
        assertEquals(3, player.getActive_status_effects().get(player.e_might));
    }

    // ---------------------------------------------------------------- Helpers

    private void wait_for_effects_to_run_out() {
        while (!rat.getActive_status_effects().isEmpty()) { rat.decrease_active_status_effects(); }
    }
}
