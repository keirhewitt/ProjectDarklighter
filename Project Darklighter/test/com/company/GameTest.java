package com.company;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Extend this to test anything in the game. Before each test it:
 *  - starts a new run, with the player in room 1
 *  - uses an empty, temporary save folder (never the real one)
 *  - captures what the game prints, see printed()
 *  - stops enemies wandering, unless the test calls make_happen(Gamble.ENEMY_WANDERS). Ones close to the player still hunt them
 *  - leaves no lights lying around the dungeon, see Gamble.LIGHT_SOURCE_APPEARS
 *
 * Use type() to answer prompts, before calling the code that asks for them. If the game asks for more than was
 * typed, the test fails with "No line found".
 *
 * Tests predict exactly what happens, so choose what the dice roll instead of repeating something until it happens:
 *  - make_happen() and prevent() decide a Gamble, i.e. make_happen(Gamble.CRITICAL_HIT)
 *  - roll_highest_numbers() and roll_lowest_numbers() decide everything else, like damage and stats
 *  - leave_nothing_to_chance() prevents every gamble and rolls the highest numbers. Start with this in a fight
 *
 * Tests are read to review the game's rules, so:
 *  - name each test after the rule it checks
 *  - give numbers a name, and use the game's own constants for them if there are any
 */
abstract class GameTest {

    protected static final String ENTER = "";
    protected static final String YES = "y";
    protected static final String NO = "n";
    protected static final String CANCEL = IO.CANCEL;
    // The player's moves in a fight. A feint never does any damage
    protected static final String ATTACK = "1";
    protected static final String BLOCK = "2";
    protected static final String FEINT = "3";
    protected static final String HEAL = "4";
    protected static final String CHANGE_WEAPON = "5";
    protected static final String THROW = "6";
    protected static final String FLEE = "7";
    protected static final String COMBAT_PROFILE = "8";            // Only offered when the player can't tell what's coming

    protected static final int PLENTY_OF_HEALTH = 10_000;
    protected static final int UNBEATABLE_STRENGTH = 100;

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

    private final Map<Gamble, Boolean> decided = new EnumMap<>(Gamble.class);
    private final Map<Gamble, Double> last_chances = new EnumMap<>(Gamble.class);

    @BeforeEach
    void start_new_run() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        Darklighter.pauser = milliseconds -> {};        // Don't wait
        Dice.number_roller = Dice.RANDOM_NUMBER;
        Dice.gambler = this::gamble;
        prevent(Gamble.ENEMY_WANDERS, Gamble.LIGHT_SOURCE_APPEARS);
        Message.player_answered();                      // So nothing waits for the last test's messages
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

    private boolean gamble(Gamble gamble, double chance) {
        last_chances.put(gamble, chance);
        return decided.containsKey(gamble) ? decided.get(gamble) : Dice.RANDOM_GAMBLE.test(gamble, chance);
    }

    /**
     * From now on these always happen, unless there is no chance of it at all
     */
    protected void make_happen(Gamble... gambles) {
        for (Gamble gamble : gambles) { decided.put(gamble, true); }
    }

    /**
     * From now on these never happen
     */
    protected void prevent(Gamble... gambles) {
        for (Gamble gamble : gambles) { decided.put(gamble, false); }
    }

    /**
     * How likely this was the last time it was rolled, from 0 to 1
     */
    protected double last_chance_of(Gamble gamble) {
        assertTrue(last_chances.containsKey(gamble), gamble + " was never rolled");
        return last_chances.get(gamble);
    }

    protected static void roll_highest_numbers() { Dice.number_roller = (lowest, highest) -> highest; }

    protected static void roll_lowest_numbers() { Dice.number_roller = (lowest, highest) -> lowest; }

    protected void leave_nothing_to_chance() {
        prevent(Gamble.values());
        roll_highest_numbers();
    }

    /**
     * Makes this character go first in a fight, as long as both roll their highest numbers
     */
    protected static void make_quicker(Character quicker, Character slower) {
        slower.setInitiative(1);
        quicker.setInitiative(2);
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

    protected static List<Enemy> enemies_in(Room room) {
        List<Enemy> enemies = new ArrayList<>();
        for (int x = 0; x < Room.SIZE; x++) {
            for (int y = 0; y < Room.SIZE; y++) {
                if (room.enemy_at(x, y) != null) { enemies.add(room.enemy_at(x, y)); }
            }
        }
        return enemies;
    }

    protected Tile players_tile() {
        return new Tile(player.getCurrent_pos_x(), player.getCurrent_pos_y());
    }

    protected static void go_to_the_next_room() { go_through_door_to(Darklighter.room_number + 1); }

    protected static void go_back_a_room() { go_through_door_to(Darklighter.room_number - 1); }

    private static void go_through_door_to(int room_number) {
        for (Direction side : Direction.values()) {
            if (leads_to(side, room_number)) {
                Darklighter.go_through(side);
                return;
            }
        }
        throw new AssertionError("There is no door to room " + room_number);
    }

    private static boolean leads_to(Direction side, int room_number) {
        Room room = Darklighter.player.getCurrent_room();
        return room.has_door(side) && room.room_through(side) == room_number;
    }

    /**
     * Where the door on this side of any room is
     */
    protected static Tile doorway(Direction side) { return new Tile(Room.door_x(side), Room.door_y(side)); }

    protected static int health_of(Character character) {
        return character.getHealth().getStat_level();
    }

    /**
     * A weak enemy, for the player to fight
     */
    protected Enemy rat() {
        int first_room = 1;                             // Enemies are weakest here
        Enemy rat = new Enemy("Rat", "Rat", player, first_room);
        rat.set_off_hand(null);                         // Some enemies use two weapons, which gives them other abilities
        rat.set_weapon_master(false);
        return rat;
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
     * Enters these commands on the map, and stops when the game asks for another
     */
    protected static void play(String... commands) {
        type(commands);
        assertThrows(NoSuchElementException.class, Darklighter::take_turns_until_death);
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
     * The player will kill the enemy with their first punch, and nothing is left to chance
     * @param answers_after_the_fight - to any other prompts
     */
    protected void let_player_win_against(Enemy enemy, String... answers_after_the_fight) {
        leave_nothing_to_chance();
        set_full_health(enemy, 1);
        set_full_health(player, PLENTY_OF_HEALTH);
        player.setStrength(UNBEATABLE_STRENGTH);
        player.unequip_weapon();                        // Leaves the player with their fists

        List<String> answers = new ArrayList<>(List.of(ATTACK, number_of_ability("Punch")));
        answers.addAll(List.of(answers_after_the_fight));
        type(answers.toArray(new String[0]));
    }

    /**
     * Everything the game has printed during this test, without any colours, as those can be in the middle of a sentence
     */
    protected String printed() { return without_colour(printed_in_colour()); }

    protected static String without_colour(String text) { return StyleHelper.without_colour(text); }

    protected String printed_in_colour() { return output.toString(StandardCharsets.UTF_8); }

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
