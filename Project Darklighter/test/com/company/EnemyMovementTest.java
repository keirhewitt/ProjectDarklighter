package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for enemies moving around a room, each time the player takes a turn (see TurnTest):
 *  1. They sometimes wander one tile, until they notice the player (see NoticingTest). Then they hunt them, moving closer every turn
 *  2. An enemy that reaches the player starts a fight, but the player walking into one always comes first
 *  3. They keep off doors, encounters and each other, and can't cross a river
 *  4. They keep out of dangerous fires, but one that is caught in a fire is burnt before it gets out
 *  5. Nobody moves during a fight, and the player can still run away if another enemy has come up behind them
 *
 * Here enemies always wander when they can, unless the test says otherwise. When there are several ways to go they
 * take the first of north, south, west and east.
 */
class EnemyMovementTest extends GameTest {

    private static final double ROUNDING = 0.0001;

    private Room room;
    private Enemy rat;

    @BeforeEach
    void stand_in_the_middle_of_an_empty_room_where_enemies_always_wander() {
        enter(new Room(player), CENTRE_TILE);
        rat = rat();
        rat.getInventory().return_inventory().clear();     // So it leaves no loot to ask the player about
        leave_nothing_to_chance();
        make_happen(Gamble.ENEMY_WANDERS);
        roll_lowest_numbers();
    }

    // ---------------------------------------------------------------- 1. Wandering and hunting

    @Test
    void an_enemy_that_has_not_noticed_the_player_wanders() {
        Tile far_away = far_from_player();
        place(rat, far_away);

        room.tick_and_move_enemies();

        assertIsOn(far_away.north(), rat);
        assertEquals(Room.WANDER_CHANCE, last_chance_of(Gamble.ENEMY_WANDERS), ROUNDING);
    }

    @Test
    void an_enemy_that_has_noticed_the_player_moves_towards_them() {
        rat.set_hunting(true);
        place(rat, tiles_north_of_player(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK));

        room.tick_and_move_enemies();

        assertIsOn(tiles_north_of_player(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK - 1), rat);
    }

    @Test
    void hunting_the_player_is_never_left_to_chance() {
        rat.set_hunting(true);
        place(rat, tiles_north_of_player(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK));
        prevent(Gamble.ENEMY_WANDERS);

        room.tick_and_move_enemies();

        assertIsOn(tiles_north_of_player(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK - 1), rat);
    }

    @Test
    void an_enemy_that_has_not_noticed_the_player_sometimes_stays_where_it_is() {
        Tile far_away = far_from_player();
        place(rat, far_away);
        prevent(Gamble.ENEMY_WANDERS);

        room.tick_and_move_enemies();

        assertIsOn(far_away, rat);
    }

    // ---------------------------------------------------------------- 2. Meeting the player

    @Test
    void an_enemy_that_reaches_the_player_fights_them() throws Exception {
        Tile players_next_tile = CENTRE_TILE.north();
        place(rat, players_next_tile.north());
        let_player_win_against(rat);

        step_north();

        assertTrue(printed().contains("Rat catches Bob!"));
        assertTrue(rat.hasDied());
    }

    @Test
    void an_enemy_the_player_walks_into_fights_them_instead_of_moving_away() throws Exception {
        place(rat, CENTRE_TILE.north());
        let_player_win_against(rat);

        step_north();

        assertTrue(printed().contains("Rat stands in Bob's way!"));
        assertTrue(rat.hasDied());
    }

    // ---------------------------------------------------------------- 3. Where they can go

    @Test
    void an_enemy_does_not_follow_the_player_into_a_doorway() {
        Tile doorway = new Tile(Room.SIZE - 1, Room.SIZE / 2);
        enter(new Room(player), doorway);
        room.add_door(Direction.SOUTH, Dungeon.OUTSIDE);
        place(rat, doorway.north());

        room.tick_and_move_enemies();

        assertIsOn(doorway.north(), rat);
    }

