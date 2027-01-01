package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for special abilities:
 *  1. Each one does bonus damage at one moment, and is the same as a standard attack at any other. Only a smite is always slightly better
 *  2. Some do more than damage: a pirouette strike can get past a guard, and a shield bash that hits stops any attack
 *  3. Smite's moment is when whoever uses it is hurt, and its highest damage goes up as they lose more health
 *  4. An ability can only be used with enough of the stats it needs. Being smitten takes faith away for a while
 *  5. Each one has a cooldown, which is a number of turns, until the next fight, or a number of new rooms to explore
 *  6. Enemies have the same abilities, with the same rules
 *  7. The player can examine them, to learn exactly when to use them and what they do
 */
class SpecialAbilityTest extends GameTest {

    private static final int SKILLED_ENOUGH_FOR_EVERY_ABILITY = 9;
    private static final int NO_BONUS = 0;
    private static final int FULL_HEALTH = 1000;
    private static final int BADLY_WOUNDED_PERCENT = Moment.BADLY_WOUNDED_BELOW_PERCENT;

    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_a_fight_where_every_roll_is_the_highest() {
        make_room_empty();
        leave_nothing_to_chance();
        rat = rat();
        rat.getInventory().return_inventory().clear();              // So it can't undo any damage by healing
        for (Character fighter : List.of(player, rat)) {
            set_full_health(fighter, FULL_HEALTH);
            fighter.setDefence(0);                                  // So all of the damage gets through
            fighter.unequip_head_armour();
            fighter.unequip_chest_armour();
            fighter.setStrength(0);
            fighter.setDexterity(0);
        }
        for (Stat stat : player.stats_that_grow()) { stat.setStat_level(SKILLED_ENOUGH_FOR_EVERY_ABILITY); }
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. The best moment

    @Test
    void a_lunging_stab_does_its_bonus_while_the_enemy_winds_up_or_heals() {
        hold(AttackType.STAB);

        assertHighestBonus(player.lunging_stab, EnemyMove.WIND_UP);
        assertHighestBonus(player.lunging_stab, EnemyMove.HEAL);
        assertNoBonus(player.lunging_stab, EnemyMove.QUICK_ATTACK);
    }

    @Test
    void a_shield_bash_does_its_bonus_before_a_heavy_attack_even_a_fake_one() {
        player.equip_shield(shield());

        assertHighestBonus(player.shield_bash, EnemyMove.HEAVY_ATTACK);
        assertHighestBonus(player.shield_bash, EnemyMove.FAKE_HEAVY_ATTACK);
        assertNoBonus(player.shield_bash, EnemyMove.QUICK_ATTACK);
    }

    @Test
    void a_spinning_kick_does_its_bonus_only_in_the_turn_after_a_kick_lands() {
        assertNoBonus(player.spinning_kick, EnemyMove.WIND_UP);

        fight = new Fight(player, rat);
        player_uses(player.kick, EnemyMove.WIND_UP);
        assertEquals(player.spinning_kick.highest_bonus_damage(), bonus_damage_now(player.spinning_kick, EnemyMove.WIND_UP));

        fight = new Fight(player, rat);
        player_uses(player.kick, EnemyMove.WIND_UP);
        fight.play_round(PlayerMove.BLOCK, EnemyMove.WIND_UP);
        assertEquals(NO_BONUS, bonus_damage_now(player.spinning_kick, EnemyMove.WIND_UP));
    }

    @Test
    void a_kick_that_misses_does_not_set_up_a_spinning_kick() {
        make_happen(Gamble.MISS);
        player_uses(player.kick, EnemyMove.WIND_UP);
        prevent(Gamble.MISS);

        assertEquals(NO_BONUS, bonus_damage_now(player.spinning_kick, EnemyMove.WIND_UP));
    }

    @Test
    void mauls_and_haymakers_do_their_bonus_to_an_enemy_that_is_off_balance() {
        hold(AttackType.CRUSH);
        assertNoBonus(player.maul, EnemyMove.WIND_UP);
        leave_rat_off_balance();
        assertEquals(player.maul.highest_bonus_damage(), bonus_damage_now(player.maul, EnemyMove.OFF_BALANCE));

        player.unequip_weapon();
        assertNoBonus(player.haymaker, EnemyMove.WIND_UP);
        leave_rat_off_balance();
        assertEquals(player.haymaker.highest_bonus_damage(), bonus_damage_now(player.haymaker, EnemyMove.OFF_BALANCE));
    }

    @Test
    void an_upward_slash_does_its_bonus_to_a_badly_wounded_enemy() {
        hold(AttackType.SLASH);

        rat.getHealth().setStat_level(FULL_HEALTH * BADLY_WOUNDED_PERCENT / 100);
        assertNoBonus(player.upward_slash, EnemyMove.WIND_UP);

        rat.getHealth().setStat_level(FULL_HEALTH * BADLY_WOUNDED_PERCENT / 100 - 1);
        assertHighestBonus(player.upward_slash, EnemyMove.WIND_UP);
    }

    @Test
    void a_hermes_rush_does_its_bonus_as_the_players_first_move() {
        hold(AttackType.STAB);
        assertHighestBonus(player.hermes_rush, EnemyMove.WIND_UP);

        explore_new_rooms(player.hermes_rush.getRecharge().amount());
        assertEquals(NO_BONUS, bonus_damage_now(player.hermes_rush, EnemyMove.WIND_UP));
    }

    @Test
    void an_ability_can_only_cause_its_status_effect_at_its_best_moment() {
        player.equip_shield(shield());
        make_happen(Gamble.STATUS_EFFECT);

        player_uses_in_new_fight(player.shield_bash, EnemyMove.WIND_UP);
        assertFalse(rat.getActive_status_effects().containsKey(player.shield_bash.getStatusEffect()));

        player_uses_in_new_fight(player.shield_bash, EnemyMove.HEAVY_ATTACK);
        assertTrue(rat.getActive_status_effects().containsKey(player.shield_bash.getStatusEffect()));
        assertEquals(Character.STATUS_EFFECT_CHANCE, last_chance_of(Gamble.STATUS_EFFECT));
    }

    // ---------------------------------------------------------------- 2. More than damage

    @Test
    void a_pirouette_strike_that_spins_past_a_guard_does_all_of_its_damage() {
        hold(AttackType.SLASH);
        make_happen(Gamble.SPINS_PAST_GUARD);

        assertHighestBonus(player.pirouette_strike, EnemyMove.GUARD);
        assertEquals(Fight.SPIN_PAST_GUARD_CHANCE, last_chance_of(Gamble.SPINS_PAST_GUARD));
    }

    @Test
    void a_pirouette_strike_that_does_not_get_past_the_guard_is_blocked_like_any_attack() {
        hold(AttackType.SLASH);

        int damage = player_uses_in_new_fight(player.pirouette_strike, EnemyMove.GUARD);

        int unblocked_damage = usual_damage(player.pirouette_strike) + player.pirouette_strike.highest_bonus_damage();
        assertEquals((int) (unblocked_damage * Fight.BLOCKED), damage);
    }

    @Test
    void a_shield_bash_that_hits_stops_any_attack() {
        player.equip_shield(shield());
        arm_rat_well_enough_to_hurt_the_player();

        for (EnemyMove attack : List.of(EnemyMove.QUICK_ATTACK, EnemyMove.HEAVY_ATTACK)) {
            player.make_every_ability_ready();
            player_uses_in_new_fight(player.shield_bash, attack);
            assertEquals(FULL_HEALTH, health_of(player), "Hurt by a " + attack);
        }
    }

    @Test
    void the_enemy_still_attacks_after_a_shield_bash_that_misses() {
        player.equip_shield(shield());
        make_happen(Gamble.MISS);                               // For both of them

        player_uses(player.shield_bash, EnemyMove.HEAVY_ATTACK);

        assertTrue(printed().contains(rat.getName() + " tries to hit"));
        assertFalse(fight.is_enemy_exposed());
    }

    @Test
    void only_stopping_a_heavy_attack_leaves_the_enemy_off_balance() {
        player.equip_shield(shield());

        player_uses_in_new_fight(player.shield_bash, EnemyMove.HEAVY_ATTACK);
        assertTrue(fight.is_enemy_exposed());

        player.make_every_ability_ready();
        player_uses_in_new_fight(player.shield_bash, EnemyMove.QUICK_ATTACK);
        assertFalse(fight.is_enemy_exposed());
    }

    @Test
    void an_enemy_hit_by_a_shield_bash_can_not_suddenly_lash_out() {
        player.equip_shield(shield());
        arm_rat_well_enough_to_hurt_the_player();
        make_happen(Gamble.LASH_OUT);

        player_uses(player.shield_bash, EnemyMove.WIND_UP);

        assertEquals(FULL_HEALTH, health_of(player));
    }

    // ---------------------------------------------------------------- 3. Smite

    @Test
    void a_smite_is_only_slightly_better_than_a_standard_attack_until_the_player_is_hurt() {
        hold(AttackType.CRUSH);

        leave_player_with_health_percent(Moment.HURT_BELOW_PERCENT);
        assertBonus(Character.SMITE_FLAT_BONUS_DAMAGE_AT_OTHER_TIMES, player.smite, EnemyMove.WIND_UP);

        leave_player_with_health_percent(Moment.HURT_BELOW_PERCENT - 1);
        assertHighestBonus(player.smite, EnemyMove.WIND_UP);
    }

    @Test
    void a_smite_hits_harder_the_closer_the_player_is_to_death() {
        hold(AttackType.CRUSH);
        int highest_when_just_hurt = usual_damage(player.smite) + player.smite.highest_bonus_damage();

        leave_player_with_health_percent(20);

        int percent_increase = 4 * Character.SMITE_HIGHEST_DAMAGE_PERCENT_INCREASE;
        assertEquals(highest_when_just_hurt * (100 + percent_increase) / 100, player_uses_in_new_fight(player.smite, EnemyMove.WIND_UP));
    }

    @Test
    void the_lowest_damage_of_a_smite_does_not_go_up_as_the_player_loses_more_health() {
        hold(AttackType.CRUSH);
        roll_lowest_numbers();
        leave_player_with_health_percent(Moment.HURT_BELOW_PERCENT - 1);
        int damage_when_just_hurt = player_uses_in_new_fight(player.smite, EnemyMove.WIND_UP);

        leave_player_with_health_percent(20);
        explore_new_rooms(player.smite.getRecharge().amount());

        assertEquals(damage_when_just_hurt, player_uses_in_new_fight(player.smite, EnemyMove.WIND_UP));
    }

    // ---------------------------------------------------------------- 4. The stats they need

    @Test
    void an_ability_can_only_be_used_with_enough_of_every_stat_it_needs() {
        for (Ability ability : every_special_ability()) {
            equip_what_is_needed_for(ability);
            stats_needed_for(ability).forEach((stat, level_needed) -> {
                stat.setStat_level(level_needed);
                assertTrue(player.special_abilities().contains(ability), ability.getName() + " with enough " + stat.getName());

                stat.setStat_level(level_needed - 1);
                assertFalse(player.special_abilities().contains(ability), ability.getName() + " without enough " + stat.getName());

                stat.setStat_level(SKILLED_ENOUGH_FOR_EVERY_ABILITY);
            });
        }
    }

    @Test
    void a_smitten_character_cannot_call_on_their_faith_until_it_wears_off() {
        hold(AttackType.CRUSH);
        player.attack_status_effects_processing(rat.smite_effect, rat, player);

        assertFalse(player.special_abilities().contains(player.smite));
        assertEquals(0, player.faith_eases_poison_chance());

        for (int turn = 0; turn < Character.SMITE_DURATION_IN_TURNS; turn++) { player.decrease_active_status_effects(); }
        assertTrue(player.special_abilities().contains(player.smite));
        assertTrue(player.faith_eases_poison_chance() > 0);
    }

    // ---------------------------------------------------------------- 5. Cooldowns

    @Test
    void an_ability_with_a_cooldown_in_turns_is_ready_again_in_the_same_fight() {
        hold(AttackType.STAB);
        player_uses(player.lunging_stab, EnemyMove.WIND_UP);

        int turns = player.lunging_stab.getRecharge().amount();
        for (int turn = 1; turn < turns; turn++) {
            assertFalse(player.is_ready(player.lunging_stab), "Turn " + turn);
            fight.play_round(PlayerMove.BLOCK, EnemyMove.WIND_UP);
        }

        assertTrue(player.is_ready(player.lunging_stab));
    }

    @Test
    void an_ability_with_a_cooldown_of_one_fight_is_only_ready_again_in_the_next_one() {
        player_uses(player.spinning_kick, EnemyMove.WIND_UP);
        fight.play_round(PlayerMove.BLOCK, EnemyMove.WIND_UP);
        assertFalse(player.is_ready(player.spinning_kick));

        new Fight(player, rat);

        assertTrue(player.is_ready(player.spinning_kick));
    }

    @Test
    void an_ability_with_a_cooldown_in_new_rooms_is_only_ready_again_after_exploring_that_many() {
        hold(AttackType.SLASH);
        player_uses(player.upward_slash, EnemyMove.WIND_UP);
        new Fight(player, rat);

        explore_new_rooms(player.upward_slash.getRecharge().amount() - 1);
        assertFalse(player.is_ready(player.upward_slash));

        explore_new_rooms(1);
        assertTrue(player.is_ready(player.upward_slash));
    }

    @Test
    void only_rooms_the_player_has_not_been_in_before_bring_abilities_back() {
        player.use_up(player.smite);
        int rooms_needed = player.smite.getRecharge().amount();

        go_to_the_next_room();
        go_back_a_room();

        assertEquals(player.smite.getRecharge().when_ready(rooms_needed - 1), player.when_ready(player.smite));
    }

    @Test
    void the_attack_menu_says_when_a_used_ability_will_be_ready() {
        player.use_up(player.spinning_kick);

        player.show_player_abilities_in_battle();

        assertTrue(printed().contains("Spinning Kick (ready next fight)"));
    }

    @Test
    void the_time_left_is_in_the_singular_when_there_is_only_one_turn_or_room() {
        assertEquals("1 turn", Recharge.turns(1).toString());
        assertEquals("2 turns", Recharge.turns(2).toString());
        assertEquals("in 1 new room", Recharge.new_rooms(2).when_ready(1));
        assertEquals("until the next fight", Recharge.next_fight().toString());
    }

    // ---------------------------------------------------------------- 6. Enemies

    @Test
    void an_enemys_lunging_stab_does_its_bonus_while_the_player_changes_weapon() {
        give_rat(AttackType.STAB, rat.lunging_stab);
        String first_weapon = "1";
        hold(AttackType.SLASH);
        type(first_weapon);

        fight.play_round(PlayerMove.CHANGE_WEAPON, EnemyMove.QUICK_ATTACK);

        int full_damage = rat.getEquipped_weapon().getDamage().highest() + rat.strength_modifier() + rat.lunging_stab.highest_bonus_damage();
        assertEquals(full_damage, FULL_HEALTH - health_of(player));
    }

    @Test
    void an_enemys_pirouette_strike_can_spin_past_the_players_guard() {
        give_rat(AttackType.SLASH, rat.pirouette_strike);
        make_happen(Gamble.SPINS_PAST_GUARD);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.QUICK_ATTACK);

        int full_damage = rat.getEquipped_weapon().getDamage().highest() + rat.strength_modifier() + rat.pirouette_strike.highest_bonus_damage();
        assertEquals(full_damage, FULL_HEALTH - health_of(player));
    }

