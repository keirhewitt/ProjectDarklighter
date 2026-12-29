package com.company;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for finding the way around a dungeon:
 *  1. Every room has its own place on a grid. The room through an east door really is to the east, and rooms never overlap
 *  2. Going through a door leads to the opposite side of the next room, and going back leads to where the player started
 *  3. The first door never opens again, and there is only one way on from the first room
 *  4. Any room can be entered from any side. Hallways and rivers turn, so they always lead straight on
 *  5. The player is told which way they came in, and where each door leads once they have been there
 *  6. Side routes fork off the way through, and end in a dead end. Every dead end has something good in it
 *  7. Rooms further into the dungeon have higher numbers, stronger enemies and more experience
 */
class DungeonTest extends GameTest {

    private static final int FIRST_ROOM = 1;
    private static final int SECOND_ROOM = 2;
    private static final int PLENTY_OF_DUNGEONS = 300;
    private static final List<List<RoomType>> NO_SIDE_ROUTES = List.of();

    @AfterEach
    void stop_using_the_same_seeds() { Dice.use_seed(System.nanoTime()); }

    // ---------------------------------------------------------------- 1. The grid

    @Test
    void no_two_rooms_are_in_the_same_place() {
        for (Dungeon dungeon : different_dungeons()) {
            Set<Layout.Square> squares = new HashSet<>();
            for (int room_number : room_numbers(dungeon)) { squares.add(dungeon.layout.square_of(room_number)); }

            assertEquals(dungeon.get_size(), squares.size());
        }
    }

    @Test
    void every_door_leads_to_the_room_on_that_side() {
        for (Dungeon dungeon : different_dungeons()) {
            for (int room_number : room_numbers(dungeon)) {
                Room room = dungeon.get_room(room_number);
                for (Direction door : doors_to_other_rooms(room)) {
                    assertEquals(dungeon.layout.square_of(room_number).next(door), dungeon.layout.square_of(room.room_through(door)));
                }
            }
        }
    }

    @Test
    void rooms_that_end_up_surrounded_are_moved_so_that_they_all_fit() {
        // The ways left to choose from are always in the order north, south, west, east
        Iterator<Integer> spiral_inwards = List.of(
                1,              // Room 1 leads north
                3, 3,           // then east twice
                2, 1,           // south twice
                2,              // west
                1               // and north, which leaves room 8 with a room on every side
        ).iterator();
        Dice.number_roller = (lowest, number_of_ways) -> {
            boolean is_first_choice = number_of_ways == 3;
            if (!is_first_choice || !spiral_inwards.hasNext()) { return lowest; }
            return spiral_inwards.next();
        };
        int rooms = 9;

        Layout layout = new Layout(ordinary_rooms(rooms), NO_SIDE_ROUTES);

        assertFalse(spiral_inwards.hasNext(), "Room 8 should have been surrounded");
        assertEquals(rooms, IntStream.rangeClosed(FIRST_ROOM, layout.get_size()).mapToObj(layout::square_of).distinct().count());
    }

    // ---------------------------------------------------------------- 2. Going through doors

    @Test
    void the_player_comes_out_of_the_opposite_side_of_the_next_room() {
        Direction way_on = way_on_from_first_room();

        Darklighter.go_through(way_on);

        assertEquals(SECOND_ROOM, Darklighter.room_number);
        assertEquals(doorway(way_on.opposite()), players_tile());
    }

    @Test
    void going_back_leads_to_the_door_the_player_left_by() {
        Room first_room = player.getCurrent_room();
        Direction way_on = way_on_from_first_room();

        Darklighter.go_through(way_on);
        Darklighter.go_through(way_on.opposite());

        assertSame(first_room, player.getCurrent_room());
        assertEquals(doorway(way_on), players_tile());
    }

    @Test
    void walking_through_every_door_and_back_ends_where_the_player_started() {
        for (Dungeon dungeon : different_dungeons()) {
            start_in(dungeon);

            walk_through_every_door_and_back();

            for (int room_number : room_numbers(dungeon)) { assertTrue(dungeon.has_visited(room_number)); }
            assertEquals(FIRST_ROOM, Darklighter.room_number);
            assertSame(dungeon.get_room(FIRST_ROOM), player.getCurrent_room());
        }
    }

