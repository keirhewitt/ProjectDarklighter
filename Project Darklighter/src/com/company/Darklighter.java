package com.company;

import java.io.*;
import java.util.Map;
import java.util.Scanner;
import java.util.function.IntConsumer;

/**
 * All exceptions will later be more specific and useful
 */
public class Darklighter  implements java.io.Serializable{

    public static Scanner INPUT = new Scanner(System.in);         // Not final, so tests can type into it
    public static Player player = null;
    public static DB_ db_ = new DB_();
    public static int enemies_killed = 0;
    public static int rooms_encountered = 0;
    public static Encounter encounter = new Encounter();
    private static final Dice dice = new Dice();
    static boolean doors_open = true;                             // The sandbox locks them, as there is nowhere to go
    static Boolean fog_of_war = null;                       // The sandbox can turn it on or off. Otherwise each type of room decides
    static Runnable under_map = () -> {};                   // What the sandbox prints there
    static final double CHANCE_THAT_EVENT_HAS_CHOICES = 0.5;       // Otherwise the player finds something
    public static int room_number = 1;
    static final int XP_PER_DEPTH = 10;                     // For reaching a new room, more the further in it is
    public static Dungeon dungeon = null;
    public static EventLog event_log = new EventLog();
    public static IntConsumer pauser = Darklighter::sleep;        // Tests replace this, so they don't have to wait
    static Map<String, Runnable> extra_commands = Map.of();       // Used instead of the usual ones. The real game has none, see Sandbox

    /**
     * Run the main menu
     * @param args
     * @throws IOException
     * @throws InterruptedException
     */
    public static void main(String[] args) throws IOException, InterruptedException {
        main_menu();
    }

    /**
     * Gives the player time to read what was just printed
     */
    public static void pause(int milliseconds) { pauser.accept(milliseconds); }

    private static void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main_menu() throws InterruptedException, IOException {
        boolean status = false;
        do {
            IO.game_intro();

            System.out.println("\n\n\n");
            DB_.registerGameResources();
            System.out.println("\n");

            pause(2000);

            IO.welcome();

            String selection = IO.read_command();
            switch (selection) {
                case "1":
                    newGame();
                    status = true;
                    break;
                case "2":
                    status = loadGame();
                    break;
                case "3":
                    //settings();
                    status = true;
                    break;
                case "4":
                    IO.credits();
                    status = true;
                    break;
                case "5":
                    System.exit(0);
            }

        } while (status == false);

    }

    /**
     * Puts a new player in the first room of a new dungeon, nothing carries over from the last run
     */
    static void start_run(String player_name) {
        doors_open = true;
        fog_of_war = null;
        under_map = () -> {};
        room_number = 1;
        enemies_killed = 0;
        rooms_encountered = 1;
        event_log = new EventLog();

        player = new Player(player_name, "Human");
        dungeon = new Dungeon(player);
        dungeon.get_room(room_number).enter_room();
        event_log.record(player.getName() + " entered the dungeon");
    }

    public static void newGame() throws InterruptedException, IOException {
        IO.new_game();
        start_run(IO.read_text());

        for (int i = 0; i < 9; i++) {
            player.add_to_inventory(db_.generate_random_normal_item());
        }
        player.getInventory().mark_everything_as_seen();            // They have carried it all since the start

        game_loop(true);

    }

    /**
     * Carries on from the last save
     * @return - false if there was nothing to load, so the player can choose something else
     */
    public static boolean loadGame() throws IOException, InterruptedException {
        if (!SaveGame.exists()) {
            System.out.println("There is no saved game to load.");
            IO.enter_continue();
            return false;
        }

        System.out.println("Loading game state....");
        try {
            SaveGame.load();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Your saved game could not be loaded, it may be from an older version of the game. (" + e + ")");
            IO.enter_continue();
            return false;
        }

        System.out.println("Game state loaded.");
        System.out.println();
        System.out.println();
        System.out.println();
        pause(2500);
        System.out.println("Welcome, " +player.shown_name());
        pause(3000);
        IO.clear_screen();
        game_loop(false);
        return true;
    }

    public static void game_loop(boolean new_game) throws InterruptedException, IOException {

        if (new_game) {

            //IO.spawn_intro();

            //pause(10000);

            //IO.room_intro();

            //pause(3000);

            //IO.enter_continue();
        }

        take_turns_until_death();

        IO.player_death();
        System.out.println("Enemies slain - " + enemies_killed);
        System.out.println("Rooms encountered - " + rooms_encountered);
        System.out.println();
        event_log.tell_story();
        IO.enter_continue();                        // The credits clear the screen
        IO.credits();
    }

