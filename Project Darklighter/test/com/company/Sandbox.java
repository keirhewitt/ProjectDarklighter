package com.company;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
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
 * Enter 'r' to start the scenario again, or 'q' to choose another. If you die, you go back to the menu too.
 * Enter 'fog' to turn fog of war on or off. Restarting doesn't change it.
 * There is a scenario for each type of room too. Enter 'n' there for a different one. Their doors never open.
 * To add a scenario, write a method like throwing() and add it to SCENARIOS.
 */
public class Sandbox {

    record Scenario(String name, Runnable set_up) {}

    static final Scenario THROWING = new Scenario("Throwing", Sandbox::throwing);
    static final Scenario MOVING_ENEMIES = new Scenario("Moving enemies", Sandbox::moving_enemies);
    static final Scenario THROWING_IN_A_FIGHT = new Scenario("Throwing in a fight", Sandbox::throwing_in_a_fight);
    static final Scenario EVERY_KIND_OF_ITEM = new Scenario("Every kind of item", Sandbox::every_kind_of_item);
    static final Scenario THROWING_POTIONS = new Scenario("Throwing potions, oil and fire", Sandbox::throwing_potions);
    static final Scenario EVENTS = new Scenario("Events: '1' hole, '2' trapped hoard, '3' altar, 'h' high stats, 'l' low stats", Sandbox::events);
    static final Scenario ORDINARY_ROOM = new Scenario("Ordinary room", Sandbox::ordinary_room);
    static final Scenario HALLWAY = new Scenario("Hallway", Sandbox::hallway);
    static final Scenario RIVER_ROOM = new Scenario("River room", Sandbox::river_room);
    static final List<Scenario> SCENARIOS = List.of(THROWING, MOVING_ENEMIES, THROWING_IN_A_FIGHT, EVERY_KIND_OF_ITEM, THROWING_POTIONS, EVENTS,
            ORDINARY_ROOM, HALLWAY, RIVER_ROOM);

    static final String RESTART = "r";
    static final String NEW_ROOM = "n";
    static final String TOGGLE_FOG = "fog";
    static final String CHOOSE_SCENARIO = "q";              // Instead of quitting, which the menu does
    static final int MIDDLE = Room.SIZE / 2;
    private static final int HEALTH_FOR_A_LONG_FIGHT = 40;
    private static final int PLENTY = 20;                   // Of each item, so they don't run out
    private static final int FIRST_ROOM = 1;                // Enemies are weakest here, and there is always at least one
    private static final int SECOND_ROOM = 2;               // The first that can be a hallway or have a river
    private static boolean fog_of_war;                      // Hides everything that isn't next to the player or lit
    private static final long SEED = 1;                     // Change it to get a different player, enemy and rolls

    public static void main(String[] args) throws IOException, InterruptedException {
        // Before anything else, as the game only reads this once
        System.setProperty("darklighter.save_dir", Path.of(System.getProperty("java.io.tmpdir"), "darklighter-sandbox").toString());
        Darklighter.pauser = milliseconds -> {};

        while (true) {                                      // Until the player quits from the menu
            start(choose_scenario());
            Darklighter.take_turns_until_death();
            IO.player_death();
            IO.enter_continue();
        }
    }

    /**
     * Closes the sandbox if they don't want one
     */
    static Scenario choose_scenario() {
        System.out.println();
        System.out.println(label(" SANDBOX ") + " Choose a scenario, or '" + IO.CANCEL + "' to quit:");
        IO.print_menu(SCENARIOS.stream().map(Scenario::name).toArray(String[]::new));
        int choice = IO.read_choice_or_cancel(SCENARIOS.size());
        if (choice == IO.CANCELLED) { System.exit(0); }
        return SCENARIOS.get(choice - 1);
    }

    /**
     * Starts with fog of war only where the real game has it
     */
    static void start(Scenario scenario) {
        fog_of_war = scenario == ORDINARY_ROOM;
        start(scenario, SEED);
    }

