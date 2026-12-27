package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for damage, which is (weapon dice + weapon modifier + strength modifier - defence roll) x bonuses:
 *  1. Every weapon rolls its own dice, and some always add a modifier
 *  2. Strength adds a fixed amount, and the defender rolls to take some off
 *  3. Bonuses, like critical hits, multiply the total
 *  4. Oil on a weapon raises its modifier until the next hit
 *  5. Players see the range of damage their weapons can do
 */
class DamageTest extends GameTest {

    private static final double NO_BONUS = 1;
    private static final boolean IGNORES_DEFENCE = true;

    private Enemy rat;

    @BeforeEach
    void fight_a_rat_with_no_armour_strength_or_defence_involved() {
        leave_nothing_to_chance();
        rat = rat();
        rat.unequip_chest_armour();
        rat.equipHeadArmour(null);
        rat.setDefence(0);
        player.setStrength(0);
        set_full_health(rat, PLENTY_OF_HEALTH);
    }

    // ---------------------------------------------------------------- 1. Weapon dice

    @Test
    void a_long_sword_rolls_one_die_with_6_sides_and_adds_1() {
        assertEquals(new DamageDice(1, 6, 1), weapon("Steel Long-Sword").getDamage());

        roll_lowest_numbers();
        assertEquals(2, weapon("Steel Long-Sword").roll_damage());

        roll_highest_numbers();
        assertEquals(7, weapon("Steel Long-Sword").roll_damage());
    }

    @Test
    void a_mace_rolls_two_dice_with_3_sides_separately() {
        assertEquals(new DamageDice(2, 3, 0), weapon("Iron Mace").getDamage());

        dice_roll(1, 3);

        assertEquals(1 + 3, weapon("Iron Mace").roll_damage());
    }

    @Test
    void fists_do_1_to_3_damage() {
        player.unequip_weapon();

        assertEquals("1-3", player.getEquipped_weapon().getDamage().toString());
    }

    // ---------------------------------------------------------------- 2. Strength and defence

    @Test
    void strength_adds_1_damage_for_about_every_4_points() {
        assertStrengthModifier(1, 3);
        assertStrengthModifier(2, 6);
        assertStrengthModifier(3, 10);
        assertStrengthModifier(4, 14);
    }

    @Test
    void the_strength_modifier_is_the_same_whatever_is_rolled() {
        player.setEquipped_weapon(weapon("Steel Long-Sword"));
        player.setStrength(10);

        roll_lowest_numbers();
        assertEquals(2 + 3, damage_from_attacking(NO_BONUS, !IGNORES_DEFENCE));

        roll_highest_numbers();
        assertEquals(7 + 3, damage_from_attacking(NO_BONUS, !IGNORES_DEFENCE));
    }

    @Test
    void the_defender_takes_off_up_to_half_their_defence() {
        player.setEquipped_weapon(weapon("Steel Long-Sword"));
        rat.setDefence(8);

        assertEquals(7 - 4, damage_from_attacking(NO_BONUS, !IGNORES_DEFENCE));
    }

    // ---------------------------------------------------------------- 3. Bonuses

    @Test
    void a_critical_hit_multiplies_the_weapon_and_strength_together_and_ignores_defence() {
        player.setEquipped_weapon(weapon("Steel Long-Sword"));
        player.setStrength(10);
        rat.setDefence(8);

        assertEquals((int) ((7 + 3) * Fight.CRITICAL), damage_from_attacking(Fight.CRITICAL, IGNORES_DEFENCE));
    }

    // ---------------------------------------------------------------- 4. Oil

    @Test
    void truer_strike_oil_adds_1_to_even_the_weakest_weapon() {
        Weapon shiv = weapon("Bone Shiv");
        assertEquals("1-3", shiv.getDamage().toString());

        shiv.add_effect(new Alchemy().truer_strike_oil);

        assertEquals("2-4", shiv.getDamage().toString());
    }

    @Test
    void oil_only_lasts_for_one_hit() {
        Weapon shiv = weapon("Bone Shiv");
        shiv.add_effect(new Alchemy().truer_strike_oil);
        player.setEquipped_weapon(shiv);

        assertEquals(3 + 1, damage_from_attacking(NO_BONUS, !IGNORES_DEFENCE));
        assertEquals(3, damage_from_attacking(NO_BONUS, !IGNORES_DEFENCE));
    }

    @Test
    void a_potion_that_is_not_meant_for_weapons_adds_no_damage() {
        Weapon shiv = weapon("Bone Shiv");

        shiv.add_effect(new Alchemy().mini_health_elixir);

        assertEquals("1-3", shiv.getDamage().toString());
    }

    // ---------------------------------------------------------------- 5. What the player sees

    @Test
    void the_range_of_damage_is_shown_when_choosing_a_weapon() {
        player.getInventory().return_inventory().clear();
        player.add_to_inventory(weapon("Steel Long-Sword"));

        player.getInventory().show_all_weapons();

        assertTrue(printed().contains("Damage"));
        assertTrue(printed().contains("2-7"));
    }

    @Test
    void the_range_of_damage_is_shown_when_looking_at_a_weapon() {
        weapon("Steel Long-Sword").print_to_string_weapon();

        assertTrue(printed().contains("2-7"));
    }

    // ---------------------------------------------------------------- Helpers

    private static Weapon weapon(String name) { return DB_.getWeapon(name); }

    /**
     * Each die lands on the next of these
     */
    private static void dice_roll(Integer... numbers) {
        Iterator<Integer> next = List.of(numbers).iterator();
        Dice.number_roller = (lowest, highest) -> next.next();
    }

    private void assertStrengthModifier(int expected, int strength) {
        player.setStrength(strength);
        assertEquals(expected, player.strength_modifier(), "With " + strength + " strength");
    }

    private int damage_from_attacking(double bonus, boolean ignores_defence) {
        int health_before = health_of(rat);
        player.attack(rat, player.standard_attack(), bonus, ignores_defence);
        return health_before - health_of(rat);
    }
}