    static void take_turns_until_death() throws InterruptedException, IOException {
        while (!player.hasDied()) {

            show_map();

            String choice = IO.standard_turn();
            if (extra_commands.containsKey(choice)) {
                extra_commands.get(choice).run();
                continue;
            }

            switch (choice) {
                case "w":
                    move(player::move_north);
                    break;
                case "s":
                    move(player::move_south);
                    break;
                case "d":
                    move(player::move_east);
                    break;
                case "a":
                    move(player::move_west);
                    break;
                case "i":
                    IO.show_player_inventory(player);                       // Show player inventory
                    if (player.getCurrent_room().has_news()) {              // They threw something, nothing else there makes news
                        take_turn_standing_still();
                    }
                    break;
                case "z":
                    wait_a_turn();
                    break;
                case "q":
                    IO.player_quit();                                       // Quits the game, unless saving fails
                    break;
                case "e":
                    System.out.println();
                    System.out.println(player.getCurrent_room());           // Prints current room object
                    System.out.println();
                    System.out.println(player.getCurrent_room().describe_doors());
                    pause(2500);
                    IO.enter_continue();
                    System.out.println("\n\n");
                    break;
                case "m":
                    IO.show_dungeon_map(dungeon, room_number);              // The rooms they have explored
                    IO.enter_continue();
                    break;
                case "c":
                    IO.show_character(player);                              // Stats, equipment and what affects them
                    IO.enter_continue();
                    break;
                case "b":
                    IO.explain_special_abilities(player);                   // When to use each one
                    IO.enter_continue();
                    break;
                case "p":
                    IO.pick_up_items();                                     // Pick up items on this tile
                    IO.enter_continue();
                    break;
                case "f":
                    IO.open_alchemy_crafting();
                    break;
                case "help":
                    IO.print_help();
                    pause(2500);
                    IO.enter_continue();
                    break;
                default:
                    System.out.println("Invalid command.");
                    IO.enter_continue();
                    break;
            }
        }
    }

    /**
     * The player is free to move around again, so any fight or event is over and can't be interrupted by a reward
     */
    static void show_map() {
        dungeon.reward_deaths_in_rooms_the_player_left();
        player.print_room_grid();
    }

    /**
     * Moves the player, which takes a turn unless something was in the way
     */
    static void move(Runnable step) throws IOException, InterruptedException {
        int x = player.getCurrent_pos_x();
        int y = player.getCurrent_pos_y();
        player.remember_position();
        step.run();
        Room room = player.getCurrent_room();           // Before process_tile, as that may lead to another room
        Enemy walked_into = room.enemy_at(player.getCurrent_pos_x(), player.getCurrent_pos_y());

        if (player.getCurrent_pos_x() != x || player.getCurrent_pos_y() != y) {
            pass_turn();
            if (player.hasDied()) {
                return;
            }
        }
        process_tile(walked_into == null);
    }

    static void wait_a_turn() throws IOException, InterruptedException {
        player.getCurrent_room().add_news(player.shown_name() + " waits.");
        take_turn_standing_still();
    }

    /**
     * Something other than moving that takes a turn. Doors and encounters don't start again, but an enemy may arrive
     */
    private static void take_turn_standing_still() throws IOException, InterruptedException {
        player.remember_position();                     // They didn't come from anywhere, see Room.player_runs_back
        pass_turn();

        Enemy enemy = player.getCurrent_room().enemy_at(player.getCurrent_pos_x(), player.getCurrent_pos_y());
        if (enemy != null && !player.hasDied()) {
            meet_enemy(enemy, true);
        }
    }

    private static void pass_turn() {
        event_log.next_turn();
        Room room = player.getCurrent_room();
        room.status_effects_wear_off(player);
        if (player.hasDied()) { return; }
        room.burn(player);                              // Before the tick, so only fire the player could see hurts them
        if (!player.hasDied()) {
            room.tick_and_move_enemies();
            dungeon.rooms_the_player_left_take_a_turn();
        }
    }

    /**
     * Called after the player moves, starts whatever is on the tile they are now on
     * Items lying on a door, enemy or encounter are offered first, as the player may not be on this tile afterwards
     * @param enemy_came_to_player - if there is an enemy here, whether it moved onto this tile after the player
     */
    private static void process_tile(boolean enemy_came_to_player) throws IOException, InterruptedException {
        if (player.on_interactive_tile()) {
            IO.offer_items_here();
        }

        Enemy enemy = player.getCurrent_room().enemy_at(player.getCurrent_pos_x(), player.getCurrent_pos_y());
        if (enemy != null) {
            meet_enemy(enemy, enemy_came_to_player);
        } else if (player.is_encounter()) {
            create_encounter();
        } else if (player.door_here() != null) {
            player.getCurrent_room().print_news();      // They may not see this map again
            IO.at_door(player.door_here());
        }
    }

