package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * Player inherits from Character and contains the unique field 'current_xp' which will track xp progress over time
 * Also employs the use of an array of integers to signify the level up stages.
 */
public class Player extends Character implements InventoryManagement, java.io.Serializable {

    // Weak, but it makes an enemy forget the other attacks it has seen, see Fight. Enemies can't, as players don't learn to dodge
    final Ability kick = new Ability("Kick", strength, 1, new DamageDice(1, 2, 0));

    // Before any levels, as stats start from 3 to 10
    static final int HIGH_STAT = 8;
    static final int LOW_STAT = 4;

    private int current_xp = 1;
    private int levels_gained = 0;
    private static final int[] XP_FOR_FIRST_LEVEL_UPS = {50, 100, 250, 500, 700, 950, 1150, 1400, 1700, 2100, 2550};
    static final int XP_FOR_EACH_LEVEL_UP_AFTER_THOSE = 500;
    private ArrayList<Formula> known_formulas;
    private ArrayList<Room> previous_rooms = new ArrayList<>();
    private int current_pos_x;
    private int current_pos_y;
    private int last_pos_x;                             // Where they came from, so they can run back there
    private int last_pos_y;
    private Room current_room;
    private Religion religion;
    private Alchemy alchemy;

    /**
     * Init Player with a name, set xp -> 1 and initialise the Player's inventory (16 slots)
     * @param name
     */
    public Player(String name, String type) {
        super(name, type);
        current_xp = 1;
        setInventory(32);
        pre_populate_player();
        religion = new Religion();
        known_formulas = new ArrayList<>();
        alchemy = new Alchemy();
    }

    /**
     * Pre-populate Player character so they start with some stuff
     */
    public void pre_populate_player() {

        Weapon loot_weapon = return_levelled_weapon_item();
        add_to_inventory(loot_weapon);
        setEquipped_weapon(loot_weapon);

        Armour loot_armour = return_levelled_armour_item();
        add_to_inventory(loot_armour);
        quick_equip(loot_armour);

        Item loot_heal_item = getInventory().loot_random_healing_item();
        if (loot_heal_item != null) {
            add_to_inventory(loot_heal_item);
        }

    }

    @Override
    protected List<Ability> unlimited_attacks() { return List.of(standard_attack(), kick); }

    /**
     * Increases Player xp by [amount]
     * @param amount
     */
    public void add_xp(int amount) {
        this.current_xp += amount;
        Message.REWARD.show(shown_name() + " gains " + amount + " xp");
        getPlayerLevel();
    }

    /**
     * Compared to somebody ordinary of the same level, so being good at something always means something
     */
    boolean is_high(Stat stat) { return stat.getStat_level() >= HIGH_STAT + stat_from_levels(); }

    boolean is_low(Stat stat) { return stat.getStat_level() <= LOW_STAT + stat_from_levels(); }

    private int stat_from_levels() { return levels_gained * STAT_PER_LEVEL; }

    boolean carries_a_light() { return getInventory().return_inventory().stream().anyMatch(item -> item.alight); }

    /**
     * Some players are healed by killing
     */
    void feed_on_death() {
        if (!has(Boon.BLOODTHIRST)) { return; }
        int healing = percent_of_max_health(Boon.BLOODTHIRST_HEALING_PERCENT_OF_MAX_HEALTH_PER_KILL);
        gainHealth(healing);
        Message.REWARD.show(shown_name() + " feeds on the death, and heals for " + healing_received(healing) + " hp");
    }

    int getCurrent_xp() { return current_xp; }

    /**
     * i.e. "40 / 100 xp to the next level"
     */
    String xp_progress() {
        return current_xp + " / " + xp_for_level_up(levels_gained + 1) + " xp to the next level";
    }

    /**
     * How much xp the player needs in total. There is always another level to reach
     * @param level_up - 1 for the first level they gain
     */
    static int xp_for_level_up(int level_up) {
        int listed = XP_FOR_FIRST_LEVEL_UPS.length;
        if (level_up <= listed) { return XP_FOR_FIRST_LEVEL_UPS[level_up - 1]; }
        return XP_FOR_FIRST_LEVEL_UPS[listed - 1] + (level_up - listed) * XP_FOR_EACH_LEVEL_UP_AFTER_THOSE;
    }

