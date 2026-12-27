package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the player is shown each turn of a fight:
 *  1. The enemy's health, and what the player can see of it: looks (if recognised), weapon, armour and shield
 *  2. The player's own health and equipment
 *  3. Nobody's stats, and never the enemy's abilities
 *  4. Status effects, for either side, but only while they are active
 */
class CombatScreenTest extends GameTest {

    private Enemy rat;

    @BeforeEach
    void meet_a_rat_with_no_equipment() {
        rat = rat();
        rat.unequip_weapon();
        rat.unequip_chest_armour();
        rat.equipHeadArmour(null);
    }

    // ---------------------------------------------------------------- 1. What is shown

    @Test
    void the_enemys_health_is_shown() {
        set_full_health(rat, 12);
        rat.getHealth().setStat_level(7);

        assertShown("(7/12)");
    }

    @Test
    void the_enemys_weapon_is_shown() {
        rat.setEquipped_weapon(new Weapon(DB_.WEAPON.get("Iron Mace")));

        assertShown("Weapon: Iron Mace");
    }

    @Test
    void the_damage_of_the_enemys_weapon_is_not_shown() {
        rat.setEquipped_weapon(new Weapon(DB_.WEAPON.get("Iron Mace")));

        assertNotShown("Iron Mace (");
    }

    @Test
    void all_of_the_enemys_armour_is_shown() {
        rat.equipHeadArmour(new Armour(DB_.ARMOUR.get("Iron Helmet")));
        rat.equipChestArmour(new Armour(DB_.ARMOUR.get("Iron Chain-Body")));

        assertShown("Armour: Iron Helmet, Iron Chain-Body");
    }

    @Test
    void the_enemys_shield_is_shown() {
        Shield shield = DB_.SHIELD.values().iterator().next();
        rat.equip_shield(shield);

        assertShown("Off-Hand: " + shield.getName());
    }

    @Test
    void armour_is_not_mentioned_when_nobody_has_any() {
        player.unequip_chest_armour();
        player.unequip_head_armour();

        assertNotShown("Armour");
    }

    @Test
    void the_enemys_race_and_size_are_shown_once_recognised() {
        rat.set_looks(Trait.ORC, Trait.HUGE);
        assertShown("Looks: unknown");

        rat.reveal_race();
        rat.reveal_size();

        assertShown("Looks: huge orc");
    }

    // ---------------------------------------------------------------- 2. The player

    @Test
    void the_players_health_is_shown() {
        set_full_health(player, 20);
        player.getHealth().setStat_level(9);

        assertShown("(9/20)");
    }

    @Test
    void the_players_equipment_is_shown() {
        Shield shield = DB_.SHIELD.values().iterator().next();
        player.setEquipped_weapon(new Weapon(DB_.WEAPON.get("Steel Dagger")));
        player.equipHeadArmour(new Armour(DB_.ARMOUR.get("Bronze Helm")));
        player.equipChestArmour(new Armour(DB_.ARMOUR.get("Scale Aventail")));
        player.equip_shield(shield);

        assertShown("Weapon: Steel Dagger (1-4 damage) | Armour: Bronze Helm, Scale Aventail | Off-Hand: " + shield.getName());
    }

    // ---------------------------------------------------------------- 3. What is hidden

    @Test
    void nobodys_stats_are_shown_in_a_fight() {
        start_fight_until_first_move();

        for (String stat : List.of("Strength", "Dexterity", "Intelligence", "XP:")) {
            assertFalse(printed().contains(stat), stat);
        }
    }

    @Test
    void the_enemys_abilities_are_not_shown_in_a_fight() {
        start_fight_until_first_move();

        assertFalse(printed().contains(rat.standard_attack().getName()));
    }

    // ---------------------------------------------------------------- 4. Status effects

    @Test
    void status_effects_are_not_mentioned_when_nobody_has_any() {
        start_fight_until_first_move();

        assertFalse(printed().toLowerCase().contains("status effects"));
    }

    @Test
    void the_players_active_effects_are_shown_with_the_turns_left() {
        int turns_left = 3;
        player.getActive_status_effects().put(player.bleed, turns_left);

        assertShown("Status effects: Bleed (3 turns left)");
    }

    @Test
    void the_enemys_active_effects_are_shown_with_the_turns_left() {
        int turns_left = 1;
        rat.getActive_status_effects().put(rat.bleed, turns_left);

        assertShown("Status effects: Bleed (1 turn left)");
    }

    @Test
    void effects_are_only_shown_for_whoever_has_them() {
        int turns_left = 3;
        rat.getActive_status_effects().put(rat.bleed, turns_left);

        String screen = combat_screen();

        assertTrue(screen.indexOf("Status effects") > screen.indexOf(rat.getName()), "It should be under the rat, who is shown last");
        assertEquals(screen.indexOf("Status effects"), screen.lastIndexOf("Status effects"), "It should only be shown once");
    }

    @Test
    void an_effect_disappears_once_it_has_expired() {
        int last_turn = 1;
        rat.getActive_status_effects().put(rat.cripple, last_turn);

        rat.decrease_active_status_effects();

        assertNotShown("Status effects");
    }

    // ---------------------------------------------------------------- Helpers

    private String combat_screen() {
        int already_printed = printed().length();
        IO.show_combat_information(player, rat);
        return printed().substring(already_printed).replaceAll("\u001B\\[[0-9;]*m", "");       // Without colours
    }

    private void assertShown(String text) {
        String screen = combat_screen();
        assertTrue(screen.contains(text), "Should show \"" + text + "\" but was:\n" + screen);
    }

    private void assertNotShown(String text) {
        String screen = combat_screen();
        assertFalse(screen.contains(text), "Should not show \"" + text + "\" but was:\n" + screen);
    }

    private void start_fight_until_first_move() {
        set_full_health(player, PLENTY_OF_HEALTH);
        leave_nothing_to_chance();
        make_quicker(player, rat);                      // So the rat can't do anything first
        type();
        assertThrows(NoSuchElementException.class, () -> new Fight(player, rat).run());
    }
}
