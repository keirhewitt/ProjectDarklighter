package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for how enemies take advantage of the player's mistakes:
 *  1. How perceptive an enemy is decides its chance to notice an opening, and the player is never told
 *  2. If it notices, it uses a special ability that suits the moment. Otherwise it attacks with any of them
 *  3. An enemy with different kinds of weapon may be a weapon master, instead of holding two at once
 *  4. A weapon master swaps to the weapon it needs for an opening, without losing its turn
 */
class EnemyTacticsTest extends GameTest {

    private static final int FULL_HEALTH = 1000;
    private static final int SKILLED_ENOUGH_FOR_EVERY_ABILITY = 9;

    private Weapon mace;
    private Weapon dagger;
    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_a_fight_with_a_skilled_rat_that_carries_a_mace_and_a_dagger() {
        make_room_empty();
        leave_nothing_to_chance();
        mace = new Weapon(DB_.getWeapon("Iron Mace"));
        dagger = new Weapon(DB_.getWeapon("Steel Dagger"));

        rat = rat();
        rat.getInventory().return_inventory().clear();
        rat.add_to_inventory(mace);
        rat.add_to_inventory(dagger);
        rat.setEquipped_weapon(dagger);
        rat.setStrength(SKILLED_ENOUGH_FOR_EVERY_ABILITY);
        rat.setDexterity(SKILLED_ENOUGH_FOR_EVERY_ABILITY);
        rat.getFaith().setStat_level(0);                        // A Hermes Rush would suit its first move too
        for (Character fighter : List.of(player, rat)) { set_full_health(fighter, FULL_HEALTH); }
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. Perceptiveness

    @Test
    void every_point_of_perceptiveness_makes_an_enemy_likelier_to_notice_up_to_a_limit() {
        int points = 3;
        rat.set_perceptiveness(points);
        assertEquals(points * Enemy.NOTICE_CHANCE_PER_POINT_OF_PERCEPTIVENESS, rat.chance_to_notice_opening());

        rat.set_perceptiveness(100);
        assertEquals(Enemy.HIGHEST_NOTICE_CHANCE, rat.chance_to_notice_opening());
    }

    @Test
    void the_chance_to_notice_an_opening_comes_from_the_enemys_perceptiveness() {
        player_changes_weapon();

        assertEquals(rat.chance_to_notice_opening(), last_chance_of(Gamble.NOTICES_OPENING));
    }

    @Test
    void the_fight_never_shows_how_perceptive_an_enemy_is() {
        IO.show_combat_information(player, rat);

        assertFalse(printed().toLowerCase().contains("percepti"));
    }

    // ---------------------------------------------------------------- 2. Taking an opening

    @Test
    void an_enemy_that_notices_an_opening_uses_the_ability_that_suits_it() {
        make_happen(Gamble.NOTICES_OPENING);

        player_changes_weapon();

        assertTrue(printed().contains("sees an opening!"));
        assertFalse(rat.is_ready(rat.lunging_stab));
    }

    @Test
    void an_enemy_that_does_not_notice_attacks_as_usual() {
        player_changes_weapon();

        assertFalse(printed().contains("sees an opening!"));
        assertTrue(health_of(player) < FULL_HEALTH);
    }

    @Test
    void there_is_nothing_to_notice_without_an_ability_that_suits_the_moment() {
        make_happen(Gamble.NOTICES_OPENING);
        rat.use_up(rat.lunging_stab);

        player_changes_weapon();

        assertFalse(printed().contains("sees an opening!"));
    }

    @Test
    void a_heavy_attack_is_too_slow_to_take_an_opening() {
        make_happen(Gamble.NOTICES_OPENING);
        type(FIRST_WEAPON);

        fight.play_round(PlayerMove.CHANGE_WEAPON, EnemyMove.HEAVY_ATTACK);

        assertFalse(printed().contains("sees an opening!"));
    }

    // ---------------------------------------------------------------- 3. Weapon masters

    @Test
    void an_enemy_that_could_hold_two_weapons_may_be_a_weapon_master_instead() {
        make_happen(Gamble.BECOMES_WEAPON_MASTER);
        rat.choose_how_to_use_weapons();
        assertTrue(rat.is_weapon_master());
        assertFalse(rat.is_holding_two_weapons());
        assertEquals(Enemy.WEAPON_MASTER_CHANCE, last_chance_of(Gamble.BECOMES_WEAPON_MASTER));

        prevent(Gamble.BECOMES_WEAPON_MASTER);
        rat.choose_how_to_use_weapons();
        assertFalse(rat.is_weapon_master());
        assertTrue(rat.is_holding_two_weapons());
    }

    @Test
    void an_enemy_that_can_not_hold_two_weapons_is_a_weapon_master_if_they_are_different_kinds() {
        rat.setDexterity(Character.DEXTERITY_TO_FIGHT_WELL_WITH_TWO_WEAPONS - 1);

        rat.choose_how_to_use_weapons();

        assertTrue(rat.is_weapon_master());
    }

    @Test
    void an_enemy_with_only_one_kind_of_weapon_is_never_a_weapon_master() {
        make_happen(Gamble.BECOMES_WEAPON_MASTER);
        rat.getInventory().return_inventory().clear();
        rat.add_to_inventory(dagger);
        rat.add_to_inventory(new Weapon(DB_.getWeapon("Bone Shiv")));

        rat.choose_how_to_use_weapons();

        assertFalse(rat.is_weapon_master());
    }

    @Test
    void the_fight_shows_the_weapons_a_weapon_master_could_swap_to() {
        IO.show_combat_information(player, rat);
        assertFalse(printed().contains("Swaps to"));

        rat.set_weapon_master(true);
        IO.show_combat_information(player, rat);
        assertTrue(without_colour(printed()).contains("Swaps to: " + mace.getName()));
    }

    // ---------------------------------------------------------------- 4. Swapping

    @Test
    void a_weapon_master_swaps_and_attacks_in_the_same_turn() {
        rat.set_weapon_master(true);
        make_happen(Gamble.NOTICES_OPENING);

        leave_player_off_balance_and_attack();

        assertEquals(mace, rat.getEquipped_weapon());
        assertFalse(rat.is_ready(rat.maul));
        assertTrue(health_of(player) < FULL_HEALTH);
    }

    @Test
    void an_enemy_that_is_not_a_weapon_master_never_swaps() {
        make_happen(Gamble.NOTICES_OPENING);

        leave_player_off_balance_and_attack();

        assertEquals(dagger, rat.getEquipped_weapon());
    }

    @Test
    void a_weapon_master_keeps_its_weapon_if_it_already_suits_the_moment() {
        rat.set_weapon_master(true);
        make_happen(Gamble.NOTICES_OPENING);

        player_changes_weapon();

        assertEquals(dagger, rat.getEquipped_weapon());
        assertFalse(rat.is_ready(rat.lunging_stab));
    }

    // ---------------------------------------------------------------- Helpers

    private static final String FIRST_WEAPON = "1";

    /**
     * Which suits a Lunging Stab
     */
    private void player_changes_weapon() {
        type(FIRST_WEAPON);
        fight.play_round(PlayerMove.CHANGE_WEAPON, EnemyMove.QUICK_ATTACK);
    }

    /**
     * Which suits a Maul
     */
    private void leave_player_off_balance_and_attack() {
        fight.play_round(PlayerMove.BLOCK, EnemyMove.FEINT);
        assertTrue(fight.is_player_exposed());
        fight.play_round(PlayerMove.FEINT, EnemyMove.QUICK_ATTACK);
    }
}
