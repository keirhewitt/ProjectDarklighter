package com.company;

import java.util.Arrays;
import java.util.List;

public class Item implements java.io.Serializable, Cloneable {

    public static final int TURNS_TO_BURN = 3;      // How long something lasts once it's on fire

    private String name;
    private String name_soaked;     // Name when item is soaked with Formula/liquid
    private String name_oiled;      // Name when oiled (Armour + Weapons)
    private String name_alight;     // Name when alight

    private String description;
    private String type;
    private double weight;
    private int value;
    private int quantity;
    private int healing_value = 0;
    private boolean healing_item;
    private boolean ingredient;
    private final ItemType[] itemType;

    private String writings = "";           // If anything has been written on this
    private boolean soaked = false;         // Check if item has been soaked
    private boolean soaked_in_oil = false;  // Burns, even if it normally wouldn't
    private boolean contains_formula = false; // Check if item contains formula
    public boolean alight = false;          // Item on fire?
    private int turns_left_to_burn = TURNS_TO_BURN;
    private boolean is_new = false;         // Picked up since the player last opened their inventory


    // This will increment by 1 for every Item created
    // Allows program to identify specific items by their ID
    private static int ID = 1;

    public Item(
            String name,
            String description,
            double weight,
            int value,
            boolean healing_item,
            int healing_value,
            ItemType[] itemType
    ) {
        this.name           = name;
        this.name_oiled     = name + " (oil)";
        this.name_soaked    = name + " (damp)";
        this.name_alight    = name + " (lit)";
        this.description    = description;
        this.weight         = weight;
        this.value          = value;
        this.quantity       = 1;
        ID++;
        this.healing_item   = healing_item;
        this.healing_value  = healing_value;
        this.type           = "Misc";
        this.itemType       = itemType;
        if (healing_value > 0) {
            type            = "Healing";
        }
    }

    public Item(
            String name,
            boolean healing_item,
            ItemType[] itemType
    ) {
        this.name           = name;
        this.quantity       = 1;
        ID++;
        this.type           = "Misc";
        this.healing_item   = healing_item;
        this.itemType       = itemType;
    }

    public Item(Item other) {
        this.name           = other.getName();
        this.name_oiled     = other.getName() + " (oil)";
        this.name_soaked    = other.getName() + " (damp)";
        this.name_alight    = other.getName() + " (lit)";
        this.description    = other.getDescription();
        this.weight         = other.getWeight();
        this.value          = other.getValue();
        this.quantity       = other.getQuantity();
        ID++;
        this.healing_item   = other.isHealing_item();
        this.healing_value  = other.getHealingAmount();
        this.type           = other.getType();
        this.itemType       = other.getItemType();
        if (healing_value > 0) {
            type="Healing";
        }
    }

    /**
     * Soak and item and change its integrity
     * Weight, status as FUEL potentially, add absorbed liquid property
     * @param liquid
     * @return boolean
     */
    public boolean soak(Item liquid) {
        if (Arrays.asList(itemType).contains(ItemType.ABSORBS)){
            soaked=true;
            // If this has been soaked with anything

            // Oil makes anything FUEL, any other liquid stops it from being FUEL until it dries
            soaked_in_oil = liquid.is_oil();
            if (!soaked_in_oil) {
                extinguish();
            }

            this.weight=weight*1.3;         // Increase weight of item
            // Return weight of item + weight of liquid
            return true;
        }
        return false;
    }

    public void dry(Item item) {
        if (this.soaked) {
            this.soaked = false;
            this.soaked_in_oil = false;
        }
    }

    /**
     * Does it break when it hits somebody, so there is nothing left of it?
     */
    public boolean shatters() { return is_oil(); }

    /**
     * Does it break when it is thrown and misses, so it is wasted? A flask of oil survives, so it can still burn there
     */
    public boolean breaks_on_the_ground() { return false; }

    /**
     * Soft enough to tie, and dry enough to have been burnable. Food soaks things up too, but doesn't burn
     */
    public boolean is_cloth() {
        List<ItemType> types = Arrays.asList(itemType);
        return types.contains(ItemType.ABSORBS) && types.contains(ItemType.FUEL);
    }

    public boolean is_oil() { return name.equalsIgnoreCase("oil"); }

    /**
     * Can this be set on fire? Not if it's already burning, or too wet
     */
    public boolean can_catch_fire() {
        return has_item_type(ItemType.FUEL) && !alight;
    }

    /**
     * Burns for one turn. Things made to hold a flame (torches, candles) don't burn away
     * @return - true if there is nothing left of it
     */
    public boolean burn() {
        if (!alight || has_item_type(ItemType.FLAME)) {
            return false;
        }
        turns_left_to_burn -= 1;
        return turns_left_to_burn <= 0;
    }