    private static void start(Scenario scenario, long seed) {
        Dice.use_seed(seed);
        DB_.registerGameResources();                        // Again, in case any items were changed last time
        Darklighter.start_run("Tester");
        Darklighter.extra_commands = Map.of(
                RESTART, () -> start(scenario, seed),
                TOGGLE_FOG, () -> fog_of_war = !fog_of_war,
                CHOOSE_SCENARIO, () -> start(choose_scenario()));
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

    /**
     * For looking through the menus. There is an enemy to the north ('w'), and the ingredients to brew something ('f')
     */
    private static void every_kind_of_item() {
        Player player = Darklighter.player;
        Room room = enter_open_room(EVERY_KIND_OF_ITEM, false);
        room.place_enemy(enemy("Rat"), player.getCurrent_pos_x() - 1, player.getCurrent_pos_y());

        player.add_to_inventory(new Weapon(DB_.getWeapon("Stone Cudgel")));
        player.add_to_inventory(new Armour(DB_.ARMOUR.get("Iron Chain-Body")));
        player.add_to_inventory(DB_.SHIELD.values().iterator().next());
        player.add_to_inventory(new Currency(25));
        for (String name : List.of("Torch", "Cloth", "Hammer")) {
            player.add_to_inventory(new Item(DB_.NORMAL_ITEM.get(name)));
        }

        Item two_vials = new Item(DB_.NORMAL_ITEM.get("Vial"));
        two_vials.increaseQuantity(1);
        player.add_to_inventory(two_vials);
        Ingredient[] recipe = player.get_alchemy().menial_poison.getRecipe();
        for (Ingredient ingredient : recipe) { player.add_to_inventory(new Ingredient(ingredient)); }
        player.add_to_inventory(brew(recipe, new Item(DB_.NORMAL_ITEM.get("Vial"))));
    }

    /**
     * An enemy that stands still within reach to the north ('w'), and every potion to throw at it. They can be drunk too
     */
    private static void throwing_potions() {
        Player player = Darklighter.player;
        Room room = enter_open_room(THROWING_POTIONS, false);
        Enemy rat = enemy("Rat");
        rat.getMaxHealth().setStat_level(HEALTH_FOR_A_LONG_FIGHT);
        rat.getHealth().setStat_level(HEALTH_FOR_A_LONG_FIGHT);
        room.place_enemy(rat, MIDDLE, player.getCurrent_pos_y());

        for (Formula formula : player.get_alchemy().every_recipe()) {
            if (formula.shatters()) { player.add_to_inventory(brew(formula.getRecipe(), new Item(DB_.NORMAL_ITEM.get("Vial")))); }
        }
        Item lit_torch = new Item(DB_.NORMAL_ITEM.get("Torch"));
        lit_torch.set_alight();
        carry_plenty_of(lit_torch);
        carry_plenty_of(new Item(DB_.NORMAL_ITEM.get("Oil")));
    }

    /**
     * Any event can be started from the map, as often as you like. Stats decide which choices there are
     */
    private static void events() {
        Player player = Darklighter.player;
        enter_open_room(EVENTS, false);
        carry_every_ordinary_item();
        player.add_to_inventory(Darklighter.encounter.generate_valuable_item());

        Map<String, Runnable> commands = new HashMap<>(Darklighter.extra_commands);
        commands.put("1", () -> start_event(new Hole(player)));
        commands.put("2", () -> start_event(new TrappedHoard(player)));
        commands.put("3", () -> start_event(new AltarsBargain(player)));
        commands.put("h", () -> set_every_stat(Player.HIGH_STAT));
        commands.put("l", () -> set_every_stat(Player.LOW_STAT));
        Darklighter.extra_commands = commands;
    }

    private static void start_event(Event event) {
        if (event.can_happen()) {
            event.happen();
        } else {
            System.out.println("The altar has nothing left to offer. Restart to try it again.");
            IO.enter_continue();
        }
    }

    private static void set_every_stat(int level) {
        for (Stat stat : Darklighter.player.stats_that_grow()) { stat.setStat_level(level); }
    }

    private static void ordinary_room() {
        enter_locked_room(ORDINARY_ROOM, FIRST_ROOM, new Room(Darklighter.player) {
            @Override
            protected boolean is_visible(int x, int y) { return !fog_of_war || is_near_player_or_lit(x, y); }

            @Override
            public void print_grid() {
                super.print_grid();
                print_room_label(ORDINARY_ROOM);
            }
        });
    }

    private static void hallway() {
        enter_locked_room(HALLWAY, SECOND_ROOM, new RoomHallway(Darklighter.player) {
            @Override
            protected boolean is_visible(int x, int y) { return !fog_of_war || is_near_player_or_lit(x, y); }

            @Override
            public void print_grid() {
                super.print_grid();
                print_room_label(HALLWAY);
            }
        });
    }

    private static void river_room() {
        enter_locked_room(RIVER_ROOM, SECOND_ROOM, new RoomRiver(Darklighter.player) {
            @Override
            protected boolean is_visible(int x, int y) { return !fog_of_war || is_near_player_or_lit(x, y); }

            @Override
            public void print_grid() {
                super.print_grid();
                print_room_label(RIVER_ROOM);
            }
        });
    }

    /**
     * A room exactly as it is in the real game, except that its doors never open
     */
    private static void enter_locked_room(Scenario scenario, int room_number, Room room) {
        room.spawn_enemies(room_number);
        room.enter_room();
        Darklighter.doors_open = false;

        long seed_for_another_room = new Dice().manualDiceRoll(Integer.MAX_VALUE);
        Map<String, Runnable> commands = new HashMap<>(Darklighter.extra_commands);
        commands.put(NEW_ROOM, () -> start(scenario, seed_for_another_room));
        Darklighter.extra_commands = commands;
    }

    private static void print_room_label(Scenario scenario) {
        print_label(scenario.name(), ", '" + NEW_ROOM + "' - another room like this");
    }

    private static void print_label(String scenario_name, String more_commands) {
        System.out.println(label(" SANDBOX: " + scenario_name + " ") + " '" + RESTART + "' - restart" + more_commands
                + ", '" + TOGGLE_FOG + "' - turn " + (fog_of_war ? "off" : "on") + " fog of war, '" + CHOOSE_SCENARIO + "' - choose another scenario");
    }

    private static Formula brew(Ingredient[] recipe, Item container) {
        Alchemy alchemy = Darklighter.player.get_alchemy();
        for (int i = 0; i < recipe.length; i++) { alchemy.setIngredient(i + 1, recipe[i]); }
        Formula formula = alchemy.craft_formula(container);
        alchemy.reset_ingredients();
        return formula;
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
     * An empty room with no way out, where the player can see everything unless they turn on fog of war. It always says that this is a sandbox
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
        protected boolean is_visible(int x, int y) { return !fog_of_war || is_near_player_or_lit(x, y); }

        @Override
        public void tick_and_move_enemies() {
            if (enemies_move) { super.tick_and_move_enemies(); } else { tick(); }
        }

        @Override
        public void print_grid() {
            super.print_grid();
            print_label(scenario_name, "");
        }
    }
}
