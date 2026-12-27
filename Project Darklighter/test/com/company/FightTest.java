package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules of a fight:
 *  1. The enemy shows its next move before the player chooses, but a feint looks like a quick attack
 *  2. Blocking stops most of the damage, and blocking a heavy attack usually leaves the enemy off balance
 *  3. Falling for a feint leaves the blocker off balance, but so does feinting at an enemy who sees through it
 *     Whoever lands a feint acts next, before the other side can do anything about it
 *  4. The next attack on somebody off balance is usually a critical hit
 *  5. The player can flee, and the enemy stays where it was
 *  6. Choosing something impossible doesn't cost the player their turn
 *  7. Whoever has the better initiative roll goes first, but nobody starts off balance. An enemy that goes first
 *     attacks straight away, and only then shows its next move and lets the player choose
 *  8. Special abilities can be used once per fight, and the standard attack as often as they like
 *  9. Every attack can miss. Attack makes that less likely, and the other side's Dexterity makes it likelier
 * 10. Nothing else happens to somebody who has died
 *
 * Every choice is a gamble, so most rules are about what usually, sometimes or rarely happens. Those tests play the
 * same round many times and count.
 */
class FightTest extends GameTest {

    private static final int MANY_TIMES = 1000;
    private static final int USUALLY = MANY_TIMES / 2;      // At least this many times
    private static final int UNBEATABLE_DEFENCE = 100;
    private static final int UNBEATABLE_DEXTERITY = 100;
    private static final int UNBEATABLE_ACCURACY = 100;
    private static final int UNBEATABLE_INITIATIVE = 1_000_000_000;       // It is rolled, so has to be huge

    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_a_fight_nobody_will_win_quickly() {
        make_room_empty();
        rat = rat();
        rat.getInventory().return_inventory().clear();
        heal_both_sides();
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

        int only_the_feint_is_a_copy = 1;
        assertEquals(EnemyMove.values().length - only_the_feint_is_a_copy, different_warnings);
    }

    @Test
    void a_heavy_attack_usually_comes_the_turn_after_winding_up() {
        int heavy_attacks = times(() -> {
            fight.play_round(PlayerMove.BLOCK, EnemyMove.WIND_UP);
            return fight.next_enemy_move() == EnemyMove.HEAVY_ATTACK;
        });

        assertUsuallyButNotAlways(heavy_attacks);
    }

    @Test
    void an_enemy_that_seems_safe_sometimes_lashes_out() {
        rat.setStrength(UNBEATABLE_STRENGTH);               // So every attack hurts
        for (EnemyMove seems_safe : List.of(EnemyMove.WIND_UP, EnemyMove.GUARD)) {
            int lashed_out = times(() -> {
                player_attacks_during(seems_safe);
                return health_of(player) < PLENTY_OF_HEALTH;
            });

            assertSometimes(lashed_out);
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

    @Test
    void a_heavy_attack_does_more_damage_than_a_quick_one() {
        assertTrue(average_damage_to_player(EnemyMove.HEAVY_ATTACK, PlayerMove.CHANGE_WEAPON)
                > average_damage_to_player(EnemyMove.QUICK_ATTACK, PlayerMove.CHANGE_WEAPON));
    }

    // ---------------------------------------------------------------- 2. Blocking

    @Test
    void blocking_stops_at_least_half_the_damage() {
        rat.setStrength(UNBEATABLE_STRENGTH);

        double unblocked = average_damage_to_player(EnemyMove.QUICK_ATTACK, PlayerMove.CHANGE_WEAPON);
        double blocked = average_damage_to_player(EnemyMove.QUICK_ATTACK, PlayerMove.BLOCK);

        assertTrue(blocked <= unblocked / 2, blocked + " should be at most half of " + unblocked);
    }

    @Test
    void a_guarding_enemy_takes_at_most_half_the_damage() {
        player.setStrength(UNBEATABLE_STRENGTH);

        double unguarded = average_damage_to_rat(EnemyMove.WIND_UP);
        double guarded = average_damage_to_rat(EnemyMove.GUARD);

        assertTrue(guarded <= unguarded / 2, guarded + " should be at most half of " + unguarded);
    }

    @Test
    void blocking_a_heavy_attack_usually_leaves_the_enemy_off_balance() {
        int left_open = times(() -> {
            fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);
            return fight.is_enemy_exposed();
        });

        assertUsuallyButNotAlways(left_open);
    }

    @Test
    void an_enemy_left_open_by_a_blocked_heavy_attack_loses_its_next_turn() {
        do {
            fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);
        } while (!fight.is_enemy_exposed());

        assertEquals(EnemyMove.OFF_BALANCE, fight.next_enemy_move());
    }

