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
 *  5. Each time they saw an attack makes them likelier to dodge that same attack, by 1% for every point of dexterity,
 *     but never past the usual limit. Other attacks still surprise them, and so does a critical hit
 *  6. Each time the player healed makes them likelier to lash out at the next heal, by 2% for every point of
 *     initiative. Only when they seemed safe, as that's when a clever player would heal
 *  7. A kick that lands makes them forget every other attack they have seen, unless they were guarding.
 *     They still remember kicks
 *
 * No gamble happens here unless the test says so. What matters is how likely each one was
 */
class LearningTest extends GameTest {

    private static final int STAT = 10;                     // Of everything the enemy learns with

    // Before the enemy has learned anything
    private static final double BASE_FEINT_RATE = Fight.FEINT_AT_GUARD_CHANCE;              // 60%
    private static final double BASE_GUARD_RATE = Fight.STOP_HEAVY_CHANCE;                  // 75%
    private static final double ENEMY_BASE_DODGE_RATE = Fight.USUAL_MISS_CHANCE;            // 10%
    private static final double ENEMY_BASE_LASH_OUT_RATE = Fight.LASH_OUT_PERCENT / 100.0;  // 2%

    // Added or taken away each time the enemy sees the same move, however likely it was to begin with
    private static final double LEARNED_EACH_TIME = STAT * Fight.LEARNED_PER_POINT;                 // 20%
    private static final double DODGE_LEARNED_EACH_TIME = STAT * Fight.DODGE_LEARNED_PER_POINT;     // 10%

    private static final int HIGHEST_STAT = 100;
    private static final double ROUNDING = 0.0001;
    private static final String STANDARD_ATTACK = "1";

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
        rat.setInitiative(STAT);
        rat.setDexterity(STAT);
        player.setAttack(STAT);                             // As good as the rat's dexterity, so 10% of attacks miss
        player.setStrength(0);                              // Too weak for special abilities, unless a test says so
        player.unequip_weapon();
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. Feints

