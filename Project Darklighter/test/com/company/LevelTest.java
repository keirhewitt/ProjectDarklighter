package com.company;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for getting stronger:
 *  1. The player levels up at set amounts of xp, whatever level they started at
 *  2. A level raises every stat and maximum health, and heals the player
 *  3. Enemies gain the same amount for each room, so the player can keep up with them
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

    // ---------------------------------------------------------------- 3. How enemies keep up

    @Test
    void enemies_gain_one_level_of_stats_for_each_room() {
        int lowest_stat_in_first_room = 3;
        int highest_stat_in_first_room = 9;
        int enough_enemies_to_be_sure = 100;
        int room = 5;
        int gained = (room - 1) * Character.STAT_PER_LEVEL;

        for (int i = 0; i < enough_enemies_to_be_sure; i++) {
            int strength = new Enemy("Rat", "Rat", player, room).getStrength().getStat_level();

            assertTrue(strength >= lowest_stat_in_first_room + gained, "Too weak: " + strength);
            assertTrue(strength <= highest_stat_in_first_room + gained, "Too strong: " + strength);
        }
    }

    @Test
    void enemies_start_with_full_health() {
        int room = 5;
        Enemy rat = new Enemy("Rat", "Rat", player, room);

        assertEquals(rat.getMaxHealth().getStat_level(), health_of(rat));
    }

    // ---------------------------------------------------------------- Helpers

    private static int level_of(Character character) { return character.getLevel().getStat_level(); }
}
