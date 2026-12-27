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
    // The player's moves in a fight. A feint never does any damage
    protected static final String ATTACK = "1";
    protected static final String BLOCK = "2";
    protected static final String FEINT = "3";
    protected static final String HEAL = "4";
    protected static final String CHANGE_WEAPON = "5";
    protected static final String FLEE = "6";

    protected static final int PLENTY_OF_HEALTH = 10_000;
    protected static final int UNBEATABLE_STRENGTH = 100;
    private static final int MORE_ROUNDS_THAN_ANY_FIGHT_NEEDS = 500;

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
        Runtime.getRuntime().addShutdownHook(new Thread(() -> delete(TEMP_FOLDER)));
    }

    private final PrintStream console = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    protected Player player;

    @BeforeEach
    void start_new_run() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        Darklighter.pauser = milliseconds -> {};        // Don't wait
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
     * Removes every door, enemy and encounter from the player's room, so nothing gets in the way
     */
    protected void make_room_empty() {
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) {
                player.getCurrent_room().encounter_completed(x, y);
                player.getCurrent_room().remove_enemy(x, y);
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
     * Types the same answers for every round. Fights have random rolls, so there's no telling how many rounds it takes
     */
    protected static void type_every_round(String... answers) {
        type(Collections.nCopies(MORE_ROUNDS_THAN_ANY_FIGHT_NEEDS, String.join("\n", answers)).toArray(new String[0]));
    }

    protected String number_of_ability(String name) {
        for (Map.Entry<Integer, Ability> ability : player.compile_active_abilities_and_return().entrySet()) {
            if (ability.getValue().getName().equals(name)) {
                return String.valueOf(ability.getKey());
            }
        }
        throw new AssertionError("The player can't use " + name);
    }

    /**
     * The player will punch until the enemy is dead. An enemy this weak dies from any hit, and never runs away
     * @param answers_after_the_fight - "y" or "n" only, as any punches left over have to be skipped
     */
    protected void let_player_win_against(Enemy enemy, String... answers_after_the_fight) {
        set_full_health(enemy, 1);
        set_full_health(player, PLENTY_OF_HEALTH);
        player.setStrength(UNBEATABLE_STRENGTH);
        player.unequip_weapon();                        // Leaves the player with their fists

        List<String> answers = new ArrayList<>();
        for (int round = 0; round < MORE_ROUNDS_THAN_ANY_FIGHT_NEEDS; round++) {
            answers.add(ATTACK);
            answers.add(number_of_ability("Punch"));
        }
        answers.addAll(List.of(answers_after_the_fight));
        type(answers.toArray(new String[0]));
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