    @Test
    void blocking_a_heavy_attack_stops_at_least_half_the_damage_on_average() {
        double unblocked = average_damage_to_player(EnemyMove.HEAVY_ATTACK, PlayerMove.CHANGE_WEAPON);
        double blocked = average_damage_to_player(EnemyMove.HEAVY_ATTACK, PlayerMove.BLOCK);

        assertTrue(blocked <= unblocked / 2, blocked + " should be at most half of " + unblocked);
    }

    @Test
    void blocking_a_quick_attack_does_not_leave_anybody_open() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.QUICK_ATTACK);

        assertFalse(fight.is_enemy_exposed());
        assertFalse(fight.is_player_exposed());
    }

    @Test
    void the_heavy_attack_is_described_before_the_result_of_blocking_it() {
        do {
            fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK);
        } while (!fight.is_enemy_exposed());

        int attack = Math.max(printed().lastIndexOf("damage to Bob"), printed().lastIndexOf("finishes Bob"));
        int result_of_blocking = printed().lastIndexOf("Your guard holds");
        assertTrue(attack >= 0 && attack < result_of_blocking);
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
        assertEquals(PLENTY_OF_HEALTH, health_of(player));
    }

    @Test
    void feinting_at_a_guarding_enemy_usually_leaves_it_off_balance() {
        int worked = times(() -> {
            fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);
            return fight.is_enemy_exposed();
        });

        assertUsuallyButNotAlways(worked);
    }

    @Test
    void feinting_at_a_guarding_enemy_leaves_the_player_off_balance_if_it_fails() {
        for (int i = 0; i < MANY_TIMES; i++) {
            fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);

            assertNotEquals(fight.is_enemy_exposed(), fight.is_player_exposed(), "Exactly one of them should be open");
        }
    }

    @Test
    void feinting_at_any_other_enemy_only_works_sometimes() {
        int worked = times(() -> {
            fight.play_round(PlayerMove.FEINT, EnemyMove.WIND_UP);
            return fight.is_enemy_exposed();
        });

        assertSometimes(worked);
    }

    @Test
    void an_enemy_that_falls_for_a_feint_does_not_attack() {
        rat.setStrength(UNBEATABLE_STRENGTH);               // Every attack would hurt
        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();

            fight.play_round(PlayerMove.FEINT, EnemyMove.HEAVY_ATTACK);

            if (fight.is_enemy_exposed()) { assertEquals(PLENTY_OF_HEALTH, health_of(player)); }
        }
    }

    @Test
    void an_enemy_that_lands_a_feint_attacks_before_the_player_can_act() {
        rat.setStrength(UNBEATABLE_STRENGTH);               // Every attack that hits would hurt
        int hurt = times(() -> {
            fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
            fight.start_next_round();
            return health_of(player) < PLENTY_OF_HEALTH;
        });

        assertUsuallyButNotAlways(hurt);
    }

    @Test
    void the_player_can_be_killed_before_they_can_act_on_a_feint_they_fell_for() {
        rat.setStrength(UNBEATABLE_STRENGTH);
        int nearly_dead = 1;
        int killed = 0;
        for (int i = 0; i < MANY_TIMES && killed == 0; i++) {
            set_full_health(player, nearly_dead);
            fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
            fight.start_next_round();
            if (player.hasDied()) { killed++; }
        }

        assertEquals(1, killed);
        assertTrue(fight.is_over());
    }

    @Test
    void the_enemy_only_gets_one_attack_from_a_feint() {
        rat.setStrength(UNBEATABLE_STRENGTH);
        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();
            fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
            fight.start_next_round();
            heal_both_sides();

            fight.start_next_round();

            assertFalse(fight.is_player_exposed());
            assertEquals(PLENTY_OF_HEALTH, health_of(player));
        }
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
        rat.setStrength(UNBEATABLE_STRENGTH);
        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();
            player_attacks_during(EnemyMove.FEINT);
            fight.start_next_round();

            assertEquals(PLENTY_OF_HEALTH, health_of(player));
        }
    }

    @Test
    void a_player_who_lands_a_feint_acts_before_the_enemy() {
        rat.setStrength(UNBEATABLE_STRENGTH);
        leave_rat_off_balance();
        heal_both_sides();

        fight.start_next_round();

        assertTrue(fight.is_enemy_exposed());
        assertEquals(PLENTY_OF_HEALTH, health_of(player));
    }

    // ---------------------------------------------------------------- 4. Critical hits

    @Test
    void attacking_an_enemy_that_is_off_balance_usually_hits_however_good_its_defence_is() {
        rat.setDefence(UNBEATABLE_DEFENCE);                 // Most attacks would do nothing
        int hits = times(() -> {
            leave_rat_off_balance();
            int health_before = health_of(rat);
            player_attacks_during(EnemyMove.WIND_UP);
            return health_of(rat) < health_before;
        });

        assertUsuallyButNotAlways(hits);
    }

    @Test
    void attacking_an_enemy_with_that_defence_rarely_hits_if_it_is_not_off_balance() {
        rat.setDefence(UNBEATABLE_DEFENCE);
        int hits = times(() -> {
            int health_before = health_of(rat);
            player_attacks_during(EnemyMove.WIND_UP);
            return health_of(rat) < health_before;
        });

        assertSometimes(hits);
    }

    @Test
    void an_attack_on_a_player_who_is_off_balance_usually_hits_however_good_their_defence_is() {
        player.setDefence(UNBEATABLE_DEFENCE);
        int hits = times(() -> {
            fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
            int health_before = health_of(player);
            player_attacks_during(EnemyMove.QUICK_ATTACK);
            return health_of(player) < health_before;
        });

        assertUsuallyButNotAlways(hits);
    }

    @Test
    void an_opening_only_lasts_one_turn() {
        leave_rat_off_balance();

        fight.play_round(PlayerMove.BLOCK, EnemyMove.WIND_UP);

        assertFalse(fight.is_enemy_exposed());
    }

    @Test
    void nobody_starts_a_fight_off_balance() throws Exception {
        int enough_fights_to_be_sure = 100;
        for (int i = 0; i < enough_fights_to_be_sure; i++) {
            heal_both_sides();
            type_every_round(FLEE);                         // Fleeing never puts anybody off balance

            new Fight(player, rat).run();
        }

        String enemy_loses_its_turn = fight.warning(EnemyMove.OFF_BALANCE);
        assertFalse(printed().contains("OFF BALANCE"));
        assertFalse(printed().contains(enemy_loses_its_turn));
    }

    @Test
    void the_player_is_shown_when_the_enemy_is_off_balance() {
        leave_rat_off_balance();

        assertTrue(printed().contains(Fight.ENEMY_OFF_BALANCE));
    }

    @Test
    void the_player_is_shown_when_they_are_off_balance() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);

        assertTrue(printed().contains(Fight.PLAYER_OFF_BALANCE));
    }

    // ---------------------------------------------------------------- 5. Fleeing

    @Test
    void fleeing_takes_the_player_back_and_leaves_the_wounded_enemy_where_it_was() throws Exception {
        Tile where_the_player_came_from = players_tile();
        Tile rats_tile = players_tile().north();
        int wounded = PLENTY_OF_HEALTH - 1;                 // Not enough to make it run away
        rat.getHealth().setStat_level(wounded);
        player.getCurrent_room().place_enemy(rat, rats_tile.x(), rats_tile.y());
        type_every_round(FLEE);

        step_north();

        assertEquals(where_the_player_came_from, players_tile());
        assertSame(rat, player.getCurrent_room().enemy_at(rats_tile.x(), rats_tile.y()));
        assertEquals(wounded, health_of(rat));
    }

    @Test
    void fleeing_is_safer_when_the_enemy_is_not_about_to_attack() {
        assertTrue(times_fled_from(EnemyMove.WIND_UP) > times_fled_from(EnemyMove.HEAVY_ATTACK));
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
        String not_on_the_list = "7";
        type(not_on_the_list, FEINT);

        assertEquals(PlayerMove.FEINT, fight.choose_player_move());
    }

    // ---------------------------------------------------------------- 7. Who goes first

    @Test
    void an_enemy_that_goes_first_usually_hurts_the_player_before_they_choose_a_move() {
        rat.getInitiative().setStat_level(UNBEATABLE_INITIATIVE);
        rat.setStrength(UNBEATABLE_STRENGTH);

        assertUsuallyButNotAlways(times(this::player_is_hurt_before_their_first_move));
    }

    @Test
    void an_enemy_that_goes_first_always_attacks_before_showing_its_next_move() {
        rat.getInitiative().setStat_level(UNBEATABLE_INITIATIVE);
        rat.setStrength(UNBEATABLE_STRENGTH);
        List<String> warnings = Stream.of(EnemyMove.values()).map(fight::warning).toList();

        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();
            String shown = shown_during(this::player_is_hurt_before_their_first_move);
            int attack = Math.max(shown.indexOf("damage to Bob"), shown.indexOf("but misses!"));
            int first_warning = warnings.stream().mapToInt(shown::indexOf).filter(at -> at >= 0).min().orElseThrow();

            assertTrue(attack >= 0 && attack < first_warning, shown);
        }
    }

    @Test
    void a_player_who_goes_first_cannot_be_hurt_before_they_choose_a_move() {
        int slowest = 1;                                    // The player wins if they roll the same
        rat.getInitiative().setStat_level(slowest);
        rat.setStrength(UNBEATABLE_STRENGTH);

        assertEquals(0, times(this::player_is_hurt_before_their_first_move));
    }

    @Test
    void the_player_is_told_who_goes_first() {
        rat.getInitiative().setStat_level(UNBEATABLE_INITIATIVE);

        times(this::player_is_hurt_before_their_first_move);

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
    void the_standard_attack_never_runs_out() {
        for (int i = 0; i < MANY_TIMES; i++) { use(player, player.standard_attack()); }

        assertCanUse(player, player.standard_attack());
    }

    @Test
    void a_special_ability_can_only_be_used_once_in_a_fight() {
        Ability haymaker = teach_haymaker_to(player);
        assertCanUse(player, haymaker);

        use(player, haymaker);

        assertCannotUse(player, haymaker);
    }

    @Test
    void special_abilities_are_back_for_the_next_fight() {
        Ability haymaker = teach_haymaker_to(player);
        use(player, haymaker);

        new Fight(player, rat);

        assertCanUse(player, haymaker);
    }

    @Test
    void enemies_can_only_use_each_special_ability_once_too() {
        Ability haymaker = teach_haymaker_to(rat);
        use(rat, haymaker);

        for (int i = 0; i < MANY_TIMES; i++) {
            assertNotEquals(haymaker, rat.roll_combat_ability());
        }
    }

    @Test
    void the_player_is_shown_which_abilities_they_have_used() {
        use(player, teach_haymaker_to(player));

        player.show_player_abilities_in_battle();

        assertTrue(printed().contains("Punch (standard attack)"));
        assertTrue(printed().contains("Haymaker (used)"));
    }

    // ---------------------------------------------------------------- 9. Missing

    @Test
    void the_players_attacks_sometimes_miss() {
        assertSometimes(times(() -> {
            String shown = shown_during(() -> player_attacks_during(EnemyMove.WIND_UP));
            return shown.contains("Bob tries to hit") && shown.contains("but misses!");
        }));
    }

    @Test
    void enemies_quick_attacks_sometimes_miss() {
        assertSometimes(times(() -> rat_misses_with(EnemyMove.QUICK_ATTACK)));
    }

    @Test
    void enemies_heavy_attacks_sometimes_miss() {
        assertSometimes(times(() -> rat_misses_with(EnemyMove.HEAVY_ATTACK)));
    }

    @Test
    void a_miss_does_no_damage() {
        player.setDexterity(UNBEATABLE_DEXTERITY);

        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();
            if (rat_misses_with(EnemyMove.HEAVY_ATTACK)) {
                assertEquals(PLENTY_OF_HEALTH, health_of(player));
            }
        }
    }

    @Test
    void blocking_a_heavy_attack_that_misses_does_not_leave_the_enemy_off_balance() {
        player.setDexterity(UNBEATABLE_DEXTERITY);

        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();
            String shown = shown_during(() -> fight.play_round(PlayerMove.BLOCK, EnemyMove.HEAVY_ATTACK));
            if (shown.contains("but misses!")) {
                assertFalse(fight.is_enemy_exposed());
                assertFalse(shown.contains("guard holds") || shown.contains("broke through"));
            }
        }
    }

    @Test
    void a_special_ability_that_misses_is_still_used_up() {
        Ability haymaker = teach_haymaker_to(player);
        rat.setDexterity(UNBEATABLE_DEXTERITY);

        int misses = times(() -> {
            player.recover_abilities();
            type(number_of_ability("Haymaker"));
            String shown = shown_during(() -> fight.play_round(PlayerMove.ATTACK, EnemyMove.WIND_UP));
            assertCannotUse(player, haymaker);
            return shown.contains("with Haymaker, but misses!");
        });

        assertSometimes(misses);
    }

    @Test
    void a_more_accurate_attacker_misses_less() {
        player.setAttack(5);
        double before = chance_player_misses();

        player.setAttack(6);

        assertTrue(chance_player_misses() < before);
    }

    @Test
    void a_more_agile_defender_is_missed_more() {
        rat.setDexterity(5);
        double before = chance_player_misses();

        rat.setDexterity(6);

        assertTrue(chance_player_misses() > before);
    }

    @Test
    void even_the_most_accurate_attacker_can_miss() {
        player.setAttack(UNBEATABLE_ACCURACY);

        assertEquals(Fight.LOWEST_MISS_CHANCE, chance_player_misses());
        assertTrue(Fight.LOWEST_MISS_CHANCE > 0);
    }

    @Test
    void even_the_most_agile_defender_is_usually_hit() {
        double half_the_time = 0.5;
        rat.setDexterity(UNBEATABLE_DEXTERITY);

        assertEquals(Fight.HIGHEST_MISS_CHANCE, chance_player_misses());
        assertTrue(Fight.HIGHEST_MISS_CHANCE < half_the_time);
    }

    @Test
    void a_critical_hit_rarely_misses_however_agile_the_defender_is() {
        boolean critical = true;
        rat.setDexterity(UNBEATABLE_DEXTERITY);

        assertEquals(Fight.LOWEST_MISS_CHANCE, Fight.miss_chance(player, rat, critical));
    }

    // ---------------------------------------------------------------- 10. Killing blows

    @Test
    void nothing_else_happens_to_an_enemy_after_the_killing_blow() {
        boolean cannot_miss = true;
        int normal_power = 1;
        for (int i = 0; i < MANY_TIMES; i++) {              // Haymakers only lower defence some of the time
            Enemy rat = rat();
            set_full_health(rat, 1);

            player.attack(rat, player.haymaker, normal_power, cannot_miss);

            assertTrue(rat.hasDied());
            assertTrue(rat.getActive_status_effects().isEmpty());
        }
        assertTrue(printed().trim().endsWith("Rat has died!"), "Their death should be the last thing said about them");
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * Plays a round many times with both sides at full health, and counts how often it goes a certain way
     */
    private int times(BooleanSupplier round) {
        int count = 0;
        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();
            if (round.getAsBoolean()) { count++; }
        }
        return count;
    }

    private String shown_during(Runnable round) {
        int already_printed = printed().length();
        round.run();
        return printed().substring(already_printed);
    }

    private boolean rat_misses_with(EnemyMove enemy_move) {
        fight = new Fight(player, rat);
        return shown_during(() -> fight.play_round(PlayerMove.BLOCK, enemy_move)).contains("but misses!");
    }

    private double chance_player_misses() {
        boolean critical = false;
        return Fight.miss_chance(player, rat, critical);
    }

    private int at_health_percent(int percent) { return percent; }

    private void assertLashOutChance(int expected_percent, int rats_health_percent) {
        int max_health = 100;
        set_full_health(rat, max_health);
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
        heal_both_sides();
        int normal_power = 1;
        boolean ignores_defence = false;
        attacker.attack(attacker == player ? rat : player, ability, normal_power, ignores_defence);
    }

    private static void assertCanUse(Character character, Ability ability) {
        assertTrue(character.compile_active_abilities_and_return().containsValue(ability), ability.getName() + " should be available");
    }

    private static void assertCannotUse(Character character, Ability ability) {
        assertFalse(character.compile_active_abilities_and_return().containsValue(ability), ability.getName() + " should be used up");
    }

    /**
     * Starts a fight, and stops it as soon as the player is asked for a move
     */
    private boolean player_is_hurt_before_their_first_move() {
        type();
        assertThrows(NoSuchElementException.class, () -> new Fight(player, rat).run());
        return health_of(player) < PLENTY_OF_HEALTH;
    }

    private void heal_both_sides() {
        set_full_health(player, PLENTY_OF_HEALTH);
        set_full_health(rat, PLENTY_OF_HEALTH);
    }

    private static void assertUsuallyButNotAlways(int times) {
        assertTrue(times > USUALLY, "It should usually happen, but only did " + times + " of " + MANY_TIMES + " times");
        assertTrue(times < MANY_TIMES, "It should be a gamble, but always happened");
    }

    private static void assertSometimes(int times) {
        assertTrue(times > 0, "It should happen sometimes");
        assertTrue(times < USUALLY, "It should not happen often, but did " + times + " of " + MANY_TIMES + " times");
    }

    private void leave_rat_off_balance() {
        do {
            fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);
        } while (!fight.is_enemy_exposed());
    }

    private void player_attacks_during(EnemyMove enemy_move) {
        player.unequip_weapon();                            // So they can punch
        type(number_of_ability("Punch"));
        fight.play_round(PlayerMove.ATTACK, enemy_move);
    }

    private double average_damage_to_player(EnemyMove enemy_move, PlayerMove player_move) {
        int total = 0;
        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();
            String first_weapon = "1";
            type(first_weapon);                             // Only asked for when changing weapon
            new Fight(player, rat).play_round(player_move, enemy_move);
            total += PLENTY_OF_HEALTH - health_of(player);
        }
        return (double) total / MANY_TIMES;
    }

    private double average_damage_to_rat(EnemyMove enemy_move) {
        int total = 0;
        for (int i = 0; i < MANY_TIMES; i++) {
            heal_both_sides();
            player_attacks_during(enemy_move);
            total += PLENTY_OF_HEALTH - health_of(rat);
        }
        return (double) total / MANY_TIMES;
    }

    private int times_fled_from(EnemyMove enemy_move) {
        int fled = 0;
        for (int i = 0; i < MANY_TIMES; i++) {
            Fight fight = new Fight(player, rat);
            fight.play_round(PlayerMove.FLEE, enemy_move);
            if (fight.player_fled()) { fled++; }
        }
        return fled;
    }
}