    @Test
    void the_player_can_walk_from_one_door_to_the_other_in_every_type_of_room_whichever_way_it_faces() {
        for (RoomType type : RoomType.values()) {
            for (Direction way_in : Direction.values()) {
                Room room = empty_room(type, way_in);
                room.enter_room();

                for (int step = 1; step < Room.SIZE; step++) { move(way_in.opposite()); }

                assertEquals(doorway(way_in.opposite()), players_tile(), type + " from the " + way_in);
            }
        }
    }

    // ---------------------------------------------------------------- 3. The first and last rooms

    @Test
    void the_way_into_the_dungeon_never_opens_again() throws Exception {
        make_room_empty();
        Room first_room = player.getCurrent_room();
        first_room.add_door(Layout.WAY_INTO_DUNGEON, Dungeon.OUTSIDE);

        step_north();
        step_south();                                       // Would fail if it asked for an answer
        Darklighter.show_map();

        assertSame(first_room, player.getCurrent_room());
        assertTrue(printed().contains(PLAYER_NAME + " cannot leave this place!"));
    }

    @Test
    void the_first_room_only_has_one_door_to_another_room() {
        for (Dungeon dungeon : different_dungeons()) { assertEquals(1, ways_on_from(dungeon.get_room(FIRST_ROOM)).size()); }
    }

    // ---------------------------------------------------------------- 4. Turning rooms

    @Test
    void the_way_on_is_straight_ahead_in_a_hallway_or_across_a_river() {
        for (Dungeon dungeon : different_dungeons()) {
            for (int room_number : room_numbers(dungeon)) {
                Room room = dungeon.get_room(room_number);
                if (room instanceof RoomHallway || room instanceof RoomRiver) {
                    assertEquals(List.of(room.way_in.opposite()), ways_on_from(room));
                }
            }
        }
    }

    @Test
    void a_hallway_entered_from_the_west_has_walls_to_the_north_and_south() {
        RoomType.HALLWAY.create(player, Direction.WEST).enter_room();
        Tile start = players_tile();

        move(Direction.NORTH);
        assertEquals(start, players_tile());
        assertTrue(printed().contains("can move neither North nor South"));

        move(Direction.EAST);
        assertEquals(start.east(), players_tile());
    }

    @Test
    void a_river_entered_from_the_west_can_only_be_crossed_at_the_bridge() {
        Room room = empty_room(RoomType.RIVER, Direction.WEST);
        room.enter_room();
        Tile bank_away_from_bridge = CENTRE_TILE.west().north();
        stand_on(bank_away_from_bridge);

        move(Direction.EAST);
        assertEquals(bank_away_from_bridge, players_tile());
        assertTrue(printed().contains("cannot cross the river, except at the bridge!"));

        stand_on(CENTRE_TILE);
        move(Direction.NORTH);
        assertEquals(CENTRE_TILE, players_tile());
        assertTrue(printed().contains("is on a bridge, with a flowing river on either side!"));

        Tile river = CENTRE_TILE.north();
        assertFalse(room.place_item(item("Pebble"), river.x(), river.y()));
    }

    // ---------------------------------------------------------------- 5. Telling the player

    @Test
    void the_player_is_told_which_way_they_came_in() throws Exception {
        Direction way_on = way_on_from_first_room();
        type(YES, ENTER);

        IO.at_door(way_on);

        assertTrue(printed().contains("You encounter a door to the " + way_on.label));
        assertTrue(printed().contains(PLAYER_NAME + " came in by the " + way_on.opposite().label + " door."));
    }

    @Test
    void a_door_says_which_room_it_leads_back_to() {
        go_to_the_next_room();
        type(NO);

        IO.at_door(player.getCurrent_room().way_in);

        assertTrue(printed().contains("door leads back to room " + FIRST_ROOM));
    }

    @Test
    void examining_a_room_says_where_each_door_leads() {
        Direction way_on = way_on_from_first_room();
        String examine = "e";

        play(examine, ENTER);
        assertTrue(printed().contains(Layout.WAY_INTO_DUNGEON.label + " - the way into the dungeon, now shut, where " + PLAYER_NAME + " came in"));
        assertTrue(printed().contains(way_on.label + " - not explored yet"));

        go_to_the_next_room();
        go_back_a_room();
        play(examine, ENTER);
        assertTrue(printed().contains(way_on.label + " - leads back to room " + SECOND_ROOM + ", where " + PLAYER_NAME + " came in"));
    }

