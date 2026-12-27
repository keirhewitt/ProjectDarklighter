package com.company;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * Extend this to test anything in the game. Before each test it:
 *  - starts a new run, with the player in room 1
 *  - uses an empty, temporary save folder (never the real one)
 *  - captures what the game prints, see printed()
 *
 * Use type() to answer prompts, before calling the code that asks for them. If the game asks for more than was
 * typed, the test fails with "No line found".
 *
 * Tests are read to review the game's rules, so:
 *  - name each test after the rule it checks
 *  - give numbers a name, and use the game's own constants for them if there are any
 */
abstract class GameTest {

    protected static final String ENTER = "";
    protected static final String YES = "y";
    protected static final String NO = "n";

    protected static final Tile CENTRE_TILE = new Tile(Room.SIZE / 2, Room.SIZE / 2);

    private static final Path TEMP_FOLDER;

    protected static final Path SAVE_FOLDER;
    protected static final Path SAVE_FILE;

    protected static final String PLAYER_NAME = "Bob";

    // The game only reads this setting once, so it has to be set before anything else happens
    static {
        try {
            TEMP_FOLDER = Files.createTempDirectory("darklighter-test");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        SAVE_FOLDER = TEMP_FOLDER.resolve("save_game");
        SAVE_FILE = SAVE_FOLDER.resolve("save.ser");
        System.setProperty("darklighter.save_dir", SAVE_FOLDER.toString());
        Darklighter.pauses = false;
        Runtime.getRuntime().addShutdownHook(new Thread(() -> delete(TEMP_FOLDER)));
    }

    private final PrintStream console = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    protected Player player;

    @BeforeEach
    void start_new_run() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        type();
        delete(SAVE_FOLDER);

        DB_.registerGameResources();
        Darklighter.start_run(PLAYER_NAME);
        player = Darklighter.player;
        output.reset();
    }

    @AfterEach
    void restore_console() {
        System.setOut(console);
    }

    /**
     * A tile in a room, x goes down the map and y goes across it
     */
    protected record Tile(int x, int y) {
        Tile north() { return new Tile(x - 1, y); }
        Tile south() { return new Tile(x + 1, y); }
        Tile west()  { return new Tile(x, y - 1); }
        Tile east()  { return new Tile(x, y + 1); }
    }

    /**
     * Turns every door and encounter in the player's room into a free tile, so nothing gets in the way
     */
    protected void make_room_empty() {
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) {
                player.getCurrent_room().encounter_completed(x, y);
            }
        }
    }

    protected Tile players_tile() {
        return new Tile(player.getCurrent_pos_x(), player.getCurrent_pos_y());
    }

    protected static int health_of(Character character) {
        return character.getHealth().getStat_level();
    }

    /**
     * A weak enemy, for the player to fight
     */
    protected Enemy rat() {
        int first_room = 1;                             // Enemies are weakest here
        return new Enemy("Rat", "Rat", player, first_room);
    }

    protected void step_north() throws Exception { Darklighter.move(player::move_north); }

    protected void step_south() throws Exception { Darklighter.move(player::move_south); }

    /**
     * Sets both current and maximum health, so the character isn't wounded
     */
    protected static void set_full_health(Character character, int health) {
        character.getMaxHealth().setStat_level(health);
        character.getHealth().setStat_level(health);
    }

    /**
     * Everything the player will enter, replacing anything typed earlier
     */
    protected static void type(String... lines) {
        StringBuilder typed = new StringBuilder();
        for (String line : lines) { typed.append(line).append("\n"); }
        Darklighter.INPUT = new Scanner(typed.toString());
    }

    /**
     * Everything the game has printed during this test
     */
    protected String printed() {
        return output.toString(StandardCharsets.UTF_8);
    }

    /**
     * An item that only does what its types say, or nothing at all if there are none
     */
    protected static Item item(String name, ItemType... types) {
        double weight = 1.0;
        int value = 1;
        boolean heals = false;
        int healing_amount = 0;
        return new Item(name, "A test item.", weight, value, heals, healing_amount, types);
    }

    private static void delete(Path path) {
        if (!Files.exists(path)) {
            return;
        }
        try (Stream<Path> files = Files.walk(path)) {
            files.sorted(Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
