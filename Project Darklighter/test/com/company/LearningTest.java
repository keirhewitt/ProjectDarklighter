package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Enemies get used to what the player keeps doing:
 *  1. They remember the player's last 5 moves. Each feint among them makes the next one less likely to work,
 *     by 2% for every point of the enemy's intelligence
 *  2. Each block among them makes a heavy attack likelier to break the next one, by 2% for every point of strength
 *  3. Each block also makes an enemy likelier to fake a heavy attack, by 2% for every point of intelligence
 *  4. A fake looks like the real thing, and blocking it is like falling for any other feint
 *
 * No gamble happens here unless the test says so. What matters is how likely each one was
 */
class LearningTest extends GameTest {

    private static final int STAT = 10;                     // So the enemy learns 20% each time
    private static final int HIGHEST_STAT = 100;
    private static final double ROUNDING = 0.0001;

    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_a_fight_that_nobody_can_win_quickly() {
        make_room_empty();
        leave_nothing_to_chance();
        rat = rat();
        set_full_health(player, PLENTY_OF_HEALTH);
        set_full_health(rat, PLENTY_OF_HEALTH);
        rat.getIntelligence().setStat_level(STAT);
        rat.setStrength(STAT);
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. Feints

    @Test
    void each_feint_at_a_guard_is_20_percent_less_likely_to_fool_an_enemy_with_10_intelligence() {
        assertEquals(0.60, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(0.40, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(0.20, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    @Test
    void an_enemy_with_1_intelligence_only_learns_2_percent() {
        rat.getIntelligence().setStat_level(1);

        assertEquals(0.60, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(0.58, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    @Test
    void weed_brain_draught_makes_an_enemy_learn_less() {
        rat.add_status_effect(rat.weed_brain);              // Takes 4 intelligence, which leaves 6

        assertEquals(0.60, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(0.48, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    @Test
    void a_feint_always_has_some_chance_however_clever_the_enemy_is() {
        rat.getIntelligence().setStat_level(HIGHEST_STAT);
        chance_of_feinting_at(EnemyMove.GUARD);

        assertEquals(0.20, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(0.05, chance_of_feinting_at(EnemyMove.QUICK_ATTACK), ROUNDING);
    }

    @Test
    void a_feint_is_forgotten_after_5_other_moves() {
        chance_of_feinting_at(EnemyMove.GUARD);

        block(EnemyMove.GUARD, 4);
        assertEquals(0.40, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);

        block(EnemyMove.GUARD, 5);
        assertEquals(0.60, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    @Test
    void a_new_fight_starts_with_nothing_learned() {
        chance_of_feinting_at(EnemyMove.GUARD);

        fight = new Fight(player, rat);

        assertEquals(0.60, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    // ---------------------------------------------------------------- 2. Breaking a guard

    @Test
    void each_block_makes_the_next_one_20_percent_less_likely_to_stop_a_heavy_attack_from_an_enemy_with_10_strength() {
        rat.getIntelligence().setStat_level(0);             // Only strength matters here

        assertEquals(0.75, chance_of_stopping_a_heavy_attack(), ROUNDING);
        assertEquals(0.55, chance_of_stopping_a_heavy_attack(), ROUNDING);
        assertEquals(0.35, chance_of_stopping_a_heavy_attack(), ROUNDING);
        assertEquals(0.35, chance_of_stopping_a_heavy_attack(), ROUNDING, "Nobody learns more than 40%");
    }

    // ---------------------------------------------------------------- 3. Faking a heavy attack

    @Test
    void an_enemy_with_10_intelligence_has_a_20_percent_chance_to_fake_a_heavy_attack_after_seeing_1_block() {
        rat.setStrength(0);                                 // Only intelligence matters here
        make_happen(Gamble.FAKES_HEAVY_ATTACK);

        block(EnemyMove.WIND_UP, 1);

        assertEquals(EnemyMove.FAKE_HEAVY_ATTACK, fight.next_enemy_move());
        assertEquals(0.20, last_chance_of(Gamble.FAKES_HEAVY_ATTACK), ROUNDING);
    }

    @Test
    void an_enemy_never_fakes_a_heavy_attack_on_a_player_who_has_not_blocked() {
        make_happen(Gamble.FAKES_HEAVY_ATTACK);

        fight.play_round(PlayerMove.FEINT, EnemyMove.WIND_UP);

        assertEquals(EnemyMove.HEAVY_ATTACK, fight.next_enemy_move());
    }

    // ---------------------------------------------------------------- 4. Facing a fake

    @Test
    void a_fake_heavy_attack_looks_exactly_like_a_real_one() {
        assertEquals(fight.warning(EnemyMove.HEAVY_ATTACK), fight.warning(EnemyMove.FAKE_HEAVY_ATTACK));
    }

    @Test
    void blocking_a_fake_heavy_attack_leaves_the_player_off_balance_and_the_enemy_strikes_next() {
        int health_before = health_of(player);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.FAKE_HEAVY_ATTACK);
        assertTrue(fight.is_player_exposed());
        assertEquals(health_before, health_of(player));

        fight.start_next_round();
        assertTrue(health_of(player) < health_before);
    }

    @Test
    void a_fake_heavy_attack_does_nothing_to_a_player_who_does_not_block() {
        int health_before = health_of(player);

        fight.play_round(PlayerMove.FEINT, EnemyMove.FAKE_HEAVY_ATTACK);

        assertFalse(fight.is_player_exposed());
        assertEquals(health_before, health_of(player));
    }

    @Test
    void combat_profile_is_offered_for_a_heavy_attack_only_if_it_might_be_a_fake() {
        player.getIntelligence().setStat_level(player.combat_profile.getStat_requirement());

        fight.enemy_move = EnemyMove.HEAVY_ATTACK;
        assertFalse(fight.can_study());

        block(EnemyMove.GUARD, 1);
        fight.enemy_move = EnemyMove.HEAVY_ATTACK;
        assertTrue(fight.can_study());
    }

    @Test
    void combat_profile_can_reveal_a_fake_heavy_attack() throws Exception {
        player.getIntelligence().setStat_level(player.combat_profile.getStat_requirement());
        make_happen(Gamble.READ_ENEMY);
        block(EnemyMove.GUARD, 1);
        fight.enemy_move = EnemyMove.FAKE_HEAVY_ATTACK;

        String study = "7";
        type(study, BLOCK);
        fight.choose_player_move();

        assertTrue(printed().contains("it's a feint!"));
    }

    // ---------------------------------------------------------------- Helpers

    private double chance_of_feinting_at(EnemyMove enemy_move) {
        fight.play_round(PlayerMove.FEINT, enemy_move);
        return last_chance_of(Gamble.ENEMY_FALLS_FOR_FEINT);
    }

    private double chance_of_stopping_a_heavy_attack() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);
        return last_chance_of(Gamble.GUARD_HOLDS);
    }

    private void block(EnemyMove enemy_move, int times) {
        for (int i = 0; i < times; i++) { fight.play_round(PlayerMove.BLOCK, enemy_move); }
    }
}
