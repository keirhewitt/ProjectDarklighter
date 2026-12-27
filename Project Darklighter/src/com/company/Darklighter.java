package com.company;

import java.io.*;
import java.util.Scanner;

/**
 * All exceptions will later be more specific and useful
 */
public class Darklighter  implements java.io.Serializable{

    public static Scanner INPUT = new Scanner(System.in);         // Not final, so tests can type into it
    public static Player player = null;
    public static String selection = "";
    public static DB_ db_ = new DB_();
    public static int enemies_killed = 0;
    public static int rooms_encountered = 0;
    public static Encounter encounter = new Encounter();
    public static int room_number = 1;
    public static Dungeon dungeon = null;
    public static EventLog event_log = new EventLog();
    public static boolean pauses = true;                          // Tests turn this off, so they don't have to wait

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
    public static void pause(int milliseconds) throws InterruptedException {
        if (pauses) {
            Thread.sleep(milliseconds);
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

            String selection = INPUT.nextLine();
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
        boolean status = false;
        do {
            IO.new_game();
            selection = INPUT.nextLine();

            if (!selection.isEmpty()) {

                start_run(selection);

                status = true;

                for (int i = 0; i < 9; i++) {
                    player.add_to_inventory(db_.generate_random_normal_item());
                }
            }
        } while (!status);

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
        System.out.println("Welcome, " +StyleHelper.BLUE + player.getName()+StyleHelper.RESET);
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

        while (!player.hasDied()) {

            player.print_room_grid();

            String choice = IO.standard_turn();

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
                    break;
                case "q":
                    IO.player_quit();                                       // Quits the game, unless saving fails
                    break;
                case "e":
                    System.out.println();
                    System.out.println(player.getCurrent_room());           // Prints current room object
                    pause(2500);
                    IO.enter_continue();
                    System.out.println("\n\n");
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

        if (player.hasDied()) {
            IO.player_death();
            System.out.println("Enemies slain - " + enemies_killed);
            System.out.println("Rooms encountered - " + rooms_encountered);
            System.out.println();
            event_log.tell_story();
            IO.enter_continue();                        // The credits clear the screen
            IO.credits();
        }

    }

    /**
     * Moves the player, which takes a turn unless something was in the way
     */
    static void move(Runnable step) throws IOException, InterruptedException {
        int x = player.getCurrent_pos_x();
        int y = player.getCurrent_pos_y();
        step.run();

        if (player.getCurrent_pos_x() != x || player.getCurrent_pos_y() != y) {
            event_log.next_turn();
            Room room = player.getCurrent_room();       // Before process_tile, as that may lead to another room
            room.burn(player);                          // Before tick, so only fire the player could see hurts them
            if (player.hasDied()) {
                return;
            }
            room.tick();
        }
        process_tile();
    }

    /**
     * Called after the player moves, starts whatever is on the tile they are now on
     * Items lying on a door or encounter are offered first, as the player may not be on this tile afterwards
     */
    private static void process_tile() throws IOException, InterruptedException {
        if (player.on_interactive_tile()) {
            IO.offer_items_here();
        }

        if (player.is_encounter()) {
            create_encounter();
        } else if (player.at_previous_door()) {
            IO.at_previous_door();
        } else if (player.at_next_door()) {
            IO.at_next_door();
        }
    }

    /**
     * Move to the next room, gets the next index in the dungeon arraylist
     */
    public static void next_room() {
        if (room_number < dungeon.get_size()) {
            room_number += 1;
        } else {

        }
        Room next_room = dungeon.get_room(room_number);
        if (!next_room.enter_room()) {                  // First time in this room
            rooms_encountered += 1;
            event_log.record(player.getName() + " reached room " + room_number);
            player.add_xp(room_number*10);
        }
    }

    /**
     * Move back a room, gets the previous index, if > 0, of dungeon arraylist
     */
    public static void previous_room() {
        if (room_number > 1) {
            room_number-=1;
            Room prev_room = dungeon.get_room(room_number);
            prev_room.enter_room();
        } else {
            System.out.println("You cannot leave this place!");
        }
    }


    /**
     * Creates an encounter based on the Room number, higher room number =
     *      Higher enemy level (all I've implemented so far)
     *      ...
     *      ...
     *      ...
     * @throws IOException
     * @throws InterruptedException
     */
    public static void create_encounter() throws IOException, InterruptedException {

        // What type of encounter?
            // Loot
            // Enemy
            // Quest?
            // Religious monument/altar?

        int encounter_type = db_.random_loot_chance(7);

        switch (encounter_type) {
            case 1:                                                     // Fight
                System.out.println("Generating enemy from Room " + room_number);
                fight(player, encounter.generate_enemy(player, room_number));
                break;
            case 2:                                                     // Healing Loot
                IO.pickup_event(encounter.generate_random_healing_item());
                break;
            case 3:                                                     // Weapon
                IO.pickup_event(encounter.generate_random_weapon());
                break;
            case 4:                                                     // Altar
                IO.altar_event(encounter.generate_random_altar());
                break;
            case 5:                                                     // Food
                IO.pickup_event(encounter.generate_food_item());
                break;
            case 6:                                                     // Regular item
                IO.pickup_event(encounter.generate_random_item());
                break;
            case 7:                                                     // Valuable item
                IO.pickup_event(encounter.generate_valuable_item());
                break;
        }
        player.complete_encounter();
        pause(1500);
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
        }
        room.print_news();
    }

    private static void record_kill(Character killer, Character killed) {
        event_log.record(killer.getName() + " killed " + killed.getName()
                + " with " + killer.getEquipped_weapon().getName());
    }

    public static void fight(Player player, Enemy enemy) throws IOException, InterruptedException {

        Ability attack_ability = null;
        boolean combat = true;
        boolean player_turn = false;
        boolean enemy_turn = false;
        int p_roll = player.roll_stat(player.getInitiative().getStat_level());
        int e_roll = enemy.roll_stat(enemy.getInitiative().getStat_level());
        int choice = 0;

        if (p_roll > e_roll || p_roll == e_roll) {
            player_turn = true;
        } else {
            enemy_turn = true;
        }

        while (combat) {

            while (player_turn) {

                int attack_option = 0;

                IO.display_player_info();
                player.decrease_active_status_effects();                // decreases active status effects

                System.out.println();
                IO.show_combat_information(player, enemy);

                pause(2000);

                choice = IO.combat_message("Select your move > ");

                switch (choice) {
                    case 1:                                             // Attack
                        do {
                            attack_option = IO.show_player_attacks();
                            attack_ability = player.compile_active_abilities_and_return().get(attack_option);
                        } while (!player.isAbility(attack_option));

                        player.attack(player, player.getEquipped_weapon(), enemy, attack_ability);

                        if (enemy.hasDied()) {
                            record_kill(player, enemy);
                            combat = false;
                        }
                        break;
                    case 2:                                             // Heal
                        player.show_player_healing_items();
                        break;
                    case 3:                                             // Change Weapon
                        player.show_player_weapons();
                        break;
                    case 4:                                             // Flee Attempt
                        System.out.println("Test Later");
                        break;
                    default:
                        System.out.println("Combat continuing...");
                        continue;                                       // Player chooses again
                }
                enemy_turn = true;
                player_turn = false;
            }
            while (enemy_turn) {

                System.out.println();

                IO.display_enemy_info(enemy);

                enemy.decrease_active_status_effects();
                IO.show_combat_information(player, enemy);

                pause(2000);

                // Check if enemy has died each loop
                // If so, add xp reward, end turn&combat
                if (enemy.hasDied()) {

                    enemies_killed += 1;
                    System.out.println();
                    player.add_xp(enemy.getXpReward());

                    combat = false;
                    enemy_turn = false;

                } else {

                    int enemy_choice = enemy.roll_combat_choice();

                    if (enemy_choice == 3) {
                        System.out.println(enemy.getName() + " manages to flee!");
                        event_log.record(enemy.getName() + " fled from " + player.getName());
                        combat = false;
                    } else {
                        // Attack, or try to heal first (2) and attack if there is nothing to heal with
                        if (enemy_choice == 1 || !enemy.check_healing()) {
                            enemy.attack(enemy, enemy.getEquipped_weapon(), player, enemy.roll_combat_ability());
                            if (player.hasDied()) {
                                record_kill(enemy, player);
                                combat = false;
                            }
                        }
                        player_turn = true;
                    }
                    enemy_turn = false;

                    if (combat) {
                        fire_burns_fighters(player, enemy);
                        if (player.hasDied()) {
                            combat = false;
                        } else if (enemy.hasDied()) {
                            enemy_turn = true;                          // Go round again, to end the fight and give the xp
                            player_turn = false;
                        }
                    }

                    pause(2000);
                }

            }
        }

    }

}