    /**
     * The player comes out of the matching door in the next room, i.e. going through an east door leads to a west one
     */
    static void go_through(Direction door) {
        room_number = player.getCurrent_room().room_through(door);
        boolean been_here_before = dungeon.get_room(room_number).enter_room(door.opposite());
        if (!been_here_before) {
            rooms_encountered += 1;
            player.recharge_abilities_in_new_room();
            event_log.record(player.getName() + " reached room " + room_number);
            player.add_xp(dungeon.layout.depth_of(room_number) * XP_PER_DEPTH);
        }
    }


    /**
     * Fights the enemy on the player's tile. They leave the map for the fight, and only come back if the player flees
     */
    private static void meet_enemy(Enemy enemy, boolean enemy_came_to_player) throws IOException, InterruptedException {
        player.getCurrent_room().print_news();          // What happened first, as the map won't be shown until after the fight
        Message.ENEMY_ACTION.show(enemy.shown_name() + (enemy_came_to_player
                ? " catches " + player.shown_name() + "!"
                : " stands in " + player.shown_name() + "'s way!"));
        player.getCurrent_room().remove_enemy(player.getCurrent_pos_x(), player.getCurrent_pos_y());
        if (fight(player, enemy)) {
            player.getCurrent_room().place_enemy(enemy, player.getCurrent_pos_x(), player.getCurrent_pos_y());
            player.getCurrent_room().player_runs_back();
        } else if (!player.hasDied()) {
            IO.offer_items_here();                      // What the enemy dropped
        }
        pause(1500);
    }

    /**
     * The player gets the credit however the enemy died, as only they start fires and throw potions
     */
    static void enemy_defeated(Enemy enemy) {
        enemies_killed += 1;
        player.feed_on_death();
        player.add_xp(enemy.getXpReward());
    }

    /**
     * Creates a random encounter, which is either an event with choices or something to find. Enemies are not one of them, see Room.spawn_enemies
     * @throws IOException
     * @throws InterruptedException
     */
    public static void create_encounter() throws IOException, InterruptedException {
        if (dice.happens(Gamble.EVENT_HAS_CHOICES, CHANCE_THAT_EVENT_HAS_CHOICES)) {
            dungeon.next_event().happen();
        } else {
            find_something();
            pause(1500);
        }
        player.complete_encounter();
    }

    private static void find_something() throws IOException, InterruptedException {
        // What type of encounter?
            // Loot
            // Quest?
            // Religious monument/altar?

        int encounter_type = db_.random_loot_chance(6);

        switch (encounter_type) {
            case 1:                                                     // Healing Loot
                IO.pickup_event(encounter.generate_random_healing_item());
                break;
            case 2:                                                     // Weapon
                IO.pickup_event(encounter.generate_random_weapon());
                break;
            case 3:                                                     // Altar
                IO.altar_event(encounter.generate_random_altar());
                break;
            case 4:                                                     // Food
                IO.pickup_event(encounter.generate_food_item());
                break;
            case 5:                                                     // Regular item
                IO.pickup_event(encounter.generate_random_item());
                break;
            case 6:                                                     // Valuable item
                IO.pickup_event(encounter.generate_valuable_item());
                break;
        }
    }

    /**
     * After each round of a fight, fire on this tile hurts both sides and then spreads
     */
    static void fire_burns_fighters(Player player, Enemy enemy) {
        event_log.next_turn();
        Room room = player.getCurrent_room();
        room.burn(enemy);
        room.burn(player);
        if (!player.hasDied()) {
            room.tick();
            dungeon.rooms_the_player_left_take_a_turn();
        }
        room.print_news();
    }

    static void record_kill(Character killer, Character killed, Ability final_attack) {
        event_log.record(killer.getName() + " killed " + killed.getName()
                + " with " + final_attack.what_it_hits_with(killer.getEquipped_weapon().getName()));
    }

    /**
     * @return - true if the player ran away, and the enemy is still alive
     */
    public static boolean fight(Player player, Enemy enemy) throws IOException, InterruptedException {
        Fight fight = new Fight(player, enemy);
        fight.run();
        return fight.player_fled();
    }

}
