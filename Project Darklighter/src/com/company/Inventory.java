package com.company;

import java.util.*;
import java.util.function.Predicate;

public class Inventory implements java.io.Serializable {

    private DB_ db_ = new DB_();
    private ArrayList<Item> inventory_items = new ArrayList<Item>();
    private int slots;
    static final String NEW_ITEM_MARK = " *";

    private final List<Item> shown_items = new ArrayList<>();       // Items in the table last shown to the player

    // Table formats - rows are given: 1 = ID, 2 = Name, 3 = Type, 4 = Healing, 5 = Value, 6 = Quantity
    private static final String ITEM_HEADER       = "| ID   | Name                          | Type        | Value | Quantity |";
    private static final String ITEM_ROW          = "| %1$-4d | %2$s | %3$-11s | %5$-5d | %6$-9d|%n";
    private static final String WEAPON_HEADER     = "| ID   | Name                          | Damage | Value | Quantity |";
    private static final String WEAPON_ROW        = "| %1$-4d | %2$s | %7$-6s | %5$-5d | %6$-9d|%n";
    private static final String HEALING_HEADER    = "| ID   | Name                      | Healing | Value | Quantity |";
    private static final String HEALING_ROW       = "| %1$-4d | %2$s | %4$-7d | %5$-5d | %6$-9d|%n";
    private static final String INGREDIENT_HEADER = "| ID   | Name                          | Value | Quantity |";
    private static final String INGREDIENT_ROW    = "| %1$-4d | %2$s | %5$-5d | %6$-9d|%n";

    public Inventory(int slots) {
        this.slots = slots;
    }

    /**
     * If the Item to be replaced is in the Inventory and has a quantity of 1,
     * Or if the Item to replaced has a quantity of > 1 but there are still slots available
     *  replace it with the given 'to_be_added' Item
     * @param to_be_added
     * @param to_be_replaced
     * @return boolean
     */
    public boolean replace_with(Item to_be_added, Item to_be_replaced) {
        if (inventory_items.contains(to_be_replaced)
                && inventory_items.get(inventory_items.indexOf(to_be_replaced)).getQuantity() == 1) {

            inventory_items.set(inventory_items.indexOf(to_be_replaced), to_be_added);
            to_be_added.set_new(true);

            return true;

        } else if (inventory_items.contains(to_be_replaced)
                && inventory_items.get(inventory_items.indexOf(to_be_replaced)).getQuantity() > 1
                && this.slots >= 1) {

            // Remove one from the quantity of the items 'to be replaced' and add the new item separately
            inventory_items.get(inventory_items.indexOf(to_be_replaced))
                    .decreaseQuantity(1);
            inventory_items.add(to_be_added);
            to_be_added.set_new(true);

            return true;

        }

        return false;
    }


    // If item is gold, do not create additional gold - add to existing gold in inventory if applicable
    // Do the same with healing items
    // NOT weapons
    public void addToInventory(Item item) {
        if (getEmpty_slots() > 0) {                       // If not slots left
            if (check_duplicate(item)) {        // If inventory contains instance of item
                add_duplicate(item);            // Add to the duplicate instead of adding a new item
            } else {                                    // If new item, add to inventory and reduce slots
                inventory_items.add(item);
                item.set_new(true);
            }
        } else {
            System.out.println("There is no space left in your inventory!");
        }
    }


    /**
     * This just removes the item from the inventory, see IO.drop_item for dropping it in the room
     * @param item - Item to drop
     */
    public void remove_item(Item item) {
        if (inventory_items.contains(item)) {
            inventory_items.remove(item);
        } else {
            System.out.println("You do not have this item to drop!");
        }
    }

    public int getEmpty_slots() {
        return slots - inventory_items.size();
    }

    public boolean check_duplicate(Item item) {
        for (Item i: inventory_items) {
            if (can_stack(i, item)) {
                return true;
            }
        }
        return false;
    }

    public void add_duplicate(Item item) {
        for (Item i: inventory_items) {
            if (can_stack(i, item)) {
                i.increaseQuantity(i == item ? 1 : item.getQuantity());     // Adding an item to itself adds one more
                i.set_new(true);
                return;
            }
        }
    }

    private boolean can_stack(Item a, Item b) {
        if (a instanceof Formula && b instanceof Formula
                && ((Formula) a).getContainer() != ((Formula) b).getContainer()) {
            return false;
        }
        return a.getName().equals(b.getName())
                && a.real_name().equals(b.real_name())              // Undiscovered ingredients share a name
                && a.get_writings().equals(b.get_writings())        // Don't lose anything written on them
                && a.getWeight().equals(b.getWeight())
                && a.getValue() == b.getValue();
    }

