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
 *  There can be a door in the middle of each side - [0][3], [6][3], [3][0], [3][6]
 *  One is where the player comes in, and each door knows which room it leads to
 */
public class Room implements java.io.Serializable  {

    public Dice d1 = new Dice();
    static final int FREE = 0;
    static final String PLAYER_SYMBOL = "@";
    static final String FREE_TILE_SYMBOL = "·";                             // Quiet, so everything else on the map stands out
    static final String ENCOUNTER_SYMBOL = "?";
    static final String DOOR_SYMBOL = "+";
    static final String ITEM_SYMBOL = "*";
    static final String FIRE_SYMBOL = "^";
    static final int ENCOUNTER = 1;
    static final int DOOR = 2;
    private int[][] tiles = new int[SIZE][SIZE];
    public Player player;
    private static final String MAP_BORDER        = "+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄+";
    private static final String MAP_BOTTOM_BORDER = "+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►+◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►+";
    private static final String EMPTY_MAP_LINE    = "|                                                                |";
    public boolean visited = false;

    public static final int FIRE_DAMAGE = 2;
    public static final double ENEMY_CHANCE = 1.0 / 7;                      // That an encounter is an enemy

    // How close the player has to be for an enemy to notice them, even diagonally. What matters is whether the player is in the light
    static final int NOTICE_DISTANCE_IN_DARK = 1;
    static final int NOTICE_DISTANCE_IN_LIGHT = 4;
    static final int DISTANCE_TO_KEEP_TRACK_IN_DARK = 2;                    // For an enemy that is already hunting them
    static final double WANDER_CHANCE = 0.3;                                // Each turn, for enemies who haven't noticed the player

    public static final int SIZE = 7;                                       // Rooms are SIZE x SIZE tiles
    static final int MIDDLE = SIZE / 2;
    static final double CERTAIN = 1;
    private static final double ENCOUNTER_CHANCE = 0.14;                    // On each tile
    static final double LIGHT_CHANCE_BESIDE_WALL = 0.02;                    // On each free tile
    static final double LIGHT_CHANCE_ELSEWHERE = 0.01;
    static final int DARK_STEPS_AROUND_LIGHT = 5;                           // Another never appears this close

    final Direction way_in;                                                 // The side the player first comes in from
    private Direction came_in_from;                                         // Last time
    private final Map<Direction, Integer> doors = new EnumMap<>(Direction.class);     // The room number each one leads to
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


    /**
     * A room the player comes into from the south
     */
    public Room(Player player) { this(player, Direction.SOUTH); }

    /**
     * It has no doors yet, see add_door
     */
    public Room(Player player, Direction way_in) {
        this.player = player;
        this.way_in = way_in;
        place_encounters();
    }

    public boolean enter_room() { return enter_room(way_in); }

    /**
     * @param side - the player starts at the door on this side
     * @return - whether they have been here before
     */
    public boolean enter_room(Direction side) {
        came_in_from = side;
        player.set_current_position(door_x(side), door_y(side));
        player.archive_current_room();
        player.set_current_room(this);
        news.clear();
        enemies.values().forEach(Enemy::forget_player);
        if (!has_visited()) {               // If player hasn't visited before
            visit_room();                   // Set visit = true
            return false;                   // Return false (no xp gain)
        }
        return true;
    }

    /**
     * Check if player can move in this direction, and tell them if they can't
     * Room types with their own rules override this
     * @return - true/false
     */
    public boolean can_go(Direction way) {
        return can_move(is_inside_after_moving(way), "cannot move " + way.label + "!");
    }

    protected boolean is_inside_after_moving(Direction way) {
        int x = player.getCurrent_pos_x() + way.move_x;
        int y = player.getCurrent_pos_y() + way.move_y;
        return is_inside(x, y);
    }

    private static boolean is_inside(int x, int y) { return x >= 0 && x < SIZE && y >= 0 && y < SIZE; }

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
     * Fills this room with enemies, who wait there until the player comes to them
     * @param depth - how far into the dungeon this room is. Enemies are stronger further in
     */
    public void spawn_enemies(int depth) {
        swap_some_encounters_for_enemies(depth);
        if (always_has_an_enemy() && enemies.isEmpty()) { spawn_enemy_on_random_tile(depth); }
    }

    /**
     * So the player regularly gains experience, and doesn't fall behind enemies further in
     */
    protected boolean always_has_an_enemy() { return true; }

