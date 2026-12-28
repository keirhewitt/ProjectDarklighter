package com.company;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Run this instead of Darklighter to try something out by hand, without playing through random rooms to reach it.
 *
 * It is the real game, started in a scenario you choose from a menu, that is exactly the same every time:
 *  - the same rolls come up, as long as you do the same things
 *  - nothing waits, so it is quick to try things
 *  - it saves to a temporary folder, so it can't touch a real save
 *
 * Enter 'r' to start the scenario again. If you die, you go back to the menu.
 * To add a scenario, write a method like throwing() and add it to SCENARIOS.
 */
public class Sandbox {

    record Scenario(String name, Runnable set_up) {}

    static final Scenario THROWING = new Scenario("Throwing", Sandbox::throwing);
    private static final List<Scenario> SCENARIOS = List.of(THROWING);

    static final String RESTART = "r";
    static final int MIDDLE = Room.SIZE / 2;
    private static final int FIRST_ROOM = 1;                // Enemies are weakest here
    private static final long SEED = 1;                     // Change it to get a different player, enemy and rolls

    public static void main(String[] args) throws IOException, InterruptedException {
        // Before anything else, as the game only reads this once
        System.setProperty("darklighter.save_dir", Path.of(System.getProperty("java.io.tmpdir"), "darklighter-sandbox").toString());
        Darklighter.pauser = milliseconds -> {};

        while (true) {                                      // Until the player quits
            start(choose_scenario());
            Darklighter.take_turns_until_death();
            IO.player_death();
            IO.enter_continue();
        }
    }

    static Scenario choose_scenario() {
        System.out.println();
        System.out.println(label(" SANDBOX ") + " Choose a scenario:");
        IO.print_menu(SCENARIOS.stream().map(Scenario::name).toArray(String[]::new));
        return SCENARIOS.get(IO.read_choice(SCENARIOS.size()) - 1);
    }

    static void start(Scenario scenario) {
        Dice.use_seed(SEED);
        DB_.registerGameResources();                        // Again, in case any items were changed last time
        Darklighter.start_run("Tester");
        Darklighter.extra_commands = Map.of(RESTART, () -> start(scenario));
        scenario.set_up().run();
    }

    private static String label(String text) {
        return StyleHelper.style(text, StyleHelper.BG_YELLOW, StyleHelper.BLACK, StyleHelper.BOLD);
    }

    /**
     * An enemy in the middle of the room, and one of every ordinary item to throw at it
     */
    private static void throwing() {
        Room room = enter_open_room(THROWING);
        room.place_enemy(new Enemy("Rat", "Rat", Darklighter.player, FIRST_ROOM), MIDDLE, MIDDLE);

        DB_.NORMAL_ITEM.values().forEach(Darklighter.player::add_to_inventory);
        Darklighter.player.add_to_inventory(DB_.getWeapon("Stone Cudgel"));     // Too heavy to throw far
    }

    private static Room enter_open_room(Scenario scenario) {
        Room room = new OpenRoom(Darklighter.player, scenario.name());
        room.enter_room();
        return room;
    }

    /**
     * An empty room with no way out, where the player can see everything. It always says that this is a sandbox
     */
    private static class OpenRoom extends Room {

        private final String scenario_name;

        OpenRoom(Player player, String scenario_name) {
            super(player);
            this.scenario_name = scenario_name;
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) { encounter_completed(x, y); }      // Doors too
            }
        }

        @Override
        protected boolean is_visible(int x, int y) { return true; }

        @Override
        public void print_grid() {
            super.print_grid();
            System.out.println(label(" SANDBOX: " + scenario_name + " ") + " '" + RESTART + "' - restart, 'q' - quit");
        }
    }
}
