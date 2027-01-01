package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules of a fight:
 *  1. The enemy shows its next move before the player chooses, but a feint looks like a quick attack
 *  2. Blocking stops most of the damage, and blocking a heavy attack can leave the enemy off balance
 *  3. Falling for a feint leaves the blocker off balance, but so does feinting at an enemy who sees through it
 *     Whoever lands a feint acts next, before the other side can do anything about it
 *  4. The next attack on somebody off balance can be a critical hit. An enemy that is off balance can't do anything that turn
 *  5. The player can flee, and the enemy stays where it was
 *  6. Choosing something impossible doesn't cost the player their turn
 *  7. Whoever has the better initiative roll goes first, but nobody starts off balance. An enemy that goes first
 *     attacks straight away, and only then shows its next move and lets the player choose
 *  8. Special abilities can be used once per fight, and the standard attack as often as they like.
 *     Players can also always kick, for 1-2 damage whatever weapon they have. Defence only takes off half as much
 *     from a kick. Enemies can't kick
 *  9. Every attack can miss. Attack makes that less likely, and the other side's Dexterity makes it likelier
 * 10. Nothing else happens to somebody who has died
 *
 * Nothing is left to chance here. Damage is really rolled (see DamageTest), but every attack here rolls exactly
 * DAMAGE_ROLLED, so the tests can show what is done to it, and no gamble happens
 * (nobody misses, lands a critical hit, falls for the player's feint and so on) unless the test says so.
 */
class FightTest extends GameTest {

    private static final int DAMAGE_ROLLED = 40;
    private static final int HEAVY_DAMAGE = 80;
    private static final int CRITICAL_DAMAGE = 60;
    private static final int BLOCKED_DAMAGE = 10;
    private static final int BLOCKED_HEAVY_DAMAGE = 20;

    private static final int AVERAGE = 5;
    private static final int UNBEATABLE = 100;
    private static final String STANDARD_ATTACK = "1";
    private static final PlayerMove NOTHING_USEFUL = PlayerMove.FEINT;      // Never works unless the test says so

    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_an_evenly_matched_fight() {
        make_room_empty();
        leave_nothing_to_chance();
        rat = rat();
        for (Character fighter : List.of(player, rat)) {
            set_full_health(fighter, PLENTY_OF_HEALTH);
            always_rolls_the_same_damage(fighter);
            fighter.setAttack(AVERAGE);
            fighter.setDexterity(AVERAGE);
        }
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. Warnings

    @Test
    void a_feint_looks_exactly_like_a_quick_attack() {
        assertEquals(fight.warning(EnemyMove.QUICK_ATTACK), fight.warning(EnemyMove.FEINT));
    }

    @Test
    void every_other_move_has_its_own_warning() {
        long different_warnings = Arrays.stream(EnemyMove.values()).map(fight::warning).distinct().count();

        int feint_and_fake_heavy_attack_are_copies = 2;
        assertEquals(EnemyMove.values().length - feint_and_fake_heavy_attack_are_copies, different_warnings);
    }

    @Test
    void a_heavy_attack_comes_the_turn_after_winding_up() {
        fight.enemy_move = EnemyMove.WIND_UP;

        assertEquals(EnemyMove.HEAVY_ATTACK, fight.next_enemy_move());
    }

    @Test
    void a_heavy_attack_doubles_the_damage_rolled() {
        fight.play_round(NOTHING_USEFUL, EnemyMove.QUICK_ATTACK);
        assertDamageTaken(DAMAGE_ROLLED, player);

        heal_both_sides();
        fight.play_round(NOTHING_USEFUL, EnemyMove.HEAVY_ATTACK);
        assertDamageTaken(HEAVY_DAMAGE, player);
    }

    @Test
    void an_enemy_that_is_winding_up_or_guarding_does_no_damage() {
        player_attacks_during(EnemyMove.WIND_UP);
        player_attacks_during(EnemyMove.GUARD);

        assertDamageTaken(0, player);
    }

    @Test
    void an_enemy_that_is_winding_up_or_guarding_can_lash_out_with_a_quick_attack() {
        make_happen(Gamble.LASH_OUT);

        for (EnemyMove seems_safe : List.of(EnemyMove.WIND_UP, EnemyMove.GUARD)) {
            heal_both_sides();
            player_attacks_during(seems_safe);
            assertDamageTaken(DAMAGE_ROLLED, player);
        }
    }

    @Test
    void an_enemy_is_likelier_to_lash_out_the_closer_it_is_to_death() {
        assertLashOutChance(2, at_health_percent(100));
        assertLashOutChance(2, at_health_percent(30));
        assertLashOutChance(2, at_health_percent(25));      // It has to be below 25%

        assertLashOutChance(4, at_health_percent(24));
        assertLashOutChance(4, at_health_percent(20));
        assertLashOutChance(6, at_health_percent(19));
        assertLashOutChance(8, at_health_percent(14));
        assertLashOutChance(10, at_health_percent(9));
        assertLashOutChance(12, at_health_percent(4));
    }

    // ---------------------------------------------------------------- 2. Blocking

    @Test
    void blocking_a_quick_attack_stops_three_quarters_of_the_damage_rolled() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.QUICK_ATTACK);

        assertDamageTaken(BLOCKED_DAMAGE, player);
    }

    @Test
    void blocking_a_quick_attack_does_not_leave_anybody_off_balance() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.QUICK_ATTACK);

        assertNobodyIsOffBalance();
    }

    @Test
    void a_guarding_enemy_stops_three_quarters_of_the_damage_rolled() {
        player_attacks_during(EnemyMove.GUARD);

        assertDamageTaken(BLOCKED_DAMAGE, rat);
    }

    @Test
    void a_guard_that_holds_against_a_heavy_attack_leaves_the_enemy_off_balance() {
        make_happen(Gamble.GUARD_HOLDS);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        assertDamageTaken(BLOCKED_HEAVY_DAMAGE, player);
        assertTrue(fight.is_enemy_exposed());
    }

    @Test
    void a_guard_that_breaks_only_turns_a_heavy_attack_into_a_normal_one() {
        prevent(Gamble.GUARD_HOLDS);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        assertDamageTaken(DAMAGE_ROLLED, player);
        assertNobodyIsOffBalance();
    }

    @Test
    void an_enemy_left_off_balance_by_a_blocked_heavy_attack_loses_its_next_turn() {
        make_happen(Gamble.GUARD_HOLDS);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        assertEquals(EnemyMove.OFF_BALANCE, fight.next_enemy_move());
    }

    @Test
    void the_heavy_attack_is_described_before_the_result_of_blocking_it() {
        make_happen(Gamble.GUARD_HOLDS);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        assertShownInOrder("damage to Bob", "Bob's guard holds");
    }

    // ---------------------------------------------------------------- 3. Feints

    @Test
    void blocking_a_feint_leaves_the_player_off_balance_to_an_attack_next_turn() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);

        assertTrue(fight.is_player_exposed());
        assertEquals(EnemyMove.QUICK_ATTACK, fight.next_enemy_move());
    }

    @Test
    void a_feint_does_nothing_to_a_player_who_does_not_block() {
        player_attacks_during(EnemyMove.FEINT);

        assertFalse(fight.is_player_exposed());
        assertDamageTaken(0, player);
    }

    @Test
    void an_enemy_that_falls_for_a_feint_is_off_balance_whatever_it_was_doing() {
        make_happen(Gamble.ENEMY_FALLS_FOR_FEINT);

        for (EnemyMove move : List.of(EnemyMove.GUARD, EnemyMove.WIND_UP, EnemyMove.QUICK_ATTACK, EnemyMove.HEAVY_ATTACK)) {
            fight.play_round(PlayerMove.FEINT, move);

            assertTrue(fight.is_enemy_exposed(), move.name());
            assertFalse(fight.is_player_exposed(), move.name());
        }
    }

    @Test
    void an_enemy_that_falls_for_a_feint_does_not_attack() {
        make_happen(Gamble.ENEMY_FALLS_FOR_FEINT);

        fight.play_round(PlayerMove.FEINT, EnemyMove.HEAVY_ATTACK);

        assertDamageTaken(0, player);
    }

    @Test
    void a_guarding_enemy_that_sees_through_a_feint_leaves_the_player_off_balance() {
        prevent(Gamble.ENEMY_FALLS_FOR_FEINT);

        fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);

        assertTrue(fight.is_player_exposed());
        assertFalse(fight.is_enemy_exposed());
    }

    @Test
    void any_other_enemy_that_sees_through_a_feint_just_carries_on() {
        prevent(Gamble.ENEMY_FALLS_FOR_FEINT);

        fight.play_round(PlayerMove.FEINT, EnemyMove.QUICK_ATTACK);

        assertNobodyIsOffBalance();
        assertDamageTaken(DAMAGE_ROLLED, player);
    }

    @Test
    void a_guarding_enemy_is_likelier_to_fall_for_a_feint_than_any_other() {
        fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);
        double chance_when_guarding = last_chance_of(Gamble.ENEMY_FALLS_FOR_FEINT);

        fight.play_round(PlayerMove.FEINT, EnemyMove.WIND_UP);
        double chance_when_not = last_chance_of(Gamble.ENEMY_FALLS_FOR_FEINT);

        assertTrue(chance_when_guarding > chance_when_not);
    }

    @Test
    void an_enemy_that_lands_a_feint_attacks_before_the_player_can_act() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
        assertDamageTaken(0, player);

        fight.start_next_round();

        assertDamageTaken(DAMAGE_ROLLED, player);
    }

    @Test
    void the_player_can_be_killed_before_they_can_act_on_a_feint_they_fell_for() {
        set_full_health(player, DAMAGE_ROLLED);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
        fight.start_next_round();

        assertTrue(player.hasDied());
        assertTrue(fight.is_over());
    }

    @Test
    void the_enemy_only_gets_one_attack_from_a_feint() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
        fight.start_next_round();
        heal_both_sides();

        fight.start_next_round();

        assertFalse(fight.is_player_exposed());
        assertDamageTaken(0, player);
    }

    @Test
    void the_player_can_block_again_after_the_enemy_has_used_its_opening() throws Exception {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
        fight.start_next_round();
        type(BLOCK);

        assertEquals(PlayerMove.BLOCK, fight.choose_player_move());
    }

    @Test
    void an_enemy_whose_feint_did_not_work_does_not_act_first() {
        player_attacks_during(EnemyMove.FEINT);

        fight.start_next_round();

        assertDamageTaken(0, player);
    }

    @Test
    void a_player_who_lands_a_feint_acts_before_the_enemy() {
        leave_rat_off_balance();

        fight.start_next_round();

        assertTrue(fight.is_enemy_exposed());
        assertDamageTaken(0, player);
    }

    // ---------------------------------------------------------------- 4. Critical hits

    @Test
    void a_critical_hit_on_an_enemy_adds_half_to_the_damage_rolled_and_ignores_its_defence() {
        leave_rat_off_balance();
        rat.setDefence(UNBEATABLE);
        make_happen(Gamble.CRITICAL_HIT);

        player_attacks_during(EnemyMove.OFF_BALANCE);

        assertDamageTaken(CRITICAL_DAMAGE, rat);
    }

    @Test
    void a_critical_hit_on_the_player_adds_half_to_the_damage_rolled_and_ignores_their_defence() {
        player.setDefence(UNBEATABLE);
        make_happen(Gamble.CRITICAL_HIT);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
        fight.start_next_round();

        assertDamageTaken(CRITICAL_DAMAGE, player);
    }

    @Test
    void an_enemy_that_recovers_in_time_takes_a_normal_attack() {
        leave_rat_off_balance();
        prevent(Gamble.CRITICAL_HIT);

        player_attacks_during(EnemyMove.OFF_BALANCE);

        assertDamageTaken(DAMAGE_ROLLED, rat);
    }

    @Test
    void only_somebody_off_balance_can_take_a_critical_hit() {
        make_happen(Gamble.CRITICAL_HIT);

        player_attacks_during(EnemyMove.QUICK_ATTACK);

        assertDamageTaken(DAMAGE_ROLLED, rat);
        assertDamageTaken(DAMAGE_ROLLED, player);
    }

    @Test
    void a_defence_that_is_too_good_stops_a_normal_attack_completely() {
        rat.setDefence(UNBEATABLE);

        player_attacks_during(EnemyMove.WIND_UP);

        assertDamageTaken(0, rat);
    }

    @Test
    void an_enemy_that_fell_for_a_feint_cannot_do_anything_on_the_turn_it_is_off_balance() {
        for (EnemyMove move : List.of(EnemyMove.GUARD, EnemyMove.WIND_UP, EnemyMove.QUICK_ATTACK, EnemyMove.HEAVY_ATTACK)) {
            make_happen(Gamble.ENEMY_FALLS_FOR_FEINT);

            fight.play_round(PlayerMove.FEINT, move);

            assertEquals(EnemyMove.OFF_BALANCE, fight.next_enemy_move(), move.name());
        }
    }

    @Test
    void a_wounded_enemy_cannot_heal_or_run_away_while_it_is_off_balance() {
        rat.add_to_inventory(Darklighter.encounter.generate_random_healing_item());
        rat.getHealth().setStat_level(rat.getMaxHealth().getStat_level() / 3);
        leave_rat_off_balance();
        make_happen(Gamble.ENEMY_HEALS, Gamble.ENEMY_RUNS_AWAY);

        assertEquals(EnemyMove.OFF_BALANCE, fight.next_enemy_move());
    }

    @Test
    void an_enemy_can_act_again_once_it_has_its_balance_back() {
        leave_rat_off_balance();
        fight.play_round(PlayerMove.BLOCK, EnemyMove.OFF_BALANCE);

        assertNotEquals(EnemyMove.OFF_BALANCE, fight.next_enemy_move());
    }

    @Test
    void being_off_balance_only_lasts_one_turn() {
        leave_rat_off_balance();

        fight.play_round(PlayerMove.BLOCK, EnemyMove.WIND_UP);

        assertFalse(fight.is_enemy_exposed());
    }

    @Test
    void nobody_starts_a_fight_off_balance_whoever_goes_first() {
        make_quicker(player, rat);
        fight_until_the_players_first_move();

        make_quicker(rat, player);
        fight_until_the_players_first_move();

        String enemy_loses_its_turn = without_colour(fight.warning(EnemyMove.OFF_BALANCE));
        assertFalse(printed().contains("OFF BALANCE"));
        assertFalse(printed().contains(enemy_loses_its_turn));
    }

    @Test
    void the_player_is_shown_when_the_enemy_is_off_balance() {
        leave_rat_off_balance();

        assertTrue(printed_in_colour().contains(Fight.ENEMY_OFF_BALANCE));
    }

    @Test
    void the_player_is_shown_when_they_are_off_balance() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);

        assertTrue(printed_in_colour().contains(Fight.PLAYER_OFF_BALANCE));
    }

    // ---------------------------------------------------------------- 5. Fleeing

    @Test
    void escaping_takes_the_player_back_and_leaves_the_wounded_enemy_where_it_was() throws Exception {
        Tile where_the_player_came_from = players_tile();
        Tile rats_tile = players_tile().north();
        int wounded = PLENTY_OF_HEALTH - 1;
        rat.getHealth().setStat_level(wounded);
        player.getCurrent_room().place_enemy(rat, rats_tile.x(), rats_tile.y());
        make_happen(Gamble.ESCAPE);
        type(FLEE);

        step_north();

        assertEquals(where_the_player_came_from, players_tile());
        assertSame(rat, player.getCurrent_room().enemy_at(rats_tile.x(), rats_tile.y()));
        assertEquals(wounded, health_of(rat));
    }

    @Test
    void a_player_who_escapes_is_not_attacked() {
        make_happen(Gamble.ESCAPE);

        fight.play_round(PlayerMove.FLEE, EnemyMove.HEAVY_ATTACK);

        assertTrue(fight.player_fled());
        assertDamageTaken(0, player);
    }

    @Test
    void a_player_who_fails_to_escape_is_still_attacked() {
        prevent(Gamble.ESCAPE);

        fight.play_round(PlayerMove.FLEE, EnemyMove.HEAVY_ATTACK);

        assertFalse(fight.is_over());
        assertDamageTaken(HEAVY_DAMAGE, player);
    }

    @Test
    void escaping_is_likelier_when_the_enemy_is_not_about_to_attack() {
        fight.play_round(PlayerMove.FLEE, EnemyMove.WIND_UP);
        double chance_when_safe = last_chance_of(Gamble.ESCAPE);

        fight.play_round(PlayerMove.FLEE, EnemyMove.HEAVY_ATTACK);
        double chance_when_attacked = last_chance_of(Gamble.ESCAPE);

        assertTrue(chance_when_safe > chance_when_attacked);
    }

    // ---------------------------------------------------------------- 6. Mistakes

    @Test
    void choosing_to_heal_with_no_healing_items_lets_the_player_choose_again() throws Exception {
        player.getInventory().return_inventory().clear();
        type(HEAL, FEINT);

        assertEquals(PlayerMove.FEINT, fight.choose_player_move());
    }

    @Test
    void choosing_to_change_weapon_without_another_lets_the_player_choose_again() throws Exception {
        player.getInventory().return_inventory().clear();
        type(CHANGE_WEAPON, FEINT);

        assertEquals(PlayerMove.FEINT, fight.choose_player_move());
    }

    @Test
    void a_player_who_is_off_balance_cannot_block_and_chooses_again() throws Exception {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
        type(BLOCK, FEINT);

        assertEquals(PlayerMove.FEINT, fight.choose_player_move());
    }

    @Test
    void a_number_that_is_not_on_the_list_lets_the_player_choose_again() throws Exception {
        String not_on_the_list = String.valueOf(PlayerMove.values().length + 1);
        type(not_on_the_list, FEINT);

        assertEquals(PlayerMove.FEINT, fight.choose_player_move());
    }

    // ---------------------------------------------------------------- 7. Who goes first

    @Test
    void an_enemy_that_goes_first_attacks_before_the_player_chooses_a_move() {
        make_quicker(rat, player);

        fight_until_the_players_first_move();

        assertDamageTaken(DAMAGE_ROLLED, player);
    }

    @Test
    void an_enemy_that_goes_first_attacks_before_showing_its_next_move() {
        make_quicker(rat, player);

        fight_until_the_players_first_move();

        String shown = printed();
        int attack = shown.indexOf("damage to Bob");
        int first_warning = Arrays.stream(EnemyMove.values()).map(fight::warning).map(GameTest::without_colour)
                .mapToInt(shown::indexOf).filter(at -> at >= 0).min().orElseThrow();
        assertTrue(attack >= 0 && attack < first_warning, shown);
    }

    @Test
    void a_player_who_goes_first_cannot_be_hurt_before_they_choose_a_move() {
        make_quicker(player, rat);

        fight_until_the_players_first_move();

        assertDamageTaken(0, player);
    }

    @Test
    void the_player_goes_first_if_both_roll_the_same() {
        rat.setInitiative(AVERAGE);
        player.setInitiative(AVERAGE);

        fight_until_the_players_first_move();

        assertTrue(printed().contains("Bob is quicker, and moves first!"));
    }

    @Test
    void the_player_is_told_when_the_enemy_goes_first() {
        make_quicker(rat, player);

        fight_until_the_players_first_move();

        assertTrue(printed().contains("Rat is quicker, and moves first!"));
    }

    // ---------------------------------------------------------------- 8. Abilities

    @Test
    void the_standard_attack_is_always_the_first_choice() {
        for (Weapon weapon : DB_.WEAPON.values()) {
            player.setEquipped_weapon(weapon);

            assertEquals(player.standard_attack(), player.compile_active_abilities_and_return().get(1), weapon.getName());
        }
    }

    @Test
    void the_standard_attack_can_be_used_again() {
        use(player, player.standard_attack());

        assertCanUse(player, player.standard_attack());
    }

    @Test
    void a_haymaker_can_lower_the_enemys_defence() {
        make_happen(Gamble.STATUS_EFFECT);

        use(player, teach_haymaker_to(player));

        assertTrue(rat.getActive_status_effects().containsKey(player.haymaker.getStatusEffect()));
    }

    @Test
    void a_player_can_kick_as_often_as_they_like() {
        use(player, player.kick);

        assertCanUse(player, player.kick);
    }

    @Test
    void a_kick_does_kick_damage_whatever_weapon_the_player_has() {
        roll_lowest_numbers();
        use(player, player.kick);
        assertDamageTaken(player.kick.getOwn_damage().lowest(), rat);

        heal_both_sides();
        roll_highest_numbers();
        use(player, player.kick);
        assertDamageTaken(player.kick.getOwn_damage().highest(), rat);
    }

    @Test
    void a_kick_is_only_reduced_by_half_of_the_defence_roll() {
        int full_defence_roll = 2;
        int half_defence_roll = 1;
        int kick_damage_rolled = player.kick.getOwn_damage().highest();
        rat.setDefence(4);                                  // Rolls up to half of this, and always its highest here

        use(player, player.standard_attack());
        assertDamageTaken(DAMAGE_ROLLED - full_defence_roll, rat);

        heal_both_sides();
        use(player, player.kick);
        assertDamageTaken(kick_damage_rolled - half_defence_roll, rat);
    }

    @Test
    void a_kick_does_not_use_up_the_oil_on_a_weapon() {
        Formula oil = new Alchemy().truer_strike_oil;
        player.getEquipped_weapon().add_effect(oil);

        use(player, player.kick);

        assertEquals(oil, player.get_weapon_formula());
    }

    @Test
    void an_enemy_killed_by_a_kick_is_not_finished_with_a_weapon() {
        set_full_health(rat, 1);

        use(player, player.kick);

        assertTrue(printed().contains("Bob finishes Rat with a kick!"));
    }

    @Test
    void an_enemy_killed_by_a_spinning_kick_is_not_finished_with_a_weapon() {
        set_full_health(rat, 1);

        use(player, player.spinning_kick);

        assertTrue(printed().contains("Bob finishes Rat with a spinning kick!"));
    }

    @Test
    void an_enemy_killed_by_a_shield_bash_is_not_finished_with_a_weapon() {
        set_full_health(rat, 1);

        use(player, player.shield_bash);

        assertTrue(printed().contains("Bob finishes Rat with a shield bash!"));
    }

    @Test
    void an_enemy_killed_by_a_special_attack_with_a_weapon_is_finished_with_that_weapon() {
        set_full_health(rat, 1);

        use(player, player.maul);

        assertTrue(printed().contains("Bob finishes Rat with " + player.getEquipped_weapon().getName() + "!"));
    }

    @Test
    void enemies_cannot_kick() {
        assertEquals(List.of(rat.standard_attack()), rat.list_of_possible_attacks());
    }

    // ---------------------------------------------------------------- 9. Missing

    @Test
    void a_player_who_misses_does_no_damage_and_is_told() {
        make_happen(Gamble.MISS);

        player_attacks_during(EnemyMove.WIND_UP);

        assertDamageTaken(0, rat);
        assertTrue(printed().contains("Bob tries to hit Rat with Crush, but misses!"));
    }

    @Test
    void an_enemy_that_misses_does_no_damage_however_hard_it_attacks() {
        make_happen(Gamble.MISS);

        fight.play_round(NOTHING_USEFUL, EnemyMove.QUICK_ATTACK);
        fight.play_round(NOTHING_USEFUL, EnemyMove.HEAVY_ATTACK);

        assertDamageTaken(0, player);
        assertTrue(printed().contains("Rat tries to hit Bob with Crush, but misses!"));
    }

    @Test
    void blocking_a_heavy_attack_that_misses_does_not_leave_the_enemy_off_balance() {
        make_happen(Gamble.MISS, Gamble.GUARD_HOLDS);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);

        assertFalse(fight.is_enemy_exposed());
        assertFalse(printed().contains("Bob's guard holds"));
    }

    @Test
    void a_special_ability_that_misses_is_still_used_up() {
        Ability haymaker = teach_haymaker_to(player);
        make_happen(Gamble.MISS);
        type(number_of_ability("Haymaker"));

        fight.play_round(PlayerMove.ATTACK, EnemyMove.WIND_UP);

        assertDamageTaken(0, rat);
        assertCannotUse(player, haymaker);
    }

    @Test
    void a_more_accurate_attacker_misses_less() {
        double before = chance_player_misses();

        player.setAttack(AVERAGE + 1);

        assertTrue(chance_player_misses() < before);
    }

    @Test
    void a_more_agile_defender_is_missed_more() {
        double before = chance_player_misses();

        rat.setDexterity(AVERAGE + 1);

        assertTrue(chance_player_misses() > before);
    }

    @Test
    void even_the_most_accurate_attacker_can_miss() {
        player.setAttack(UNBEATABLE);

        assertEquals(Fight.LOWEST_MISS_CHANCE, chance_player_misses());
        assertTrue(Fight.LOWEST_MISS_CHANCE > 0);
    }

    @Test
    void even_the_most_agile_defender_is_usually_hit() {
        double half_the_time = 0.5;
        rat.setDexterity(UNBEATABLE);

        assertEquals(Fight.HIGHEST_MISS_CHANCE, chance_player_misses());
        assertTrue(Fight.HIGHEST_MISS_CHANCE < half_the_time);
    }

    @Test
    void a_critical_hit_rarely_misses_however_agile_the_defender_is() {
        leave_rat_off_balance();
        rat.setDexterity(UNBEATABLE);
        make_happen(Gamble.CRITICAL_HIT);

        player_attacks_during(EnemyMove.OFF_BALANCE);

        assertEquals(Fight.LOWEST_MISS_CHANCE, last_chance_of(Gamble.MISS));
    }

    // ---------------------------------------------------------------- 10. Killing blows

    @Test
    void nothing_else_happens_to_an_enemy_after_the_killing_blow() {
        Ability haymaker = teach_haymaker_to(player);
        set_full_health(rat, 1);
        make_happen(Gamble.STATUS_EFFECT);                  // Which would lower the defence of anybody still alive

        use(player, haymaker);

        assertTrue(rat.hasDied());
        assertTrue(rat.getActive_status_effects().isEmpty());
        assertTrue(printed().trim().endsWith("Rat has died!"), "Their death should be the last thing said about them");
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * All of the damage comes from the weapon, so nothing else about the fighter changes it.
     * They also aren't strong enough for any special abilities
     */
    private static void always_rolls_the_same_damage(Character fighter) {
        fighter.setEquipped_weapon(new Weapon("Club", "", AttackType.CRUSH, 0.00, new DamageDice(1, DAMAGE_ROLLED, 0), new ItemType[]{ItemType.HITS}));
        fighter.unequip_chest_armour();
        fighter.equipHeadArmour(null);
        fighter.setStrength(0);
        fighter.setDefence(0);
    }

    private void heal_both_sides() {
        set_full_health(player, PLENTY_OF_HEALTH);
        set_full_health(rat, PLENTY_OF_HEALTH);
    }

    private static void assertDamageTaken(int expected, Character fighter) {
        assertEquals(expected, PLENTY_OF_HEALTH - health_of(fighter), "Damage to " + fighter.getName());
    }

    private void assertNobodyIsOffBalance() {
        assertFalse(fight.is_player_exposed(), "The player should not be off balance");
        assertFalse(fight.is_enemy_exposed(), "The enemy should not be off balance");
    }

    private void assertShownInOrder(String first, String second) {
        int start = printed().indexOf(first);
        assertTrue(start >= 0 && printed().indexOf(second) > start, "Should show \"" + first + "\" then \"" + second + "\"");
    }

    private void player_attacks_during(EnemyMove enemy_move) {
        type(STANDARD_ATTACK);
        fight.play_round(PlayerMove.ATTACK, enemy_move);
    }

    /**
     * The player lands a feint, then the gamble goes back to never happening
     */
    private void leave_rat_off_balance() {
        make_happen(Gamble.ENEMY_FALLS_FOR_FEINT);
        fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);
        prevent(Gamble.ENEMY_FALLS_FOR_FEINT);
    }

    /**
     * Starts a fight, and stops it as soon as the player is asked for a move
     */
    private void fight_until_the_players_first_move() {
        type();
        assertThrows(NoSuchElementException.class, () -> new Fight(player, rat).run());
    }

    /**
     * In a new fight, because enemies learn to dodge an attack they have seen before (see LearningTest)
     */
    private double chance_player_misses() {
        fight = new Fight(player, rat);
        player_attacks_during(EnemyMove.WIND_UP);
        return last_chance_of(Gamble.MISS);
    }

    private int at_health_percent(int percent) { return percent; }

    private void assertLashOutChance(int expected_percent, int rats_health_percent) {
        set_full_health(rat, 100);
        rat.getHealth().setStat_level(rats_health_percent);

        assertEquals(expected_percent, fight.lash_out_percent(), "At " + rats_health_percent + "% health");
    }

    /**
     * Haymakers need strength and bare fists
     */
    private static Ability teach_haymaker_to(Character character) {
        character.unequip_weapon();
        character.setStrength(character.haymaker.getStat_requirement());
        return character.haymaker;
    }

    private void use(Character attacker, Ability ability) {
        int normal_power = 1;
        boolean ignores_defence = false;
        boolean at_best_moment = true;
        attacker.attack(attacker == player ? rat : player, ability, normal_power, ignores_defence, at_best_moment);
    }

    private static void assertCanUse(Character character, Ability ability) {
        assertTrue(character.compile_active_abilities_and_return().containsValue(ability), ability.getName() + " should be available");
    }

    private static void assertCannotUse(Character character, Ability ability) {
        assertFalse(character.compile_active_abilities_and_return().containsValue(ability), ability.getName() + " should be used up");
    }
}
