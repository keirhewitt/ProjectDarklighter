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
 *  4. They last just as long outside a fight, for the player and for enemies, and can kill there too. A death on the map
 *     is shown under it, after what caused it
 *  5. Poison takes a share of somebody's full health, so it's as dangerous to the strong as to the weak. Each turn,
 *     their faith may ease it slightly, and more faith makes that likelier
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
    void an_upward_slash_can_make_an_enemy_bleed_every_round_until_it_wears_off() {
        make_happen(Gamble.STATUS_EFFECT);
        player.setStrength(UNBEATABLE_STRENGTH);
        double normal_power = 1;
        boolean ignores_defence = true;
        boolean at_best_moment = true;
        player.attack(rat, player.upward_slash, normal_power, ignores_defence, at_best_moment);
        int health_after_the_slash = health_of(rat);

        for (int round = 1; round <= Character.BLEED_DURATION_IN_TURNS; round++) {
            rat.decrease_active_status_effects();
            assertEquals(health_after_the_slash - Character.BLEED_FLAT_DAMAGE_PER_TURN * round, health_of(rat));
        }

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
    void drinking_a_second_elixir_of_might_starts_its_rounds_again_without_adding_more_strength() {
        player.setStrength(10);
        player.add_status_effect(player.e_might);
        player.decrease_active_status_effects();

        player.add_status_effect(player.e_might);

        assertEquals(10 + 4, player.getStrength().getStat_level());
        assertEquals(Character.MIGHT_DURATION_IN_TURNS, player.getActive_status_effects().get(player.e_might));
    }

    // ---------------------------------------------------------------- 4. Outside a fight

    @Test
    void poison_hurts_the_player_every_turn_on_the_map_until_it_runs_out() throws Exception {
        make_room_empty();
        set_full_health(player, PLENTY_OF_HEALTH);
        player.add_status_effect(player.menial_p);
        int turns = player.menial_p.getDuration_in_turns();
        int one_turn_after_it_runs_out = turns + 1;

        for (int turn = 0; turn < one_turn_after_it_runs_out; turn++) { Darklighter.wait_a_turn(); }

        assertEquals(PLENTY_OF_HEALTH - player.poison_damage_per_turn(player.menial_p) * turns, health_of(player));
    }

    @Test
    void poison_can_kill_the_player_on_the_map_and_tells_them_why_first() throws Exception {
        make_room_empty();
        set_full_health(player, PLENTY_OF_HEALTH);
        player.getHealth().setStat_level(player.poison_damage_per_turn(player.menial_p));
        player.add_status_effect(player.menial_p);

        Darklighter.wait_a_turn();

        assertTrue(player.hasDied());
        assertTrue(printed().indexOf("damage due to Menial Poison") < printed().indexOf(PLAYER_NAME + " has died!"));
        assertTrue(printed().contains("damage due to Menial Poison"));
    }

    @Test
    void poison_can_kill_an_enemy_on_the_map_and_the_player_gets_the_credit() {
        make_room_empty();
        Room room = player.getCurrent_room();
        Tile rats_tile = players_tile().north();
        room.place_enemy(rat, rats_tile.x(), rats_tile.y());
        rat.getHealth().setStat_level(rat.poison_damage_per_turn(rat.menial_p));
        rat.add_status_effect(rat.menial_p);
        int kills = Darklighter.enemies_killed;

        room.tick();

        assertTrue(rat.hasDied());
        assertNull(room.enemy_at(rats_tile.x(), rats_tile.y()));
        assertEquals(kills + 1, Darklighter.enemies_killed);
    }

    @Test
    void the_death_of_an_enemy_on_the_map_is_shown_under_the_map_after_what_killed_them() {
        make_room_empty();
        Room room = player.getCurrent_room();
        Tile rats_tile = players_tile().north();
        room.place_enemy(rat, rats_tile.x(), rats_tile.y());
        rat.getHealth().setStat_level(1);
        rat.add_status_effect(rat.menial_p);

        room.tick();
        assertFalse(printed().contains("Rat has died!"), "It would be above the map, where it's easy to miss");
        room.print_grid();

        int map = printed().indexOf("HEALTH");
        int cause = printed().indexOf("damage due to Menial Poison");
        int death = printed().indexOf("Rat has died!");
        assertTrue(map >= 0 && map < cause && cause < death);
    }

    // ---------------------------------------------------------------- 5. Poison

    @Test
    void each_poison_takes_its_percentage_of_full_health_even_from_somebody_wounded() {
        int one_percent = PLENTY_OF_HEALTH / 100;
        int wounded_health = PLENTY_OF_HEALTH / 2;
        for (StatusEffect poison : List.of(rat.menial_p, rat.vigorous_p)) {
            rat.getHealth().setStat_level(wounded_health);

            rat.process_status_effects(poison);

            assertEquals(wounded_health - one_percent * poison.getAmount(), health_of(rat), poison.getName());
        }
    }

    @Test
    void poison_always_does_some_damage_however_little_health_somebody_has() {
        make_happen(Gamble.FAITH_EASES_POISON);
        int lowest_health = 1;
        set_full_health(rat, lowest_health);

        rat.process_status_effects(rat.menial_p);

        assertEquals(0, health_of(rat));
    }

    @Test
    void vigorous_poison_is_worse_than_menial_poison_but_cannot_kill_somebody_healthy() {
        int whole_health = 100;

        assertTrue(total_percentage(rat.menial_p) < total_percentage(rat.vigorous_p));
        assertTrue(total_percentage(rat.vigorous_p) < whole_health);
    }

    @Test
    void faith_can_ease_a_turn_of_poison_and_tells_the_player() {
        make_happen(Gamble.FAITH_EASES_POISON);
        int usual_damage = rat.poison_damage_per_turn(rat.menial_p);
        int eased_damage = (int) (usual_damage * (1 - Character.FRACTION_OF_POISON_DAMAGE_EASED_BY_FAITH));

        rat.process_status_effects(rat.menial_p);

        assertEquals(PLENTY_OF_HEALTH - eased_damage, health_of(rat));
        assertTrue(printed().contains("eased by their faith"));
    }

    @Test
    void more_faith_is_likelier_to_ease_poison_up_to_a_limit() {
        int low_faith = 3;
        int high_faith = 10;
        int highest_faith = 100;

        assertTrue(chance_to_ease_poison_with(low_faith) < chance_to_ease_poison_with(high_faith));
        assertEquals(Character.HIGHEST_CHANCE_TO_EASE_POISON, chance_to_ease_poison_with(highest_faith));
    }

    // ---------------------------------------------------------------- Helpers

    private static int total_percentage(StatusEffect poison) {
        return poison.getAmount() * poison.getDuration_in_turns();
    }

    private double chance_to_ease_poison_with(int faith) {
        rat.getFaith().setStat_level(faith);
        rat.process_status_effects(rat.menial_p);
        return last_chance_of(Gamble.FAITH_EASES_POISON);
    }

    private void wait_for_effects_to_run_out() {
        while (!rat.getActive_status_effects().isEmpty()) { rat.decrease_active_status_effects(); }
    }
}
