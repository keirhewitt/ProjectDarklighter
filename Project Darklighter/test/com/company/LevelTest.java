package com.company;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for getting stronger:
 *  1. The player levels up at set amounts of xp, whatever level they started at
 *  2. A level raises every stat and maximum health, and heals the player
 *  3. There is always another level to reach
 *  4. Enemies get stronger the same way. They usually gain 3 levels for every 4 rooms, but some are weaker or stronger than that
 *     (see RunBalanceTest for whether the player keeps up with them)
 */
class LevelTest extends GameTest {

    private static final int XP_FOR_FIRST_LEVEL_UP = 50;
    private static final int XP_FOR_SECOND_LEVEL_UP = 100;

    // ---------------------------------------------------------------- 1. When the player levels up

    @Test
    void the_first_level_up_takes_the_same_xp_whatever_level_the_player_started_at() {
        for (int starting_level : List.of(3, 5, 8)) {
            Player player = new Player(PLAYER_NAME, "Human");
            player.setLevel(starting_level);

            player.add_xp(XP_FOR_FIRST_LEVEL_UP);

            assertEquals(starting_level + 1, level_of(player));
        }
    }

    @Test
    void too_little_xp_does_not_level_the_player_up() {
        int level_before = level_of(player);
        int xp_players_start_with = 1;

        player.add_xp(XP_FOR_FIRST_LEVEL_UP - xp_players_start_with - 1);

        assertEquals(level_before, level_of(player));
    }

    @Test
    void enough_xp_for_two_levels_gives_both_at_once() {
        int level_before = level_of(player);

        player.add_xp(XP_FOR_SECOND_LEVEL_UP);

        assertEquals(level_before + 2, level_of(player));
    }

    // ---------------------------------------------------------------- 2. What a level gives

    @Test
    void levelling_up_raises_every_stat() {
        List<Stat> stats = List.of(player.attack, player.defence, player.strength, player.initiative,
                player.intelligence, player.dexterity, player.faith);
        List<Integer> stats_before = stats.stream().map(Stat::getStat_level).toList();

        player.add_xp(XP_FOR_FIRST_LEVEL_UP);

        for (int i = 0; i < stats.size(); i++) {
            assertEquals(stats_before.get(i) + Character.STAT_PER_LEVEL, stats.get(i).getStat_level(), stats.get(i).getName());
        }
    }

    @Test
    void levelling_up_raises_maximum_health_and_heals_the_player() {
        int max_health_before = player.getMaxHealth().getStat_level();
        int almost_dead = 1;
        player.getHealth().setStat_level(almost_dead);

        player.add_xp(XP_FOR_FIRST_LEVEL_UP);

        int new_max_health = max_health_before + Character.HEALTH_PER_LEVEL;
        assertEquals(new_max_health, player.getMaxHealth().getStat_level());
        assertEquals(new_max_health, health_of(player));
    }

    // ---------------------------------------------------------------- 3. No highest level

    @Test
    void there_is_always_another_level_to_reach() {
        int more_level_ups_than_any_run_has = 100;
        int level_before = level_of(player);

        player.add_xp(Player.xp_for_level_up(more_level_ups_than_any_run_has));

        assertEquals(level_before + more_level_ups_than_any_run_has, level_of(player));
    }

    @Test
    void every_level_up_takes_more_xp_in_total_than_the_one_before() {
        int more_level_ups_than_any_run_has = 100;

        for (int level_up = 2; level_up <= more_level_ups_than_any_run_has; level_up++) {
            assertTrue(Player.xp_for_level_up(level_up) > Player.xp_for_level_up(level_up - 1), "Level up " + level_up);
        }
    }

    // ---------------------------------------------------------------- 4. How enemies get stronger

    @Test
    void new_players_and_first_room_enemies_have_stats_from_3_to_10() {
        roll_lowest_numbers();
        assertEquals(3, new Player(PLAYER_NAME, "Human").getStrength().getStat_level());
        assertEquals(3, enemy_in_room(1).getStrength().getStat_level());

        roll_highest_numbers();
        assertEquals(10, new Player(PLAYER_NAME, "Human").getStrength().getStat_level());
        assertEquals(10, enemy_in_room(1).getStrength().getStat_level());
    }

    @Test
    void enemies_usually_gain_3_levels_for_every_4_rooms() {
        int first_room = 1;

        assertEquals(0, Enemy.usual_levels_gained(first_room));
        assertEquals(3, Enemy.usual_levels_gained(first_room + 4));
        assertEquals(6, Enemy.usual_levels_gained(first_room + 8));
    }

    @Test
    void some_enemies_have_gained_a_few_levels_more_or_less_than_usual() {
        int room = 9;
        int usual_levels = Enemy.usual_levels_gained(room);

        roll_lowest_numbers();
        assertEquals(usual_levels - Enemy.MOST_LEVELS_BELOW_USUAL, levels_gained_by_enemy_in(room));

        roll_highest_numbers();
        assertEquals(usual_levels + Enemy.MOST_LEVELS_ABOVE_USUAL, levels_gained_by_enemy_in(room));
    }

    @Test
    void no_enemy_is_weaker_than_one_in_the_first_room() {
        roll_lowest_numbers();
        int second_room = 2;

        assertEquals(0, levels_gained_by_enemy_in(second_room));
    }

    @Test
    void enemies_start_with_full_health() {
        int room = 5;
        Enemy rat = new Enemy("Rat", "Rat", player, room);

        assertEquals(rat.getMaxHealth().getStat_level(), health_of(rat));
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * Compared to one in the first room, so choose what the dice roll first
     */
    private int levels_gained_by_enemy_in(int room) {
        int extra_strength = enemy_in_room(room).getStrength().getStat_level() - enemy_in_room(1).getStrength().getStat_level();
        return extra_strength / Character.STAT_PER_LEVEL;
    }

    private Enemy enemy_in_room(int room) { return new Enemy("Rat", "Rat", player, room); }

    private static int level_of(Character character) { return character.getLevel().getStat_level(); }
}
