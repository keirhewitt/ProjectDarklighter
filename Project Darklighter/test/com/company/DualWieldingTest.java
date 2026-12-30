package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for fighting with a weapon in each hand:
 *  1. A light weapon can be held in the off-hand next to any other weapon. A shield has to be put away. Without enough
 *     Dexterity every attack is likelier to miss, which the player has to find out for themselves
 *  2. When equipping a weapon that could go in either hand, the player is asked which one. Two identical ones can be in both
 *  3. Some special abilities need two weapons
 *  4. Crossed Blades catches a quick attack, but a feint leaves whoever tries it off balance
 *  5. Akimbo Rush strikes with both weapons just after the enemy fails to hit, with extra damage if they both hit
 *  6. An enemy that carries two weapons can hold both, but only with enough Dexterity
 *  7. It saves Akimbo Rush for when it notices the player fail to hit, and uses Crossed Blades to cut back at whoever hits its guard
 */
class DualWieldingTest extends GameTest {

    private static final int FULL_HEALTH = 1000;
    private static final int SKILLED_ENOUGH_FOR_EVERY_ABILITY = 9;
    private static final int CLUMSY_WITH_TWO_WEAPONS = Character.DEXTERITY_TO_FIGHT_WELL_WITH_TWO_WEAPONS - 1;
    private static final String EQUIP = "3";
    private static final String MAIN_HAND = "1";
    private static final String OFF_HAND = "2";