    public void write_on(String note) {
        if (Arrays.asList(itemType).contains(ItemType.WRITABLE)) {
            add_writing(note);
        }
    }

    /**
     * Check if this item has the given itemType
     * @param it
     * @return
     */
    public boolean has_item_type(ItemType it) {
        if (it == ItemType.FUEL && soaked) {
            return soaked_in_oil;
        }
        if (Arrays.asList(itemType).contains(it)) {
            return true;
        }
        return false;
    }

    /**
     * Gets the relevant name dependent on the state of the Item
     * @return String name
     */
    public String getName() {
        if (this instanceof Ingredient) {       // If player does not know the ingredient
            if (!((Ingredient) this).known) {
                return "? ? ?";
            }
        } else {
            if (alight) {
                return name_alight;
            } else if (soaked_in_oil || contains_formula) {
                return name_oiled;
            } else if (soaked) {
                return name_soaked;
            }
        }
        return name;
    }

    /**
     * The name with this kind of item's colour, for any message or menu
     */
    public String shown_name() { return StyleHelper.style(getName(), colour()); }

    /**
     * The same, but wide enough to fill a column in a table
     */
    String shown_name(int width) { return StyleHelper.style(String.format("%-" + width + "s", getName()), colour()); }

    boolean is_new() { return is_new; }

    void set_new(boolean is_new) { this.is_new = is_new; }

    /**
     * Every kind of item has its own. Never plain green or red, as those mean the player and enemies
     */
    protected String colour() { return healing_item ? StyleHelper.PINK : StyleHelper.ORANGE; }

    /**
     * The actual name, even if the player hasn't discovered it or the item's state has changed it
     */
    public String real_name() { return name; }

    protected String real_description() { return description; }

    public String getDescription() {
        if (this instanceof Ingredient) {       // If player does not know Ingredient, give vague description
            if (!((Ingredient) this).known) {
                return ((Ingredient) this).vague_desc;
            }
        }
        return description;
    }

    public void print_to_string() {
        final int DESC_WIDTH = 61; // Width for description text inside the box

        try {
            String wrappedDesc = wrapText(this.description, DESC_WIDTH);

            StringBuilder sb = new StringBuilder();

            sb.append(String.format(
                    "+--------------------------------+---------+-----------+----------+%n"));

            // Header row
            sb.append(String.format(
                    "| %-30s | %-7s | %-9s | %-8s |%n",
                    "Name", "Value", "Weight", "Quantity"
            ));
            sb.append(String.format(
                    "+--------------------------------+---------+-----------+----------+%n"));

            // Item row
            sb.append(String.format(
                    "| %s | %-7s | %-9s | %-8s |%n",
                    shown_name(30),
                    String.valueOf(this.getValue()),
                    String.valueOf(this.getWeight()),
                    String.valueOf(this.getQuantity())
            ));

            // ---------------------------
            // 2. DESCRIPTION BOX
            // ---------------------------
            sb.append(String.format("+-----------------------------------------------------------------+%n"));

            // Plain description header
            sb.append(String.format("| %-63s |%n", "Description"));
            sb.append(String.format("+-----------------------------------------------------------------+%n"));

            // Wrap description
            for (String line : wrappedDesc.split("\n")) {
                sb.append(String.format("| %-63s |%n", line));
            }

            sb.append(String.format("+-----------------------------------------------------------------+%n"));

            // ---------------------------
            // 3. APPLY ANSI STYLES
            // ---------------------------
            String output = sb.toString();

            // Style table header row
            output = output.replace(
                    "| Name                           | Value   | Weight    | Quantity |",
                    String.format(
                            "| %-43s | %-11s | %-13s | %-12s |",
                            StyleHelper.style("Name", StyleHelper.BOLD, StyleHelper.BLUE),
                            StyleHelper.style("Value", StyleHelper.BOLD, StyleHelper.CYAN),
                            StyleHelper.style("Weight", StyleHelper.BOLD, StyleHelper.CYAN),
                            StyleHelper.style("Quantity", StyleHelper.BOLD, StyleHelper.CYAN)
                    )
            );

            // Style description header
            output = output.replace(
                    "| Description                                                      |",
                    "| " + StyleHelper.style("Description", StyleHelper.BOLD, StyleHelper.YELLOW)
                            + "                                                      |"
            );

            // ---------------------------
            // 4. PRINT TABLE
            // ---------------------------
            System.out.print(output);

        } catch (Exception e) {
            System.out.println("Error printing item to string: " + this.getName());
            throw e;
        }
    }