    @Test
    void an_enemy_has_to_wait_for_an_ability_to_come_back_too() {
        give_rat(AttackType.STAB, rat.lunging_stab);

        fight.play_round(PlayerMove.BLOCK, EnemyMove.QUICK_ATTACK);

        assertFalse(rat.is_ready(rat.lunging_stab));
        assertEquals(List.of(rat.standard_attack()), rat.list_of_possible_attacks());
    }

    // ---------------------------------------------------------------- 7. Examining them

    @Test
    void examining_an_ability_says_when_to_use_it_what_the_bonus_is_and_when_it_comes_back() {
        Ability maul = player.maul;

        String explanation = explanation_of(maul);

        assertTrue(explanation.contains(maul.getName() + " - " + maul.getDescription()));
        assertTrue(explanation.contains("Best when: " + Moment.OPPONENT_OFF_BALANCE.description));
        assertTrue(explanation.contains(maul.lowest_bonus_damage() + "-" + maul.highest_bonus_damage() + " extra damage"));
        assertTrue(explanation.contains("extra damage, but only then"));
        assertTrue(explanation.contains(AbilityExplanation.what_it_does(maul.getStatusEffect())));
        assertTrue(explanation.contains("Cooldown: " + maul.getRecharge()));
    }

    @Test
    void examining_smite_says_how_strong_it_is_with_the_health_the_player_has_left() {
        hold(AttackType.CRUSH);
        leave_player_with_health_percent(20);
        int increase = 4 * Character.SMITE_HIGHEST_DAMAGE_PERCENT_INCREASE;

        assertTrue(explanation_of(player.smite).contains("only " + Character.SMITE_FLAT_BONUS_DAMAGE_AT_OTHER_TIMES + " at other times"));
        assertTrue(explanation_of(player.smite).contains("Right now: +" + increase + "%, so up to " + player.highest_damage_with_traits(player.smite, player.is_hurt()) + " damage"));
    }

