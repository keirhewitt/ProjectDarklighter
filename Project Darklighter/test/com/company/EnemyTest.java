package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for enemies in rooms:
 *  1. Enemies are there from the moment the dungeon is made, and get stronger further in (see LevelTest)
 *  2. The player can see them on the map, and fights them by stepping onto their tile
 *  3. Everything they carry is dropped where they die, and nothing if they flee
 *  4. Fire hurts them where they stand, and the player gets the credit
 *  5. They are saved with the room they are in
 *  6. They sometimes run from a fight, more often the closer they are to death
 *  7. In the first room they are a fair match for a new player: similar health, and usually armed
 */
class EnemyTest extends GameTest {

    private static final int FIRST_ROOM = 1;
    private static final int LATER_ROOM = 5;
    private static final int CHOICES_MADE = 10_000;     // Enough for the odds to show

    private Room room;

    @BeforeEach
    void start_in_an_empty_room() {
        room = player.getCurrent_room();
        make_room_empty();
    }

    // ---------------------------------------------------------------- 1. Where enemies come from

    @Test
    void a_new_dungeon_already_has_enemies_in_it() {
        int enough_dungeons_to_be_sure = 20;
        List<Enemy> enemies = new ArrayList<>();

        for (int i = 0; i < enough_dungeons_to_be_sure; i++) {
            Dungeon dungeon = new Dungeon(player);
            for (int number = 1; number <= dungeon.get_size(); number++) {
                enemies.addAll(enemies_in(dungeon.get_room(number)));
            }
        }

        assertFalse(enemies.isEmpty());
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
    void there_is_always_an_enemy_in_the_first_room() {
        int enough_rooms_to_be_sure = 100;

        for (int i = 0; i < enough_rooms_to_be_sure; i++) {
            Room room = new Room(player);
            room.spawn_enemies(FIRST_ROOM);

            assertFalse(enemies_in(room).isEmpty());
        }
    }

    @Test
    void enemies_in_later_rooms_are_stronger_on_average() {
        assertTrue(average_attack_in(LATER_ROOM) > average_attack_in(FIRST_ROOM));
    }

    @Test
    void encounters_never_create_an_enemy() throws Exception {
        int enough_encounters_to_be_sure = 200;

        for (int i = 0; i < enough_encounters_to_be_sure; i++) {
            type(NO);
            Darklighter.create_encounter();
        }

        assertFalse(printed().contains("Select your move"), "A fight should not have started");
    }

    // ---------------------------------------------------------------- 2. Meeting an enemy

    @Test
    void an_enemy_next_to_the_player_is_shown_on_the_map() {
        String enemy_symbol = StyleHelper.PURPLE + "E" + StyleHelper.RESET;
        place(rat(), players_tile().north());

        room.print_grid();

        assertTrue(printed().contains(enemy_symbol));
    }

    @Test
    void an_enemy_too_far_away_to_see_is_not_shown_on_the_map() {
        String enemy_symbol = StyleHelper.PURPLE + "E" + StyleHelper.RESET;
        place(rat(), players_tile().north().north());

        room.print_grid();

        assertFalse(printed().contains(enemy_symbol));
    }

    @Test
    void stepping_onto_an_enemys_tile_starts_a_fight() throws Exception {
        Enemy rat = rat();
        place(rat, players_tile().north());
        let_player_win_against(rat, NO);                // No to picking up the loot

        step_north();

        assertTrue(printed().contains("Rat stands in your way!"));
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
        rat.getHealth().setStat_level(PLENTY_OF_HEALTH / 2);        // Wounded enough to sometimes run away
        set_full_health(player, PLENTY_OF_HEALTH);
        type_every_round(FEINT);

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
        assertTrue(printed().contains("You have gained"), "The player should be given xp");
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
    void an_enemy_that_is_not_wounded_never_runs_away() {
        int full_health = 100;

        assertEquals(0, times_running_away_at(full_health));
    }

    @Test
    void enemies_are_likelier_to_run_away_the_more_wounded_they_are() {
        int wounded = times_running_away_at(50);
        int badly_wounded = times_running_away_at(30);
        int nearly_dead = times_running_away_at(10);

        assertTrue(0 < wounded && wounded < badly_wounded && badly_wounded < nearly_dead,
                wounded + ", " + badly_wounded + " and " + nearly_dead + " should be in order");
    }

    @Test
    void even_an_enemy_that_is_nearly_dead_usually_keeps_fighting() {
        int at_most = CHOICES_MADE / 4;

        assertTrue(times_running_away_at(10) < at_most);
    }

    // ---------------------------------------------------------------- 7. A fair match

    @Test
    void enemies_in_the_first_room_have_about_as_much_health_as_a_new_player() {
        int health_of_a_new_player = new Player(PLAYER_NAME, "Human").getMaxHealth().getStat_level();
        int close = 3;

        for (Enemy enemy : many_enemies_in_the_first_room()) {
            assertEquals(health_of_a_new_player, enemy.getMaxHealth().getStat_level(), close);
        }
    }

    @Test
    void the_weakest_and_toughest_enemies_both_appear_in_the_first_room() {
        List<Integer> healths = many_enemies_in_the_first_room().stream()
                .map(enemy -> enemy.getMaxHealth().getStat_level()).toList();

        assertEquals(Enemy.LEAST_HEALTH, Collections.min(healths));
        assertEquals(Enemy.MOST_HEALTH, Collections.max(healths));
    }

    @Test
    void most_enemies_have_a_weapon_but_some_fight_with_their_fists() {
        List<Enemy> enemies = many_enemies_in_the_first_room();
        int most = enemies.size() * 3 / 4;

        long armed = enemies.stream().filter(enemy -> !enemy.getEquipped_weapon().getName().equals("Fists")).count();

        assertTrue(armed > most, armed + " of " + enemies.size() + " were armed");
        assertTrue(armed < enemies.size(), "Some should be unarmed");
    }

    // ---------------------------------------------------------------- Helpers

    private List<Enemy> many_enemies_in_the_first_room() {
        int many = 1000;
        return Stream.generate(() -> Darklighter.encounter.generate_enemy(player, FIRST_ROOM)).limit(many).toList();
    }

    private int times_running_away_at(int percent_health) {
        int run_away = 3;                               // See Enemy.roll_combat_choice
        Enemy rat = rat();
        rat.unequip_chest_armour();                     // Enemies in armour run away less, see Trait
        rat.equipHeadArmour(null);
        set_full_health(rat, 100);
        rat.getHealth().setStat_level(percent_health);

        int count = 0;
        for (int i = 0; i < CHOICES_MADE; i++) {
            if (rat.roll_combat_choice() == run_away) { count++; }
        }
        return count;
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

    private double average_attack_in(int room_number) {
        return rooms_with_enemies(room_number).stream()
                .flatMap(room -> enemies_in(room).stream())
                .mapToInt(enemy -> enemy.getAttack().getStat_level())
                .average().orElseThrow();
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

    private static List<Enemy> enemies_in(Room room) {
        return tiles_with_enemies(room).stream().map(tile -> room.enemy_at(tile.x(), tile.y())).toList();
    }
}
