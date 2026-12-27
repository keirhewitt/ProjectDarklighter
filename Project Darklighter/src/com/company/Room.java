package com.company;

import java.util.*;

/**
 * Rooms will be the stages for each encounter
 * Player will move between randomly generated rooms, populated with enemies, loot etc.
 * Rooms will contain a grid and players will move within this grid.
 * Each tile on the grid will either be 0, 1 or 2
 *  1 - Instance (Could be loot or enemy or other..)
 *  0 - Free tile (Nothing)
 *  2 - Door
 *
 *  Doors will HAVE to be - at least 1 where you came in (bottom middle - [6][3])**
 *                        - Then one at another mid point in the room
 *                          i.e. [0][3], [3][0], [3][6]
 *
 * Player will always be facing North - 1 Door will always be [6][3]
 */
public class Room implements java.io.Serializable  {

    public Dice d1 = new Dice();
    private int[][] tiles = new int[7][7];
    public Player player;
    public String middleAlignRoom = "| %-63s|";
    public boolean visited = false;

    public static final int FIRE_DAMAGE = 2;

    public static final int SIZE = 7;                                       // Rooms are SIZE x SIZE tiles
    private final Map<Integer, List<Item>> ground = new HashMap<>();        // Items lying on each tile
    private final List<String> news = new ArrayList<>();                    // What happened since the player last looked

    /**


             0,0     0,1     0,2     0,3     0,4     0,5     0,6
             < >     < >     < >     < >     < >     < >     < >

             1,0     1,1     1,2     1,3     1,4     1,5     1,6
             < >     < >     < >     < >     < >     < >     < >

             2,0     2,1     2,2     2,3     2,4     2,5     2,6
             < >     < >     < >     < >     < >     < >     < >

             3,0     3,1     3,2     3,3     3,4     3,5     3,6
             < >     < >     < >     < >     < >     < >     < >

             4,0     4,1     4,2     4,3     4,4     4,5     4,6
             < >     < >     < >     < >     < >     < >     < >

             5,0     5,1     5,2     5,3     5,4     5,5     5,6
             < >     < >     < >     < >     < >     < >     < >

             6,0     6,1     6,2     6,3     6,4     6,5     6,6
             < >     < >     < >     < >     < >     < >     < >

    */


    public Room(Player player) {
        create_standard_grid();
        set_door();
        this.player = player;
    }

    public boolean enter_room() {
        player.set_current_position(6, 3);
        player.archive_current_room();
        player.set_current_room(this);
        news.clear();
        if (!has_visited()) {               // If player hasn't visited before
            visit_room();                   // Set visit = true
            return false;                   // Return false (no xp gain)
        }
        return true;
    }

    /**
     * Check if player can move in this direction, and tell them if they can't
     * Room types with their own rules override these
     * @return - true/false
     */
    public boolean check_north() {
        return can_move(player.getCurrent_pos_x() >= 1, "You cannot move North!");
    }

    public boolean check_east() {
        return can_move(player.getCurrent_pos_y() <= 5, "You cannot move East!");
    }

    public boolean check_west() {
        return can_move(player.getCurrent_pos_y() >= 1, "You cannot move West!");
    }

    public boolean check_south() {
        return can_move(player.getCurrent_pos_x() <= 5, "You cannot move South!");
    }

    protected boolean can_move(boolean allowed, String blocked_message) {
        if (!allowed) {
            System.out.println(blocked_message);
        }
        return allowed;
    }

    /**
     * Returns true/false if player has visited the room before
     * @return
     */
    public boolean has_visited() {
        return visited;
    }

    public void visit_room() {
        this.visited=true;
    }

    /**
     * Items lying on the given tile
     */
    public List<Item> items_at(int x, int y) {
        return ground.computeIfAbsent(x * SIZE + y, tile -> new ArrayList<>());
    }

    /**
     * Leaves an item on the given tile, where it stays until somebody picks it up
     * @return - false if the item was lost instead (i.e. fell in a river)
     */
    public boolean place_item(Item item, int x, int y) {
        items_at(x, y).add(item);
        return true;
    }

    /**
     * Can something be thrown through this tile? Anything else is a wall
     */
    protected boolean is_open(int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE;
    }