    @Test
    void examining_an_ability_that_has_been_used_says_how_long_is_left() {
        player.use_up(player.smite);
        explore_new_rooms(1);

        assertTrue(explanation_of(player.smite).contains("Now ready " + player.when_ready(player.smite)));
    }

    @Test
    void every_special_ability_can_be_examined() {
        for (Ability ability : every_special_ability()) {
            assertTrue(explanation_of(ability).contains(ability.best_time_to_use()), ability.getName());
        }
    }

    @Test
    void abilities_can_be_examined_in_a_fight_without_using_up_the_turn() {
        String standard_attack = "1";
        type(IO.EXAMINE_ABILITIES, standard_attack);

        assertEquals(Integer.parseInt(standard_attack), IO.show_player_attacks());

        assertTrue(printed().contains("Best when: " + Moment.OPPONENT_JUST_KICKED.description));
    }

    @Test
    void abilities_can_be_examined_from_the_map() {
        String abilities = "b";

        play(abilities, ENTER);

        assertTrue(printed().contains("Best when: " + Moment.OPPONENT_JUST_KICKED.description));
    }

    @Test
    void a_player_without_special_abilities_is_told_how_to_get_them() {
        for (Stat stat : player.stats_that_grow()) { stat.setStat_level(1); }

        IO.explain_special_abilities(player);

        assertTrue(printed().contains("doesn't have any special abilities"));
    }

