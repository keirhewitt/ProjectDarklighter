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
 * Use type() to answer prompts, one line at a time, before calling the code that asks for them.
 */
abstract class GameTest {

    private static final Deque<String> TYPED = new ArrayDeque<>();
    private static final Path TEMP_FOLDER;

    protected static final Path SAVE_FOLDER;
    protected static final Path SAVE_FILE;

    // The game reads both of these once, when its classes load, so they have to be set up before anything else
    static {
        try {
            TEMP_FOLDER = Files.createTempDirectory("darklighter-test");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        SAVE_FOLDER = TEMP_FOLDER.resolve("save_game");
        SAVE_FILE = SAVE_FOLDER.resolve("save.ser");
        System.setProperty("darklighter.save_dir", SAVE_FOLDER.toString());
        System.setIn(new TypedInput());
        Runtime.getRuntime().addShutdownHook(new Thread(() -> delete(TEMP_FOLDER)));
    }

    private final PrintStream console = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    protected Player player;

    @BeforeEach
    void start_new_run() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        TYPED.clear();
        delete(SAVE_FOLDER);

        DB_.registerGameResources();
        player = new Player("Bob", "Human");
        Darklighter.player = player;
        Darklighter.dungeon = new Dungeon(player);
        Darklighter.room_number = 1;
        Darklighter.enemies_killed = 0;
        Darklighter.rooms_encountered = 0;
        Darklighter.dungeon.get_room(1).enter_room();
        output.reset();
    }

    @AfterEach
    void restore_console() {
        System.setOut(console);
    }

    /**
     * Lines the player will enter, use "" for just pressing Enter
     */
    protected static void type(String... lines) {
        TYPED.addAll(Arrays.asList(lines));
    }

    /**
     * Everything the game has printed during this test
     */
    protected String printed() {
        return output.toString(StandardCharsets.UTF_8);
    }

    /**
     * A plain item with nothing special about it
     */
    protected static Item item(String name) {
        return new Item(name, "A test item.", 1.0, 1, false, 0, new ItemType[]{ItemType.NA});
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

    /**
     * Hands over one typed line at a time. Fails the test if the game asks for more, rather than waiting forever
     */
    private static class TypedInput extends InputStream {
        private byte[] line = new byte[0];
        private int position = 0;

        @Override
        public int read() {
            if (position == line.length) {
                if (TYPED.isEmpty()) {
                    throw new AssertionError("The game asked for input that the test didn't type()");
                }
                line = (TYPED.remove() + "\n").getBytes(StandardCharsets.UTF_8);
                position = 0;
            }
            return line[position++] & 0xff;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) {
            int count = 0;
            do {
                buffer[offset + count++] = (byte) read();
            } while (count < length && position < line.length);
            return count;
        }
    }
}
