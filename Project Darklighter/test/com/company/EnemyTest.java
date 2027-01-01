package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for enemies in rooms:
 *  1. Enemies are there from the moment the dungeon is made, and get stronger further in (see LevelTest)
 *     Every room has at least one, except that a hallway might be empty
 *  2. The player can see them on the map, and fights them by stepping onto their tile
 *  3. Everything they carry is dropped where they die, and nothing if they flee
 *  4. Fire hurts them where they stand, and the player gets the credit
 *  5. They are saved with the room they are in
 *  6. They sometimes run from a fight, more often the more wounded they are, but never when they are healthy
 *  7. In the first room they are a fair match for a new player, who has 20 health: within 3 of that
 */
class EnemyTest extends GameTest {

    private static final int FIRST_ROOM = 1;
    private static final int RUN_AWAY = 3;              // See Enemy.roll_combat_choice

    private Room room;

    @BeforeEach
    void start_in_an_empty_room() {
        room = player.getCurrent_room();
        make_room_empty();
    }

    // ---------------------------------------------------------------- 1. Where enemies come from

    @Test
    void a_new_dungeon_already_has_enemies_in_it() {
        Dungeon dungeon = new Dungeon(player);

        assertFalse(enemies_in(dungeon.get_room(FIRST_ROOM)).isEmpty());
    }

    @Test
    void an_enemy_replaces_the_encounter_on_its_tile() {
        for (Room room : rooms_with_enemies(FIRST_ROOM)) {
            for (Tile tile : tiles_with_enemies(room)) {
                assertFalse(room.is_encounter(tile.x(), tile.y()));
            }
        }
    }

    @Test
    void ordinary_rooms_and_rivers_have_an_enemy_even_without_any_encounters() {
        for (RoomType type : List.of(RoomType.ORDINARY, RoomType.RIVER)) {
            Room room = room_without_encounters(type);

            room.spawn_enemies(FIRST_ROOM);

            assertEquals(1, enemies_in(room).size(), type + " room");
        }
    }

    @Test
    void a_hallway_without_any_encounters_has_no_enemies() {
        Room hallway = room_without_encounters(RoomType.HALLWAY);

        hallway.spawn_enemies(FIRST_ROOM);

        assertTrue(enemies_in(hallway).isEmpty());
    }

    @Test
    void an_enemy_never_starts_in_the_water_or_on_a_door() {
        int number_of_tiles = Room.SIZE * Room.SIZE;
        for (int roll = 1; roll <= number_of_tiles; roll++) {
            Room river_room = room_without_encounters(RoomType.RIVER);
            river_room.add_door(river_room.way_in, FIRST_ROOM);
            always_roll(roll);

            river_room.spawn_enemies(FIRST_ROOM);

            Tile enemys_tile = tiles_with_enemies(river_room).get(0);
            assertTrue(river_room.can_walk_on(enemys_tile.x(), enemys_tile.y()), enemys_tile.toString());
        }
    }

    // ---------------------------------------------------------------- 2. Meeting an enemy

    @Test
    void an_enemy_next_to_the_player_is_shown_on_the_map() {
        String enemy_symbol = StyleHelper.PURPLE + rat().map_symbol() + StyleHelper.RESET;
        place(rat(), players_tile().north());

        room.print_grid();

        assertTrue(printed_in_colour().contains(enemy_symbol));
    }

    @Test
    void an_enemy_too_far_away_to_see_is_not_shown_on_the_map() {
        String enemy_symbol = StyleHelper.PURPLE + rat().map_symbol() + StyleHelper.RESET;
        place(rat(), players_tile().north().north());

        room.print_grid();

        assertFalse(printed_in_colour().contains(enemy_symbol));
    }

    @Test
    void stepping_onto_an_enemys_tile_starts_a_fight() throws Exception {
        Enemy rat = rat();
        place(rat, players_tile().north());
        let_player_win_against(rat, NO);                // No to picking up the loot

        step_north();

        assertTrue(printed().contains("Rat stands in Bob's way!"));
        assertTrue(rat.hasDied());
    }

    @Test
    void a_defeated_enemy_is_no_longer_on_the_map() throws Exception {
        Tile rats_tile = players_tile().north();
        Enemy rat = rat();
        place(rat, rats_tile);
        let_player_win_against(rat, NO);

        step_north();

        assertNoEnemyOnTile(rats_tile);
    }

    // ---------------------------------------------------------------- 3. Loot