    @Test
    void a_status_effect_is_only_explained_for_abilities_that_have_one() {
        String status_effect_line = "Can cause: ";

        assertTrue(player.maul.has_status_effect());
        assertTrue(explanation_of(player.maul).contains(status_effect_line));
        assertFalse(player.lunging_stab.has_status_effect());
        assertFalse(explanation_of(player.lunging_stab).contains(status_effect_line));
    }

    // ---------------------------------------------------------------- Helpers

    private List<Ability> every_special_ability() {
        return List.of(player.lunging_stab, player.pirouette_strike, player.shield_bash, player.spinning_kick, player.maul,
                player.haymaker, player.upward_slash, player.hermes_rush, player.smite, player.crossed_blades, player.akimbo_rush);
    }

    private Map<Stat, Integer> stats_needed_for(Ability ability) {
        boolean needs_faith = ability.getFaith_requirement() > 0;
        return needs_faith
                ? Map.of(ability.getStat(), ability.getStat_requirement(), player.getFaith(), ability.getFaith_requirement())
                : Map.of(ability.getStat(), ability.getStat_requirement());
    }

    private void equip_what_is_needed_for(Ability ability) {
        if (ability.needs_two_weapons()) {
            hold(AttackType.SLASH);
            player.set_off_hand(weapon(AttackType.STAB));
            return;
        }
        switch (ability.getWeapon_type()) {
            case STAB, SLASH, CRUSH -> hold(ability.getWeapon_type());
            case SHIELD -> player.equip_shield(shield());
            default -> player.unequip_weapon();                 // For fists and kicks
        }
    }