    private void swap_some_encounters_for_enemies(int depth) {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                boolean encounter = is_open(x, y) && is_encounter(x, y);
                if (encounter && d1.chance_roll() < ENEMY_CHANCE) {
                    encounter_completed(x, y);
                    spawn_enemy(depth, x, y);
                }
            }
        }
    }

    private void spawn_enemy_on_random_tile(int depth) {
        List<int[]> free_tiles = tiles_enemies_can_walk_on();
        int[] tile = free_tiles.get(d1.manualDiceRoll(free_tiles.size()) - 1);
        spawn_enemy(depth, tile[0], tile[1]);
    }

    private void spawn_enemy(int depth, int x, int y) { place_enemy(Darklighter.encounter.generate_enemy(player, depth), x, y); }

    private List<int[]> tiles_enemies_can_walk_on() {
        List<int[]> tiles_to_walk_on = new ArrayList<>();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                if (can_walk_on(x, y)) { tiles_to_walk_on.add(new int[]{x, y}); }
            }
        }
        return tiles_to_walk_on;
    }

    /**
     * Leaves lit torches beside walls and lit candlesticks elsewhere, wherever there is nothing else. Call this last, once
     * everything else is in the room
     */
    void place_light_sources() {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                if (!has_space_for_light(x, y)) { continue; }
                boolean beside_wall = is_beside_wall(x, y);
                if (d1.happens(Gamble.LIGHT_SOURCE_APPEARS, beside_wall ? LIGHT_CHANCE_BESIDE_WALL : LIGHT_CHANCE_ELSEWHERE)) {
                    place_item(Darklighter.encounter.generate_lit(beside_wall ? "Torch" : "Candlestick"), x, y);
                }
            }
        }
    }

    private boolean has_space_for_light(int x, int y) {
        boolean is_empty = can_walk_on(x, y) && enemy_at(x, y) == null && items_at(x, y).isEmpty();
        return is_empty && !is_light_within(DARK_STEPS_AROUND_LIGHT, x, y) && !would_set_something_alight(x, y);
    }

    private boolean is_beside_wall(int x, int y) {
        return Arrays.stream(Direction.values()).anyMatch(way -> !is_open(x + way.move_x, y + way.move_y));
    }

    private boolean is_light_within(int steps, int x, int y) {
        for (int other_x = 0; other_x < SIZE; other_x++) {
            for (int other_y = 0; other_y < SIZE; other_y++) {
                if (Math.abs(other_x - x) + Math.abs(other_y - y) <= steps && is_burning(other_x, other_y)) { return true; }
            }
        }
        return false;
    }

    /**
     * Fire spreads to the tiles next to it
     */
    private boolean would_set_something_alight(int x, int y) {
        return Arrays.stream(Direction.values()).anyMatch(way -> is_inside(x + way.move_x, y + way.move_y)
                && items_at(x + way.move_x, y + way.move_y).stream().anyMatch(Item::can_catch_fire));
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
    protected boolean is_open(int x, int y) { return is_inside(x, y); }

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
     * Enemies move one tile out of a fire, or towards the player if they know or can guess where they are. If not, they sometimes wander
     * An enemy the player has walked into stays where it is, to fight them
     */
    private void move_enemies() {
        for (int tile : new TreeSet<>(enemies.keySet())) {
            int x = tile / SIZE;
            int y = tile % SIZE;
            if (distance_to_player(x, y) == 0) { continue; }

            look_for_player(enemy_at(x, y), x, y);
            move_enemy(enemy_at(x, y), x, y);
        }
    }

    private void move_enemy(Enemy enemy, int x, int y) {
        Integer destination = destination_of(enemy);
        List<int[]> steps = steps_from(x, y);
        if (is_dangerous(x, y)) {
            take_one_of(steps, enemy, x, y);                // Anywhere out of the fire
        } else if (destination != null) {
            steps.removeIf(step -> steps_between(step[0], step[1], destination) >= steps_between(x, y, destination));
            if (is_search_over(steps, destination)) { enemy.stop_searching(); }
            take_one_of(steps, enemy, x, y);
        } else if (d1.happens(Gamble.ENEMY_WANDERS, WANDER_CHANCE)) {
            take_one_of(steps, enemy, x, y);
        }
    }

    /**
     * The tile an enemy is heading for, or null if it has nowhere to be
     */
    private Integer destination_of(Enemy enemy) {
        if (enemy.is_hunting()) { return players_tile_key(); }
        return enemy.getTile_to_search();
    }

    private void take_one_of(List<int[]> steps, Enemy enemy, int x, int y) {
        if (steps.isEmpty()) { return; }
        int[] step = steps.get(d1.manualDiceRoll(steps.size()) - 1);
        remove_enemy(x, y);
        place_enemy(enemy, step[0], step[1]);
    }

    /**
     * Whether an enemy is about to get there, or can't get any closer
     */
    private static boolean is_search_over(List<int[]> steps_closer, int destination) {
        return steps_closer.isEmpty() || steps_closer.stream().anyMatch(step -> tile_key(step[0], step[1]) == destination);
    }

    /**
     * Sends an enemy to where the player is standing now, because something came from there. It doesn't know if they
     * have moved since, unless it notices them on the way
     */
    void search_for_player(Enemy enemy) {
        if (enemy.is_hunting()) { return; }
        enemy.set_tile_to_search(players_tile_key());
        news.add(enemy.shown_name() + " is coming to see who threw that!");
    }

    private int players_tile_key() { return tile_key(player.getCurrent_pos_x(), player.getCurrent_pos_y()); }

    private static int steps_between(int x, int y, int tile) { return Math.abs(tile / SIZE - x) + Math.abs(tile % SIZE - y); }

    /**
     * Starts or stops hunting the player, and tells them if that changes
     */
    private void look_for_player(Enemy enemy, int x, int y) {
        boolean was_hunting = enemy.is_hunting();
        enemy.set_hunting(is_within(notice_distance_of(enemy), x, y));
        if (enemy.is_hunting()) { enemy.stop_searching(); }
        if (enemy.is_hunting() == was_hunting) { return; }

        String who = can_see(x, y) ? enemy.shown_name() : "Something in the dark";
        if (!enemy.is_hunting()) {
            news.add(who + " has lost track of " + player.shown_name() + ".");
        } else if (distance_to_player(x, y) > 1) {          // Any closer, and it's about to catch them anyway
            news.add(who + " has noticed " + player.shown_name() + "!");
        }
    }

    private int notice_distance_of(Enemy enemy) {
        if (is_lit(player.getCurrent_pos_x(), player.getCurrent_pos_y())) { return NOTICE_DISTANCE_IN_LIGHT; }
        return enemy.is_hunting() ? DISTANCE_TO_KEEP_TRACK_IN_DARK : NOTICE_DISTANCE_IN_DARK;
    }

    /**
     * Whether the player is this close, even diagonally
     */
    private boolean is_within(int distance, int x, int y) {
        return Math.abs(player.getCurrent_pos_x() - x) <= distance
                && Math.abs(player.getCurrent_pos_y() - y) <= distance;
    }

    /**
     * How many steps away the player is
     */
    private int distance_to_player(int x, int y) { return steps_between(x, y, players_tile_key()); }

    /**
     * The tiles next to this one that an enemy would step onto. They stay out of dangerous fires
     */
    private List<int[]> steps_from(int x, int y) {
        List<int[]> steps = new ArrayList<>();
        for (Direction way : Direction.values()) {
            int next_x = x + way.move_x;
            int next_y = y + way.move_y;
            if (can_walk_on(next_x, next_y) && enemy_at(next_x, next_y) == null && !is_dangerous(next_x, next_y)) {
                steps.add(new int[]{next_x, next_y});
            }
        }
        return steps;
    }

    /**
     * Enemies keep off doors and encounters, so they never get in the way of what is there
     */
    protected boolean can_walk_on(int x, int y) { return is_open(x, y) && check_tile(x, y) == FREE; }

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
            return (is_dangerous(x, y) || enemy_at(x, y).is_on_fire() ? StyleHelper.RED : StyleHelper.PURPLE) + enemy_at(x, y).map_symbol() + StyleHelper.RESET;
        }
        if (is_burning(x, y)) {
            String colour = is_dangerous(x, y) ? StyleHelper.RED : StyleHelper.YELLOW;
            return colour + (is_free(tile) ? FIRE_SYMBOL : symbol_of(tile)) + StyleHelper.RESET;
        }
        if (is_free(tile) && !items_at(x, y).isEmpty()) {
            return StyleHelper.GREEN + ITEM_SYMBOL + StyleHelper.RESET;
        }
        return colour_of(tile) + symbol_of(tile) + (colour_of(tile).isEmpty() ? "" : StyleHelper.RESET);
    }

    private static String symbol_of(Object tile) {
        if (tile.equals(FREE)) { return FREE_TILE_SYMBOL; }
        if (tile.equals(ENCOUNTER)) { return ENCOUNTER_SYMBOL; }
        return tile.equals(DOOR) ? DOOR_SYMBOL : tile.toString();
    }

    /**
     * Empty for a tile that is as bright as the light it's in
     */
    private static String colour_of(Object tile) {
        if (tile.equals(ENCOUNTER)) { return StyleHelper.LIGHT_BLUE; }
        return tile.equals(DOOR) ? StyleHelper.TAN : "";
    }

    private static boolean is_free(Object tile) { return tile.equals(FREE); }

    /**
     * Drawn right after the tile's symbol, in the space before its edge, if that symbol hides items lying there
     */
    protected String item_mark(int x, int y, Object tile) {
        boolean hides_items = enemy_at(x, y) != null || !is_free(tile);
        return hides_items && !items_at(x, y).isEmpty() ? StyleHelper.GREEN + ITEM_SYMBOL + StyleHelper.RESET : " ";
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
        ScreenPanels.place_side_by_side(map_lines(), new EquipmentDiagram(player).lines()).forEach(System.out::println);
        print_items_here();
        print_news_under_map();
        Darklighter.under_map.run();
    }

    /**
     * The whole map from its top border to its bottom one. Every line is as wide as the others
     */
    List<String> map_lines() {
        List<String> lines = new ArrayList<>();
        lines.add(MAP_BORDER);
        lines.add("|               HEALTH - " + health_bar() + "                 |");
        lines.add(MAP_BORDER);
        lines.addAll(List.of(EMPTY_MAP_LINE, EMPTY_MAP_LINE));
        for (int x = 0; x < SIZE; x++) { lines.add(row_of_tiles(x)); }
        lines.addAll(List.of(EMPTY_MAP_LINE, EMPTY_MAP_LINE));
        lines.add(MAP_BORDER);
        lines.add("|             Type 'help' to see all of the controls             |");
        lines.add("| --------------------------------+----------------------------- |");
        lines.addAll(legend_lines());
        lines.add(MAP_BOTTOM_BORDER);
        return lines;
    }

    private String row_of_tiles(int x) {
        StringBuilder row = new StringBuilder("|           ");
        for (int y = 0; y < SIZE; y++) {
            row.append(drawn_tile(x, y, player.getCurrent_pos_x() == x && player.getCurrent_pos_y() == y));
        }
        return row.append("           |").toString();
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

    private static List<String> legend_lines() {
        int columns = 4;
        List<String> rows = Legend.in_columns(columns,
                Legend.entry(PLAYER_SYMBOL, "PLAYER"),
                Legend.entry(FREE_TILE_SYMBOL, "FREE TILE"),
                Legend.entry(ENCOUNTER_SYMBOL, "ENCOUNTER"),
                Legend.entry(DOOR_SYMBOL, "DOOR"),
                Legend.entry(ITEM_SYMBOL, "ITEM"),
                Legend.entry(FIRE_SYMBOL, "FIRE"),
                Legend.entry("A-Z", "ENEMY"));
        return rows.stream().map(row -> "|   " + row + "  |").toList();
    }

    /**
     * Whether the map shows what is on this tile
     */
    protected boolean can_see(int x, int y) {
        return is_near_player_or_lit(x, y) || (Darklighter.fog_of_war == null ? !has_fog_of_war() : !Darklighter.fog_of_war);
    }

    /**
     * Whether tiles are hidden until the player is near. Some types of room show everything
     */
    protected boolean has_fog_of_war() { return true; }

    /**
     * Whether this tile is in the light, so it can be seen from anywhere. The player can see tiles next to them without any
     */
    protected boolean is_lit(int x, int y) { return is_lit_by_fire(x, y); }

    /**
     * Anything burning lights up its own tile and every tile around it, even diagonally
     */
    private boolean is_lit_by_fire(int x, int y) {
        for (int near_x = Math.max(x - 1, 0); near_x <= Math.min(x + 1, SIZE - 1); near_x++) {
            for (int near_y = Math.max(y - 1, 0); near_y <= Math.min(y + 1, SIZE - 1); near_y++) {
                if (is_burning(near_x, near_y) || is_somebody_on_fire(near_x, near_y)) { return true; }
            }
        }
        return false;
    }

    private boolean is_somebody_on_fire(int x, int y) {
        Enemy enemy = enemy_at(x, y);
        return enemy != null && enemy.is_on_fire() || distance_to_player(x, y) == 0 && player.is_on_fire();
    }

    protected boolean is_near_player_or_lit(int x, int y) {
        return is_within(1, x, y) || is_lit_by_fire(x, y);
    }

    /**
     * A single tile, as the map shows it. It is hidden if the player can't see it
     */
    protected String drawn_tile(int x, int y, boolean player_here) {
        return drawn_tile_between("[", "]", x, y, player_here, tiles[x][y]);
    }

    /**
     * Tiles in the light are the brightest. The ones the player can only see because they are close are grey, and hidden
     * ones are darker still. Anything with its own colour keeps it
     */
    protected String drawn_tile_between(String left, String right, int x, int y, boolean player_here, Object tile) {
        if (!player_here && !can_see(x, y)) {
            return hidden_tile_between(left, right);
        }
        String brightness = is_lit(x, y) ? "" : StyleHelper.GREY;
        String contents = player_here ? StyleHelper.style(PLAYER_SYMBOL, StyleHelper.YELLOW) + " " : tile_symbol(x, y, tile) + item_mark(x, y, tile);
        return brightness + left + " " + contents + brightness + right + StyleHelper.RESET + " ";
    }

    protected static String hidden_tile_between(String left, String right) {
        return StyleHelper.style(left + " ", StyleHelper.DARK_GREY) + StyleHelper.style("#", StyleHelper.BLACK)
                + StyleHelper.style(" " + right, StyleHelper.DARK_GREY) + " ";
    }

    private void place_encounters() {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                tiles[x][y] = d1.chance_roll() < encounter_chance(x, y) ? ENCOUNTER : FREE;
            }
        }
    }

    /**
     * From 0 to 1. Called before the room is finished, so it can only use way_in
     */
    protected double encounter_chance(int x, int y) { return ENCOUNTER_CHANCE; }

    /**
     * Puts a door in the middle of this side
     */
    void add_door(Direction side, int leads_to_room) {
        doors.put(side, leads_to_room);
        tiles[door_x(side)][door_y(side)] = DOOR;
    }

    static int door_x(Direction side) { return MIDDLE + side.move_x * MIDDLE; }

    static int door_y(Direction side) { return MIDDLE + side.move_y * MIDDLE; }

    /**
     * Which side the door on this tile is on, null if there isn't one
     */
    Direction door_at(int x, int y) {
        for (Direction side : doors.keySet()) {
            if (check_tile(x, y) == DOOR && door_x(side) == x && door_y(side) == y) { return side; }
        }
        return null;
    }

    boolean has_door(Direction side) { return doors.containsKey(side); }

    /**
     * Whether the only way out is the way the player came in. The first room never is, as it has the way into the dungeon too
     */
    boolean is_dead_end() { return doors.size() == 1; }

    int room_through(Direction door) { return doors.get(door); }

    Collection<Integer> rooms_through_doors() { return doors.values(); }

    /**
     * i.e. "East - leads back to room 3, where Bob came in"
     */
    String describe_doors() {
        String description = "Doors:";
        for (Direction side : doors.keySet()) {
            description += "\n    " + side.label + " - " + Darklighter.dungeon.describe_way_to(room_through(side));
            if (side == came_in_from) { description += ", where " + player.shown_name() + " came in"; }
        }
        return description;
    }

    /**
     * Return the number stored at the given tile
     * @param x - x co-ord
     * @param y - y co-ord
     * @return number at tile (0,1 or 2)
     */
    public int check_tile(int x, int y) {
        return tiles[x][y];
    }

    /**
     * Checks if there is an encounter at the given tile
     */
    public boolean is_encounter(int x, int y) {
        return check_tile(x, y) == ENCOUNTER;
    }

    /**
     * When an encounter has been completed, set the tile to 0
     * @param x - x co-ord
     * @param y - y co-ord
     */
    public void encounter_completed(int x, int y) {
        tiles[x][y] = FREE;
    }

    public String toString() {
        return StyleHelper.style("A dark room lies before you.. you can't make out walls that are not immediately adjacent,\nAnd there" +
                " isn't enough visibility to make out a roof - perhaps verticality\nIs of no consequence to you in here.", StyleHelper.BG_WHITE, StyleHelper.BLACK, StyleHelper.ITALIC);
    }
}