    // xp cannot go below 1
    public void reduce_xp(int amount) {
        this.current_xp -= amount;
        if (current_xp <= 1) {
            current_xp = 1;
        }
        getPlayerLevel();
    }

    /**
     * Gains a level for each xp_for_level_up reached, which makes the player stronger and heals them
     */
    public void getPlayerLevel() {
        int level = getLevel().getStat_level();

        while (current_xp >= xp_for_level_up(levels_gained + 1)) {
            levels_gained += 1;
            level += 1;
            grow(1);
            System.out.println("\n\n\n");
            System.out.println( "+ - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - +");
            System.out.println( "   ██     ███████ █    ██ ██████ █         ██    ██ █████  \n" +
                                    "   ██     ██     ██    █ ██     ██         ██    █ ██   ██ \n" +
                                    "   ██     █████  ██    █ █████  ██         ██    █ ██████  \n" +
                                    "   ██     ██      ██  ██ ██     ██         ██    █ ██      \n" +
                                    "   ██████ ███████  ████  ██████ ███████     ██████ ██      ");
            System.out.println( "+ - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - +");
            super.setLevel(level);
            Darklighter.event_log.record(getName() + " reached level " + level);
            System.out.println("| You are now level " + StyleHelper.style(getLevel().getStat_level(), StyleHelper.BLUE, StyleHelper.BOLD));
            System.out.println("| All stats +" + STAT_PER_LEVEL + ", max health +" + HEALTH_PER_LEVEL + ", and you are fully healed");
        }

    }

    /**
     *  -- Player position
     * @param pos_x - set the x co-ord
     * @param pos_y - set the y co-ord
     */
    public void set_current_position(int pos_x, int pos_y) {
        this.current_pos_x = pos_x;
        this.current_pos_y = pos_y;
    }

    public void remember_position() {
        last_pos_x = current_pos_x;
        last_pos_y = current_pos_y;
    }

    public void step_back() { set_current_position(last_pos_x, last_pos_y); }

    public int getCurrent_pos_x() { return current_pos_x; }

    public int getCurrent_pos_y() { return current_pos_y; }

    public void print_room_grid() { current_room.print_grid(); }

    /**
     * --- Movement (the room decides if the player can move, and tells them if not)
     */
    public void move_north() { move(Direction.NORTH); }

    public void move_east() { move(Direction.EAST); }

    public void move_west() { move(Direction.WEST); }

    public void move_south() { move(Direction.SOUTH); }

    private void move(Direction way) {
        if (current_room.can_go(way)) { set_current_position(current_pos_x + way.move_x, current_pos_y + way.move_y); }
    }

    public void archive_current_room() {
        if (current_room != null) {
            previous_rooms.add(current_room);
            current_room = null;
        }
    }

    /**
     * Checks if the Player's current tile is an encounter
     * @return true if encounter (1) or false if not (0 or 2)
     */
    public boolean is_encounter() {
        return current_room.is_encounter(current_pos_x, current_pos_y);
    }

    /**
     * Checks if anything happens on the Player's current tile (i.e. a door, enemy or encounter)
     */
    public boolean on_interactive_tile() {
        return current_room.check_tile(current_pos_x, current_pos_y) != 0
                || current_room.enemy_at(current_pos_x, current_pos_y) != null;
    }

    /**
     * Which side of the room the door on the Player's current tile is on, null if there isn't one
     */
    Direction door_here() { return current_room.door_at(current_pos_x, current_pos_y); }

    /**
     * Call when encounter has been completed
     */
    public void complete_encounter() {
        current_room.encounter_completed(current_pos_x, current_pos_y);
    }

    public void set_current_room(Room room) {
        this.current_room = room;
    }

    public Room getCurrent_room() { return current_room; }

    public Alchemy get_alchemy() { return alchemy; }


    public Scripture get_active_scripture() { return getReligion().getActive(); }