    private void hold(AttackType style) { player.setEquipped_weapon(weapon(style)); }

    private static Weapon weapon(AttackType style) {
        return DB_.WEAPON.values().stream().filter(weapon -> weapon.getAttack_style() == style).map(Weapon::new).findFirst().orElseThrow();
    }

    private static Shield shield() { return new Shield(DB_.SHIELD.values().iterator().next()); }

    /**
     * Just skilled enough for this ability, which it uses first because the dice always roll the highest
     */
    private void give_rat(AttackType style, Ability ability) {
        rat.setEquipped_weapon(weapon(style));
        rat.setDexterity(ability.getStat_requirement());
        player.setDefence(0);
    }

    private void arm_rat_well_enough_to_hurt_the_player() { rat.setEquipped_weapon(new Weapon(DB_.getWeapon("Steel Long-Sword"))); }

    private void leave_rat_off_balance() {
        fight = new Fight(player, rat);
        make_happen(Gamble.ENEMY_FALLS_FOR_FEINT);
        fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);
        prevent(Gamble.ENEMY_FALLS_FOR_FEINT);
    }

    private void leave_player_with_health_percent(int percent) {
        player.getHealth().setStat_level(player.getMaxHealth().getStat_level() * percent / 100);
    }

    private void explore_new_rooms(int rooms) {
        for (int room = 0; room < rooms; room++) { player.recharge_abilities_in_new_room(); }
    }

    /**
     * Uses the attack during the enemy's move
     * @return - the damage it did
     */
    private int player_uses(Ability ability, EnemyMove enemy_move) {
        int health_before = health_of(rat);
        type(number_of_ability(ability.getName()));
        fight.play_round(PlayerMove.ATTACK, enemy_move);
        return health_before - health_of(rat);
    }

    private int player_uses_in_new_fight(Ability ability, EnemyMove enemy_move) {
        fight = new Fight(player, rat);
        return player_uses(ability, enemy_move);
    }

    /**
     * The most it would do if it weren't special
     */
    private int usual_damage(Ability ability) { return player.getEquipped_weapon().getDamage().highest() + player.strength_modifier(); }

    private int bonus_damage_now(Ability ability, EnemyMove enemy_move) {
        return player_uses(ability, enemy_move) - usual_damage(ability);
    }

    private void assertHighestBonus(Ability ability, EnemyMove enemy_move) {
        assertBonus(ability.highest_bonus_damage(), ability, enemy_move);
    }

    private void assertNoBonus(Ability ability, EnemyMove enemy_move) { assertBonus(NO_BONUS, ability, enemy_move); }

    /**
     * In a new fight, with the ability ready
     */
    private void assertBonus(int expected, Ability ability, EnemyMove enemy_move) {
        fight = new Fight(player, rat);
        explore_new_rooms(ability.getRecharge().amount());
        assertEquals(expected, bonus_damage_now(ability, enemy_move), ability.getName() + " during " + enemy_move);
    }

    private String explanation_of(Ability ability) {
        return without_colour(String.join("\n", new AbilityExplanation(player, ability).lines()));
    }
}
