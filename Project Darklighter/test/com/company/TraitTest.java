package com.company;

import com.company.Fight.EnemyMove;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for enemies' traits (see Trait for the exact numbers):
 *  1. Every enemy has a race and a size, and its weapon and armour count as traits too
 *  2. Each trait makes an enemy fight in its own way
 *  3. Traits add up, but never make an enemy completely predictable
 *  4. The game never says what a trait means (see IntelligenceTest for how players recognise them)
 */
class TraitTest extends GameTest {

    private static final List<EnemyMove> CHOICES =
            List.of(EnemyMove.QUICK_ATTACK, EnemyMove.FEINT, EnemyMove.WIND_UP, EnemyMove.GUARD);

    // ---------------------------------------------------------------- 1. Where traits come from

    @Test
    void enemies_come_in_every_race_and_size() {
        int enough_enemies_to_be_sure = 500;
        Set<Trait> seen = new HashSet<>();

        for (int i = 0; i < enough_enemies_to_be_sure; i++) {
            seen.addAll(Darklighter.encounter.generate_enemy(player, 1).getTraits());
        }

        assertTrue(seen.containsAll(List.of(Trait.RACES)));
        assertTrue(seen.containsAll(List.of(Trait.SIZES)));
    }

    @Test
    void what_an_enemy_carries_counts_as_a_trait() {
        Enemy enemy = enemy(Trait.HUMAN, Trait.MEDIUM);
        Weapon mace = new Weapon(DB_.WEAPON.get("Iron Mace"));

        enemy.setEquipped_weapon(mace);
        enemy.equipHeadArmour(player.return_levelled_armour_item());

        assertTrue(enemy.getTraits().containsAll(List.of(Trait.CRUSHING_WEAPON, Trait.ARMOUR)));
    }

    // ---------------------------------------------------------------- 2. How each one fights

    @Test
    void goblins_feint_more_than_any_other_race() {
        assertRaceDoesThisMost(Trait.GOBLIN, EnemyMove.FEINT);
    }

    @Test
    void orcs_wind_up_heavy_attacks_more_than_any_other_race() {
        assertRaceDoesThisMost(Trait.ORC, EnemyMove.WIND_UP);
    }

    @Test
    void dwarves_guard_more_than_any_other_race() {
        assertRaceDoesThisMost(Trait.DWARF, EnemyMove.GUARD);
    }

    @Test
    void goblins_run_away_the_most_and_orcs_the_least() {
        assertTrue(Trait.GOBLIN.liking_for(EnemyMove.FLEE) > Trait.HUMAN.liking_for(EnemyMove.FLEE));
        assertTrue(Trait.DWARF.liking_for(EnemyMove.FLEE) > Trait.ORC.liking_for(EnemyMove.FLEE));
    }

    @Test
    void a_wounded_goblin_runs_away_more_often_than_a_wounded_orc() {
        assertTrue(times_running_away(enemy(Trait.GOBLIN, Trait.MEDIUM)) > times_running_away(enemy(Trait.ORC, Trait.MEDIUM)));
    }

    @Test
    void small_enemies_prefer_quick_attacks_and_huge_ones_prefer_heavy_attacks() {
        Enemy small = enemy(Trait.HUMAN, Trait.SMALL);
        Enemy huge = enemy(Trait.HUMAN, Trait.HUGE);

        assertTrue(chance(EnemyMove.QUICK_ATTACK, small) > chance(EnemyMove.QUICK_ATTACK, huge));
        assertTrue(chance(EnemyMove.WIND_UP, huge) > chance(EnemyMove.WIND_UP, small));
    }

    @Test
    void each_kind_of_weapon_suits_a_different_move() {
        assertTrue(chance_with("Steel Dagger", EnemyMove.FEINT) > chance_with("Iron Mace", EnemyMove.FEINT));
        assertTrue(chance_with("Bronze Falchion", EnemyMove.QUICK_ATTACK) > chance_with("Steel Dagger", EnemyMove.QUICK_ATTACK));
        assertTrue(chance_with("Iron Mace", EnemyMove.WIND_UP) > chance_with("Bronze Falchion", EnemyMove.WIND_UP));
    }

