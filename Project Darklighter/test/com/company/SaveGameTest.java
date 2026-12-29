package com.company;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules of saving:
 *  1. Loading a save puts everything back as it was
 *  2. There is one save, and it is never lost or damaged by a failure
 */
class SaveGameTest extends GameTest {

    private static final int FIRST_ROOM = 1;
    private static final int SECOND_ROOM = 2;

    // ---------------------------------------------------------------- 1. Everything is put back as it was

    @Test
    void player_is_still_in_the_same_place() throws Exception {
        Darklighter.next_room();
        player.set_current_position(CENTRE_TILE.x(), CENTRE_TILE.y());

        restart_from_save();

        assertEquals("Bob", player.getName());
        assertEquals(SECOND_ROOM, Darklighter.room_number);
        assertEquals(CENTRE_TILE, players_tile());
    }

    @Test
    void dungeon_and_score_are_kept() throws Exception {
        int dungeon_size = Darklighter.dungeon.get_size();
        int enemies_killed = 4;
        int rooms_encountered = 7;
        Darklighter.enemies_killed = enemies_killed;
        Darklighter.rooms_encountered = rooms_encountered;

        restart_from_save();

        assertEquals(dungeon_size, Darklighter.dungeon.get_size());
        assertEquals(enemies_killed, Darklighter.enemies_killed);
        assertEquals(rooms_encountered, Darklighter.rooms_encountered);
    }

    @Test
    void player_can_carry_on_moving_around_the_loaded_dungeon() throws Exception {
        restart_from_save();
        Room first_room = Darklighter.dungeon.get_room(FIRST_ROOM);
        assertSame(first_room, player.getCurrent_room());

        first_room.enter_room();                        // The room moves its own player, so it must be the loaded one
        Tile tile_ahead = players_tile().north();
        player.move_north();

        assertEquals(tile_ahead, players_tile());
    }

    @Test
    void items_on_the_ground_stay_in_every_room() throws Exception {
        Darklighter.dungeon.get_room(FIRST_ROOM).place_item(item("Pebble"), CENTRE_TILE.x(), CENTRE_TILE.y());
        Darklighter.dungeon.get_room(SECOND_ROOM).place_item(item("Bone"), CENTRE_TILE.x(), CENTRE_TILE.y());

        restart_from_save();

        assertEquals("Pebble", only_item_in_the_centre_of(FIRST_ROOM).getName());
        assertEquals("Bone", only_item_in_the_centre_of(SECOND_ROOM).getName());
    }

    @Test
    void items_in_the_inventory_keep_their_quantity_and_writing() throws Exception {
        int number_of_letters = 3;
        Item letters = item("Letter", ItemType.WRITABLE);
        letters.setQuantity(number_of_letters);
        letters.write_on("Beware the Sphinx");
        player.add_to_inventory(letters);

        restart_from_save();

        Item loaded_letters = find_in_inventory("Letter");
        assertEquals(number_of_letters, loaded_letters.getQuantity());
        assertEquals("Beware the Sphinx", loaded_letters.get_writings());
    }

    @Test
    void equipped_weapon_is_still_the_one_in_the_inventory() throws Exception {
        String weapon_name = player.getEquipped_weapon().getName();

        restart_from_save();

        assertEquals(weapon_name, player.getEquipped_weapon().getName());
        assertTrue(player.is_in_inventory(player.getEquipped_weapon()));
    }

    @Test
    void active_status_effects_still_affect_the_player() throws Exception {
        int damage_per_turn = 2;
        int turns_left = 3;
        StatusEffect bleeding = new StatusEffect(
                "Bleeding", StatusEffectType.FLAT_DAMAGE_PER_TURN, player.getHealth(), damage_per_turn, turns_left);
        player.getActive_status_effects().put(bleeding, turns_left);
        int health_before = health_of(player);

        restart_from_save();
        player.decrease_active_status_effects();        // One turn of combat

        assertEquals(health_before - damage_per_turn, health_of(player));
        assertTrue(player.getActive_status_effects().containsValue(turns_left - 1));
    }

