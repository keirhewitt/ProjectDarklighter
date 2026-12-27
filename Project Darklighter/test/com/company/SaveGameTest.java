package com.company;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Saving a run and loading it back
 */
class SaveGameTest extends GameTest {

    /**
     * Saves, clears the current run as if the game had been restarted, then loads
     */
    private Player save_and_load() throws Exception {
        SaveGame.save();
        Darklighter.player = null;
        Darklighter.dungeon = null;
        Darklighter.room_number = 1;
        Darklighter.enemies_killed = 0;
        Darklighter.rooms_encountered = 0;
        SaveGame.load();
        return Darklighter.player;
    }

    @Test
    void saving_creates_only_the_save_file() throws IOException {
        assertFalse(SaveGame.exists());

        SaveGame.save();

        assertTrue(SaveGame.exists());
        assertArrayEquals(new String[]{"save.ser"}, SAVE_FOLDER.toFile().list());
    }

    @Test
    void progress_through_the_dungeon_is_kept() throws Exception {
        int size = Darklighter.dungeon.get_size();
        Darklighter.next_room();
        player.set_current_position(5, 2);
        Darklighter.enemies_killed = 4;
        Darklighter.rooms_encountered = 7;

        Player loaded = save_and_load();

        assertNotSame(player, loaded);
        assertEquals("Bob", loaded.getName());
        assertEquals(size, Darklighter.dungeon.get_size());
        assertEquals(2, Darklighter.room_number);
        assertEquals(4, Darklighter.enemies_killed);
        assertEquals(7, Darklighter.rooms_encountered);
        assertEquals(5, loaded.getCurrent_pos_x());
        assertEquals(2, loaded.getCurrent_pos_y());
    }

    @Test
    void player_and_dungeon_still_refer_to_each_other() throws Exception {
        Player loaded = save_and_load();

        assertSame(Darklighter.dungeon.get_room(1), loaded.getCurrent_room());

        loaded.getCurrent_room().enter_room();          // The room moves its own player, so it must be the loaded one
        loaded.move_north();
        assertEquals(5, loaded.getCurrent_pos_x());
    }

    @Test
    void items_on_the_ground_stay_in_every_room() throws Exception {
        Darklighter.dungeon.get_room(1).place_item(item("Pebble"), 2, 4);
        Darklighter.dungeon.get_room(2).place_item(item("Bone"), 5, 3);

        save_and_load();

        assertEquals("Pebble", Darklighter.dungeon.get_room(1).items_at(2, 4).get(0).getName());
        assertEquals("Bone", Darklighter.dungeon.get_room(2).items_at(5, 3).get(0).getName());
    }

    @Test
    void inventory_is_kept_with_quantities_and_writing() throws Exception {
        Item letter = item("Letter");
        letter.write_on("Beware the Sphinx");
        letter.increaseQuantity(2);
        int quantity = letter.getQuantity();
        player.add_to_inventory(letter);
        int items = player.getInventory().return_inventory().size();

        Player loaded = save_and_load();

        assertEquals(items, loaded.getInventory().return_inventory().size());
        Item loaded_letter = loaded.getInventory().return_inventory().get(items - 1);
        assertEquals("Letter", loaded_letter.getName());
        assertEquals(quantity, loaded_letter.getQuantity());
        assertEquals(letter.get_writings(), loaded_letter.get_writings());
    }

    @Test
    void equipped_weapon_is_still_the_one_in_the_inventory() throws Exception {
        String weapon = player.getEquipped_weapon().getName();

        Player loaded = save_and_load();

        assertEquals(weapon, loaded.getEquipped_weapon().getName());
        assertTrue(loaded.is_in_inventory(loaded.getEquipped_weapon()));
    }

    @Test
    void active_status_effects_are_kept() throws Exception {
        StatusEffect effect = new StatusEffect("Bleeding", StatusEffectType.MINUS_PROGRESSIVE, player.getHealth(), 2, 3);
        player.getActive_status_effects().put(effect, 3);

        Player loaded = save_and_load();

        assertEquals(1, loaded.getActive_status_effects().size());
        StatusEffect loaded_effect = loaded.getActive_status_effects().keySet().iterator().next();
        assertEquals("Bleeding", loaded_effect.getName());
        assertEquals(3, loaded.getActive_status_effects().get(loaded_effect));
        assertSame(loaded.getHealth(), loaded_effect.getStat_affected());       // Or it would hurt a copy of the stat
    }

    @Test
    void discovered_recipes_are_kept() throws Exception {
        player.get_alchemy().discover_formula(player.get_alchemy().menial_poison);

        Alchemy loaded = save_and_load().get_alchemy();

        assertTrue(loaded.is_formula_known(loaded.menial_poison));
        assertFalse(loaded.is_formula_known(loaded.vigorous_poison));
    }

    @Test
    void abilities_are_kept() throws Exception {
        int abilities = player.compile_active_abilities_and_return().size();

        assertEquals(abilities, save_and_load().compile_active_abilities_and_return().size());
    }

    @Test
    void saving_again_replaces_the_last_save() throws Exception {
        SaveGame.save();
        Darklighter.enemies_killed = 9;

        save_and_load();

        assertEquals(9, Darklighter.enemies_killed);
    }

    @Test
    void failed_save_keeps_the_last_one() throws Exception {
        SaveGame.save();
        byte[] last_save = Files.readAllBytes(SAVE_FILE);
        player.add_to_inventory(new UnsaveableItem());

        assertThrows(IOException.class, SaveGame::save);

        assertArrayEquals(last_save, Files.readAllBytes(SAVE_FILE));
    }

    @Test
    void unreadable_save_does_not_change_the_current_run() throws Exception {
        Files.createDirectories(SAVE_FOLDER);
        Files.writeString(SAVE_FILE, "not a save");
        Dungeon dungeon = Darklighter.dungeon;

        assertThrows(IOException.class, SaveGame::load);

        assertSame(player, Darklighter.player);
        assertSame(dungeon, Darklighter.dungeon);
    }

    private static class UnsaveableItem extends Item {
        private final Object not_serializable = new Object();

        UnsaveableItem() {
            super("Cursed Idol", "Refuses to be saved.", 1.0, 1, false, 0, new ItemType[]{ItemType.NA});
        }
    }
}