    @Test
    void the_player_is_told_when_they_reach_a_dead_end() {
        Dungeon dungeon = different_dungeons().get(0);
        start_in(dungeon);
        Room dead_end = room_numbers(dungeon).stream().map(dungeon::get_room).filter(room -> ways_on_from(room).isEmpty()).findFirst().orElseThrow();
        dungeon.get_room(dead_end.room_through(dead_end.way_in)).enter_room();
        type(YES, ENTER);

        IO.at_door(dead_end.way_in.opposite());

        assertSame(dead_end, player.getCurrent_room());
        assertTrue(printed().contains("There is no other way out."));
    }

    // ---------------------------------------------------------------- 6. Side routes and dead ends

    @Test
    void every_dungeon_has_a_room_with_a_choice_of_doors_that_lead_further_in() {
        for (Dungeon dungeon : different_dungeons()) { assertFalse(rooms_with_a_choice(dungeon).isEmpty()); }
    }

    @Test
    void a_side_route_never_starts_from_the_first_or_last_room() {
        int rooms_on_the_way_through = 3;
        int only_room_to_fork_from = 2;
        List<RoomType> side_route = List.of(RoomType.HALLWAY, RoomType.ORDINARY);

        Layout layout = new Layout(ordinary_rooms(rooms_on_the_way_through), List.of(side_route));

        assertEquals(rooms_on_the_way_through + side_route.size(), layout.get_size());
        long ways_on = IntStream.rangeClosed(SECOND_ROOM, layout.get_size()).filter(room_number -> layout.room_before(room_number) == only_room_to_fork_from).count();
        assertEquals(2, ways_on);
    }

    @Test
    void a_side_route_is_left_out_if_it_could_only_start_from_a_hallway() {
        List<RoomType> straight_through = List.of(RoomType.ORDINARY, RoomType.HALLWAY, RoomType.ORDINARY);

        Layout layout = new Layout(straight_through, List.of(ordinary_rooms(1)));

        assertEquals(straight_through.size(), layout.get_size());
    }

    @Test
    void every_dead_end_has_a_weapon_or_armour_and_a_healing_item_in_the_middle_of_the_room() {
        for (Dungeon dungeon : different_dungeons()) {
            for (int room_number : room_numbers(dungeon)) {
                Room room = dungeon.get_room(room_number);
                List<Item> stash = room.items_at(CENTRE_TILE.x(), CENTRE_TILE.y());

                assertEquals(ways_on_from(room).isEmpty(), !stash.isEmpty());
                if (!stash.isEmpty()) {
                    assertTrue(stash.stream().anyMatch(item -> item instanceof Weapon || item instanceof Armour));
                    assertTrue(stash.stream().anyMatch(item -> item.getHealingAmount() > 0));
                }
            }
        }
    }

    @Test
    void a_weapon_in_a_dead_end_is_the_strongest_of_several_random_ones() {
        int weapon = 1;
        Iterator<Integer> rolls = List.of(weapon, 1, 2, 3).iterator();
        Dice.number_roller = (lowest, highest) -> rolls.hasNext() ? rolls.next() : lowest;
        List<Weapon> first_few = new ArrayList<>(DB_.WEAPON.values()).subList(0, Encounter.STASH_PICKED_FROM);
        int best_damage = first_few.stream().mapToInt(choice -> choice.getDamage().highest()).max().orElseThrow();

        Weapon found = (Weapon) Darklighter.encounter.generate_stash().get(0);

        assertEquals(best_damage, found.getDamage().highest());
    }

    // ---------------------------------------------------------------- 7. How far in a room is

    @Test
    void a_room_never_has_a_lower_number_than_one_closer_to_the_entrance() {
        for (Dungeon dungeon : different_dungeons()) {
            Layout layout = dungeon.layout;
            for (int room_number = SECOND_ROOM; room_number <= dungeon.get_size(); room_number++) {
                assertEquals(layout.depth_of(layout.room_before(room_number)) + 1, layout.depth_of(room_number));
                assertTrue(layout.depth_of(room_number) >= layout.depth_of(room_number - 1));
            }
        }
    }

