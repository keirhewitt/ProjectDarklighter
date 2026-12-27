package com.company;

import java.io.*;
import java.nio.file.*;

/**
 * Everything needed to carry on with a run, kept in a single file
 *
 * The player and dungeon are saved together, as they refer to each other (the player's room is one of the dungeon's)
 */
public class SaveGame implements Serializable {

    // The tests set this property, so they can't overwrite a real save
    private static final Path SAVE_FILE = Paths.get(System.getProperty("darklighter.save_dir", "save_game"), "save.ser");

    private final Player player;
    private final Dungeon dungeon;
    private final int room_number;
    private final int enemies_killed;
    private final int rooms_encountered;
    private final EventLog event_log;

    private SaveGame() {
        player = Darklighter.player;
        dungeon = Darklighter.dungeon;
        room_number = Darklighter.room_number;
        enemies_killed = Darklighter.enemies_killed;
        rooms_encountered = Darklighter.rooms_encountered;
        event_log = Darklighter.event_log;
    }

    public static boolean exists() {
        return Files.exists(SAVE_FILE);
    }

    /**
     * Saves the current run, replacing the last save
     * Written to a temporary file first, so the last save survives if this one fails
     */
    public static void save() throws IOException {
        Files.createDirectories(SAVE_FILE.getParent());
        Path unfinished = SAVE_FILE.resolveSibling("save.tmp");

        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(unfinished)))) {
            out.writeObject(new SaveGame());
        }
        Files.move(unfinished, SAVE_FILE, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Puts the saved run back, nothing changes if it can't be read
     */
    public static void load() throws IOException, ClassNotFoundException {
        SaveGame saved;
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(SAVE_FILE)))) {
            saved = (SaveGame) in.readObject();
        }

        Darklighter.player = saved.player;
        Darklighter.dungeon = saved.dungeon;
        Darklighter.room_number = saved.room_number;
        Darklighter.enemies_killed = saved.enemies_killed;
        Darklighter.rooms_encountered = saved.rooms_encountered;
        Darklighter.event_log = saved.event_log;
    }
}