    private Weapon sword;
    private Weapon dagger;
    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void hold_a_sword_and_a_dagger_where_every_roll_is_the_highest() {
        make_room_empty();
        leave_nothing_to_chance();
        sword = new Weapon(DB_.getWeapon("Steel Long-Sword"));
        dagger = new Weapon(DB_.getWeapon("Steel Dagger"));
        player.unequip_shield();
        player.setEquipped_weapon(sword);
        player.setDexterity(SKILLED_ENOUGH_FOR_EVERY_ABILITY);
        player.set_off_hand(dagger);

        rat = rat();
        rat.getInventory().return_inventory().clear();          // So it can't undo any damage by healing
        rat.setEquipped_weapon(new Weapon(sword));              // Strong enough to hurt the player
        for (Character fighter : List.of(player, rat)) {
            set_full_health(fighter, FULL_HEALTH);
            fighter.setDefence(0);                              // So all of the damage gets through
            fighter.unequip_head_armour();
            fighter.unequip_chest_armour();
        }
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. Holding two weapons

    @Test
    void a_light_weapon_can_be_held_in_the_off_hand_with_any_dexterity() {
        int lowest_dexterity = 0;
        player.set_off_hand(null);
        player.setDexterity(lowest_dexterity);

        assertTrue(player.can_hold_in_off_hand(dagger));
    }

    @Test
    void a_clumsy_player_with_two_weapons_misses_if_either_of_two_attack_rolls_does() {
        boolean misses = true;
        boolean hits = false;
        player.setDexterity(CLUMSY_WITH_TWO_WEAPONS);

        decide_misses_in_order(hits, misses);
        assertEquals(0, player_uses(player.standard_attack(), EnemyMove.WIND_UP));

        decide_misses_in_order(misses);
        assertEquals(0, player_uses(player.standard_attack(), EnemyMove.WIND_UP));

        decide_misses_in_order(hits, hits);
        assertEquals(highest_damage_with(sword), player_uses(player.standard_attack(), EnemyMove.WIND_UP));
    }

    @Test
    void only_one_attack_roll_is_made_with_enough_dexterity_or_a_single_weapon() {
        boolean hits = false;
        boolean second_roll_would_miss = true;

        player.setDexterity(Character.DEXTERITY_TO_FIGHT_WELL_WITH_TWO_WEAPONS);
        decide_misses_in_order(hits, second_roll_would_miss);
        assertEquals(highest_damage_with(sword), player_uses(player.standard_attack(), EnemyMove.WIND_UP));

        player.setDexterity(CLUMSY_WITH_TWO_WEAPONS);
        player.set_off_hand(null);
        decide_misses_in_order(hits, second_roll_would_miss);
        assertEquals(highest_damage_with(sword), player_uses(player.standard_attack(), EnemyMove.WIND_UP));
    }

    @Test
    void a_heavy_weapon_can_not_be_held_in_the_off_hand() {
        player.set_off_hand(null);
        assertTrue(sword.getWeight() > Weapon.LIGHT_WEAPON_HIGHEST_WEIGHT);
        player.setEquipped_weapon(dagger);

        assertFalse(player.can_hold_in_off_hand(sword));
    }

    @Test
    void the_off_hand_is_only_for_a_second_weapon() {
        player.set_off_hand(null);
        player.unequip_weapon();

        assertFalse(player.can_hold_in_off_hand(dagger));
    }

    @Test
    void a_single_weapon_can_not_be_in_both_hands() {
        player.setEquipped_weapon(dagger);

        assertNull(player.getOff_hand());
        assertFalse(player.is_holding_two_weapons());
        assertFalse(player.can_hold_in_off_hand(dagger));
    }

    @Test
    void a_shield_is_put_away_to_hold_a_second_weapon() throws Exception {
        player.equip_shield(new Shield(DB_.SHIELD.values().iterator().next()));

        equip_from_inventory(dagger, OFF_HAND);

        assertEquals(dagger, player.getOff_hand());
        assertFalse(player.special_abilities().contains(player.shield_bash));
    }

    // ---------------------------------------------------------------- 2. Choosing a hand

    @Test
    void the_player_chooses_which_hand_a_light_weapon_goes_in() throws Exception {
        player.set_off_hand(null);
        equip_from_inventory(dagger, OFF_HAND);
        assertEquals(sword, player.getEquipped_weapon());
        assertEquals(dagger, player.getOff_hand());

        player.set_off_hand(null);
        equip_from_inventory(dagger, MAIN_HAND);
        assertEquals(dagger, player.getEquipped_weapon());
        assertNull(player.getOff_hand());
    }

    @Test
    void cancelling_the_choice_of_hand_changes_nothing() throws Exception {
        player.set_off_hand(null);

        equip_from_inventory(dagger, CANCEL);

        assertEquals(sword, player.getEquipped_weapon());
        assertNull(player.getOff_hand());
    }

    @Test
    void a_clumsy_player_is_not_told_that_two_weapons_are_a_bad_idea() throws Exception {
        player.set_off_hand(null);
        player.setDexterity(CLUMSY_WITH_TWO_WEAPONS);

        equip_from_inventory(dagger, OFF_HAND);

        assertEquals(dagger, player.getOff_hand());
        assertFalse(printed().contains("Dexterity"));
    }

    @Test
    void one_of_two_identical_weapons_can_be_held_in_each_hand() throws Exception {
        String hold_another = "1";
        hold_two_identical_daggers(hold_another);

        assertEquals(dagger, player.getEquipped_weapon());
        assertEquals(dagger, player.getOff_hand());
        assertTrue(player.special_abilities().contains(player.akimbo_rush));
    }

    @Test
    void throwing_one_of_two_identical_weapons_leaves_the_off_hand_empty() throws Exception {
        String hold_another = "1";
        hold_two_identical_daggers(hold_another);

        IO.take_one(dagger);

        assertEquals(dagger, player.getEquipped_weapon());
        assertNull(player.getOff_hand());
    }

    @Test
    void one_of_two_identical_weapons_can_still_be_put_away() throws Exception {
        String put_it_away = "2";
        hold_two_identical_daggers(put_it_away);

        assertTrue(player.is_unarmed());
        assertNull(player.getOff_hand());
    }

    // ---------------------------------------------------------------- 3. Abilities that need two weapons

    @Test
    void dual_wielding_abilities_can_only_be_used_with_a_weapon_in_each_hand() {
        List<Ability> dual_wielding_abilities = List.of(player.crossed_blades, player.akimbo_rush);
        assertTrue(player.special_abilities().containsAll(dual_wielding_abilities));

        player.set_off_hand(null);
        for (Ability ability : dual_wielding_abilities) { assertFalse(player.special_abilities().contains(ability)); }

        player.set_off_hand(dagger);
        player.unequip_weapon();
        for (Ability ability : dual_wielding_abilities) { assertFalse(player.special_abilities().contains(ability)); }
    }

    // ---------------------------------------------------------------- 4. Crossed Blades

    @Test
    void crossed_blades_catches_a_quick_attack_and_cuts_back_with_its_bonus() {
        int damage = player_uses(player.crossed_blades, EnemyMove.QUICK_ATTACK);

        assertEquals(FULL_HEALTH, health_of(player));
        assertEquals(highest_damage_with(sword) + player.crossed_blades.highest_bonus_damage(), damage);
        assertFalse(fight.is_enemy_exposed());
    }

    @Test
    void crossed_blades_leaves_the_player_off_balance_if_it_was_only_a_feint() {
        int damage = player_uses(player.crossed_blades, EnemyMove.FEINT);

        assertEquals(0, damage);
        assertTrue(fight.is_player_exposed());
        assertFalse(player.is_ready(player.crossed_blades));
    }

    @Test
    void crossed_blades_that_misses_does_not_catch_the_attack() {
        boolean player_misses = true;
        boolean enemy_misses = false;
        decide_misses_in_order(player_misses, enemy_misses);

        player_uses(player.crossed_blades, EnemyMove.QUICK_ATTACK);

        assertTrue(health_of(player) < FULL_HEALTH);
    }

    @Test
    void crossed_blades_can_not_catch_a_heavy_attack() {
        int damage = player_uses(player.crossed_blades, EnemyMove.HEAVY_ATTACK);

        assertEquals(highest_damage_with(sword), damage);
        assertTrue(health_of(player) < FULL_HEALTH);
    }

    // ---------------------------------------------------------------- 5. Akimbo Rush

    @Test
    void akimbo_rush_strikes_with_both_weapons_and_does_extra_damage_for_each_after_a_feint() {
        enemy_feints();

        assertEquals(highest_damage_with(sword) + highest_damage_with(dagger) + extra_damage_if_both_hit(), akimbo_rush());
    }

    @Test
    void akimbo_rush_also_works_after_the_enemy_misses() {
        enemy_misses();

        assertEquals(highest_damage_with(sword) + highest_damage_with(dagger) + extra_damage_if_both_hit(), akimbo_rush());
    }

    @Test
    void only_the_weapon_that_hits_does_damage_and_there_is_no_extra() {
        boolean misses = true;
        boolean hits = false;

        enemy_feints();
        decide_misses_in_order(misses, hits);
        assertEquals(highest_damage_with(dagger), akimbo_rush());

        player.make_every_ability_ready();
        enemy_feints();
        decide_misses_in_order(hits, misses);
        assertEquals(highest_damage_with(sword), akimbo_rush());
    }

    @Test
    void at_any_other_time_akimbo_rush_only_strikes_with_the_main_weapon() {
        assertEquals(highest_damage_with(sword), akimbo_rush());
    }

    @Test
    void a_guard_takes_the_same_off_the_extra_damage_as_off_any_attack() {
        enemy_feints();

        int damage = player_uses(player.akimbo_rush, EnemyMove.GUARD);

        assertEquals(blocked(highest_damage_with(sword)) + blocked(highest_damage_with(dagger)) + blocked(extra_damage_if_both_hit()), damage);
    }

    @Test
    void each_weapon_only_uses_up_its_own_coating() {
        Formula oil = new Alchemy().truer_strike_oil;
        dagger.add_effect(oil);

        akimbo_rush();                                          // Only with the sword, as it isn't the right moment
        assertEquals(oil, dagger.getCurrent_effect());

        player.make_every_ability_ready();
        enemy_feints();
        akimbo_rush();
        assertNull(dagger.getCurrent_effect());
    }

    // ---------------------------------------------------------------- 6. Enemies holding two weapons

    @Test
    void an_enemy_holds_its_lightest_weapon_in_the_off_hand_and_its_heaviest_in_the_other() {
        give_rat_only(sword, dagger);

        rat.hold_two_weapons_if_able();

        assertEquals(sword, rat.getEquipped_weapon());
        assertEquals(dagger, rat.getOff_hand());
    }

    @Test
    void an_enemy_can_hold_two_identical_light_weapons() {
        dagger.setQuantity(2);
        give_rat_only(dagger);

        rat.hold_two_weapons_if_able();

        assertEquals(dagger, rat.getEquipped_weapon());
        assertEquals(dagger, rat.getOff_hand());
    }

    @Test
    void an_enemy_without_enough_dexterity_only_holds_one_weapon() {
        give_rat_only(sword, dagger);
        rat.setDexterity(CLUMSY_WITH_TWO_WEAPONS);

        rat.hold_two_weapons_if_able();

        assertNull(rat.getOff_hand());
    }

    @Test
    void an_enemy_without_a_light_weapon_only_holds_one() {
        give_rat_only(sword, new Weapon(DB_.getWeapon("Iron Mace")));

        rat.hold_two_weapons_if_able();

        assertNull(rat.getOff_hand());
    }

    @Test
    void an_enemy_with_a_single_weapon_does_not_hold_it_in_both_hands() {
        give_rat_only(dagger);

        rat.hold_two_weapons_if_able();

        assertNull(rat.getOff_hand());
    }

    // ---------------------------------------------------------------- 7. Enemies using them

    @Test
    void an_enemy_rushes_with_both_weapons_when_the_players_attack_misses() {
        arm_rat_with_two_weapons();
        boolean player_misses = true;
        decide_misses_in_order(player_misses);

        player_uses(player.standard_attack(), EnemyMove.QUICK_ATTACK);

        assertEquals(damage_of_rats_akimbo_rush(), damage_to_player());
    }

    @Test
    void an_enemy_rushes_with_both_weapons_when_it_sees_through_the_players_feint() {
        arm_rat_with_two_weapons();

        fight.play_round(PlayerMove.FEINT, EnemyMove.QUICK_ATTACK);

        assertEquals(damage_of_rats_akimbo_rush(), damage_to_player());
    }

    @Test
    void an_enemy_only_rushes_once_in_a_fight() {
        arm_rat_with_two_weapons();
        fight.play_round(PlayerMove.FEINT, EnemyMove.QUICK_ATTACK);
        set_full_health(player, FULL_HEALTH);

        fight.play_round(PlayerMove.FEINT, EnemyMove.QUICK_ATTACK);

        assertFalse(rat.is_ready(rat.akimbo_rush));
        assertTrue(damage_to_player() < damage_of_rats_akimbo_rush());
    }

    @Test
    void an_enemy_saves_its_rush_while_the_player_keeps_hitting_or_blocking() {
        arm_rat_with_two_weapons();

        player_uses(player.standard_attack(), EnemyMove.QUICK_ATTACK);
        fight.play_round(PlayerMove.BLOCK, EnemyMove.QUICK_ATTACK);

        assertTrue(rat.is_ready(rat.akimbo_rush));
    }

    @Test
    void an_enemy_does_not_rush_as_part_of_a_heavy_attack() {
        arm_rat_with_two_weapons();

        fight.play_round(PlayerMove.FEINT, EnemyMove.HEAVY_ATTACK);

        assertTrue(rat.is_ready(rat.akimbo_rush));
    }

    @Test
    void hitting_the_guard_of_an_enemy_with_two_weapons_lets_it_cut_back() {
        arm_rat_with_two_weapons();

        int damage = player_uses(player.standard_attack(), EnemyMove.GUARD);

        assertEquals(blocked(highest_damage_with(sword)), damage);
        assertEquals(highest_damage_of_rat_with(sword) + rat.crossed_blades.highest_bonus_damage(), damage_to_player());
    }

    @Test
    void an_enemy_that_does_not_notice_the_opening_does_not_cut_back() {
        arm_rat_with_two_weapons();
        prevent(Gamble.NOTICES_OPENING);

        player_uses(player.standard_attack(), EnemyMove.GUARD);

        assertEquals(0, damage_to_player());
    }

    @Test
    void an_enemy_does_not_cut_back_when_nothing_hits_its_guard() {
        arm_rat_with_two_weapons();
        boolean player_misses = true;

        fight.play_round(PlayerMove.BLOCK, EnemyMove.GUARD);
        decide_misses_in_order(player_misses);
        player_uses(player.standard_attack(), EnemyMove.GUARD);

        assertEquals(0, damage_to_player());
        assertTrue(rat.is_ready(rat.crossed_blades));
    }

    @Test
    void an_enemy_does_not_cut_back_while_waiting_for_the_ability_to_come_back() {
        arm_rat_with_two_weapons();
        rat.use_up(rat.crossed_blades);

        player_uses(player.standard_attack(), EnemyMove.GUARD);

        assertEquals(0, damage_to_player());
    }

    @Test
    void the_warning_for_a_guard_says_if_the_enemy_could_cut_back() {
        assertFalse(fight.warning(EnemyMove.GUARD).contains("crosses their blades"));

        arm_rat_with_two_weapons();
        assertTrue(fight.warning(EnemyMove.GUARD).contains("crosses their blades"));
    }

    // ---------------------------------------------------------------- Helpers

    private void give_rat_only(Weapon... weapons) {
        rat.getInventory().return_inventory().clear();
        for (Weapon weapon : weapons) { rat.add_to_inventory(weapon); }
        rat.setDexterity(Character.DEXTERITY_TO_FIGHT_WELL_WITH_TWO_WEAPONS);
    }

    private void arm_rat_with_two_weapons() {
        give_rat_only(new Weapon(sword), new Weapon(dagger));
        rat.setDexterity(SKILLED_ENOUGH_FOR_EVERY_ABILITY);
        rat.hold_two_weapons_if_able();
        make_happen(Gamble.NOTICES_OPENING);
    }

    private int damage_of_rats_akimbo_rush() {
        return highest_damage_of_rat_with(sword) + highest_damage_of_rat_with(dagger) + extra_damage_if_both_hit();
    }

    private int highest_damage_of_rat_with(Weapon weapon) { return weapon.getDamage().highest() + rat.strength_modifier(); }

    private int damage_to_player() { return FULL_HEALTH - health_of(player); }

    private void equip_from_inventory(Weapon weapon, String... which_hand) throws Exception {
        List<String> answers = new ArrayList<>(List.of(EQUIP));
        answers.addAll(List.of(which_hand));
        type(answers.toArray(new String[0]));
        IO.use_weapon_armour_shield_item(weapon);
    }

    /**
     * Holds one, then chooses it again
     */
    private void hold_two_identical_daggers(String choice) throws Exception {
        dagger.setQuantity(2);
        player.set_off_hand(null);
        player.setEquipped_weapon(dagger);
        equip_from_inventory(dagger, choice);
    }

    private void enemy_feints() { fight.play_round(PlayerMove.FEINT, EnemyMove.FEINT); }

    private void enemy_misses() {
        make_happen(Gamble.MISS);
        fight.play_round(PlayerMove.FEINT, EnemyMove.QUICK_ATTACK);
        prevent(Gamble.MISS);
    }

    /**
     * Whether each attack misses, by either side. Enemies notice every opening, and every other gamble fails
     */
    private void decide_misses_in_order(Boolean... misses) {
        Iterator<Boolean> remaining = List.of(misses).iterator();
        Dice.gambler = (gamble, chance) -> gamble == Gamble.NOTICES_OPENING
                || gamble == Gamble.MISS && remaining.hasNext() && remaining.next();
    }

    private int akimbo_rush() { return player_uses(player.akimbo_rush, EnemyMove.WIND_UP); }

    /**
     * @return - the damage it did
     */
    private int player_uses(Ability ability, EnemyMove enemy_move) {
        int health_before = health_of(rat);
        type(number_of_ability(ability.getName()));
        fight.play_round(PlayerMove.ATTACK, enemy_move);
        return health_before - health_of(rat);
    }

    private int highest_damage_with(Weapon weapon) { return weapon.getDamage().highest() + player.strength_modifier(); }

    private static int extra_damage_if_both_hit() { return 2 * Character.AKIMBO_RUSH_EXTRA_DAMAGE_PER_WEAPON.highest(); }

    private static int blocked(int damage) { return (int) (damage * Fight.BLOCKED); }
}