    /**
     * New items are marked, but only until the player has seen them here
     */
    public void display_inventory() {
        print_table(ITEM_HEADER, ITEM_ROW, in_order());
        mark_everything_as_seen();
    }

    void mark_everything_as_seen() { inventory_items.forEach(item -> item.set_new(false)); }

    /**
     * Sorted each time, as items are renamed when they are lit, soaked or discovered. It sorts the inventory itself, so
     * the numbers in a menu always match it
     */
    List<Item> in_order() {
        inventory_items.sort(ItemCategory.INVENTORY_ORDER);
        return inventory_items;
    }

    /**
     * The item's name, with an asterisk if it is new, and wide enough to fill its column
     */
    static String name_cell(Item item, int width) {
        if (!item.is_new()) { return item.shown_name(width); }
        String padding = " ".repeat(Math.max(0, width - item.getName().length() - NEW_ITEM_MARK.length()));
        return item.shown_name() + StyleHelper.style(NEW_ITEM_MARK, StyleHelper.YELLOW) + padding;
    }

    /**
     * Prints a table of the given items, numbered from 1
     */
    private void print_table(String header, String row, List<Item> items) {
        String border = header.replaceAll("[^|]", "-").replace('|', '+');

        System.out.println(border);
        System.out.println(header);
        System.out.println(border);
        int name_width = header.split("\\|")[2].length() - 2;           // Without the space on either side
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.format(row,
                    i + 1,
                    name_cell(item, name_width),
                    item.getType(),
                    item.getHealingAmount(),
                    item.getValue(),
                    item.getQuantity(),
                    item instanceof Weapon ? ((Weapon) item).getDamage() : "");
        }
        System.out.println(border);
    }

    /**
     * Shows every item that passes the filter, and remembers them so the player can choose one by ID
     *
     * @return - true/false - depending on if there was anything to show
     */
    private boolean show_items(String header, String row, Predicate<Item> filter) {
        shown_items.clear();
        for (Item i: in_order()) {
            if (filter.test(i)) {
                shown_items.add(i);
            }
        }

        if (shown_items.isEmpty()) {
            return false;
        }
        print_table(header, row, shown_items);
        return true;
    }

    public boolean show_all_items() {
        return show_items(ITEM_HEADER, ITEM_ROW, i -> true);
    }

    public boolean show_all_weapons() {
        return show_items(WEAPON_HEADER, WEAPON_ROW, i -> i instanceof Weapon);
    }

    public boolean show_all_ingredients() {
        return show_items(INGREDIENT_HEADER, INGREDIENT_ROW, i -> i instanceof Ingredient);
    }

    public boolean show_healing_items() {
        return show_items(HEALING_HEADER, HEALING_ROW, Item::isHealing_item);
    }

    /**
     * Gets an item by ID from the table that was last shown
     * The table is forgotten once an item has been chosen
     *
     * @param index - ID shown in the table
     * @return - Item, or null if the ID wasn't in the table
     */
    public Item choose_item(int index) {
        if (index < 1 || index > shown_items.size()) {
            return null;
        }
        Item item = shown_items.get(index - 1);
        shown_items.clear();
        return item;
    }

    public Ingredient choose_ingredient(int index) {
        return (Ingredient) choose_item(index);
    }

    public Weapon choose_weapon(int index) {
        return (Weapon) choose_item(index);
    }

    public Item choose_healing_item(int index) {
        Item the_item = choose_item(index);
        if (the_item != null) {
            Message.PLAYER_ACTION.show(Darklighter.player.shown_name() + " uses "
                    + the_item.shown_name()
                    + " to heal for "
                    + StyleHelper.GREEN
                    + Darklighter.player.healing_received(the_item.getHealingAmount())
                    + StyleHelper.RESET
                    + " hp");
        }
        return the_item;
    }

    // Returns a random Item ( healing item )
    public Item loot_random_healing_item() {
        return db_.return_random_healing_item();
    }

    // Returns a random Weapon
    public Weapon loot_random_weapon() {
        return db_.return_random_weapon();
    }

    // Returns a random valuable Item
    public Item loot_random_valuable_item() {
        return db_.return_random_valuable_item();
    }

    public Item loot_random_normal_item() {
        return db_.generate_random_normal_item();
    }

    // Returns a random armour item
    public Armour loot_random_armour_item() { return db_.return_random_armour_item(); }

    public boolean check_inventory_for_gold() {
        for (Item i: inventory_items) {
            if (i instanceof Currency) {
                return true;
            }
        }
        return false;
    }

    // Returns the ArrayList object
    public ArrayList<Item> return_inventory() {
        return inventory_items;
    }

}
