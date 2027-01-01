package com.company;

import java.io.IOException;
import java.util.*;
import java.util.function.IntFunction;

/**
 * Handles the Input/Output of the program
 */
public final class IO  implements java.io.Serializable{

    static final String CANCEL = "x";                   // Backs out of any menu, without using up a turn
    static final String EXAMINE_ABILITIES = "e";
    static final int CANCELLED = -1;                    // Instead of the number of a choice
    private static final String CANCEL_HINT = "or '" + CANCEL + "' to cancel";



    /**
     * Pushes everything currently shown off the top of the screen
     */
    public static void clear_screen() {
        System.out.println("\n".repeat(54));
    }

    /**
     * The Main Menu
     *
     *
     *
     */
    public static void welcome() {
        clear_screen();
        System.out.println("");
        System.out.println("+ - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - +");
        System.out.println("|   +--------------------------------------------------------+  |");
        System.out.println("|   |  █▀▄▀█ ██   ▄█    ▄       █▀▄▀█ ▄███▄      ▄     ▄     |  |\n" +
                           "|   |  █ █ █ █ █  ██     █      █ █ █ █▀   ▀      █     █    |  |\n" +
                           "|   |  █ ▄ █ █▄▄█ ██ ██   █     █ ▄ █ ██▄▄    ██   █ █   █   |  |\n" +
                           "|   |  █   █ █  █ ▐█ █ █  █     █   █ █▄   ▄▀ █ █  █ █   █   |  |\n" +
                           "|   |     █     █  ▐ █  █ █        █  ▀███▀   █  █ █ █▄ ▄█   |  |\n" +
                           "|   |    ▀     █     █   ██       ▀           █   ██  ▀▀▀    |  |\n" +
                           "|   |         ▀                                              |  |");
        System.out.println("|   +--------------------------------------------------------+  |");
        System.out.println("+ - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - +");
        System.out.println();
        System.out.println("| [1]------------------->  New Game  <--------------------------|");
        System.out.println();
        System.out.println("| [2]------------------->  Load Game  <-------------------------|");
        System.out.println();
        System.out.println("| [3]------------------->  Settings  <--------------------------|");
        System.out.println();
        System.out.println("| [4]-------------------->  Credits   <-------------------------|");
        System.out.println();
        System.out.println("| [5]------------------->  Exit Game  <-------------------------|");
        System.out.println("|                                                               |");
        System.out.println("+ - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - +");
        System.out.print("Choose an option > ");
    }

    /**
     * Prompts player to enter their character's name
     *
     *
     */
    public static void new_game() {
        clear_screen();
        System.out.println("+~~~~~~~~~~~~~~~~~~~~~~+ ");
        System.out.println("↓    ENTER YOUR NAME   ↓");
        System.out.println("+~~~~~~~~~~~~~~~~~~~~~~+");
        System.out.println();
        System.out.println();
        System.out.print(">  ");
    }

    /**
     * Splash/title screen for the game
     *
     *
     */
    public static void game_intro() {
        clear_screen();
        System.out.println("+--------------------------------------------------------------+");
        System.out.println("|                                                              |");
        System.out.println("|                                                              |");
        System.out.println("|                         Welcome to..                         |");
        System.out.println("|                                                              |");
        System.out.println("|                                                              |");
        System.out.println("|                                                              |");
        System.out.println("|                 ╔╦╗╔═╗╦═╗╦╔═╦  ╦╔═╗╦ ╦╔╦╗╔═╗╦═╗              |");
        System.out.println("|                  ║║╠═╣╠╦╝╠╩╗║  ║║ ╦╠═╣ ║ ║╣ ╠╦╝              |");
        System.out.println("|                 ═╩╝╩ ╩╩╚═╩ ╩╩═╝╩╚═╝╩ ╩ ╩ ╚═╝╩╚═              |");
        System.out.println("|                                                              |");
        System.out.println("|                                                              |");
        System.out.println("|                 A Rogue-Like Dungeon Crawler                 |");
        System.out.println("|                                                              |");
        System.out.println("|                                                              |");
        System.out.println("|                                                              |");
        System.out.println("|                  Survive as long as you can!                 |");
        System.out.println("|                                                              |");
        System.out.println("|                                                              |");
        System.out.println("+--------------------------------------------------------------+");
        System.out.println("\n\n\n\n\n");

    }