    @Test
    void enemies_have_one_level_of_extra_health_for_each_room_between_them_and_the_entrance() {
        for (Dungeon dungeon : different_dungeons()) {
            for (int room_number : room_numbers(dungeon)) {
                int extra_health = (dungeon.layout.depth_of(room_number) - 1) * Character.HEALTH_PER_LEVEL;
                for (Enemy enemy : enemies_in(dungeon.get_room(room_number))) {
                    int health_before_growing = enemy.getMaxHealth().getStat_level() - extra_health;
                    assertTrue(health_before_growing >= Enemy.LEAST_HEALTH && health_before_growing <= Enemy.MOST_HEALTH,
                            "Room " + room_number + ", " + health_before_growing);
                }
            }
        }
    }

    @Test
    void new_rooms_the_same_distance_from_the_entrance_give_the_same_experience() {
        Dungeon dungeon = different_dungeons().get(0);
        start_in(dungeon);
        Room fork = rooms_with_a_choice(dungeon).get(0);
        fork.enter_room();
        int depth_of_next_rooms = dungeon.layout.depth_of(fork.room_through(ways_on_from(fork).get(0)));

        for (Direction way_on : ways_on_from(fork)) {
            int xp_before = player.getCurrent_xp();
            Darklighter.go_through(way_on);
            assertEquals(depth_of_next_rooms * Darklighter.XP_PER_DEPTH, player.getCurrent_xp() - xp_before);
            Darklighter.go_through(way_on.opposite());
        }
    }

    // ---------------------------------------------------------------- Helpers

    private static List<Enemy> enemies_in(Room room) {
        List<Enemy> enemies = new ArrayList<>();
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) {
                if (room.enemy_at(x, y) != null) { enemies.add(room.enemy_at(x, y)); }
            }
        }
        return enemies;
    }

    private static List<RoomType> ordinary_rooms(int how_many) { return Collections.nCopies(how_many, RoomType.ORDINARY); }

    private static Direction way_on_from_first_room() { return ways_on_from(Darklighter.dungeon.get_room(FIRST_ROOM)).get(0); }

    private static List<Direction> ways_on_from(Room room) {
        return doors_to_other_rooms(room).stream().filter(side -> side != room.way_in).toList();
    }

    private static List<Room> rooms_with_a_choice(Dungeon dungeon) {
        return room_numbers(dungeon).stream().map(dungeon::get_room).filter(room -> ways_on_from(room).size() > 1).toList();
    }

    private void walk_through_every_door_and_back() {
        Room room = player.getCurrent_room();
        for (Direction way_on : ways_on_from(room)) {
            Darklighter.go_through(way_on);
            walk_through_every_door_and_back();
            Darklighter.go_through(way_on.opposite());
            assertSame(room, player.getCurrent_room());
            assertEquals(doorway(way_on), players_tile());
        }
    }

    /**
     * Every size, with different types of room in different places. The same ones each time
     */
    private List<Dungeon> different_dungeons() {
        return IntStream.rangeClosed(1, PLENTY_OF_DUNGEONS).mapToObj(seed -> {
            Dice.use_seed(seed);
            return new Dungeon(player);
        }).toList();
    }

    private static List<Integer> room_numbers(Dungeon dungeon) {
        return IntStream.rangeClosed(FIRST_ROOM, dungeon.get_size()).boxed().toList();
    }

    private static List<Direction> doors_to_other_rooms(Room room) {
        return Arrays.stream(Direction.values()).filter(side -> room.has_door(side) && room.room_through(side) != Dungeon.OUTSIDE).toList();
    }

    private void start_in(Dungeon dungeon) {
        Darklighter.dungeon = dungeon;
        Darklighter.room_number = FIRST_ROOM;
        dungeon.get_room(FIRST_ROOM).enter_room();
    }

    private Room empty_room(RoomType type, Direction way_in) {
        Room room = type.create(player, way_in);
        room.encounter_completed(CENTRE_TILE.x(), CENTRE_TILE.y());
        return room;
    }

    private void move(Direction way) {
        switch (way) {
            case NORTH -> player.move_north();
            case SOUTH -> player.move_south();
            case WEST -> player.move_west();
            case EAST -> player.move_east();
        }
    }

    private void stand_on(Tile tile) { player.set_current_position(tile.x(), tile.y()); }
}