    @Test
    void an_enemy_killed_in_a_fight_drops_everything_it_carried() throws Exception {
        Item cheese = item("Cheese");
        Item key = item("Key");
        Enemy rat = rat_carrying(cheese, key);
        let_player_win_against(rat);

        Darklighter.fight(player, rat);

        assertItemIsOnTile(cheese, players_tile());
        assertItemIsOnTile(key, players_tile());
    }

    @Test
    void the_player_can_pick_up_the_loot_straight_after_the_fight() throws Exception {
        Item cheese = item("Cheese");
        Enemy rat = rat_carrying(cheese);
        place(rat, players_tile().north());
        let_player_win_against(rat, YES);

        step_north();

        assertTrue(player.is_in_inventory(cheese));
    }

    @Test
    void loot_the_player_turns_down_stays_where_the_enemy_died() throws Exception {
        Item cheese = item("Cheese");
        Enemy rat = rat_carrying(cheese);
        Tile rats_tile = players_tile().north();
        place(rat, rats_tile);
        let_player_win_against(rat, NO);

        step_north();

        assertItemIsOnTile(cheese, rats_tile);
    }

    @Test
    void an_enemy_that_flees_takes_everything_with_it() throws Exception {
        Item key = item("Key");
        Enemy rat = rat_carrying(key);
        set_full_health(rat, PLENTY_OF_HEALTH);
        rat.getHealth().setStat_level(PLENTY_OF_HEALTH / 2);        // Only wounded enemies run away
        set_full_health(player, PLENTY_OF_HEALTH);
        leave_nothing_to_chance();
        make_happen(Gamble.ENEMY_RUNS_AWAY);
        type(FEINT);

        Darklighter.fight(player, rat);

        assertFalse(rat.hasDied());
        assertTrue(items_on(players_tile()).isEmpty(), "Nothing should be dropped");
    }

    // ---------------------------------------------------------------- 4. Fire