    private String wrapText(String text, int width) {
        StringBuilder sb = new StringBuilder();
        int pos = 0;

        while (pos < text.length()) {
            int end = Math.min(pos + width, text.length());

            // Try not to cut words
            if (end < text.length() && text.charAt(end) != ' ') {
                int space = text.lastIndexOf(' ', end);
                if (space > pos) end = space;
            }

            sb.append(text, pos, end).append("\n");

            // Skip trailing spaces
            pos = end;
            while (pos < text.length() && text.charAt(pos) == ' ') pos++;
        }

        return sb.toString().trim();
    }

    public void print_to_string_healing() {
        System.out.format("+-----------------------+-------------------------------------------+--------------+----------------+----------+%n");
        System.out.format("| Name                  | Description                               | Healing Item | Healing Amount | Quantity |%n");
        System.out.format("+-----------------------+-------------------------------------------+--------------+----------------+----------+%n");
        String leftAlignFormatHealing = "| %s | %-41s | %-12s | %-14s | %-9d |%n";
        System.out.format(leftAlignFormatHealing,
                shown_name(21),
                this.getDescription(),
                this.healing_item,
                this.getHealingAmount(),
                this.getQuantity()
        );
        System.out.format("+-----------------------+-------------------------------------------+--------------+----------------+----------+%n");
    }

    public void print_to_string_weapon() {
        if (this instanceof Weapon) {
            System.out.format("+-----------------------------------+---------------+------------+----------+%n");
            System.out.format("| Name                              | Attack Style  | Damage     | Weight   |%n");
            System.out.format("+-----------------------------------+---------------+------------+----------+%n");
            String leftAlignFormatWeapon = "| %s | %-13s | %-10s | %-8s |%n";
            System.out.format(leftAlignFormatWeapon,
                    shown_name(33),
                    ((Weapon) this).getAttack_style(),
                    ((Weapon) this).getDamage(),
                    this.getWeight()
            );
            System.out.format("+-----------------------------------+---------------+------------+----------+%n");
        }
    }

    public void print_to_string_armour_shield() {
        if (this instanceof Armour) {
            String type;

            if (this instanceof Shield) {
                type = "Shield";
            } else if (((Armour) this).headArmour()) {
                type = "Head";
            } else {
                type = "Chest";
            }

            System.out.format("+-------------------------------------+---------------+------------+------------+%n");
            System.out.format("| Name                                | Armour Type   | Durability | Weight     |%n");
            System.out.format("+-------------------------------------+---------------+------------+------------+%n");
            String leftAlignFormatArmour = "| %s | %-13s | %-10s | %-10s |%n";
            System.out.format(leftAlignFormatArmour,
                    shown_name(35),
                    type,
                    ((Armour) this).getArmour_durability() + "/" + ((Armour) this).getMax_armour_durability(),
                    this.getWeight()
            );
            System.out.format("+-------------------------------------+---------------+------------+------------+%n");
        }
    }

    public void add_writing(String note)            { this.writings += note; }

    public String get_writings()                    { return writings; }

    // Returns weapon weight in the format of String (to include 'kg')
    public Double getWeight()                       { return this.weight; }

    public String getType()                         { return type; }

    public int getValue()                           { return value; }

    public int getQuantity()                        { return quantity; }

    public void set_alight()                        { this.alight=true; }

    public void extinguish()                        { this.alight=false; }

    public void set_contains_formula()              { this.contains_formula = true; }

    public void remove_formula()                    { this.contains_formula = false; }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setType(String type)                { this.type = type; }

    public void setWeight(double weight)            { this.weight = weight; }

    public void setValue(int value)                 { this.value = value; }

    public void increaseQuantity(int value)         { this.quantity += value; }

    public void setQuantity(int value)              { this.quantity = value; }

    public void decreaseQuantity(int value)         { this.quantity -= value; }

    /**
     * Takes one off this stack
     * @return - the single item, still the same type (Weapon, Formula etc.) and in the same state
     */
    public Item split_one() {
        try {
            Item one = (Item) clone();
            one.quantity = 1;
            this.quantity -= 1;
            return one;
        } catch (CloneNotSupportedException e) {
            throw new IllegalStateException(e);             // Can't happen, Item is Cloneable
        }
    }

    public ItemType[] getItemType()                 { return itemType; }

    public int getHealingAmount()                           { return healing_value; }

    public boolean isHealing_item()                         { return healing_item; }

    public String toString() {
        return String.format("%s: %13s%n" +           // Format - String: String\n
                             "%s: %3s%n" +           // Format - String: String\n
                             "%s: %8b%n" +           // Format - Boolean: String\n
                             "%s: %4d%n",            // Format - String: Int\n
                             "Item",name,
                             "Description",description,
                             "Healing",healing_item,
                             "Quantity",quantity
        );
    }
}