    @Test
    void each_feint_at_a_guard_makes_the_next_one_less_likely_to_fool_the_enemy() {
        assertEquals(BASE_FEINT_RATE, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(BASE_FEINT_RATE - LEARNED_EACH_TIME, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(BASE_FEINT_RATE - LEARNED_EACH_TIME * 2, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    @Test
    void an_enemy_with_less_intelligence_learns_less_from_a_feint() {
        int intelligence = 1;
        rat.getIntelligence().setStat_level(intelligence);

        assertEquals(BASE_FEINT_RATE, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(BASE_FEINT_RATE - intelligence * Fight.LEARNED_PER_POINT, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    @Test
    void weed_brain_draught_makes_an_enemy_learn_less() {
        rat.add_status_effect(rat.weed_brain);
        int intelligence_left = STAT - 4;

        assertEquals(BASE_FEINT_RATE, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(BASE_FEINT_RATE - intelligence_left * Fight.LEARNED_PER_POINT, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    @Test
    void a_feint_always_has_some_chance_however_clever_the_enemy_is() {
        rat.getIntelligence().setStat_level(HIGHEST_STAT);
        chance_of_feinting_at(EnemyMove.GUARD);

        assertEquals(BASE_FEINT_RATE - Fight.MOST_LEARNED, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
        assertEquals(Fight.LOWEST_FEINT_CHANCE, chance_of_feinting_at(EnemyMove.QUICK_ATTACK), ROUNDING);
    }

    @Test
    void a_feint_is_forgotten_after_enough_other_moves() {
        chance_of_feinting_at(EnemyMove.GUARD);

        block(EnemyMove.GUARD, Fight.MOVES_REMEMBERED - 1);
        assertEquals(BASE_FEINT_RATE - LEARNED_EACH_TIME, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);

        block(EnemyMove.GUARD, Fight.MOVES_REMEMBERED);
        assertEquals(BASE_FEINT_RATE, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    @Test
    void a_new_fight_starts_with_nothing_learned() {
        chance_of_feinting_at(EnemyMove.GUARD);

        fight = new Fight(player, rat);

        assertEquals(BASE_FEINT_RATE, chance_of_feinting_at(EnemyMove.GUARD), ROUNDING);
    }

    // ---------------------------------------------------------------- 2. Breaking a guard

    @Test
    void each_block_makes_the_next_one_less_likely_to_stop_a_heavy_attack() {
        rat.getIntelligence().setStat_level(0);             // Only strength matters here

        assertEquals(BASE_GUARD_RATE, chance_of_stopping_a_heavy_attack(), ROUNDING);
        assertEquals(BASE_GUARD_RATE - LEARNED_EACH_TIME, chance_of_stopping_a_heavy_attack(), ROUNDING);
        assertEquals(BASE_GUARD_RATE - LEARNED_EACH_TIME * 2, chance_of_stopping_a_heavy_attack(), ROUNDING);
        assertEquals(BASE_GUARD_RATE - Fight.MOST_LEARNED, chance_of_stopping_a_heavy_attack(), ROUNDING, "Nobody learns more than 40%");
    }

    // ---------------------------------------------------------------- 3. Faking a heavy attack

    @Test
    void an_enemy_may_fake_a_heavy_attack_after_seeing_a_block() {
        rat.setStrength(0);                                 // Only intelligence matters here
        make_happen(Gamble.FAKES_HEAVY_ATTACK);

        block(EnemyMove.WIND_UP, 1);

        assertEquals(EnemyMove.FAKE_HEAVY_ATTACK, fight.next_enemy_move());
        assertEquals(LEARNED_EACH_TIME, last_chance_of(Gamble.FAKES_HEAVY_ATTACK), ROUNDING);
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

    // ---------------------------------------------------------------- 5. Dodging

    @Test
    void each_time_an_attack_is_repeated_the_enemy_is_likelier_to_dodge_it() {
        assertEquals(ENEMY_BASE_DODGE_RATE, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
        assertEquals(ENEMY_BASE_DODGE_RATE + DODGE_LEARNED_EACH_TIME, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
        assertEquals(ENEMY_BASE_DODGE_RATE + DODGE_LEARNED_EACH_TIME * 2, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
        assertEquals(Fight.HIGHEST_MISS_CHANCE, chance_of_dodging(STANDARD_ATTACK), ROUNDING, "Nobody dodges more than this");
    }

    @Test
    void an_attack_is_forgotten_after_enough_other_moves() {
        chance_of_dodging(STANDARD_ATTACK);

        block(EnemyMove.GUARD, Fight.MOVES_REMEMBERED - 1);
        assertEquals(ENEMY_BASE_DODGE_RATE + DODGE_LEARNED_EACH_TIME, chance_of_dodging(STANDARD_ATTACK), ROUNDING);

        block(EnemyMove.GUARD, Fight.MOVES_REMEMBERED);
        assertEquals(ENEMY_BASE_DODGE_RATE, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
    }

    @Test
    void seeing_one_attack_does_not_make_an_enemy_likelier_to_dodge_a_different_one() {
        player.setStrength(player.haymaker.getStat_requirement());
        String haymaker = number_of_ability("Haymaker");

        chance_of_dodging(STANDARD_ATTACK);

        assertEquals(ENEMY_BASE_DODGE_RATE, chance_of_dodging(haymaker), ROUNDING);
        assertEquals(ENEMY_BASE_DODGE_RATE + DODGE_LEARNED_EACH_TIME, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
    }

    @Test
    void seeing_an_attack_before_does_not_make_a_critical_hit_with_it_likelier_to_miss() {
        chance_of_dodging(STANDARD_ATTACK);
        make_happen(Gamble.ENEMY_FALLS_FOR_FEINT, Gamble.CRITICAL_HIT);
        fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);

        assertEquals(Fight.LOWEST_MISS_CHANCE, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
    }

    @Test
    void the_player_is_told_when_an_enemy_dodges_an_attack_it_has_seen_before() {
        make_happen(Gamble.MISS);

        chance_of_dodging(STANDARD_ATTACK);
        assertTrue(printed().contains("Bob tries to hit Rat with Punch, but misses!"));

        chance_of_dodging(STANDARD_ATTACK);
        assertTrue(printed().contains("Bob tries to hit Rat with Punch, but they have seen that before, and dodge it!"));
    }

    // ---------------------------------------------------------------- 6. Healing

    @Test
    void each_heal_makes_the_enemy_likelier_to_lash_out_at_the_next_one() {
        assertEquals(ENEMY_BASE_LASH_OUT_RATE, chance_of_lashing_out_at(PlayerMove.HEAL), ROUNDING);
        assertEquals(ENEMY_BASE_LASH_OUT_RATE + LEARNED_EACH_TIME, chance_of_lashing_out_at(PlayerMove.HEAL), ROUNDING);
        assertEquals(ENEMY_BASE_LASH_OUT_RATE + LEARNED_EACH_TIME * 2, chance_of_lashing_out_at(PlayerMove.HEAL), ROUNDING);
        assertEquals(ENEMY_BASE_LASH_OUT_RATE + Fight.MOST_LEARNED, chance_of_lashing_out_at(PlayerMove.HEAL), ROUNDING, "Nobody learns more than 40%");
    }

    @Test
    void an_enemy_that_expects_a_heal_is_no_likelier_to_lash_out_at_anything_else() {
        chance_of_lashing_out_at(PlayerMove.HEAL);

        assertEquals(ENEMY_BASE_LASH_OUT_RATE, chance_of_lashing_out_at(PlayerMove.BLOCK), ROUNDING);
    }

    @Test
    void a_heal_is_forgotten_after_enough_other_moves() {
        chance_of_lashing_out_at(PlayerMove.HEAL);

        block(EnemyMove.GUARD, Fight.MOVES_REMEMBERED - 1);
        assertEquals(ENEMY_BASE_LASH_OUT_RATE + LEARNED_EACH_TIME, chance_of_lashing_out_at(PlayerMove.HEAL), ROUNDING);

        block(EnemyMove.GUARD, Fight.MOVES_REMEMBERED);
        assertEquals(ENEMY_BASE_LASH_OUT_RATE, chance_of_lashing_out_at(PlayerMove.HEAL), ROUNDING);
    }

    @Test
    void the_player_is_told_when_an_enemy_was_waiting_for_them_to_heal() {
        make_happen(Gamble.LASH_OUT);

        chance_of_lashing_out_at(PlayerMove.HEAL);
        assertTrue(printed().contains("Rat suddenly lashes out!"));

        chance_of_lashing_out_at(PlayerMove.HEAL);
        assertTrue(printed().contains("Rat was waiting for you to heal, and lashes out!"));
    }

    // ---------------------------------------------------------------- 7. Kicking

    @Test
    void a_kick_that_lands_makes_the_enemy_forget_the_standard_attack() {
        chance_of_dodging(STANDARD_ATTACK);
        chance_of_dodging(STANDARD_ATTACK);

        kick_during(EnemyMove.WIND_UP);

        assertTrue(printed().contains("Rat stumbles, and loses track of your attacks!"));
        assertEquals(ENEMY_BASE_DODGE_RATE, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
    }

    @Test
    void a_kick_that_misses_does_not_make_the_enemy_forget_anything() {
        chance_of_dodging(STANDARD_ATTACK);

        make_happen(Gamble.MISS);
        kick_during(EnemyMove.WIND_UP);

        assertEquals(ENEMY_BASE_DODGE_RATE + DODGE_LEARNED_EACH_TIME, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
    }

    @Test
    void an_enemy_that_guards_against_a_kick_does_not_forget_anything() {
        chance_of_dodging(STANDARD_ATTACK);

        kick_during(EnemyMove.GUARD);

        assertEquals(ENEMY_BASE_DODGE_RATE + DODGE_LEARNED_EACH_TIME, chance_of_dodging(STANDARD_ATTACK), ROUNDING);
    }

    @Test
    void an_enemy_learns_to_dodge_kicks_too() {
        String kick = number_of_ability("Kick");

        assertEquals(ENEMY_BASE_DODGE_RATE, chance_of_dodging(kick), ROUNDING);
        assertEquals(ENEMY_BASE_DODGE_RATE + DODGE_LEARNED_EACH_TIME, chance_of_dodging(kick), ROUNDING);
    }

    @Test
    void a_kick_does_not_make_the_enemy_forget_that_the_player_has_been_blocking() {
        block(EnemyMove.GUARD, 1);
        chance_of_dodging(STANDARD_ATTACK);

        kick_during(EnemyMove.WIND_UP);

        assertEquals(BASE_GUARD_RATE - LEARNED_EACH_TIME, chance_of_stopping_a_heavy_attack(), ROUNDING);
    }

    // ---------------------------------------------------------------- Helpers

    private void kick_during(EnemyMove enemy_move) {
        type(number_of_ability("Kick"));
        fight.play_round(PlayerMove.ATTACK, enemy_move);
    }

    private double chance_of_dodging(String attack) {
        type(attack);
        fight.play_round(PlayerMove.ATTACK, EnemyMove.WIND_UP);
        return last_chance_of(Gamble.MISS);
    }

    /**
     * The player has nothing to heal with, but trying still takes their turn once they have chosen it
     */
    private double chance_of_lashing_out_at(PlayerMove player_move) {
        player.getInventory().return_inventory().clear();
        fight.play_round(player_move, EnemyMove.WIND_UP);
        return last_chance_of(Gamble.LASH_OUT);
    }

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