    @Test
    void fire_hurts_an_enemy_standing_in_it() {
        Enemy rat = rat();
        set_full_health(rat, PLENTY_OF_HEALTH);
        place(rat, CENTRE_TILE);
        place(burning_cloth(), CENTRE_TILE);

        room.tick();

        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE, health_of(rat));
    }

    @Test
    void fire_does_not_hurt_an_enemy_next_to_it() {
        Enemy rat = rat();
        set_full_health(rat, PLENTY_OF_HEALTH);
        place(rat, CENTRE_TILE.north());
        place(burning_cloth(), CENTRE_TILE);

        room.tick();

        assertEquals(PLENTY_OF_HEALTH, health_of(rat));
    }

    @Test
    void an_enemy_that_burns_to_death_drops_its_loot_where_it_stood() {
        Item key = item("Key");
        Enemy rat = rat_carrying(key);
        set_full_health(rat, Room.FIRE_DAMAGE);
        place(rat, CENTRE_TILE);
        place(burning_cloth(), CENTRE_TILE);

        room.tick();

        assertNoEnemyOnTile(CENTRE_TILE);
        assertItemIsOnTile(key, CENTRE_TILE);
    }

    @Test
    void loot_that_can_burn_catches_the_fire_that_killed_its_owner() {
        Item scroll = item("Scroll", ItemType.FUEL);
        Enemy rat = rat_carrying(scroll);
        set_full_health(rat, Room.FIRE_DAMAGE);
        place(rat, CENTRE_TILE);
        place(burning_cloth(), CENTRE_TILE);

        room.tick();

        assertTrue(scroll.alight);
    }

    @Test
    void the_player_gets_the_credit_for_an_enemy_that_burns_to_death() {
        Enemy rat = rat();
        set_full_health(rat, Room.FIRE_DAMAGE);
        place(rat, CENTRE_TILE);
        place(burning_cloth(), CENTRE_TILE);

        room.tick();

        assertEquals(1, Darklighter.enemies_killed);
        assertTrue(printed().contains("Bob gains"), "The player should be given xp");
    }

    // ---------------------------------------------------------------- 5. Saving

    @Test
    void enemies_are_where_they_were_after_loading_a_save() throws Exception {
        Enemy rat = rat_carrying(item("Key"));
        set_full_health(rat, PLENTY_OF_HEALTH);
        int wounded = PLENTY_OF_HEALTH / 2;
        rat.getHealth().setStat_level(wounded);
        place(rat, CENTRE_TILE);
        SaveGame.save();
        Darklighter.start_run("Alice");

        SaveGame.load();

        Enemy loaded_rat = Darklighter.player.getCurrent_room().enemy_at(CENTRE_TILE.x(), CENTRE_TILE.y());
        assertEquals("Rat", loaded_rat.getName());
        assertEquals(wounded, health_of(loaded_rat));
        assertEquals("Key", loaded_rat.getInventory().return_inventory().get(0).getName());
    }

    // ---------------------------------------------------------------- 6. Running away

    @Test
    void a_wounded_enemy_can_run_away() {
        make_happen(Gamble.ENEMY_RUNS_AWAY);
        prevent(Gamble.ENEMY_HEALS);

        assertEquals(RUN_AWAY, rat_at_health_percent(50).roll_combat_choice());
    }

    @Test
    void an_enemy_that_is_not_wounded_never_runs_away() {
        make_happen(Gamble.ENEMY_RUNS_AWAY);
        prevent(Gamble.ENEMY_HEALS);

        assertNotEquals(RUN_AWAY, rat_at_health_percent(100).roll_combat_choice());
    }

    @Test
    void enemies_are_likelier_to_run_away_the_more_wounded_they_are() {
        double wounded = rat_at_health_percent(50).run_away_chance();
        double badly_wounded = rat_at_health_percent(30).run_away_chance();
        double nearly_dead = rat_at_health_percent(10).run_away_chance();

        assertTrue(wounded < badly_wounded);
        assertTrue(badly_wounded < nearly_dead);
    }

    // ---------------------------------------------------------------- 7. A fair match

    @Test
    void a_new_player_starts_with_all_of_their_20_health() {
        assertEquals(20, player.getMaxHealth().getStat_level());
        assertEquals(20, health_of(player));
    }

    @Test
    void enemies_in_the_first_room_have_within_3_health_of_a_new_player() {
        int health_of_a_new_player = player.getMaxHealth().getStat_level();

        roll_lowest_numbers();
        assertEquals(health_of_a_new_player - 3, health_of(rat()));

        roll_highest_numbers();
        assertEquals(health_of_a_new_player + 3, health_of(rat()));
    }

    // ---------------------------------------------------------------- Helpers

    private Enemy rat_at_health_percent(int percent) {
        Enemy rat = rat();
        set_full_health(rat, 100);
        rat.getHealth().setStat_level(percent);
        return rat;
    }

    private static Item burning_cloth() {
        Item cloth = item("Cloth", ItemType.FUEL);
        cloth.set_alight();
        return cloth;
    }

    private Enemy rat_carrying(Item... items) {
        Enemy rat = rat();
        rat.getInventory().return_inventory().clear();
        for (Item item : items) { rat.add_to_inventory(item); }
        return rat;
    }

    private void place(Enemy enemy, Tile tile) { room.place_enemy(enemy, tile.x(), tile.y()); }

    private void place(Item item, Tile tile) { room.place_item(item, tile.x(), tile.y()); }

    private List<Item> items_on(Tile tile) { return room.items_at(tile.x(), tile.y()); }

    private void assertItemIsOnTile(Item item, Tile tile) {
        assertTrue(items_on(tile).contains(item), item.getName() + " should be on " + tile);
    }

    private void assertNoEnemyOnTile(Tile tile) {
        assertNull(room.enemy_at(tile.x(), tile.y()), "Nobody should be standing on " + tile);
    }

    private Room room_without_encounters(RoomType type) {
        Room room = type.create(player, Direction.SOUTH);
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) { room.encounter_completed(x, y); }
        }
        return room;
    }

    /**
     * Or the closest number to it that can be rolled
     */
    private static void always_roll(int number) {
        Dice.number_roller = (lowest, highest) -> Math.max(lowest, Math.min(number, highest));
    }

    /**
     * Enough rooms, all made for the same room number, to be sure that some have enemies
     */
    private List<Room> rooms_with_enemies(int room_number) {
        int enough_rooms_to_be_sure = 100;
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < enough_rooms_to_be_sure; i++) {
            Room room = new Room(player);
            room.spawn_enemies(room_number);
            if (!enemies_in(room).isEmpty()) { rooms.add(room); }
        }
        assertFalse(rooms.isEmpty(), "Some rooms should have enemies");
        return rooms;
    }

    private static List<Tile> tiles_with_enemies(Room room) {
        List<Tile> tiles = new ArrayList<>();
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) {
                if (room.enemy_at(x, y) != null) { tiles.add(new Tile(x, y)); }
            }
        }
        return tiles;
    }
}