    @Test
    void boons_and_drawbacks_still_affect_the_player() throws Exception {
        player.receive(Boon.FIREPROOF);
        player.receive(Drawback.FRAIL);

        restart_from_save();

        assertTrue(player.has(Boon.FIREPROOF));
        assertTrue(player.has(Drawback.FRAIL));
    }

    @Test
    void only_discovered_recipes_are_known() throws Exception {
        player.get_alchemy().discover_formula(player.get_alchemy().menial_poison);

        restart_from_save();

        Alchemy alchemy = player.get_alchemy();
        assertTrue(alchemy.is_formula_known(alchemy.menial_poison));
        assertFalse(alchemy.is_formula_known(alchemy.vigorous_poison));
    }

    @Test
    void player_has_the_same_number_of_abilities() throws Exception {
        int abilities_before = player.compile_active_abilities_and_return().size();

        restart_from_save();

        assertEquals(abilities_before, player.compile_active_abilities_and_return().size());
    }

    // ---------------------------------------------------------------- 2. One save, which is never lost

    @Test
    void saving_creates_one_file_and_leaves_nothing_else_behind() throws IOException {
        assertFalse(SaveGame.exists());

        SaveGame.save();

        assertTrue(SaveGame.exists());
        String[] only_the_save = {SAVE_FILE.getFileName().toString()};
        assertArrayEquals(only_the_save, SAVE_FOLDER.toFile().list());
    }

    @Test
    void saving_again_replaces_the_last_save() throws Exception {
        int kills_at_first_save = 1;
        int kills_at_second_save = 2;

        Darklighter.enemies_killed = kills_at_first_save;
        SaveGame.save();
        Darklighter.enemies_killed = kills_at_second_save;
        restart_from_save();

        assertEquals(kills_at_second_save, Darklighter.enemies_killed);
    }

    @Test
    void a_failed_save_keeps_the_last_one() throws Exception {
        SaveGame.save();
        byte[] last_save = Files.readAllBytes(SAVE_FILE);
        player.add_to_inventory(new UnsaveableItem());

        assertThrows(IOException.class, SaveGame::save);

        assertArrayEquals(last_save, Files.readAllBytes(SAVE_FILE));
    }

    @Test
    void an_unreadable_save_does_not_change_the_current_run() throws Exception {
        Files.createDirectories(SAVE_FOLDER);
        Files.writeString(SAVE_FILE, "this is not a saved game");
        Dungeon current_dungeon = Darklighter.dungeon;

        assertThrows(IOException.class, SaveGame::load);

        assertSame(player, Darklighter.player);
        assertSame(current_dungeon, Darklighter.dungeon);
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * Saves, forgets the current run as if the game had been closed, then loads
     * From then on, 'player' is the loaded player
     */
    private void restart_from_save() throws Exception {
        SaveGame.save();

        Darklighter.player = null;
        Darklighter.dungeon = null;
        Darklighter.room_number = 0;
        Darklighter.enemies_killed = 0;
        Darklighter.rooms_encountered = 0;

        SaveGame.load();
        assertNotSame(player, Darklighter.player);
        player = Darklighter.player;
    }

    private static Item only_item_in_the_centre_of(int room_number) {
        var items = Darklighter.dungeon.get_room(room_number).items_at(CENTRE_TILE.x(), CENTRE_TILE.y());
        assertEquals(1, items.size());
        return items.get(0);
    }

    private Item find_in_inventory(String name) {
        return player.getInventory().return_inventory().stream()
                .filter(item -> item.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError(name + " is not in the inventory"));
    }

    private static class UnsaveableItem extends Item {
        private final Object not_serializable = new Object();

        UnsaveableItem() {
            super(item("Cursed Idol"));
        }
    }
}