    /**
     * How many tiles something travels from (x,y) before it runs out of distance or hits a wall
     */
    public int throw_distance(int x, int y, int move_x, int move_y, int max) {
        int travelled = 0;
        while (travelled < max && is_open(x + move_x * (travelled + 1), y + move_y * (travelled + 1))) {
            travelled++;
        }
        return travelled;
    }

    public boolean is_burning(int x, int y) {
        return items_at(x, y).stream().anyMatch(item -> item.alight);
    }

    /**
     * Is there a fire big enough to hurt? A torch or candle can be stepped over
     */
    public boolean is_dangerous(int x, int y) {
        return items_at(x, y).stream().anyMatch(item -> item.alight && !item.has_item_type(ItemType.FLAME));
    }

    /**
     * Hurts a character on the player's tile if it's on fire (enemies are always fought on the player's tile)
     */
    public void burn(Character character) {
        if (!is_dangerous(player.getCurrent_pos_x(), player.getCurrent_pos_y())) {
            return;
        }
        news.add("The fire burns " + character.getName() + " for "
                + StyleHelper.style(FIRE_DAMAGE, StyleHelper.RED) + " damage!");
        if (character.getHealth().getStat_level() <= FIRE_DAMAGE) {
            print_news();                               // Say what killed them first
        }
        character.loseHealth(FIRE_DAMAGE);
        if (character.hasDied()) {
            Darklighter.event_log.record(character.getName() + " burned to death");
        }
    }