    /**
     * Player is prompted for Tutorial at the start of each new game
     *
     * Gets player familiar with Grid system and controls
     *
     * @throws InterruptedException
     */
    public static void tutorial() throws InterruptedException {
        Room room = new Room(Darklighter.player);

        Darklighter.player.getCurrent_room().print_grid();
        System.out.println();
        System.out.println();
        System.out.println("-------------------"+StyleHelper.GREEN +"TUTORIAL"+StyleHelper.RESET +" ---------------------------");
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println("The grid above shows you each"+StyleHelper.BLUE +" tile "+StyleHelper.RESET +"in the room");
        System.out.println();
        Darklighter.pause(2500);
        IO.enter_continue();
        System.out.println("The yellow '" +StyleHelper.YELLOW +Room.PLAYER_SYMBOL+StyleHelper.RESET +"' is YOU.");
        Darklighter.pause(2500);
        System.out.println();
        System.out.println("Each '"+StyleHelper.BLUE +Room.FREE_TILE_SYMBOL+StyleHelper.RESET +"' on the grid represents a free tile");
        System.out.println();
        Darklighter.pause(2500);
        IO.enter_continue();
        System.out.println();
        System.out.println("Each '"+StyleHelper.BLUE +Room.ENCOUNTER_SYMBOL+StyleHelper.RESET +"' on the grid represents an encounter");
        Darklighter.pause(2500);
        System.out.println();
        System.out.println("This could be loot, an altar or a battle - you will only know once you move to the tile");
        System.out.println();
        IO.enter_continue();
        System.out.println("Each '"+StyleHelper.BLUE +Room.DOOR_SYMBOL+StyleHelper.RESET +"' on the grid represents a door");
        System.out.println();
        Darklighter.pause(2500);
        System.out.println("This will prompt you to go into the next room, leaving this one to come back to - if you wish.");
        System.out.println();
        IO.enter_continue();

        clear_screen();

        System.out.println("Now we're going to go over the controls");
        System.out.println();
        Darklighter.pause(2500);
        System.out.print("To move forward, you must enter a command - enter 'w' and then hit enter");
        System.out.print(" > ");
        while (!read_command().equals("w")) {
           System.out.println("Please input 'w' and hit the Enter key");
           System.out.print(" > ");
        }
        Darklighter.player.move_north();
        System.out.println("You have moved north 1 tile space");
        System.out.println();
        Darklighter.pause(2500);
        IO.enter_continue();

        System.out.println("\n\n\n");
        System.out.println("At the moment we don't have any weapons or armour equipped, let's change that" +
                "in case we run into an enemy!");
        System.out.println();
        Darklighter.pause(2500);
        System.out.println("To open your inventory, input 'i' and press Enter");
        System.out.print(" > ");
        while (!read_command().equals("i")) {
            System.out.println("Please input 'i' and hit the Enter key");
            System.out.print(" > ");
        }
        Darklighter.player.display_inventory();
        System.out.println();
        System.out.println("This screen shows us each item in our inventory and valuable information about it.");
        Darklighter.pause(2500);
        System.out.println("We select items from it by inputting the ID number and pressing Enter.");
        IO.enter_continue();
        System.out.println("Try and equip your weapon by inputting '1' and pressing Enter");
        System.out.println(" > ");
        while (!read_command().equals("1")) {
            System.out.println("Please input '1' and hit the Enter key");
            System.out.print(" > ");
        }

        String choice = read_command();

        try {
            Item chosen_item = Darklighter.player.getInventory().return_inventory().get(Integer.parseInt(choice)-1);
            item_options(chosen_item, Darklighter.player);
        } catch (IndexOutOfBoundsException io) {
            System.out.println("Please enter a '1' and hit Enter");
            show_player_inventory(Darklighter.player);
        } catch (NumberFormatException nf) {
            System.out.println("You need to enter a number");
        } catch (NullPointerException | InterruptedException np) {
            System.out.println("** Please choose an item from the list **");
            show_player_inventory(Darklighter.player);
        }

        Darklighter.pause(2500);
        System.out.println();
        System.out.println("You have now equipped a weapon!");
        System.out.println();
        Darklighter.pause(2500);
        System.out.println("It's now time to equip armour");
        IO.enter_continue();
        System.out.println();
        System.out.println("Try and equip your armour by inputting '2' and pressing Enter");
        System.out.println(" > ");
        try {
            choice = read_command();
            while (!read_command().equals("2")) {
                System.out.println("Please input '2' and hit the Enter key");
                System.out.print(" > ");
            }
            Item chosen_item = Darklighter.player.getInventory().return_inventory().get(Integer.parseInt(choice)-1);
            item_options(chosen_item, Darklighter.player);
        } catch (IndexOutOfBoundsException io) {
            System.out.print("Try again. Input '2' and hit Enter > ");
            choice = read_command();
        } catch (ClassCastException ce) {
            System.out.print("Try again. Input '2' and hit Enter > ");
            choice = read_command();
        } catch (NullPointerException ne) {
            System.out.print("Try again. Input '2' and hit Enter > ");
            choice = read_command();
        }

        Darklighter.pause(2500);
        System.out.println();
        System.out.println("You have now equipped some armour!");
        System.out.println();
        Darklighter.pause(2500);
        IO.enter_continue();
        clear_screen();

        System.out.println("We're now ready for battle!");
        IO.enter_continue();
    }

    /**
     * Called at the start of a new game
     *
     *
     */
    public static void spawn_intro() {
        System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n");
        System.out.println("You awaken in a dark room...");
        System.out.println("... . . .");
        System.out.print("It is impossible to see the other side, and you feel the darkness around you, clawing " +
                "at your soul - beckoning it towards capitulation and\ninevitable corruption.");
        System.out.println("... . . .");
        System.out.print("You wanted to find this.. ... place? You chose this path, yet you cannot remember " +
                "why you would choose such a sullen and destitute journey..\nyou have the urge to wake up " +
                "from all of this, go back to whatever it was that preceded these events - for merely being conscious " +
                "at \nthis point is dangerous enough, you could fall back asleep and lose yourself again.. never " +
                "to be troubled or hurt.");
        System.out.println("... . . .");
        System.out.print("Another, smaller, and more potent part of you implores you to continue, to find" +
                " what is darker than even this, should such a dwelling exist.\nThis part of you scares you, " +
                "it means to destroy you.. why would your instincts draw your toward such chaos?");
        System.out.println("... . . .");
        System.out.println(".. .");
        System.out.println("In spite of your cherished comforts, you wade forward.");
        System.out.println("\n\n");
    }

    public static void room_intro() {
        System.out.println("\n\n\n");
        System.out.println("Your best move is to find your way around, no point sitting here\n" +
                "and waiting for death.. See what you can find.");
    }

    /**
     * Quick method for stopping the game until the player has entered any button
     *
     * (Provides the Enter button as the command)
     */
    public static void enter_continue() {
        System.out.println();
        System.out.println(StyleHelper.style("Press [Enter] to continue", StyleHelper.YELLOW));
        Darklighter.INPUT.nextLine();
    }

    public static void credits() throws InterruptedException, IOException {
        clear_screen();
        System.out.println("You stumble, and fall to your knees.. slain in Darklighter.");
        System.out.println("\n\n");
        System.out.println("Created by Keir Hewitt");
        Darklighter.pause(2500);
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.print("Would you like to return to the main menu? (y/n)");
        if (read_yes_no()) {
            Darklighter.main_menu();
        }
    }

