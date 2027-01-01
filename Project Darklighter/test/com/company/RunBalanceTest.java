package com.company;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules that keep a whole run fair, for a player who wins every fight:
 *  1. They never go through two rooms in a row without an enemy to gain experience from
 *  2. If they explore every room, they are at least as strong as the average enemy, however far in they are
 *  3. If they skip the side routes, they gain fewer levels, but the average enemy is still less than a level ahead
 *  4. If they avoid every fight, enemies end up far enough ahead to be dangerous
 *
 * These play through the same dungeons each time, without the fights. If a change to enemies or experience breaks one of
 * these, runs have become easier or harder
 */
class RunBalanceTest extends GameTest {

    private static final int FIRST_ROOM = 1;
    private static final int PLENTY_OF_DUNGEONS = 300;
    private static final int DANGEROUS_LEVELS_AHEAD = 3;                // The player loses about 1 in 3 of these fights

    private enum Fights { ALL, NONE }

    @AfterEach
    void stop_using_the_same_seeds() { Dice.use_seed(System.nanoTime()); }

    // ---------------------------------------------------------------- 1. Enough enemies

    @Test
    void the_player_never_goes_through_two_rooms_in_a_row_without_an_enemy() {
        for (int seed = 1; seed <= PLENTY_OF_DUNGEONS; seed++) {
            Dungeon dungeon = start_run_in_dungeon(seed);
            for (int room_number : every_room(dungeon)) {
                int room_before = dungeon.layout.room_before(room_number);
                boolean both_empty = room_number != FIRST_ROOM
                        && enemies_in(dungeon.get_room(room_number)).isEmpty() && enemies_in(dungeon.get_room(room_before)).isEmpty();

                assertFalse(both_empty, "Dungeon " + seed + ", rooms " + room_before + " and " + room_number);
            }
        }
    }

    // ---------------------------------------------------------------- 2. Exploring everything

    @Test
    void a_player_who_explores_every_room_is_at_least_as_strong_as_the_average_enemy() {
        average_levels_ahead_of_player(this::every_room, Fights.ALL).forEach((depth, levels_ahead) -> {
            if (depth != FIRST_ROOM) { assertTrue(levels_ahead <= 0, described(depth, levels_ahead)); }
        });
    }

    // ---------------------------------------------------------------- 3. Skipping side routes

    @Test
    void the_average_enemy_is_less_than_a_level_ahead_of_a_player_who_skips_side_routes() {
        average_levels_ahead_of_player(this::rooms_on_the_way_through, Fights.ALL).forEach((depth, levels_ahead) ->
                assertTrue(levels_ahead < 1, described(depth, levels_ahead)));
    }

    @Test
    void a_player_who_skips_side_routes_ends_up_weaker_than_one_who_explores_every_room() {
        double ahead_of_explorer = last_of(average_levels_ahead_of_player(this::every_room, Fights.ALL));
        double ahead_of_player_in_a_hurry = last_of(average_levels_ahead_of_player(this::rooms_on_the_way_through, Fights.ALL));

        assertTrue(ahead_of_player_in_a_hurry > ahead_of_explorer);
    }

    // ---------------------------------------------------------------- 4. Avoiding fights

    @Test
    void enemies_end_up_far_ahead_of_a_player_who_avoids_every_fight() {
        double levels_ahead = last_of(average_levels_ahead_of_player(this::rooms_on_the_way_through, Fights.NONE));

        assertTrue(levels_ahead >= DANGEROUS_LEVELS_AHEAD, levels_ahead + " levels ahead");
    }

    // ---------------------------------------------------------------- Helpers

    private interface Route { List<Integer> rooms_of(Dungeon dungeon); }

    /**
     * How many levels the enemies at each depth are above the player when they meet, on average. Negative if they are below
     */
    private SortedMap<Integer, Double> average_levels_ahead_of_player(Route route, Fights fights) {
        SortedMap<Integer, List<Integer>> levels_ahead = new TreeMap<>();
        for (int seed = 1; seed <= PLENTY_OF_DUNGEONS; seed++) {
            Dungeon dungeon = start_run_in_dungeon(seed);
            for (int room_number : route.rooms_of(dungeon)) {
                int depth = dungeon.layout.depth_of(room_number);
                if (room_number != FIRST_ROOM) { player.add_xp(depth * Darklighter.XP_PER_DEPTH); }
                for (Enemy enemy : enemies_in(dungeon.get_room(room_number))) {
                    levels_ahead.computeIfAbsent(depth, new_depth -> new ArrayList<>()).add(level_of(enemy) - level_of(player));
                    if (fights == Fights.ALL) { Darklighter.enemy_defeated(enemy); }
                }
            }
        }
        SortedMap<Integer, Double> averages = new TreeMap<>();
        levels_ahead.forEach((depth, levels) -> averages.put(depth, levels.stream().mapToInt(Integer::intValue).average().orElseThrow()));
        return averages;
    }

    private Dungeon start_run_in_dungeon(int seed) {
        Dice.use_seed(seed);
        Darklighter.start_run(PLAYER_NAME);
        player = Darklighter.player;
        return Darklighter.dungeon;
    }

    /**
     * In the order the player would explore them, as rooms further in have higher numbers
     */
    private List<Integer> every_room(Dungeon dungeon) { return IntStream.rangeClosed(FIRST_ROOM, dungeon.get_size()).boxed().toList(); }

    /**
     * The shortest way to the room furthest from the entrance
     */
    private List<Integer> rooms_on_the_way_through(Dungeon dungeon) {
        LinkedList<Integer> rooms = new LinkedList<>(List.of(dungeon.get_size()));
        while (rooms.getFirst() != FIRST_ROOM) { rooms.addFirst(dungeon.layout.room_before(rooms.getFirst())); }
        return rooms;
    }

    private static double last_of(SortedMap<Integer, Double> averages) { return averages.get(averages.lastKey()); }

    private static String described(int depth, double levels_ahead) {
        return "Enemies " + depth + " rooms in are " + levels_ahead + " levels ahead of the player on average";
    }

    private static int level_of(Character character) { return character.getLevel().getStat_level(); }
}