    @Test
    void enemies_do_not_move_onto_each_other() {
        Enemy goblin = rat();
        Tile next_to_player = tiles_north_of_player(1);
        Tile behind = tiles_north_of_player(2);
        place(rat, next_to_player);
        place(goblin, behind);
        set_on_fire(CENTRE_TILE);                           // So the nearest one won't move out of the way

        room.tick_and_move_enemies();

        assertIsOn(next_to_player, rat);
        assertIsOn(behind, goblin);
    }

    @Test
    void an_enemy_cannot_cross_a_river_to_reach_the_player() {
        Tile river = new Tile(Room.SIZE / 2, 0);
        enter(new RoomRiver(player, Direction.SOUTH), river.south());
        place(rat, river.north());

        room.tick_and_move_enemies();

        assertIsOn(river.north(), rat);
    }

    @Test
    void enemies_in_a_hallway_stay_between_its_walls() {
        Tile end_of_hallway = new Tile(Room.SIZE - 1, Room.SIZE / 2);
        enter(new RoomHallway(player, Direction.SOUTH), end_of_hallway);
        Tile far_away = tiles_north_of_player(Room.DISTANCE_TO_KEEP_TRACK_IN_DARK + 1);
        place(rat, far_away);

        room.tick_and_move_enemies();

        assertIsOn(far_away.north(), rat);
    }

    // ---------------------------------------------------------------- 4. Fire

    @Test
    void an_enemy_will_not_walk_through_fire_to_reach_the_player() {
        Tile behind_the_fire = tiles_north_of_player(2);
        place(rat, behind_the_fire);
        set_on_fire(tiles_north_of_player(1));

        room.tick_and_move_enemies();

        assertIsOn(behind_the_fire, rat);
    }

    @Test
    void an_enemy_caught_in_a_fire_is_burnt_once_and_then_gets_out() {
        prevent(Gamble.ENEMY_WANDERS);                        // They always try to escape a fire
        int health_before = health_of(rat);
        Tile fire = far_from_player();
        place(rat, fire);
        set_on_fire(fire);

        room.tick_and_move_enemies();
        assertIsOn(fire.north(), rat);

        room.tick_and_move_enemies();
        assertEquals(health_before - Room.FIRE_DAMAGE, health_of(rat));
    }

    // ---------------------------------------------------------------- 5. During and after a fight

    @Test
    void nobody_moves_during_a_fight() {
        place(rat, tiles_north_of_player(1));

        room.tick();

        assertIsOn(tiles_north_of_player(1), rat);
    }

    @Test
    void a_player_who_runs_away_does_not_run_into_another_enemy() {
        Tile came_from = CENTRE_TILE.south();
        player.set_current_position(came_from.x(), came_from.y());
        player.remember_position();
        player.set_current_position(CENTRE_TILE.x(), CENTRE_TILE.y());
        place(rat, came_from);

        room.player_runs_back();

        assertEquals(CENTRE_TILE.north(), players_tile());
    }

    // ---------------------------------------------------------------- Helpers

    private void enter(Room room, Tile tile) {
        this.room = room;
        room.enter_room();
        make_room_empty();
        player.set_current_position(tile.x(), tile.y());
    }

    private Tile tiles_north_of_player(int tiles) {
        return new Tile(players_tile().x() - tiles, players_tile().y());
    }

    private Tile far_from_player() {
        int too_far_to_notice = Room.DISTANCE_TO_KEEP_TRACK_IN_DARK + 1;
        return new Tile(players_tile().x(), players_tile().y() - too_far_to_notice);
    }

    private void place(Enemy enemy, Tile tile) { room.place_enemy(enemy, tile.x(), tile.y()); }

    private void set_on_fire(Tile tile) {
        Item cloth = item("Cloth", ItemType.FUEL);
        cloth.set_alight();
        room.place_item(cloth, tile.x(), tile.y());
    }

    private void assertIsOn(Tile tile, Enemy enemy) {
        assertSame(enemy, room.enemy_at(tile.x(), tile.y()), enemy.getName() + " should be on " + tile);
    }
}