    @Test
    void enemies_in_armour_guard_more() {
        Enemy enemy = enemy(Trait.HUMAN, Trait.MEDIUM);
        double without_armour = chance(EnemyMove.GUARD, enemy);

        enemy.equipHeadArmour(player.return_levelled_armour_item());

        assertTrue(chance(EnemyMove.GUARD, enemy) > without_armour);
    }

    // ---------------------------------------------------------------- 3. Combining them

    @Test
    void traits_add_up() {
        double huge_orc = chance(EnemyMove.WIND_UP, enemy(Trait.ORC, Trait.HUGE));

        assertTrue(huge_orc > chance(EnemyMove.WIND_UP, enemy(Trait.ORC, Trait.MEDIUM)));
        assertTrue(huge_orc > chance(EnemyMove.WIND_UP, enemy(Trait.HUMAN, Trait.HUGE)));
    }

    @Test
    void no_enemy_is_ever_completely_predictable() {
        double almost_certain = 0.75;
        double almost_never = 0.01;
        for (Trait race : Trait.RACES) {
            for (Trait size : Trait.SIZES) {
                for (Weapon weapon : DB_.WEAPON.values()) {
                    Enemy enemy = enemy(race, size);
                    enemy.setEquipped_weapon(weapon);
                    for (EnemyMove move : CHOICES) {
                        String who = size + " " + race + " with " + weapon.getName() + ", " + move;
                        assertTrue(chance(move, enemy) < almost_certain, who);
                        assertTrue(chance(move, enemy) > almost_never, who);
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- 4. What the player is told

    @Test
    void a_recognised_race_and_size_are_shown_during_a_fight() {
        Enemy small_goblin = enemy(Trait.GOBLIN, Trait.SMALL);
        small_goblin.reveal_race();
        small_goblin.reveal_size();

        IO.show_combat_information(player, small_goblin);

        assertTrue(printed().contains("small goblin"));
    }

    @Test
    void an_unrecognised_race_and_size_are_never_shown() {
        Enemy small_goblin = enemy(Trait.GOBLIN, Trait.SMALL);

        IO.show_combat_information(player, small_goblin);

        assertFalse(printed().contains("goblin"));
        assertFalse(printed().contains("small"));
    }

    @Test
    void enemies_that_differ_only_in_looks_give_the_same_warnings() {
        for (EnemyMove move : EnemyMove.values()) {
            assertEquals(warning_from(enemy(Trait.GOBLIN, Trait.SMALL), move), warning_from(enemy(Trait.ORC, Trait.HUGE), move));
        }
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * An enemy with nothing but its race and size
     */
    private Enemy enemy(Trait race, Trait size) {
        Enemy enemy = rat();
        enemy.set_looks(race, size);
        enemy.unequip_weapon();
        enemy.unequip_chest_armour();
        enemy.equipHeadArmour(null);
        return enemy;
    }

    private static double chance(EnemyMove move, Enemy enemy) { return Fight.chance_of(move, enemy); }

    private double chance_with(String weapon, EnemyMove move) {
        Enemy enemy = enemy(Trait.HUMAN, Trait.MEDIUM);
        enemy.setEquipped_weapon(new Weapon(DB_.WEAPON.get(weapon)));
        return chance(move, enemy);
    }

    private void assertRaceDoesThisMost(Trait race, EnemyMove move) {
        double chance = chance(move, enemy(race, Trait.MEDIUM));
        for (Trait other : Trait.RACES) {
            if (other != race) {
                assertTrue(chance > chance(move, enemy(other, Trait.MEDIUM)), race + " should do this more than " + other);
            }
        }
    }

    private static int times_running_away(Enemy enemy) {
        int run_away = 3;                               // See Enemy.roll_combat_choice
        int choices_made = 10_000;
        int nearly_dead = 10;
        set_full_health(enemy, 100);
        enemy.getHealth().setStat_level(nearly_dead);

        int count = 0;
        for (int i = 0; i < choices_made; i++) {
            if (enemy.roll_combat_choice() == run_away) { count++; }
        }
        return count;
    }

    private String warning_from(Enemy enemy, EnemyMove move) { return new Fight(player, enemy).warning(move); }
}