    /**
     * A turn passes in this room, called each time the player moves and after each round of a fight
     * Things that catch fire this turn start to spread it and burn away from the next one
     */
    public void tick() {
        List<Item> catching = new ArrayList<>();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                if (fire_reaches(x, y)) {
                    for (Item item : items_at(x, y)) {
                        if (item.can_catch_fire()) { catching.add(item); }
                    }
                }
            }
        }

        List<String> burnt = new ArrayList<>();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                items_at(x, y).removeIf(item -> burns_away(item, burnt));
            }
        }
        if (!burnt.isEmpty()) {
            Darklighter.event_log.record("Fire destroyed " + String.join(", ", burnt));
        }

        for (Item item : catching) {
            news.add(IO.item_label(item) + " catches fire!");
            item.set_alight();
        }
    }

    private boolean burns_away(Item item, List<String> burnt) {
        String label = IO.item_label(item);
        if (item.burn()) {
            news.add(label + " burns away to nothing.");
            burnt.add(item.real_name());
            return true;
        }
        return false;
    }

    /**
     * Fire reaches everything on its own tile, and the tiles directly next to it
     */
    private boolean fire_reaches(int x, int y) {
        return is_burning(x, y)
                || x > 0 && is_burning(x - 1, y)
                || x < SIZE - 1 && is_burning(x + 1, y)
                || y > 0 && is_burning(x, y - 1)
                || y < SIZE - 1 && is_burning(x, y + 1);
    }

    /**
     * What to draw for a tile the player can see - items show on free tiles, but never hide a door or encounter
     */
    protected String tile_symbol(int x, int y, Object tile) {
        if (is_burning(x, y)) {
            String colour = is_dangerous(x, y) ? StyleHelper.RED : StyleHelper.YELLOW;
            return colour + (tile.toString().equals("0") ? "^" : tile) + StyleHelper.RESET;
        }
        if (tile.toString().equals("0") && !items_at(x, y).isEmpty()) {
            return StyleHelper.GREEN + "*" + StyleHelper.RESET;
        }
        return tile.toString();
    }

    private void print_items_here() {
        List<String> names = new ArrayList<>();
        for (Item item : items_at(player.getCurrent_pos_x(), player.getCurrent_pos_y())) {
            names.add(IO.item_label(item));
        }
        if (!names.isEmpty()) {
            System.out.println("On the ground: " + String.join(", ", names) + " - enter 'p' to pick up");
        }
    }

    /**
     * Display the grid
     */
    public void print_grid() {

        System.out.println("\n\n\n\n\n\n\n\n\n");
        System.out.println("+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄+");
        System.out.println("|               HEALTH - " + health_bar() + "                 |");
        System.out.println("+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄+");
        System.out.format(middleAlignRoom, "              Currently Equipped: " + player.getEquipped_weapon().getName());
        System.out.println();
        System.out.println("| - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -|");
        System.out.println("|                                                                |");
        System.out.println("|                                                                |");

        for (int i = 0; i < 7; i++) {
            System.out.print("|           ");
            for (int j = 0; j < 7; j++) {
                print_tile(i, j, player.getCurrent_pos_x() == i && player.getCurrent_pos_y() == j);
            }
            System.out.println("           |");
        }
        System.out.println("|                                                                |");
        System.out.println("|                                                                |");
        System.out.println("+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄+");
        System.out.println("|                                                                |");
        System.out.println(controls_line());
        System.out.println("| --------------------------------+----------------------------- |");
        System.out.println("|   X → PLAYER  |  0 → FREE TILE  |  1 → ENCOUNTER  |  2 → DOOR  |");
        System.out.println("|   * → ITEM ON THE GROUND  |  ^ → FIRE  |  p → PICK UP          |");
        System.out.println("+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►+◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►+");
        print_items_here();
        print_news();
    }

    /**
     * Tells the player what has happened in the room since they were last told
     */
    public void print_news() {
        news.forEach(System.out::println);
        news.clear();
    }

    private String health_bar() {
        int filled = (player.getHealth().getStat_level() * 10) / player.getMaxHealth().getStat_level();
        String bar = "[ ";
        for (int i = 1; i <= filled; i++) { bar += "▓ "; }
        for (int i = 1; i <= 10 - filled; i++) { bar += "░ "; }
        return bar + "]";
    }

    protected String controls_line() {
        return "|                For info on controls type 'help'                |";
    }

    /**
     * Prints a single tile - only the tiles next to the player are visible, or ones lit up by fire
     */
    protected void print_tile(int x, int y, boolean player_here) {
        boolean visible = Math.abs(player.getCurrent_pos_x() - x) <= 1
                && Math.abs(player.getCurrent_pos_y() - y) <= 1
                || is_burning(x, y);

        if (player_here) {
            System.out.print("[ "+StyleHelper.YELLOW +"X"+StyleHelper.RESET +" ] ");
        } else if (visible) {
            System.out.print("[ " + tile_symbol(x, y, tiles[x][y]) + " ] ");
        } else {
            System.out.print("[ "+StyleHelper.BLACK +"#"+StyleHelper.RESET + " ] ");
        }
    }

    /**
     * loops through tiles and sets each tile to 1 or 0 if not already a door (2)
     */
    public void create_standard_grid() {
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[0].length; j++) {

                // Set starting point in room to 0
                if (i == 6 && j == 3) {
                    tiles[i][j] = 2;
                }

                if (tiles[i][j] != 2) {
                    tiles[i][j] = d1.tile_spawn(); // Returns 1 or 0 randomly
                }
            }
        }
    }


    /**
     * Return the number stored at the given tile
     * @param x - x co-ord
     * @param y - y co-ord
     * @return number at tile (0,1 or 2)
     */
    public int check_tile(int x, int y) {
        return (int)tiles[x][y];
    }

    /**
     * Checks if there is an encounter at the given tile
     */
    public boolean is_encounter(int x, int y) {
        return check_tile(x, y) == 1;
    }

    /**
     * When an encounter has been completed, set the tile to 0
     * @param x - x co-ord
     * @param y - y co-ord
     */
    public void encounter_completed(int x, int y) {
        tiles[x][y] = 0;
    }

    /**
     * Choose random other door position - ({0,3}, {3,0}, {3,6}) - to create a door
     */
    public void set_door() {
        int[][] doors = {{0, 3}, {3, 0}, {3, 6}};

        int[] option = doors[d1.manualDiceRoll(3) - 1];

        tiles[option[0]][option[1]] = 2;
    }

    public String toString() {
        return StyleHelper.style("A dark room lies before you.. you can't make out walls that are not immediately adjacent,\nAnd there" +
                " isn't enough visibility to make out a roof - perhaps verticality\nIs of no consequence to you in here.", StyleHelper.BG_WHITE, StyleHelper.BLACK, StyleHelper.ITALIC);
    }
}
