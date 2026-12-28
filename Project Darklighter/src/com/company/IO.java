package com.company;

import java.io.IOException;
import java.util.*;

/**
 * Handles the Input/Output of the program
 */
public final class IO  implements java.io.Serializable{

    private static int DECISION;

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
        System.out.println("The yellow '" +StyleHelper.YELLOW +"X"+StyleHelper.RESET +"' is YOU.");
        Darklighter.pause(2500);
        System.out.println();
        System.out.println("Each '"+StyleHelper.BLUE +"0"+StyleHelper.RESET +"' on the grid represents a free tile");
        System.out.println();
        Darklighter.pause(2500);
        IO.enter_continue();
        System.out.println();
        System.out.println("Each '"+StyleHelper.BLUE +"1"+StyleHelper.RESET +"' on the grid represents an encounter");
        Darklighter.pause(2500);
        System.out.println();
        System.out.println("This could be loot, an altar or a battle - you will only know once you move to the tile");
        System.out.println();
        IO.enter_continue();
        System.out.println("Each '"+StyleHelper.BLUE +"2"+StyleHelper.RESET +"' on the grid represents a door");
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
        while (!Darklighter.INPUT.nextLine().equals("w")) {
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
        while (!Darklighter.INPUT.nextLine().equals("i")) {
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
        while (!Darklighter.INPUT.nextLine().equals("1")) {
            System.out.println("Please input '1' and hit the Enter key");
            System.out.print(" > ");
        }

        String choice = Darklighter.INPUT.nextLine();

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
            choice = Darklighter.INPUT.nextLine();
            while (!Darklighter.INPUT.nextLine().equals("2")) {
                System.out.println("Please input '2' and hit the Enter key");
                System.out.print(" > ");
            }
            Item chosen_item = Darklighter.player.getInventory().return_inventory().get(Integer.parseInt(choice)-1);
            item_options(chosen_item, Darklighter.player);
        } catch (IndexOutOfBoundsException io) {
            System.out.print("Try again. Input '2' and hit Enter > ");
            choice = Darklighter.INPUT.nextLine();
        } catch (ClassCastException ce) {
            System.out.print("Try again. Input '2' and hit Enter > ");
            choice = Darklighter.INPUT.nextLine();
        } catch (NullPointerException ne) {
            System.out.print("Try again. Input '2' and hit Enter > ");
            choice = Darklighter.INPUT.nextLine();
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
        if (Darklighter.INPUT.nextLine().equals("y")) {
            Darklighter.main_menu();
        }
    }

    /**
     * This will be called when a player is on a '2' tile
     *
     * If the player accepts('y'):
     *      Creates a new instance of room and assigns player to it
     *
     * Otherwise:
     *      Player remains in this room
     */
    public static void at_next_door() {
        System.out.println("\n\n\n");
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
        System.out.println();
        System.out.println("You encounter a door... walk through it? (y/n) > ");
        if (read_yes_no()) {
            Darklighter.next_room();
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " walks through the door.");
            System.out.println("\n\n\n\n\n\n\n");
            System.out.println("You enter a similarly dark and gloomy room..");
            enter_continue();
            System.out.println();
        } else {
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " chooses not to walk through the door.");
            System.out.println();
        }
    }

    public static void at_previous_door() {
        System.out.println("\n\n\n");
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
        System.out.println();
        System.out.println("You walk back to the previous door, walk through it? (y/n) > ");
        if (read_yes_no()) {
            Darklighter.previous_room();
            System.out.println("\n\n\n\n\n\n\n");
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " re-enters this room.");
            enter_continue();
            System.out.println();
        } else {
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " turns away from the previous room.");
            System.out.println();
        }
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

        return readLine().trim().toLowerCase();
    }

    /**
     * Prints controls to player
     *
     */
    public static void print_help() {

        System.out.println("--Movement:");
        System.out.println("    "+StyleHelper.YELLOW+"'w' - move North"+StyleHelper.RESET);
        System.out.println("    "+StyleHelper.YELLOW+"'d' - move East"+StyleHelper.RESET);
        System.out.println("    "+StyleHelper.YELLOW+"'s' - move South"+StyleHelper.RESET);
        System.out.println("    "+StyleHelper.YELLOW+"'a' - move West"+StyleHelper.RESET);
        System.out.println("--Quit: ");
        System.out.println(StyleHelper.YELLOW+"    'q'"+StyleHelper.RESET);
        System.out.println("--Examine: ");
        System.out.println(StyleHelper.YELLOW+"    'e'"+StyleHelper.RESET);
        System.out.println("Inventory:");
        System.out.println(StyleHelper.YELLOW+"    'i'"+StyleHelper.RESET);
        System.out.println("Wait for a turn:");
        System.out.println(StyleHelper.YELLOW+"    'z'"+StyleHelper.RESET);
        System.out.println("Pick up:");
        System.out.println(StyleHelper.YELLOW+"    'p'"+StyleHelper.RESET);
        System.out.println("Alchemy:");
        System.out.println(StyleHelper.YELLOW+"    'f'"+StyleHelper.RESET);

    }

    public static void e_to_exit() {
        System.out.println(StyleHelper.YELLOW + "Info: enter 'e' to exit this menu." + StyleHelper.RESET);
        System.out.println();
    }

    /**
     * Opens the alchemy crafting UI
     *
     * Player can select Ingredients to combine and make a solution
     *
     * @return boolean
     * @throws IOException
     *
     *
     *
     * ************************************
     * ************************************
     * ************************************
     *
     * <<< ERROR WITH THIS LOOP WHEN EXITING AFTER TRYING TO CRAFT ITEM, CHOOSING INVALID CONTAINER
     * THEN ENTERING 'E' TO EXIT THE MENU, IT RE_PROMPTS MULTIPLE TIMES BEFORE ACCEPTING THE EXIT COMMAND
     *
     * ************************************
     * ************************************
     * ************************************
     *
     *
     *
     *
     *
     *
     *
     */
    public static boolean open_alchemy_crafting() throws IOException, InterruptedException {

        while (true) {

            Darklighter.player.get_alchemy().check_formula();
            Darklighter.player.get_alchemy().alchemy_crafting_UI();
            String choice = "";

            e_to_exit();

            System.out.println("Enter one of the numbers to edit the ingredient section: ");
            System.out.print(" > ");

            choice = Darklighter.INPUT.nextLine();

            if (!choice.equals("e")) {                  // Enter 'e' to exit this menu

                if (choice.toLowerCase().equals("z")
                        && Darklighter.player.get_alchemy().check_formula()) {   // Enter 'z' to craft the item
                    if (craft_alchemy_item()) {
                        return true;
                    } else {
                        open_alchemy_crafting();            // Return to alchemy UI on unsuccessful craft
                    }
                }

                try {

                    DECISION = Integer.parseInt(choice);  // Otherwise, try to cast as int

                } catch (NumberFormatException e) {                             // Catch Format exception for errors
                    System.out.println("Please enter a relevant command.");
                    System.out.println();
                    open_alchemy_crafting();
                }

                if (DECISION >= 1 && DECISION <= Alchemy.SLOTS) {
                    edit_ingredient_slot(DECISION);
                } else {
                    System.out.println("Incorrect value entered.");
                }
            } else {
                Darklighter.player.get_alchemy().reset_ingredients();
                return false;
            }
        }
    }

    /**
     * Fills the given ingredient slot, or changes/empties it if it is already filled
     */
    private static void edit_ingredient_slot(int slot) {
        Alchemy alchemy = Darklighter.player.get_alchemy();

        if (alchemy.getIngredient(slot) != null && !change_or_remove_ingredient()) {
            alchemy.setIngredient(slot, null);          // Player chose to remove it
            return;
        }

        Ingredient chosen = choose_ingredient(slot);
        if (chosen == null) {
            System.out.println("No ingredient chosen.");
        } else {
            alchemy.setIngredient(slot, chosen);
        }
    }

    /**
     * Shows user the available ingredients
     * Prompts them to choose one via ID
     * Accepts 'e' to quit menu
     * @return Ingredient / Null - notify quit
     */
    public static Ingredient choose_ingredient(int num) {

        boolean chosen = false;
        Item ingredient_chosen = null;
        String choice = "";

        while (!chosen) {

            Darklighter.player.getInventory().show_all_ingredients();           // Display Ingredients

            try {
                System.out.print("Select an ingredient ("+num+") > ");

                choice = Darklighter.INPUT.nextLine();

                if (choice.equals("e")) {                                       // If player wants to exit this
                    return null;
                }

                ingredient_chosen = Darklighter                                 // Otherwise get the ingredient
                        .player
                        .getInventory()
                        .choose_ingredient(Integer.parseInt(choice));

                chosen = true;                                                  // Set 'chosen' to true
            } catch (IndexOutOfBoundsException ie) {                            // If index not in array
                System.out.println("That was not an ingredient.");
                choose_ingredient(num);
            } catch (NumberFormatException ne) {                                // If num not given
                System.out.println("Please enter 'e' to quit or select a number from the Ingredients list.");
                choose_ingredient(num);
            }
        }
        return (Ingredient) ingredient_chosen;
    }

    /**
     * When player selects Ingredient slot that already has ingredient in it
     * Prompt them to change or remove it
     * @return = true=change/false=remove
     */
    public static boolean change_or_remove_ingredient() {
        String choice = "";
        System.out.println("Would you like to ("+StyleHelper.YELLOW+"c"+StyleHelper.RESET+")hange or ("+StyleHelper.YELLOW+"r"+StyleHelper.RESET+")emove ingredient?");

        try {
            choice = Darklighter.INPUT.nextLine();
        } catch (ClassCastException ce) {
            System.out.println("Please enter either 'c' or 'r'");
            System.out.println();
            change_or_remove_ingredient();
        }
        if (choice.equals("c")) {
            return true;
        } else if (choice.equals("r")) {
            return false;
        } else {
            System.out.println("Please enter 'c' or 'r' for change/remove");
            System.out.println();
            change_or_remove_ingredient();
        }
        return false;
    }

    public static boolean craft_alchemy_item() throws InterruptedException {
        String choice = "";
        Item container = null;
        Formula crafted_formula = null;

        System.out.println();
        Darklighter.player.getInventory().show_all_items();
        System.out.println();

        e_to_exit();

        System.out.println("Choose an item to store this in.");
        System.out.print(" > ");

        choice = Darklighter.INPUT.nextLine();

        if (!choice.equals("e")) {

            try {

                DECISION = Integer.parseInt(choice);
                container = Darklighter.player.getInventory().choose_item(DECISION);
                crafted_formula = Darklighter.player.get_alchemy().craft_formula(container);

                if (crafted_formula == null) {
                    System.out.println("Cannot store "
                            + Darklighter.player.get_alchemy().the_formula.getName()
                            + " inside " + container.getName()
                            + ".");
                    Darklighter.pause(2500);
                    return false;
                } else {
                    System.out.println(crafted_formula.getName() + " created.");
                    System.out.println(crafted_formula.getName());          // Works
                    System.out.println(crafted_formula.getGroup());         // Works
                    System.out.println(crafted_formula.getContainer());     // Works
                    System.out.println(crafted_formula.getType());          // This is null ?? Should be populated
                    System.out.println(crafted_formula.getDescription());   // This is null ?? Should be ""
                    if (Darklighter.player.getInventory().replace_with(crafted_formula,container)) {
                        Darklighter.player.get_alchemy().use_up_ingredients(Darklighter.player);
                        Darklighter.event_log.record(Darklighter.player.getName() + " brewed " + crafted_formula.getName());
                        return true;
                    } else {
                        System.out.println("Error adding to inventory.");
                    }
                }

            } catch (NumberFormatException ne) {
                System.out.println("Please enter a numerical value.");
                craft_alchemy_item();
            } catch (NullPointerException ne) {
                System.out.println("That is not an item, please choose a number from the list.");
                craft_alchemy_item();
            }

        }
        return false;

    }

    /**
     * Calls the display_inventory() method from the player object
     *
     * Gives the player the option to choose an item from the inventory
     *
     * Or enter 'x' to leave
     * @param player
     */
    public static void show_player_inventory(Player player) {

        System.out.println("\n\n\n\n\n\n\n");

        player.display_inventory();
        System.out.println();
        System.out.println("Choose an Item or press 'X' to return > ");

        String choice = Darklighter.INPUT.next();

        if (!choice.equals("x")) {                                      // If player hasn't chosen to exit

            try {                                                       // Try and use the item selected
                DECISION = Integer.parseInt(choice);
                Item chosen_item = player.getInventory().return_inventory().get(Integer.parseInt(choice)-1);

                item_options(chosen_item, Darklighter.player);

            } catch (IndexOutOfBoundsException io) {                    // If choice not in the list shown
                System.out.println("** Invalid choice, please choose from the list **");
                show_player_inventory(player);
            } catch (NumberFormatException | InterruptedException e) {  // If input is not a number
                System.out.println("Exiting inventory...");
            } catch (NullPointerException np) {  // If item is null
                System.out.println("** Please choose an item from the list **");
                show_player_inventory(player);
            }
        }
    }

    public static boolean prompt_use(Item item) throws InterruptedException {
        System.out.println();
        System.out.println(item);
        System.out.println();

        System.out.print(StyleHelper.BG_GREEN+"Use item? (y/n)"+StyleHelper.RESET+" > ");

        String choice = Darklighter.INPUT.nextLine();

        if (choice.equals("y")) {
            return true;
        }
        return false;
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

        if (item instanceof Weapon || item instanceof Shield || item instanceof Armour) {

            use_weapon_armour_shield_item(item);
        }
        else if (item instanceof Formula || item instanceof Ingredient) {

            use_formula_ingredient(item);
        }
        else if (item instanceof Currency) {

            use_currency_item(item);
        }
        else {

            use_general_item(item);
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
                if (confirm_action("Do you want to split " +StyleHelper.BLUE+ i2.getName() +StyleHelper.RESET+ "?")) {
                    splits(i2);
                    System.out.println(i2.getName() + " split.");
                }
            } else {
                if (confirm_action("Do you want to split " +StyleHelper.BLUE+ i1.getName() +StyleHelper.RESET+ "?")) {
                    splits(i1);
                    System.out.println(i1.getName() + " split.");
                }
            }

        // WRITES and WRITABLE
        } else if (i1.has_item_type(ItemType.WRITES) && i2.has_item_type(ItemType.WRITABLE) ||
                i2.has_item_type(ItemType.WRITES) && i1.has_item_type(ItemType.WRITABLE)) {

            if (i2.has_item_type(ItemType.WRITABLE)) {
                write_on(i2);
                Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " scribbles hastily with " + StyleHelper.style(i1.getName(), StyleHelper.BLUE) + ".");
            } else {
                write_on(i1);
                Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " scribbles hastily with " + StyleHelper.style(i2.getName(), StyleHelper.BLUE) + ".");
            }

        // SOAKS and ABSORBS
        } else if (i1.has_item_type(ItemType.SOAKS) && i2.has_item_type(ItemType.ABSORBS) ||
                i2.has_item_type(ItemType.SOAKS) && i1.has_item_type(ItemType.ABSORBS)) {

            if (i2.has_item_type(ItemType.ABSORBS)) {
                if (confirm_action("Soak " +StyleHelper.BLUE+ i2.getName() +StyleHelper.RESET+ " with " +StyleHelper.BLUE+ i1.getName() +StyleHelper.RESET+ "?")) {
                    absorbs(i2, i1);
                    Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " soaks " + i2.getName() + " with " + i1.getName() + ".");
                }
            } else {
                if (confirm_action("Soak " +StyleHelper.BLUE+ i1.getName() +StyleHelper.RESET+ " with " +StyleHelper.BLUE+ i2.getName() +StyleHelper.RESET+ "?")) {
                    absorbs(i1, i2);
                    Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " soaks " + i1.getName() + " with " + i2.getName() + ".");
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
        if (confirm_action("Set " +StyleHelper.BLUE+ item.getName() +StyleHelper.RESET+ " alight?")) {
            item.set_alight();
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " sets " + item.getName() + " alight.");
            Darklighter.event_log.record(Darklighter.player.getName() + " set " + item.real_name() + " alight");
        }
    }

    private static void coat_weapon(Formula f, Weapon w) {
        if (confirm_action("Coat " +StyleHelper.BLUE+ w.getName() +StyleHelper.RESET+ " with " +StyleHelper.GREEN+ f.getName() +StyleHelper.RESET+ "?")
                && !Darklighter.player.apply_formula(f, w)) {
            System.out.println(w.getName() + " is already coated.");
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
                Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " cuts " + item.getName() + " into rags.");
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
        System.out.println("Write something on the " + surface.getName() +".");
        System.out.print(" > ");

        note = readLine().trim();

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
        System.out.println("    Looks: " + enemy.looks() + " | " + equipment(enemy, false));
        print_active_effects(enemy);
    }

    private static String equipment(Character character, boolean show_damage) {
        List<String> equipped = new ArrayList<>();
        Weapon weapon = character.getEquipped_weapon();
        equipped.add("Weapon: " + weapon.getName() + (show_damage ? " (" + weapon.getDamage() + " damage)" : ""));

        List<String> armour = new ArrayList<>();
        if (character.getHeadArmour() != null) { armour.add(character.getHeadArmour().getName()); }
        if (character.getChestArmour() != null) { armour.add(character.getChestArmour().getName()); }
        if (!armour.isEmpty()) { equipped.add("Armour: " + String.join(", ", armour)); }

        if (character.getOff_hand() != null) { equipped.add("Off-Hand: " + character.getOff_hand().getName()); }
        return String.join(" | ", equipped);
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
     * @return
     */
    public static int show_player_attacks() {
        Message.before_menu();
        Darklighter.player.show_player_abilities_in_battle();
        System.out.print(" > ");
        try {
            return Integer.parseInt(readLine().trim());
        } catch (NumberFormatException nf) {
            Message.MISTAKE.show("Please enter a numeric value from the list!");
            return 0;                       // Not a valid ability, so the player is asked again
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
            return Integer.parseInt(readLine().trim().toLowerCase());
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
     * Keeps asking until the player enters a number from 1 to max
     */
    static int read_choice(int max) {
        while (true) {
            try {
                DECISION = Integer.parseInt(readLine().trim());
            } catch (NumberFormatException ne) {
                DECISION = 0;
            }

            if (DECISION >= 1 && DECISION <= max) {
                return DECISION;
            }

            System.out.println("Please enter a value from 1-" + max);
            System.out.print(" > ");
        }
    }

    /**
     * Prompts player for a second item from the inventory and combines the two
     */
    private static void combine_with(Item item) throws InterruptedException {
        System.out.println();
        Darklighter.player.display_inventory();
        System.out.println("Select an item to combine with: ");
        System.out.print(" > ");

        String choice = Darklighter.INPUT.nextLine();

        if (choice.equals("x")) {                       // Player has chosen to exit
            return;
        }

        try {
            DECISION = Integer.parseInt(choice);
            Item chosen_item = Darklighter.player.getInventory().return_inventory().get(DECISION - 1);
            combine_items(item, chosen_item);
        } catch (IndexOutOfBoundsException io) {        // If choice not in the list shown
            System.out.println("** Invalid choice, please choose from the list **");
            show_player_inventory(Darklighter.player);
        } catch (NumberFormatException e) {             // If input is not a number
            System.out.println("Exiting inventory...use_general_item");
        } catch (NullPointerException np) {             // If item is null
            System.out.println("** Please choose an item from the list **");
            show_player_inventory(Darklighter.player);
        }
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
        return StyleHelper.style(item.getName(), StyleHelper.BLUE)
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
     * Throws one of the item in a direction. It falls at the feet of the first enemy in the way
     * What happened is shown under the map, next to where it landed
     */
    private static void throw_item(Item item) {
        System.out.print("Throw it which way? ('w','a','s','d', or 'e' to keep it) > ");
        String direction = readLine().trim().toLowerCase();
        while (!direction.matches("[wasde]")) {
            System.out.print("Please enter 'w','a','s','d' or 'e' > ");
            direction = readLine().trim().toLowerCase();
        }
        if (direction.equals("e")) {
            return;
        }

        Player player = Darklighter.player;
        Room room = player.getCurrent_room();
        int move_x = direction.equals("w") ? -1 : direction.equals("s") ? 1 : 0;
        int move_y = direction.equals("a") ? -1 : direction.equals("d") ? 1 : 0;

        Item thrown = take_one(item);
        int distance = room.throw_distance(player.getCurrent_pos_x(), player.getCurrent_pos_y(), move_x, move_y, throw_range(item));
        int landed_x = player.getCurrent_pos_x() + move_x * distance;
        int landed_y = player.getCurrent_pos_y() + move_y * distance;
        boolean landed = room.place_item(thrown, landed_x, landed_y);
        Enemy enemy = room.enemy_at(landed_x, landed_y);

        if (!landed) {
            room.add_news(item_label(thrown) + " splashes into the river and is swept away.");
        } else if (distance == 0) {
            room.add_news(item_label(thrown) + " hits the wall and falls at " + player.shown_name() + "'s feet.");
        } else if (enemy != null) {
            room.add_news(item_label(thrown) + " hits " + enemy.shown_name() + " and falls at their feet.");
        } else {
            room.add_news(item_label(thrown) + " lands " + distance + (distance == 1 ? " step" : " steps") + " away.");
        }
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
        List<Item> items = player.getInventory().return_inventory();
        List<String> options = new ArrayList<>();
        for (Item item : items) { options.add(item_label(item) + (player.isEquipped(item) ? " (equipped)" : "")); }
        options.add("Nothing");

        Message.before_menu();
        System.out.println("What would you like to throw?");
        print_menu(options.toArray(new String[0]));
        int choice = read_choice(options.size());
        return choice == options.size() ? null : items.get(choice - 1);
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
            print_menu(options.toArray(new String[0]));
            int choice = read_choice(options.size());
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

    public static void use_currency_item(Item item) {
        give_item_options(item);

        switch (read_choice(4)) {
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
                throw_item(item);
                break;
        }
    }

    /**
     * Shows and handles the options for general items
     * Healing items have an extra 'Heal' option
     * @param item
     */
    public static void use_general_item(Item item) throws InterruptedException {
        give_item_options(item);

        boolean healing = item.isHealing_item();
        int choice = read_choice(healing ? 5 : 4);

        if (healing && choice == 3) {
            Darklighter.player.heal(item);
            return;
        }
        if (healing && choice > 3) {
            choice--;                   // Skip past 'Heal', so the rest line up with a normal item
        }

        switch (choice) {
            case 1:
                combine_with(item);
                break;
            case 2:
                examine_item(item);
                break;
            case 3:
                drop_item(item);
                break;
            case 4:
                throw_item(item);
                break;
        }
    }

    /**
     * If a potion is stored poorly, it has a chance to spill and go all over you, applying the potion's effects to you
     * @param f
     */
    public static void potion_accidently_activates(Formula f) {
        System.out.println("Perhaps you should have stored this more appropriately, " + '\n' +
                "Your " +StyleHelper.GREEN+ f.getName()+StyleHelper.RESET+ " spills from the "+StyleHelper.BLUE+ f.getContainer().getName() +StyleHelper.RESET+ " that it was held in!");
        System.out.println();
        System.out.println("The contents go all over you!");
        Darklighter.player.consume_formula(f);
    }

    public static void use_weapon_armour_shield_item(Item item) throws InterruptedException {
        give_item_options(item);

        switch (read_choice(5)) {
            case 1:
                combine_with(item);
                break;
            case 2:
                examine_item(item);
                break;
            case 3:
                if (Darklighter.player.isEquipped(item)) {
                    unequip_item(item);
                    Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " puts away their " + StyleHelper.style(item.getName(), StyleHelper.BLUE) + ".");
                } else {
                    Darklighter.player.quick_equip(item);
                    System.out.println(StyleHelper.BLUE + item.getName() + StyleHelper.RESET + " equipped.");
                }
                break;
            case 4:
                drop_item(item);
                break;
            case 5:
                throw_item(item);
                break;
        }
    }

    public static void use_formula_ingredient(Item item) throws InterruptedException {
        give_item_options(item);

        switch (read_choice(5)) {
            case 1:
                combine_with(item);
                break;
            case 2:
                examine_item(item);
                break;
            case 3:
                if (confirm_action("Consume " + item.getName() +"?")) {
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
                throw_item(item);
                break;
        }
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
        String answer = readLine().trim().toLowerCase();

        while (!answer.equals("y") && !answer.equals("n")) {
            System.out.println();
            System.out.print("Invalid input, please enter 'y' or 'n' > ");
            answer = readLine().trim().toLowerCase();
        }
        return answer.equals("y");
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
                if (Darklighter.INPUT.nextLine().equals("y")) {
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

    public static String readLine() {
        String line = Darklighter.INPUT.nextLine();
        while (line.isEmpty()) {
            line = Darklighter.INPUT.nextLine();
        }
        Message.player_answered();
        return line;
    }

    public static void pickup_event(Item item) throws IOException {

        assert !item.getName().isEmpty();

        System.out.println();
        System.out.print("You find '" + StyleHelper.style(item.getName(), StyleHelper.BLUE, StyleHelper.BOLD) + "', would you like to pick it up?" + yesNo() + " > ");

        if (read_yes_no()) {
            System.out.println();
            if (!Darklighter.player.add_to_inventory(item)) {
                leave_on_ground(item);
            }
            System.out.println();
        }
        else {
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " moves on from this item, leaving it to gather dust..");
            leave_on_ground(item);
        }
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
            print_menu("Use", "Examine", Darklighter.player.isEquipped(i) ? "Un-Equip" : "Equip", "Drop", "Throw");

        } else if (i instanceof Formula || i instanceof Ingredient) {

            print_menu("Use", "Examine", "Consume", "Drop", "Throw");

        } else if (i instanceof Currency) {

            print_menu("Split", "Examine", "Drop", "Throw");

        } else if (i.isHealing_item()) {

            i.print_to_string_healing();
            System.out.println();
            print_menu("Use", "Examine", "Heal", "Drop", "Throw");

        } else {

            i.print_to_string();
            System.out.println();
            print_menu("Use", "Examine", "Drop", "Throw");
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
        System.out.print("Would you like to save your game?" + yesNo() + " > ");
        if (read_yes_no()) {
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