    /**
     * This will be called when a player is on a door. They stay in this room unless they answer 'y'
     */
    static void at_door(Direction door) {
        int leads_to = Darklighter.player.getCurrent_room().room_through(door);
        if (leads_to == Dungeon.OUTSIDE) {
            Darklighter.player.getCurrent_room().add_news("The way into the dungeon is shut. " + Darklighter.player.shown_name() + " cannot leave this place!");
            return;
        }

        boolean been_there = Darklighter.dungeon.has_visited(leads_to);
        System.out.println("\n\n\n");
        if (been_there) { draw_open_door(); } else { draw_closed_door(); }
        System.out.println();
        System.out.println((been_there ? "The " + door.label + " door leads back to room " + leads_to : "You encounter a door to the " + door.label)
                + "... walk through it? (y/n) > ");
        boolean walk_through = read_yes_no();
        if (!Darklighter.doors_open) { return; }
        if (walk_through) {
            walk_through(door, been_there);
        } else {
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " chooses not to walk through the door.");
            System.out.println();
        }
    }

    private static void walk_through(Direction door, boolean been_there) {
        Darklighter.go_through(door);
        Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " walks through the door.");
        System.out.println("\n\n\n\n\n\n\n");
        System.out.println(been_there ? "You are back in room " + Darklighter.room_number + ".." : "You enter a similarly dark and gloomy room..");
        System.out.println(Darklighter.player.shown_name() + " came in by the " + door.opposite().label + " door.");
        if (Darklighter.player.getCurrent_room().is_dead_end()) { System.out.println("There is no other way out."); }
        enter_continue();
        System.out.println();
    }

    private static void draw_closed_door() {
        System.out.println("      ______\n" +
                "   ,-' ;  ! `-.\n" +
                "  / :  !  :  . \\\n" +
                " |_ ;   __:  ;  |\n" +
                " )| .  :)(.  !  |\n" +
                " |\"    (##)  _  |\n" +
                " |  :  ;`'  (_) (\n" +
                " |  :  :  .     |\n" +
                " )_ !  ,  ;  ;  |\n" +
                " || .  .  :  :  |\n" +
                " |\" .  |  :  .  |\n" +
                " |mt-2_;----.___|");
    }

    private static void draw_open_door() {
        System.out.println(" ____________\n" +
                "|\\   .,______| |\n" +
                "|  ,-'   -_.  | |\n" +
                "| /   ,,_   \"  | |\n" +
                "| |  `  ,'  |   | |\n" +
                "| |  ', x   ,   | |\n" +
                "| )  ~     |%== | |\n" +
                "| |     /] ,|   | |\n" +
                "| |  :  [# ()   | |\n" +
                "| |  '    ; |   | |\n" +
                "| |  ; ., ' |   | |\n" +
                "| )       ` |   | |\n" +
                "| || :  ,, ,'   | |\n" +
                "| |    ,'       | |\n" +
                "|_| ,'__________|_|");
    }

    public static void finish_dungeon() throws IOException, InterruptedException {
        System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n");
        System.out.println("Well done! You have beaten this dungeon.");
        Darklighter.main_menu();
    }

    /**
     * Presented to the player for each(mostly, so far) non-combat turn
     *
     * Shows Player level, rooms encountered, num of enemies killed
     *
     * Prompts for next command
     */
    public static String standard_turn() {
        System.out.println(Darklighter.player.getName()
                + " [ LEVEL-"
                + Darklighter.player.getLevel().getStat_level()
                + " ]"
                + " | Rooms encountered - "
                + StyleHelper.YELLOW
                + Darklighter.rooms_encountered
                + StyleHelper.RESET
                + " | Enemies killed - "
                + StyleHelper.RED
                + Darklighter.enemies_killed
                + StyleHelper.RESET);
        System.out.println();
        System.out.print("Enter a command > ");

        return read_command();
    }

    /**
     * Prints controls to player
     *
     */
    /**
     * The only place that lists the controls, so any new command on the map needs a line here
     */
    public static void print_help() {
        System.out.println();
        System.out.println("Controls:");
        print_control("w", "Move north");
        print_control("a", "Move west");
        print_control("s", "Move south");
        print_control("d", "Move east");
        print_control("z", "Wait for a turn");
        print_control("p", "Pick up items here");
        print_control("i", "Inventory (* next to anything new)");
        print_control("c", "Character (stats, equipment and what affects you)");
        print_control("b", "Abilities (when to use them, and what they do)");
        print_control("m", "Map of the rooms you have explored");
        print_control("e", "Examine the room and its doors");
        print_control("f", "Brew (alchemy)");
        print_control("q", "Quit, after choosing whether to save");
        System.out.println();
        System.out.println("Light:");
        System.out.println("    Tiles in the light are bright. " + StyleHelper.style("Grey ones are in the dark, but close enough to see", StyleHelper.GREY));
        System.out.println();
    }

    private static void print_control(String key, String what_it_does) {
        System.out.println("    " + StyleHelper.style(key, StyleHelper.YELLOW) + " - " + what_it_does);
    }

    /**
     * Opens the alchemy crafting UI, where the player chooses ingredients to combine
     *
     * @return - true if they made something, false if they cancelled
     */
    public static boolean open_alchemy_crafting() throws InterruptedException {
        Alchemy alchemy = Darklighter.player.get_alchemy();

        while (true) {
            boolean can_craft = alchemy.check_formula();
            alchemy.alchemy_crafting_UI();
            System.out.println("Enter a number to edit that ingredient, " + CANCEL_HINT);
            System.out.print(" > ");
            String choice = read_command();

            if (choice.equals(CANCEL)) {
                alchemy.reset_ingredients();
                return false;
            } else if (choice.equals("z") && can_craft) {
                if (craft_alchemy_item()) { return true; }
            } else if (choice.matches("[1-" + Alchemy.SLOTS + "]")) {
                edit_ingredient_slot(Integer.parseInt(choice));
            } else {
                Message.MISTAKE.show("Please enter a number from 1 to " + Alchemy.SLOTS + ", " + CANCEL_HINT);
            }
        }
    }

    /**
     * Fills the given ingredient slot, or changes/empties it if it is already filled
     */
    private static void edit_ingredient_slot(int slot) {
        Alchemy alchemy = Darklighter.player.get_alchemy();

        if (alchemy.getIngredient(slot) != null) {
            System.out.println("What would you like to do with " + alchemy.getIngredient(slot).shown_name() + "?");
            print_menu_with_cancel("Change it", "Remove it");
            int change = 1;
            int choice = read_choice_or_cancel(2);
            if (choice != change) {
                if (choice != CANCELLED) { alchemy.setIngredient(slot, null); }
                return;
            }
        }

        Ingredient chosen = choose_ingredient(slot);
        if (chosen != null) { alchemy.setIngredient(slot, chosen); }
    }

    /**
     * @return - null if the player cancels, or doesn't have any
     */
    private static Ingredient choose_ingredient(int slot) {
        Inventory inventory = Darklighter.player.getInventory();
        if (!inventory.show_all_ingredients()) {
            Message.MISTAKE.show(Darklighter.player.shown_name() + " doesn't have any ingredients!");
            return null;
        }
        return choose_from_table("Select an ingredient (" + slot + ")", inventory::choose_ingredient);
    }

    /**
     * Keeps asking until the player enters an ID from the table they have just been shown
     * @return - null if they cancel
     */
    static <T extends Item> T choose_from_table(String prompt, IntFunction<T> choose) {
        while (true) {
            System.out.print(prompt + ", " + CANCEL_HINT + " > ");
            String answer = read_command();
            if (answer.equals(CANCEL)) { return null; }
            try {
                T item = choose.apply(Integer.parseInt(answer));
                if (item != null) { return item; }
            } catch (NumberFormatException e) {
                // Not a number, so ask again below
            }
            Message.MISTAKE.show("Please enter a number from the list!");
        }
    }

    /**
     * @return - false if nothing was made, because the player cancelled or chose something that can't hold it
     */
    public static boolean craft_alchemy_item() throws InterruptedException {
        Player player = Darklighter.player;
        Alchemy alchemy = player.get_alchemy();

        System.out.println();
        player.getInventory().show_all_items();
        Item container = choose_from_table("Choose an item to store this in", player.getInventory()::choose_item);
        if (container == null) { return false; }

        Formula crafted_formula = alchemy.craft_formula(container);
        if (crafted_formula == null) {
            Message.MISTAKE.show("Cannot store " + alchemy.the_formula.shown_name() + " inside " + container.shown_name() + ".");
            Darklighter.pause(2500);
            return false;
        }
        if (!player.getInventory().replace_with(crafted_formula, container)) {
            System.out.println("Error adding to inventory.");
            return false;
        }

        Message.PLAYER_ACTION.show(player.shown_name() + " brews " + crafted_formula.shown_name() + ".");
        alchemy.use_up_ingredients(player);
        Darklighter.event_log.record(player.getName() + " brewed " + crafted_formula.getName());
        return true;
    }

    /**
     * Calls the display_inventory() method from the player object
     *
     * Gives the player the option to choose an item from the inventory
     *
     * Or cancel to leave
     * @param player
     */
    public static void show_player_inventory(Player player) throws InterruptedException {

        System.out.println("\n\n\n\n\n\n\n");

        player.display_inventory();
        System.out.println();
        System.out.print("Choose an item, " + CANCEL_HINT + " > ");

        List<Item> items = player.getInventory().return_inventory();
        int choice = read_choice_or_cancel(items.size());
        if (choice != CANCELLED) { item_options(items.get(choice - 1), player); }
    }

    public static boolean prompt_use(Item item) throws InterruptedException {
        System.out.println();
        System.out.println(item);
        System.out.println();

        System.out.print(StyleHelper.BG_GREEN+"Use item? (y/n)"+StyleHelper.RESET+" > ");

        return read_yes_no();
    }

    /**
     * Finds a use for the selected Item
     *
     * Checks what type of Item it is: Weapon,Armour,Healing,Shield
     *
     * Prompts player for relevant options depending on this type
     * @param item - item to use
     * @param player  - player object
     * @throws InterruptedException
     */
    public static void item_options(Item item, Player player) throws InterruptedException {
        boolean did_something;
        if (item instanceof Weapon || item instanceof Armour) {
            did_something = use_weapon_armour_shield_item(item);
        } else if (item instanceof Formula || item instanceof Ingredient) {
            did_something = use_formula_ingredient(item);
        } else if (item instanceof Currency) {
            did_something = use_currency_item(item);
        } else {
            did_something = use_general_item(item);
        }

        if (!did_something) {
            show_player_inventory(player);          // Straight back, as there is nothing new to read
            return;
        }
        if (player.getCurrent_room().has_news()) {
            return;                                 // Something was thrown, so go back to the map to see where it went
        }

        System.out.println();
        System.out.println();
        System.out.println("Going back to inventory...");

        Darklighter.pause(2500);

        System.out.println();
        System.out.println();

        show_player_inventory(player);
    }

    /**
     * Use casting and ItemType enum to combine two Items
     */
    public static void combine_items(Item i1, Item i2) throws InterruptedException {

        // Formula and Weapon
        if (i1 instanceof Formula && i2 instanceof Weapon) {
            coat_weapon((Formula) i1, (Weapon) i2);
        } else if (i2 instanceof Formula && i1 instanceof Weapon) {
            coat_weapon((Formula) i2, (Weapon) i1);

        // CUTTER and SPLITS
        } else if (i1.has_item_type(ItemType.CUTTER) && i2.has_item_type(ItemType.SPLITS) ||
                i2.has_item_type(ItemType.CUTTER) && i1.has_item_type(ItemType.SPLITS)) {

            if (i2.has_item_type(ItemType.SPLITS)) {
                if (confirm_action("Do you want to split " +i2.shown_name()+ "?")) {
                    splits(i2);
                    System.out.println(i2.shown_name() + " split.");
                }
            } else {
                if (confirm_action("Do you want to split " +i1.shown_name()+ "?")) {
                    splits(i1);
                    System.out.println(i1.shown_name() + " split.");
                }
            }

        // WRITES and WRITABLE
        } else if (i1.has_item_type(ItemType.WRITES) && i2.has_item_type(ItemType.WRITABLE) ||
                i2.has_item_type(ItemType.WRITES) && i1.has_item_type(ItemType.WRITABLE)) {

            if (i2.has_item_type(ItemType.WRITABLE)) {
                write_on(i2);
                Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " scribbles hastily with " + i1.shown_name() + ".");
            } else {
                write_on(i1);
                Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " scribbles hastily with " + i2.shown_name() + ".");
            }

        // SOAKS and ABSORBS
        } else if (i1.has_item_type(ItemType.SOAKS) && i2.has_item_type(ItemType.ABSORBS) ||
                i2.has_item_type(ItemType.SOAKS) && i1.has_item_type(ItemType.ABSORBS)) {

            if (i2.has_item_type(ItemType.ABSORBS)) {
                if (confirm_action("Soak " +i2.shown_name()+ " with " +i1.shown_name()+ "?")) {
                    absorbs(i2, i1);
                    Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " soaks " + i2.shown_name() + " with " + i1.shown_name() + ".");
                }
            } else {
                if (confirm_action("Soak " +i1.shown_name()+ " with " +i2.shown_name()+ "?")) {
                    absorbs(i1, i2);
                    Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " soaks " + i1.shown_name() + " with " + i2.shown_name() + ".");
                }
            }

        // FLAME and FUEL
        } else if (i1.has_item_type(ItemType.FLAME) && i2.has_item_type(ItemType.FUEL) ||
                i2.has_item_type(ItemType.FLAME) && i1.has_item_type(ItemType.FUEL)) {

            light(i1.has_item_type(ItemType.FUEL) ? i1 : i2);

        } else {
            System.out.println("This does not produce anything.");
        }
        Darklighter.pause(2500);

    }

    private static void light(Item item) {
        if (confirm_action("Set " +item.shown_name()+ " alight?")) {
            item.set_alight();
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " sets " + item.shown_name() + " alight.");
            Darklighter.event_log.record(Darklighter.player.getName() + " set " + item.real_name() + " alight");
        }
    }

    private static void coat_weapon(Formula f, Weapon w) {
        if (confirm_action("Coat " +w.shown_name()+ " with " +f.shown_name()+ "?")
                && !Darklighter.player.apply_formula(f, w)) {
            System.out.println(w.shown_name() + " is already coated.");
        }
    }

    /**
     * Split in item into multiple items
     * @param item
     * @return
     */
    public static boolean splits(Item item) {
        // Vial, Scrap of Paper, Wooden Bowl, Quill, Basket
        if (item.has_item_type(ItemType.SPLITS)) {
            if (item.getName().equals("Cloth") || item.getName().equals("Bandage")) {
                Item rags = new Item("Rags","Torn and used cloth rag.", 0.0012, 2, false, 0,
                        new ItemType[]{ItemType.WRITABLE,ItemType.ABSORBS,ItemType.FUEL});
                Darklighter.player.getInventory().replace_with(rags, item);
                Darklighter.player.add_to_inventory(rags);
                Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " cuts " + item.shown_name() + " into rags.");
                return true;
            } else if (item.getName().equals("Tunic")) {
                Item rags = new Item("Rags","Torn and used cloth rag.", 0.0012, 2, false, 0,
                        new ItemType[]{ItemType.WRITABLE,ItemType.ABSORBS,ItemType.FUEL});
                Darklighter.player.getInventory().replace_with(rags, item);
                Darklighter.player.add_to_inventory(rags);
                Darklighter.player.add_to_inventory(rags);
                Darklighter.player.add_to_inventory(rags);
                Darklighter.player.add_to_inventory(rags);
                return true;
            } else if (item.getName().equals("Rags")) {
                Item torn_cloth_strands = new Item("Torn cloth strands","Ripped from a larger thread.", 0.0004, 3, false, 0,
                        new ItemType[]{ItemType.WRITABLE,ItemType.ABSORBS,ItemType.FUEL});
                Darklighter.player.getInventory().replace_with(torn_cloth_strands, item);
                Darklighter.player.add_to_inventory(torn_cloth_strands);
                Darklighter.player.add_to_inventory(torn_cloth_strands);
            } else if (item.getName().equals("Vial")) {
                Item glass_shards = new Item("Glass Shards","Sharp glass fragments, splintered from a small object.", 0.00013, 5, false, 0,
                        new ItemType[]{ItemType.NA});
                Darklighter.player.getInventory().replace_with(glass_shards, item);
                Darklighter.player.add_to_inventory(glass_shards);
                Darklighter.player.add_to_inventory(glass_shards);
            } else if (item.getName().equals("Scrap of Paper")) {

            } else if (item.getName().equals("Wooden Bowl")) {

            } else if (item.getName().equals("Quill")) {

            } else if (item.getName().equals("Basket")) {

            }
        }
        return false;
    }

    public static boolean absorbs(Item item, Item liquid) {
        if (item.has_item_type(ItemType.ABSORBS)) {
            item.soak(liquid);
            return true;
        }
        return false;
    }

    public static void write_on(Item surface) {

        String note = "";
        System.out.println("Write something on the " + surface.shown_name() +".");
        System.out.print(" > ");

        note = read_text();

        surface.write_on(note);
    }

    /**
     * Displays each side's health, equipment and active status effects, and what the enemy looks like
     */
    public static void show_combat_information(Player player, Enemy enemy) {
        System.out.println("-".repeat(66));
        print_health_bar(player, player.getName(), StyleHelper.GREEN);
        System.out.println("    " + equipment(player, true));
        print_active_effects(player);
        print_health_bar(enemy, enemy.getName(), StyleHelper.RED);
        System.out.println("    Looks: " + enemy.looks() + " | " + equipment(enemy, false) + spare_weapons(enemy));
        print_active_effects(enemy);
    }

    private static String spare_weapons(Enemy enemy) {
        List<String> names = enemy.spare_weapons().stream().map(Weapon::shown_name).toList();
        return names.isEmpty() ? "" : " | Swaps to: " + String.join(", ", names);
    }

    private static String damage_of(Weapon weapon) { return " (" + weapon.getDamage() + " damage)"; }

    private static String equipment(Character character, boolean show_damage) {
        List<String> equipped = new ArrayList<>();
        Weapon weapon = character.getEquipped_weapon();
        equipped.add("Weapon: " + weapon.shown_name() + (show_damage ? damage_of(weapon) : ""));

        List<String> armour = new ArrayList<>();
        if (character.getHeadArmour() != null) { armour.add(character.getHeadArmour().shown_name()); }
        if (character.getChestArmour() != null) { armour.add(character.getChestArmour().shown_name()); }
        if (!armour.isEmpty()) { equipped.add("Armour: " + String.join(", ", armour)); }

        Item off_hand = character.getOff_hand();
        if (off_hand != null) { equipped.add("Off-Hand: " + off_hand.shown_name() + (off_hand instanceof Weapon second && show_damage ? damage_of(second) : "")); }
        return String.join(" | ", equipped);
    }

    static void show_dungeon_map(Dungeon dungeon, int players_room) {
        System.out.println("\n" + new DungeonMap(dungeon, players_room).draw());
        int columns = 2;
        List<String> legend = Legend.in_columns(columns,
                Legend.entry(Room.PLAYER_SYMBOL, "PLAYER"),
                Legend.entry(DungeonMap.UNEXPLORED_SYMBOL, "NOT EXPLORED"));
        System.out.println("\n    " + String.join("\n    ", legend) + "\n");
    }

    /**
     * Everything the player can know about themselves, except what they carry
     */
    static void show_character(Player player) {
        System.out.println();
        System.out.println(player);
        System.out.println();
        print_health_bar(player, player.getName(), StyleHelper.GREEN);
        System.out.println("    " + player.xp_progress());
        System.out.println("    " + equipment(player, true));
        print_active_effects(player);
    }

    private static void print_active_effects(Character character) {
        List<String> effects = new ArrayList<>();
        character.getActive_status_effects().forEach((effect, turns) -> effects.add(
                StyleHelper.style(effect.getName(), StyleHelper.RED) + turns_left(turns)));
        if (character.is_on_fire()) {
            effects.add(StyleHelper.style("On fire", StyleHelper.RED) + turns_left(character.getTurns_left_on_fire()));
        }
        if (character.is_covered_in_oil()) { effects.add(StyleHelper.style("Covered in oil", StyleHelper.YELLOW)); }
        if (!effects.isEmpty()) {
            System.out.println("    Status effects: " + String.join(", ", effects));
        }
        print_lasting_changes(character);
    }

    private static void print_lasting_changes(Character character) {
        List<String> changes = new ArrayList<>();
        for (Boon boon : character.getBoons()) { changes.add(StyleHelper.style(boon.effect, StyleHelper.GREEN)); }
        for (Drawback drawback : character.getDrawbacks()) { changes.add(StyleHelper.style(drawback.effect, StyleHelper.RED)); }
        if (!changes.isEmpty()) { System.out.println("    For good: " + String.join(", ", changes)); }
    }

    private static String turns_left(int turns) { return " (" + turns + (turns == 1 ? " turn" : " turns") + " left)"; }

    private static void print_health_bar(Character character, String name, String name_colour) {
        int health = character.getHealth().getStat_level();
        int max_health = character.getMaxHealth().getStat_level();
        int filled = (health * 10) / max_health;        // Show health as 'out of 10', PURELY for UI sake

        System.out.print("[Level-" + StyleHelper.PURPLE + character.getLevel().getStat_level() + StyleHelper.RESET + "]"
                + name_colour + name + StyleHelper.RESET + " - [");
        for (int i = 1; i <= filled; i++) { System.out.print("▓"); }
        for (int i = 1; i <= 10 - filled; i++) { System.out.print("░"); }
        System.out.println("] (" + health + "/" + max_health + ")");
    }

    /**
     * Displays the attacks available to the player in combat
     *
     * Prompts the player to choose one
     *
     * @return - CANCELLED if they back out
     */
    public static int show_player_attacks() {
        Message.before_menu();
        Darklighter.player.show_player_abilities_in_battle();
        System.out.println("    [" + EXAMINE_ABILITIES + "] Examine special abilities");
        System.out.println("    [" + CANCEL + "] Cancel");
        System.out.print(" > ");
        String answer = read_command();
        if (answer.equals(CANCEL)) { return CANCELLED; }
        if (answer.equals(EXAMINE_ABILITIES)) {
            explain_special_abilities(Darklighter.player);
            return show_player_attacks();
        }
        try {
            return Integer.parseInt(answer);
        } catch (NumberFormatException nf) {
            Message.MISTAKE.show("Please enter a numeric value from the list!");
            return 0;                       // Not a valid ability, so the player is asked again
        }
    }

    /**
     * Only the ones they can use with their stats and what they have equipped
     */
    static void explain_special_abilities(Player player) {
        System.out.println();
        List<Ability> abilities = player.special_abilities();
        if (abilities.isEmpty()) {
            System.out.println(player.shown_name() + " doesn't have any special abilities. They need higher stats, or a different weapon or shield.");
        }
        for (Ability ability : abilities) {
            new AbilityExplanation(player, ability).lines().forEach(System.out::println);
            System.out.println();
        }
    }

    public static int combat_message(String message, boolean can_study) throws IOException {
        Message.before_menu();
        System.out.println("1. Attack");
        System.out.println("2. Block");
        System.out.println("3. Feint");
        System.out.println("4. Heal");
        System.out.println("5. Change Weapon");
        System.out.println("6. Throw");
        System.out.println("7. Flee");
        if (can_study) {
            System.out.println("8. Combat Profile (once per fight, and you can still act)");
        }
        System.out.print(message);
        try {
            return Integer.parseInt(read_command());
        } catch (NumberFormatException ne) {
            Message.MISTAKE.show("Please enter a numerical value.");
            return combat_message(message, can_study);
        }
    }

    /**
     * Prints a numbered list of options, followed by the input prompt
     */
    static void print_menu(String... options) {
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.print(" > ");
    }

    /**
     * The same, but the player can back out. Read their answer with read_choice_or_cancel
     */
    static void print_menu_with_cancel(String... options) {
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.println(CANCEL + ". Cancel");
        System.out.print(" > ");
    }

    /**
     * Keeps asking until the player enters a number from 1 to max
     */
    static int read_choice(int max) { return read_choice(max, false); }

    /**
     * @return - CANCELLED if the player backs out
     */
    static int read_choice_or_cancel(int max) { return read_choice(max, true); }

    private static int read_choice(int max, boolean can_cancel) {
        while (true) {
            String answer = read_command();
            if (can_cancel && answer.equals(CANCEL)) { return CANCELLED; }

            int choice = 0;
            try {
                choice = Integer.parseInt(answer);
            } catch (NumberFormatException e) {
                // Not a number, so ask again below
            }
            if (choice >= 1 && choice <= max) { return choice; }

            Message.MISTAKE.show("Please enter a number from 1 to " + max + (can_cancel ? ", " + CANCEL_HINT : ""));
            System.out.print(" > ");
        }
    }

    /**
     * Prompts player for a second item from the inventory and combines the two
     * @return - false if they cancel
     */
    private static boolean combine_with(Item item) throws InterruptedException {
        System.out.println();
        Darklighter.player.display_inventory();
        System.out.print("Select an item to combine with, " + CANCEL_HINT + " > ");

        List<Item> items = Darklighter.player.getInventory().return_inventory();
        int choice = read_choice_or_cancel(items.size());
        if (choice == CANCELLED) { return false; }

        combine_items(item, items.get(choice - 1));
        return true;
    }

    /**
     * Shows the item's description and anything written on it
     */
    private static void examine_item(Item item) {
        System.out.println(StyleHelper.ITALIC+item.getDescription()+StyleHelper.RESET);
        if (!item.get_writings().isEmpty()) {
            System.out.println();
            System.out.println(StyleHelper.YELLOW+"Writings: "+StyleHelper.RESET);
            System.out.println(StyleHelper.ITALIC+item.get_writings()+StyleHelper.RESET);
        }
    }

    /**
     * Name of an item, including how many there are
     */
    public static String item_label(Item item) {
        return item.shown_name()
                + (item.getQuantity() > 1 ? " x" + item.getQuantity() : "");
    }

    /**
     * Drops the item (or the whole stack) on the tile the player is standing on
     */
    private static void drop_item(Item item) {
        if (confirm_action("Are you sure you want to drop " + item_label(item) + "?")) {
            let_go(item);
            leave_on_ground(item);
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " drops " + item_label(item) + " on the ground.");
        }
    }

    /**
     * How many tiles an item can be thrown, lighter items go further
     */
    static int throw_range(Item item) { return item.getWeight() < 1 ? 3 : item.getWeight() < 3 ? 2 : 1; }

    /**
     * Throws one of the item in a direction
     * @return - false if they cancel
     */
    private static boolean throw_item(Item item) {
        String direction = ask_direction_to_throw();
        if (direction.equals(CANCEL)) { return false; }

        new DistantThrow(Darklighter.player, take_one(item), direction).resolve();
        return true;
    }

    private static String ask_direction_to_throw() {
        System.out.print("Throw it which way? ('w','a','s','d'), " + CANCEL_HINT + " > ");
        return read_one_of("wasd" + CANCEL, "Please enter 'w','a','s' or 'd', " + CANCEL_HINT + " > ");
    }

    /**
     * Keeps asking until the player enters one of these letters
     */
    private static String read_one_of(String letters, String ask_again) {
        String answer = read_command();
        while (!answer.matches("[" + letters + "]")) {
            System.out.print(ask_again);
            answer = read_command();
        }
        return answer;
    }

    /**
     * Takes one of the item off the player, to be thrown
     */
    static Item take_one(Item item) {
        if (item.getQuantity() > 1) { return item.split_one(); }
        let_go(item);
        return item;
    }

    /**
     * @return - what the player wants to throw in a fight, or null if they change their mind
     */
    static Item choose_item_to_throw() {
        Player player = Darklighter.player;
        List<Item> items = player.getInventory().in_order();
        List<String> options = new ArrayList<>();
        for (Item item : items) { options.add(item_label(item) + (player.isEquipped(item) ? " (equipped)" : "")); }

        Message.before_menu();
        System.out.println("What would you like to throw?");
        print_menu_with_cancel(options.toArray(new String[0]));
        int choice = read_choice_or_cancel(options.size());
        return choice == CANCELLED ? null : items.get(choice - 1);
    }

    /**
     * Takes the item off the player completely, including if it's equipped
     */
    private static void let_go(Item item) {
        while (Darklighter.player.isEquipped(item)) {           // The same weapon could be in both hands
            unequip_item(item);
        }
        Darklighter.player.remove_from_inventory(item);
    }

    /**
     * Asks if the player wants to pick up what's on this tile, does nothing if the tile is empty
     */
    public static void offer_items_here() {
        Player player = Darklighter.player;
        List<String> names = new ArrayList<>();
        for (Item item : player.getCurrent_room().items_at(player.getCurrent_pos_x(), player.getCurrent_pos_y())) {
            names.add(item_label(item));
        }

        if (!names.isEmpty() && confirm_action("On the ground: " + String.join(", ", names) + ". Pick up?")) {
            pick_up_items();
        }
    }

    /**
     * Pick up something from the tile the player is standing on, asks which if there is more than one
     */
    public static void pick_up_items() {
        Player player = Darklighter.player;
        List<Item> here = player.getCurrent_room().items_at(player.getCurrent_pos_x(), player.getCurrent_pos_y());

        if (here.isEmpty()) {
            System.out.println("There is nothing here to pick up.");
            return;
        }

        List<Item> chosen = new ArrayList<>(here);
        if (here.size() > 1) {
            List<String> options = new ArrayList<>();
            for (Item item : here) { options.add(item_label(item)); }
            options.add("Everything");

            System.out.println("What would you like to pick up?");
            print_menu_with_cancel(options.toArray(new String[0]));
            int choice = read_choice_or_cancel(options.size());
            if (choice == CANCELLED) { return; }
            if (choice <= here.size()) {
                chosen = Collections.singletonList(here.get(choice - 1));
            }
        }

        for (Item item : chosen) {
            if (player.add_to_inventory(item)) {                // Stays on the ground if there's no space
                here.remove(item);
            }
        }
    }

    private static void unequip_item(Item item) {
        if (item instanceof Shield) {
            Darklighter.player.unequip_shield();
        } else if (item instanceof Armour) {
            if (((Armour) item).headArmour()) {
                Darklighter.player.unequip_head_armour();
            } else {
                Darklighter.player.unequip_chest_armour();
            }
        } else if (Darklighter.player.getOff_hand() == item) { // If the weapon is in off-hand
            Darklighter.player.set_off_hand(null);                  // Set off-hand to null (dual wield)
        } else {
            Darklighter.player.unequip_weapon();                    // If in main_hand, just unequip it
        }
    }

    static boolean use_currency_item(Item item) {
        give_item_options(item);

        switch (read_choice_or_cancel(4)) {
            case CANCELLED:
                return false;
            case 1:
                System.out.println("Split, Implement later");
                break;
            case 2:
                examine_item(item);
                break;
            case 3:
                drop_item(item);
                break;
            case 4:
                return throw_item(item);
        }
        return true;
    }

    // Each of these returns false if the player cancels, so nothing happened

    /**
     * Shows and handles the options for general items
     * Healing items have an extra 'Heal' option
     * @param item
     */
    static boolean use_general_item(Item item) throws InterruptedException {
        give_item_options(item);

        boolean healing = item.isHealing_item();
        int choice = read_choice_or_cancel(healing ? 5 : 4);
        if (choice == CANCELLED) { return false; }

        if (healing && choice == 3) {
            Darklighter.player.heal(item);
            return true;
        }
        if (healing && choice > 3) {
            choice--;                   // Skip past 'Heal', so the rest line up with a normal item
        }

        switch (choice) {
            case 1:
                return combine_with(item);
            case 2:
                examine_item(item);
                break;
            case 3:
                drop_item(item);
                break;
            case 4:
                return throw_item(item);
        }
        return true;
    }

    /**
     * If a potion is stored poorly, it has a chance to spill and go all over you, applying the potion's effects to you
     * @param f
     */
    public static void potion_accidently_activates(Formula f) {
        System.out.println("Perhaps you should have stored this more appropriately, " + '\n' +
                "Your " +f.shown_name()+ " spills from the "+f.getContainer().shown_name()+ " that it was held in!");
        System.out.println();
        System.out.println("The contents go all over you!");
        Darklighter.player.consume_formula(f);
    }

    /**
     * A light weapon can go in either hand, if the player already holds another
     */
    private static boolean equip(Item item) {
        Player player = Darklighter.player;
        if (item instanceof Weapon weapon && player.can_hold_in_off_hand(weapon)) {
            System.out.println("Which hand?");
            print_menu_with_cancel("Main hand", "Off-hand");
            int choice = read_choice_or_cancel(2);
            if (choice == CANCELLED) { return false; }
            if (choice == 2) {
                player.set_off_hand(weapon);
                System.out.println(weapon.shown_name() + " equipped in the off-hand.");
                return true;
            }
        }
        player.quick_equip(item);
        System.out.println(item.shown_name() + " equipped.");
        return true;
    }

    /**
     * Identical weapons are one stack, so if they hold one of them they may be able to hold another
     */
    private static boolean equip_another_or_put_away(Item item) {
        Player player = Darklighter.player;
        if (could_hold_another(item)) {
            print_menu_with_cancel("Hold another in the off-hand", "Put it away");
            int choice = read_choice_or_cancel(2);
            if (choice == CANCELLED) { return false; }
            if (choice == 1) {
                player.set_off_hand(item);
                System.out.println("Another " + item.shown_name() + " equipped in the off-hand.");
                return true;
            }
        }
        unequip_item(item);
        Message.PLAYER_ACTION.show(player.shown_name() + " puts away their " + item.shown_name() + ".");
        return true;
    }

    private static boolean could_hold_another(Item item) {
        Player player = Darklighter.player;
        return player.isEquipped(item) && item instanceof Weapon weapon && player.can_hold_in_off_hand(weapon);
    }

    private static String equip_option(Item item) {
        if (could_hold_another(item)) { return "Equip another or un-equip"; }
        return Darklighter.player.isEquipped(item) ? "Un-Equip" : "Equip";
    }

    static boolean use_weapon_armour_shield_item(Item item) throws InterruptedException {
        give_item_options(item);

        switch (read_choice_or_cancel(5)) {
            case CANCELLED:
                return false;
            case 1:
                return combine_with(item);
            case 2:
                examine_item(item);
                break;
            case 3:
                return Darklighter.player.isEquipped(item) ? equip_another_or_put_away(item) : equip(item);
            case 4:
                drop_item(item);
                break;
            case 5:
                return throw_item(item);
        }
        return true;
    }

    static boolean use_formula_ingredient(Item item) throws InterruptedException {
        give_item_options(item);

        switch (read_choice_or_cancel(5)) {
            case CANCELLED:
                return false;
            case 1:
                return combine_with(item);
            case 2:
                examine_item(item);
                break;
            case 3:
                if (confirm_action("Consume " + item.shown_name() +"?")) {
                    if (item instanceof Formula) {
                        Darklighter.player.consume_formula((Formula) item);
                    } else {
                        // Consume ingredient
                    }
                }
                break;
            case 4:
                drop_item(item);
                break;
            case 5:
                return throw_item(item);
        }
        return true;
    }

    public static String yesNo() {
        return " ("
                + StyleHelper.style("y", StyleHelper.GREEN, StyleHelper.BOLD)
                + "/"
                + StyleHelper.style("n", StyleHelper.RED, StyleHelper.BOLD)
                + ")";
    }

    /**
     * Prompts player with yes/no to confirm an action
     * @param message
     * @return
     */
    public static boolean confirm_action(String message) {
        System.out.println(message + yesNo());
        System.out.print(" > ");
        return read_yes_no();
    }

    /**
     * Keeps asking until the player enters 'y' or 'n'
     */
    private static boolean read_yes_no() {
        return read_one_of("yn", System.lineSeparator() + "Invalid input, please enter 'y' or 'n' > ").equals("y");
    }

    public static void altar_event(Altar altar) throws InterruptedException {
        System.out.print("You come across an altar, inspect it? " + yesNo() + " > ");

        if (read_yes_no()) {
            System.out.println();
            System.out.println(altar.getDescription());
            System.out.println();

            if (altar.getScripture() != null && altar.getAlignment() != null) {
                System.out.println("On a dusty plaque at the foot of the monument, you make out a word ... ");
                System.out.println("... .");
                System.out.println("'" + altar.getAlignment() + "'");
                System.out.println();
                System.out.print("Accept the lessons from this altar? (y/n) > ");
                if (read_yes_no()) {
                    Darklighter.player.getReligion().setAlignment(altar.getGod());
                    Darklighter.event_log.record(
                            Darklighter.player.getName() + " accepted the lessons of an altar to " + altar.getAlignment());
                    System.out.println();
                    System.out.println();
                    System.out.println("Alignment changed - " + Darklighter
                            .player
                            .getReligion()
                            .get_alignment());
                    if (Darklighter.player.getFaith().getStat_level() >= altar.getScripture().getFaith_level_required()) {
                        Darklighter.player.set_active_scripture(altar.getScripture());
                        System.out.println();
                        System.out.println("Your understanding and experience with theology grows, this\n" +
                                "Lesson has bolstered your spirit and aligned your faith with a certain purpose.\n");
                        Darklighter.pause(2000);
                        System.out.println("Active" +StyleHelper.BLUE + "scripture " +StyleHelper.RESET +"set - ");
                        Darklighter.pause(1500);
                        System.out.println(Darklighter.player.get_active_scripture());
                        Darklighter.pause(1000);
                        IO.enter_continue();
                    } else {
                        System.out.println();
                        System.out.println("You attempt to understand the scripture.. the translation is hazy and\n " +
                                "Leaves you unfulfilled, perhaps you should re-visit this once your connection\n" +
                                "With theology is stronger.");
                        Darklighter.pause(1000);
                        IO.enter_continue();
                    }
                } else {
                    Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " rejects this prophecy in search of their own values.");
                    System.out.println();
                    System.out.println();
                }
            }
        }
        else {
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " leaves this religious monument, and continues forward.");
        }
    }

    /**
     * What the player typed, for anything they choose or answer. Capitals and spaces around it make no difference
     */
    static String read_command() { return read_text().toLowerCase(); }

    /**
     * What the player typed with its capitals kept, for names and notes. Waits until there is something
     */
    static String read_text() {
        String text = Darklighter.INPUT.nextLine().trim();
        while (text.isEmpty()) {
            text = Darklighter.INPUT.nextLine().trim();
        }
        Message.player_answered();
        return text;
    }

    public static void pickup_event(Item item) throws IOException {

        assert !item.getName().isEmpty();

        System.out.println();
        System.out.print("You find '" + item.shown_name() + "', would you like to pick it up?" + yesNo() + " > ");

        if (read_yes_no()) {
            System.out.println();
            take_or_leave(item);
            System.out.println();
        }
        else {
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " moves on from this item, leaving it to gather dust..");
            leave_on_ground(item);
        }
    }

    /**
     * Leaves it on the ground if there is no room for it
     */
    static void take_or_leave(Item item) {
        if (!Darklighter.player.add_to_inventory(item)) { leave_on_ground(item); }
    }

    private static void leave_on_ground(Item item) {
        Player player = Darklighter.player;
        player.getCurrent_room().place_item(item, player.getCurrent_pos_x(), player.getCurrent_pos_y());
    }


    public static void give_item_options(Item i) {

        System.out.println();
        System.out.println("What would you like to do with this?");
        System.out.println();

        if (i instanceof Armour || i instanceof Weapon) {

            if (i instanceof Armour) {
                i.print_to_string_armour_shield();
            } else {
                i.print_to_string_weapon();
            }
            System.out.println();
            print_menu_with_cancel("Use", "Examine", equip_option(i), "Drop", "Throw");

        } else if (i instanceof Formula || i instanceof Ingredient) {

            print_menu_with_cancel("Use", "Examine", "Consume", "Drop", "Throw");

        } else if (i instanceof Currency) {

            print_menu_with_cancel("Split", "Examine", "Drop", "Throw");

        } else if (i.isHealing_item()) {

            i.print_to_string_healing();
            System.out.println();
            print_menu_with_cancel("Use", "Examine", "Heal", "Drop", "Throw");

        } else {

            i.print_to_string();
            System.out.println();
            print_menu_with_cancel("Use", "Examine", "Drop", "Throw");
        }
    }

    public static void give_altar_options(Altar a) {

        System.out.println();
        System.out.println("What would you like to do with this?");
        print_menu("Pray", "Examine", "Offer", "Curse", "Destroy");
    }

    public static void player_death() {
        System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n");
        System.out.println("You have died!");
    }

    /**
     * Prompts player to save their game on exit
     *
     * If yes, the run is saved - if that fails the game carries on, so nothing is lost
     *
     * If not, program terminates without saving data.
     *
     * @throws IOException
     */
    public static void player_quit() throws IOException {
        System.out.println("\n\n\n");
        System.out.print("Would you like to save your game before leaving?" + yesNo() + ", " + CANCEL_HINT + " > ");
        String answer = read_one_of("yn" + CANCEL, "Please enter 'y' or 'n', " + CANCEL_HINT + " > ");
        if (answer.equals(CANCEL)) { return; }          // Back to the game
        if (answer.equals("y")) {
            try {
                SaveGame.save();
                System.out.println("Game state saved.");
            } catch (IOException e) {
                System.out.println("Your game could not be saved! (" + e + ")");
                enter_continue();
                return;
            }
        }
        System.exit(0);
    }

}
