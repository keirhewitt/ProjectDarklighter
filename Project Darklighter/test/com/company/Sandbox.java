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
    static final Scenario MOVING_ENEMIES = new Scenario("Moving enemies", Sandbox::moving_enemies);
    static final Scenario THROWING_IN_A_FIGHT = new Scenario("Throwing in a fight", Sandbox::throwing_in_a_fight);
    private static final List<Scenario> SCENARIOS = List.of(THROWING, MOVING_ENEMIES, THROWING_IN_A_FIGHT);

    static final String RESTART = "r";
    static final int MIDDLE = Room.SIZE / 2;
    private static final int HEALTH_FOR_A_LONG_FIGHT = 40;
    private static final int PLENTY = 20;                   // Of each item, so they don't run out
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
     * An enemy that stands still in the middle of the room, and one of every ordinary item to throw at it
     */
    private static void throwing() {
        Room room = enter_open_room(THROWING, false);
        room.place_enemy(enemy("Rat"), MIDDLE, MIDDLE);
        carry_every_ordinary_item();
        Darklighter.player.add_to_inventory(DB_.getWeapon("Stone Cudgel"));     // Too heavy to throw far
    }

    /**
     * Two enemies at the far side of the room, who wander until the player gets close. There are things to burn too,
     * to see how they deal with fire
     */
    private static void moving_enemies() {
        Room room = enter_open_room(MOVING_ENEMIES, true);
        room.place_enemy(enemy("Rat"), 0, 0);
        room.place_enemy(enemy("Goblin"), 0, Room.SIZE - 1);
        carry_every_ordinary_item();
    }

    /**
     * Step north ('w') to fight an enemy, with fire, oil and heavy things to throw at it
     */
    private static void throwing_in_a_fight() {
        Player player = Darklighter.player;
        Room room = enter_open_room(THROWING_IN_A_FIGHT, false);
        Enemy rat = enemy("Rat");
        room.place_enemy(rat, player.getCurrent_pos_x() - 1, player.getCurrent_pos_y());
        for (Character fighter : List.of(player, rat)) {
            fighter.getMaxHealth().setStat_level(HEALTH_FOR_A_LONG_FIGHT);
            fighter.getHealth().setStat_level(HEALTH_FOR_A_LONG_FIGHT);
        }

        for (String name : List.of("Torch", "Oil", "Cloth")) {
            Item lit = new Item(DB_.NORMAL_ITEM.get(name));
            lit.set_alight();
            carry_plenty_of(lit);
            carry_plenty_of(new Item(DB_.NORMAL_ITEM.get(name)));
        }
        carry_plenty_of(new Item(DB_.NORMAL_ITEM.get("Hammer")));
        carry_plenty_of(new Weapon(DB_.getWeapon("Stone Cudgel")));
    }

    private static void carry_plenty_of(Item item) {
        item.increaseQuantity(PLENTY - item.getQuantity());
        Darklighter.player.add_to_inventory(item);
    }

    private static Enemy enemy(String name) { return new Enemy(name, name, Darklighter.player, FIRST_ROOM); }

    private static void carry_every_ordinary_item() {
        DB_.NORMAL_ITEM.values().forEach(Darklighter.player::add_to_inventory);
    }

    private static Room enter_open_room(Scenario scenario, boolean enemies_move) {
        Room room = new OpenRoom(Darklighter.player, scenario.name(), enemies_move);
        room.enter_room();
        return room;
    }

    /**
     * An empty room with no way out, where the player can see everything. It always says that this is a sandbox
     */
    private static class OpenRoom extends Room {

        private final String scenario_name;
        private final boolean enemies_move;

        OpenRoom(Player player, String scenario_name, boolean enemies_move) {
            super(player);
            this.scenario_name = scenario_name;
            this.enemies_move = enemies_move;
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) { encounter_completed(x, y); }      // Doors too
            }
        }

        @Override
        protected boolean is_visible(int x, int y) { return true; }

        @Override
        public void tick_and_move_enemies() {
            if (enemies_move) { super.tick_and_move_enemies(); } else { tick(); }
        }

        @Override
        public void print_grid() {
            super.print_grid();
            System.out.println(label(" SANDBOX: " + scenario_name + " ") + " '" + RESTART + "' - restart, 'q' - quit");
        }
    }
}
