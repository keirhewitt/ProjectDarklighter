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
    private static final int MAP_TEXT_WIDTH = 63;
    public boolean visited = false;

    public static final int FIRE_DAMAGE = 2;
    public static final double ENEMY_CHANCE = 1.0 / 7;                      // That an encounter is an enemy

    static final int NOTICE_DISTANCE = 2;                                   // How close enemies notice the player, even diagonally
    static final double WANDER_CHANCE = 0.3;                                // Each turn, for enemies who haven't noticed the player
    private static final int[][] STEPS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};    // North, south, west, east

    public static final int SIZE = 7;                                       // Rooms are SIZE x SIZE tiles
    private final Map<Integer, List<Item>> ground = new HashMap<>();        // Items lying on each tile
    private final Map<Integer, Enemy> enemies = new HashMap<>();            // Who is standing on each tile
    private final List<String> news = new ArrayList<>();                    // What happened since the player last looked
    private final List<Enemy> died_while_player_was_away = new ArrayList<>();     // Until the player is rewarded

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
        return can_move(player.getCurrent_pos_x() >= 1, "cannot move North!");
    }

    public boolean check_east() {
        return can_move(player.getCurrent_pos_y() <= 5, "cannot move East!");
    }

    public boolean check_west() {
        return can_move(player.getCurrent_pos_y() >= 1, "cannot move West!");
    }

    public boolean check_south() {
        return can_move(player.getCurrent_pos_x() <= 5, "cannot move South!");
    }

    /**
     * @param why_not - follows the player's name, i.e. "cannot move South!"
     */
    protected boolean can_move(boolean allowed, String why_not) {
        if (!allowed) {
            Message.MISTAKE.show(player.shown_name() + " " + why_not);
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

    private static int tile_key(int x, int y) { return x * SIZE + y; }

    /**
     * Swaps some of this room's encounters for enemies, who wait there until the player comes to them
     * There is always at least one in the first room, so the player can gain experience while enemies are weakest
     * @param room_number - enemies are stronger in higher rooms
     */
    public void spawn_enemies(int room_number) {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                boolean encounter = is_open(x, y) && check_tile(x, y) != 0 && check_tile(x, y) != 2;
                if (encounter && d1.chance_roll() < ENEMY_CHANCE) {
                    encounter_completed(x, y);
                    place_enemy(Darklighter.encounter.generate_enemy(player, room_number), x, y);
                }
            }
        }

        while (room_number == 1 && enemies.isEmpty()) {
            int x = d1.manualDiceRoll(SIZE) - 1;
            int y = d1.manualDiceRoll(SIZE) - 1;
            if (check_tile(x, y) != 2) {
                encounter_completed(x, y);
                place_enemy(Darklighter.encounter.generate_enemy(player, room_number), x, y);
            }
        }
    }

    /**
     * Who is standing on the given tile, null if there's nobody
     */
    public Enemy enemy_at(int x, int y) { return enemies.get(tile_key(x, y)); }

    public void place_enemy(Enemy enemy, int x, int y) { enemies.put(tile_key(x, y), enemy); }

    public void remove_enemy(int x, int y) { enemies.remove(tile_key(x, y)); }

    /**
     * Everything the enemy was carrying falls on the given tile
     */
    public void drop_loot(Enemy enemy, int x, int y) {
        List<Item> carried = enemy.getInventory().return_inventory();
        for (Item item : carried) { place_item(item, x, y); }
        carried.clear();
    }

    /**
     * Items lying on the given tile
     */
    public List<Item> items_at(int x, int y) {
        return ground.computeIfAbsent(tile_key(x, y), tile -> new ArrayList<>());
    }

    /**
     * Leaves an item on the given tile, where it stays until somebody picks it up
     * @return - false if the item was lost instead (i.e. fell in a river)
     */
    public boolean place_item(Item item, int x, int y) {
        if (sweeps_away_items_at(x, y)) { return false; }
        items_at(x, y).add(item);
        return true;
    }

    /**
     * Is anything that lands here lost?
     */
    protected boolean sweeps_away_items_at(int x, int y) { return false; }

    /**
     * Can something be thrown through this tile? Anything else is a wall
     */
    protected boolean is_open(int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE;
    }

    /**
     * How many tiles something travels from (x,y) before it runs out of distance, hits a wall or reaches an enemy
     */
    public int throw_distance(int x, int y, int move_x, int move_y, int max) {
        int travelled = 0;
        while (travelled < max && is_open(x + move_x * (travelled + 1), y + move_y * (travelled + 1))) {
            travelled++;
            if (enemy_at(x + move_x * travelled, y + move_y * travelled) != null) { break; }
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
     * Hurts a character on the player's tile (the player, or who they are fighting) if it or they are on fire
     */
    public void burn(Character character) {
        burn(character, player.getCurrent_pos_x(), player.getCurrent_pos_y());
    }

    /**
     * A fire on the ground and being on fire both hurt, so somebody can be burnt twice
     */
    private void burn(Character character, int x, int y) {
        if (is_dangerous(x, y)) {
            if (character.is_covered_in_oil()) {
                news.add("The oil on " + character.shown_name() + " catches fire!");
                character.set_on_fire();
            }
            burn(character, "The fire burns " + character.shown_name());
        }
        if (character.is_on_fire() && !character.hasDied()) {
            character.burn_for_a_turn();
            burn(character, character.shown_name() + " is on fire, and burns");
            if (!character.is_on_fire() && !character.hasDied()) {
                news.add("The flames on " + character.shown_name() + " go out.");
            }
        }
    }

    private void burn(Character character, String what_happens) {
        int damage = character.damage_from_fire(FIRE_DAMAGE);
        if (damage == 0) {
            news.add("The flames don't hurt " + character.shown_name() + ".");
            return;
        }
        news.add(what_happens + " for " + StyleHelper.damage(damage) + " damage!");
        character.loseHealth(damage, news::add);
        if (character.hasDied()) {
            Darklighter.event_log.record(character.getName() + " burned to death");
        }
        tell_if_player_died();
    }

    /**
     * Status effects like poison last for a number of turns, in or out of a fight
     */
    public void status_effects_wear_off(Character character) {
        character.decrease_active_status_effects(news::add);
        character.die_if_out_of_health(news::add);
        tell_if_player_died();
    }

    /**
     * News is usually shown under the map, but there won't be another map once the player has died
     */
    private void tell_if_player_died() {
        if (player.hasDied()) { print_news(); }
    }

    /**
     * Enemies are hurt by poison, being on fire or standing in one. They drop what they carry if it kills them
     */
    private void hurt_enemies() {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Enemy enemy = enemy_at(x, y);
                if (enemy == null) { continue; }

                status_effects_wear_off(enemy);
                if (!enemy.hasDied()) { burn(enemy, x, y); }
                if (enemy.hasDied()) { enemy_dies_on_map(enemy, x, y); }
            }
        }
    }

    private void enemy_dies_on_map(Enemy enemy, int x, int y) {
        remove_enemy(x, y);
        drop_loot(enemy, x, y);
        if (player_is_here()) {
            Darklighter.enemy_defeated(enemy);
        } else {
            died_while_player_was_away.add(enemy);
        }
    }

    private boolean player_is_here() { return player.getCurrent_room() == this; }

    /**
     * @return - everybody who died while the player was away, but only the first time it is asked
     */
    List<Enemy> take_unrewarded_deaths() {
        List<Enemy> deaths = new ArrayList<>(died_while_player_was_away);
        died_while_player_was_away.clear();
        return deaths;
    }

    /**
     * Effects and fire carry on after the player leaves, but enemies stay where they are, as there's nobody to hunt.
     * The player only hears about deaths, not every flame in between
     */
    void take_turn_without_player() {
        tick();
        news.clear();
    }

    /**
     * A turn passes in this room after a round of a fight. Nobody else moves, so they can't interrupt it
     */
    public void tick() {
        hurt_enemies();                                 // Before the fire spreads, the same as for the player
        spread_fire();
    }

    /**
     * A turn passes in this room after the player moves, waits or throws something
     */
    public void tick_and_move_enemies() {
        hurt_enemies();
        move_enemies();                                 // After they burn, so a fire always hurts them before they escape it
        spread_fire();
    }

    /**
     * Enemies move one tile out of a fire, or towards the player if they are close. If they aren't, they sometimes wander
     * An enemy the player has walked into stays where it is, to fight them
     */
    private void move_enemies() {
        for (int tile : new TreeSet<>(enemies.keySet())) {
            int x = tile / SIZE;
            int y = tile % SIZE;
            if (distance_to_player(x, y) == 0) { continue; }

            boolean hunting = has_noticed_player(x, y);
            boolean moves = is_dangerous(x, y) || hunting || d1.happens(Gamble.ENEMY_WANDERS, WANDER_CHANCE);
            List<int[]> steps = steps_from(x, y);
            if (hunting && !is_dangerous(x, y)) {
                steps.removeIf(step -> distance_to_player(step[0], step[1]) >= distance_to_player(x, y));
            }
            if (moves && !steps.isEmpty()) {
                int[] step = steps.get(d1.manualDiceRoll(steps.size()) - 1);
                Enemy enemy = enemy_at(x, y);
                remove_enemy(x, y);
                place_enemy(enemy, step[0], step[1]);
            }
        }
    }

    private boolean has_noticed_player(int x, int y) {
        return Math.abs(player.getCurrent_pos_x() - x) <= NOTICE_DISTANCE
                && Math.abs(player.getCurrent_pos_y() - y) <= NOTICE_DISTANCE;
    }

    /**
     * How many steps away the player is
     */
    private int distance_to_player(int x, int y) {
        return Math.abs(player.getCurrent_pos_x() - x) + Math.abs(player.getCurrent_pos_y() - y);
    }

    /**
     * The tiles next to this one that an enemy would step onto. They stay out of dangerous fires
     */
    private List<int[]> steps_from(int x, int y) {
        List<int[]> steps = new ArrayList<>();
        for (int[] step : STEPS) {
            int next_x = x + step[0];
            int next_y = y + step[1];
            if (can_walk_on(next_x, next_y) && enemy_at(next_x, next_y) == null && !is_dangerous(next_x, next_y)) {
                steps.add(new int[]{next_x, next_y});
            }
        }
        return steps;
    }

    /**
     * Enemies keep off doors and encounters, so they never get in the way of what is there
     */
    protected boolean can_walk_on(int x, int y) { return is_open(x, y) && check_tile(x, y) == 0; }

    /**
     * The player runs back to where they came from. If another enemy has taken that tile, they run to a free one instead
     */
    void player_runs_back() {
        List<int[]> other_ways = steps_from(player.getCurrent_pos_x(), player.getCurrent_pos_y());
        player.step_back();
        if (enemy_at(player.getCurrent_pos_x(), player.getCurrent_pos_y()) != null && !other_ways.isEmpty()) {
            player.set_current_position(other_ways.get(0)[0], other_ways.get(0)[1]);
        }
    }

    /**
     * Things that catch fire this turn start to spread it and burn away from the next one
     */
    private void spread_fire() {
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
     * What to draw for a tile the player can see - items show on free tiles, but never hide a door, enemy or encounter
     */
    protected String tile_symbol(int x, int y, Object tile) {
        if (enemy_at(x, y) != null) {
            return (is_dangerous(x, y) || enemy_at(x, y).is_on_fire() ? StyleHelper.RED : StyleHelper.PURPLE) + "E" + StyleHelper.RESET;
        }
        if (is_burning(x, y)) {
            String colour = is_dangerous(x, y) ? StyleHelper.RED : StyleHelper.YELLOW;
            return colour + (tile.toString().equals("0") ? "^" : tile) + StyleHelper.RESET;
        }
        if (tile.toString().equals("0") && !items_at(x, y).isEmpty()) {
            return StyleHelper.GREEN + "*" + StyleHelper.RESET;
        }
        return tile.toString();
    }

    /**
     * Drawn right after the tile's symbol, in the space before its edge, if that symbol hides items lying there
     */
    protected String item_mark(int x, int y, Object tile) {
        boolean hides_items = enemy_at(x, y) != null || !tile.toString().equals("0");
        return hides_items && !items_at(x, y).isEmpty() ? StyleHelper.GREEN + "*" + StyleHelper.RESET : " ";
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
        String equipped = "              Currently Equipped: ";
        System.out.print("| " + equipped + player.getEquipped_weapon().shown_name(MAP_TEXT_WIDTH - equipped.length()) + "|");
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
        System.out.println("|   * → ITEM  |  ^ → FIRE  |  E → ENEMY  | p → PICK UP  z → WAIT |");
        System.out.println("|   i → INVENTORY  |  c → CHARACTER  |  e → EXAMINE  |  f → BREW |");
        System.out.println("+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►+◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►+");
        print_items_here();
        print_news_under_map();
    }

    /**
     * Something the player will be told under the map, the next time they see it
     */
    public void add_news(String what) { news.add(what); }

    public boolean has_news() { return !news.isEmpty(); }

    /**
     * Tells the player what has happened in the room since they were last told
     */
    public void print_news() {
        news.forEach(Message.WORLD::show);
        news.clear();
    }

    /**
     * The same, but all at once. The map stays on the screen, so there's no need to slow the player down
     */
    private void print_news_under_map() {
        Message.WORLD.show_together(news);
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
     * Whether the map shows what is on this tile. Some types of room have no fog of war, and show everything
     */
    protected boolean is_visible(int x, int y) { return is_near_player_or_lit(x, y); }

    protected boolean is_near_player_or_lit(int x, int y) {
        return Math.abs(player.getCurrent_pos_x() - x) <= 1
                && Math.abs(player.getCurrent_pos_y() - y) <= 1
                || is_burning(x, y);
    }

    /**
     * Prints a single tile, if the player can see it
     */
    protected void print_tile(int x, int y, boolean player_here) {
        if (player_here) {
            System.out.print("[ "+StyleHelper.YELLOW +"X"+StyleHelper.RESET +" ] ");
        } else if (is_visible(x, y)) {
            System.out.print("[ " + tile_symbol(x, y, tiles[x][y]) + item_mark(x, y, tiles[x][y]) + "] ");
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