    /**
     * Uses the item given in the parameter and if there is more than 1, reduce the quantity by 1
     * Otherwise, remove the item from the inventory
     * @param item - Item to heal
     */
    public void heal(Item item) {
        Item healing_item = null;
        for (Item i: getInventory().return_inventory()) {
            if (i.equals(item)) {
                healing_item = i;
                int healing_amount = i.getHealingAmount();                     // Before anything that makes healing worse
                Message.RESULT.show(shown_name() + " healed for " + healing_received(healing_amount) + " hp!");
                this.gainHealth(healing_amount);
            }
        }
        if (healing_item != null) {
            has_used(healing_item);
        }
    }

    // Called after item has been use up and needs to be either:
    // Reduced in quantity or;
    // Removed
    public void has_used(Item item) {
        if (item.getQuantity() > 1) {
            item.decreaseQuantity(1);
        } else {
            remove_from_inventory(item);
        }
    }

    /**
     * Quickly equip item, determines item Type and sorts accordingly
     * @param item
     */
    public void quick_equip(Item item) {
        if (item instanceof Shield) {
            this.equip_shield((Shield) item);
        }
        else if (item instanceof Armour) {
            if (((Armour) item).chestArmour()) {
                this.equipChestArmour((Armour) item);
            } else if (((Armour) item).headArmour()) {
                this.equipHeadArmour((Armour) item);
            }
        }  else if (item instanceof Weapon) {
            this.setEquipped_weapon((Weapon) item);
        }
    }

    /**
     * Return true/false if inventory contains object
     * @param item
     * @return
     */
    public boolean is_in_inventory(Item item) {
        return getInventory().return_inventory().contains(item);
    }

    public boolean has_weapons() {
        for (Item i: getInventory().return_inventory()) {
            if (i instanceof Weapon) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return - false if they cancel
     */
    public boolean show_player_weapons() {
        if (!has_weapons()) {
            Message.MISTAKE.show(shown_name() + " doesn't have any other weapons!");
        } else {
            Message.before_menu();
            getInventory().show_all_weapons();
            System.out.println();

            Weapon weapon = IO.choose_from_table("Select a weapon", getInventory()::choose_weapon);
            if (weapon == null) { return false; }
            setEquipped_weapon(weapon);
            Message.PLAYER_ACTION.show(shown_name() + " equips their " + getEquipped_weapon().shown_name());
        }
        return true;
    }

    /**
     * @return - false if they cancel
     */
    public boolean show_player_healing_items() {
        if (!has_healing_items()) {
            Message.MISTAKE.show(shown_name() + " doesn't have any healing items!");
        } else {
            Message.before_menu();
            getInventory().show_healing_items();             // Calls the Inventory method via Player
            System.out.println();

            Item item = IO.choose_from_table("Select a healing item", getInventory()::choose_healing_item);
            if (item == null) { return false; }
            heal(item);
        }
        return true;
    }

    public void set_active_scripture(Scripture scripture) {
        if (scripture.getType_of_modifier() != null) {
            if (scripture.getType_of_modifier().toLowerCase().equals("plus")) {
                for (Stat s: stats) {
                    if (s.equals(scripture.getStat_affected())) {
                        s.increaseStatLevel(scripture.getEffect());
                    }
                }
            } else if (scripture.getType_of_modifier().toLowerCase().equals("minus")) {
                for (Stat s : stats) {
                    if (s.equals(scripture.getStat_affected())) {
                        s.decreaseStatLevel(scripture.getEffect());
                    }
                }
            }
        }
    }

    /**
     * Add item to Inventory as long as there is a free slot
     * @param item - item to add to inventory
     * @return boolean - true if added, false if no free spaces
     */
    @Override
    public boolean add_to_inventory(Item item) {
        if (getInventory().getEmpty_slots() >= 1) {
            getInventory().addToInventory(item);
            System.out.println(item.shown_name() + " added to inventory.");
            return true;
        }
        System.out.println("No space in inventory to add " + item.shown_name() + "!");
        return false;
    }

    /**
     * Removes given item from inventory, if it exists in arraylist
     * @param item - item to add
     * @return - true if removed, false if not
     */
    @Override
    public boolean remove_from_inventory(Item item) {
        if (is_in_inventory(item)) {
            getInventory().remove_item(item);
            return true;
        }
        return false;
    }

    public Religion getReligion() { return religion; }

    public String toString() { return stat_table(StyleHelper.BG_YELLOW); }

}
