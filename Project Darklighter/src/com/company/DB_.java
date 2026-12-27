package com.company;

import java.util.*;

/**
 * This will contain all of the records of names of enemies/items etc.. which will be pulled from
 * at random when creating these objects
 */
public class DB_  implements java.io.Serializable {

    private final int highValue = 100;
    private final Dice d1 = new Dice();
    public static final Map<String, Armour> ARMOUR = new HashMap<>();
    public static final Map<String, Weapon> WEAPON = new HashMap<>();
    public static final Map<String, Ingredient> INGREDIENT = new HashMap<>();
    public static final Map<String, Altar> ALTAR = new HashMap<>();
    public static final Map<String, Item> ITEM = new HashMap<>();

    // Kept apart from ITEM, so they aren't picked as healing or valuable loot
    public static final Map<String, Item> NORMAL_ITEM = new LinkedHashMap<>();
    public static final Map<String, Item> FOOD = new LinkedHashMap<>();
    public static final Map<String, Shield> SHIELD = new LinkedHashMap<>();

    public static void registerArmour(String id, Armour armour) {
        ARMOUR.put(id, armour);
    }

    public static void registerWeapon(String id, Weapon weapon) {
        WEAPON.put(id, weapon);
    }

    public static void registerIngredient(String id, Ingredient ingredient) {
        INGREDIENT.put(id, ingredient);
    }

    public static void registerAltar(String id, Altar altar) {
        ALTAR.put(id, altar);
    }

    public static void registerItem(String id, Item item) {
        ITEM.put(id, item);
    }

    public static void registerNormalItem(Item item) {
        NORMAL_ITEM.put(item.getName(), item);
    }

    public static void registerFood(Item food) {
        FOOD.put(food.getName(), food);
    }

    public static void registerShield(Shield shield) {
        SHIELD.put(shield.getName(), shield);
    }

    public static Armour getArmour(String id) {
        return new Armour(ARMOUR.get(id));
    }

    public static Weapon getWeapon(String id) {
        return new Weapon(WEAPON.get(id));
    }

    public static Ingredient getIngredient(String id) {
        return new Ingredient(INGREDIENT.get(id));
    }

    public static Altar getAltar(String id) {
        return new Altar(ALTAR.get(id));
    }

    public static Item getItem(String id) {
        return new Item(ITEM.get(id));
    }

    public static Set<String> allArmourIDs() {
        return ARMOUR.keySet();
    }

    public static Set<String> allWeaponIDs() {
        return WEAPON.keySet();
    }

    public static Set<String> allIngredientIDs() {
        return INGREDIENT.keySet();
    }

    public static Set<String> allAltarIDs() {
        return ALTAR.keySet();
    }

    public static Set<String> allItemIDs() {
        return ITEM.keySet();
    }

    public static void registerGameResources() {
        ArmourDefinitions.registerAll();
        System.out.println("Loaded armour: " + DB_.allArmourIDs());
        WeaponDefinitions.registerAll();
        System.out.println("Loaded weapons: " + DB_.allWeaponIDs());
        IngredientDefinitions.registerAll();
        System.out.println("Loaded ingredients: " + DB_.allIngredientIDs());
        AltarDefinitions.registerAll();
        System.out.println("Loaded altars: " + DB_.allAltarIDs());
        ItemDefinitions.registerAll();
        System.out.println("Loaded items: " + DB_.allItemIDs());
    }

    /**
     * * *
     * ------------> RANDOM LOOT ITEMS <------------------- *
                                                        * * *
                                                            */
    // Regular names
    private String[] prefix_name = {"Eustace","Vance","Denier","Molk","Voorg","Pik",
            "Roister","Gujg","Enlett","Cisz","Mayvent","Alenn","Alain","Joreg",
            "Mance","Mace","Ivan","Dusty","Ik","Dijkstra","Enigma","Leon",
            "Mosk","Enneruil","Iban","Clohsk","Tyvin","Mann","Yvin","Rex","Molly",
            "Lod","Mangey","Fox","Kreeg","Adane"};
    // 'The Butcher' , 'Doc' , 'Deranged' etc..
    private String[] prefix_title = {"The King","'Valiant'","'Smiley'","'Big Iron'","'Defeater'"};


    // 'The terrible' , 'Crusher' etc..
    private String[] middle_nickname = {"'Crusher'","'Terrible'","'Callous'","'Poison'","'Rat'",
            "'Skeever'","'Double-Blade'","'Bone-Crusher'","'Skull-Taker'","'Soul-Warden'","'Death-Bringer'",
            "'The One-Armed Slayer'","'The Inn-Murderer'","'Black-Wolf'","'The Sinner'","'Hangman'",
            "'The Red Town Executor'","'Meathook'","'Lockjaw'","'Hammer-Fist'","'The 4th Assassin'",
            "'Brutal'","'Lucifer'","'Rascal'","'Hook'","'Scar'","'Cull'","'Vendetta'"};
    // 'to' , 'of' , 'from' etc..
    private String[] middle_connector = {"of","from","the Killer of","the Butcher of","the Bitch of",
            "the Vampire of",", Demon of",", Pillager of", ", Knight of",", Paladin of",", the Horror of",
            ", Destroyer of"};

    // 'The Killer' , 'The Maniacal' ,
    private String[] lastname_title = {"the Butcher","the Pious","the Deranged","the Small",
            "the Righteous","the Fallible","the Vain","the Drunk","the Venomous","the Malevolent",
            "the Marked","the Fatal","the Terrible","the Manslayer","the Slayer","the Killer","the Maniacal," +
            "the Callous","the Wicked","the Hateful","the Damnable","the Meek","the Cruel",
            "the Rich","the Man","the Frail","the Detestable","the Putrid"};
    // Place names
    private String[] lastname_place = {"Innespire","Duvalle","Solace Harbor","Rees Village",
            "Frugael Castle","Phantaemiel","Unn De Messvin","Sarre e Mieqew","Red Town","Arimor",
            "Seegil Rock","Port Fontrass","Deep Wood Pass","Ytrium Woods","Voodoo Valley",
            "Priests End Forest","Cauvin","Pontar","East Duntine","Quaillsesce","Mann eveille",
            "Misty Redoubt","Castle Strong","Vermuir","Phaedminn","Riverside Manor","Derren Lake",
            "Ken Far Village","Loot Town","East Hestwick","Miruine"};
    // Just lastnames
    private String[] lastname = {"Roche", "Gaul","Stone","Vandran","Greed",
            "Dunsville","de Vier","Dubrakc","Grave","Mileui","Annsbuer","Eltt"
            ,"Vorrg","Uyk","Ulyrik","Dredd","Folst","Mez","Flynt","Doe","Roz",
            "deRidder","Meiuvide","Malrog","Qionze","Harraway","Kotsch-Konner",
            "Devil"};


    /** Combinations:
     * Generate a random enemy name and return it
     */
    public String generate_enemy_name() {
        String name = "";

        int combination = d1.manualDiceRoll(8);

        switch (combination) {
            case 1:
                name = d1.random_enemy_name(prefix_name) + " " + d1.random_enemy_name(lastname);
                break;
            case 2:
                name = d1.random_enemy_name(prefix_name)
                        + " " + d1.random_enemy_name(middle_connector)
                        + " " + d1.random_enemy_name(lastname_place);
                break;
            case 3:
                name = d1.random_enemy_name(prefix_name)
                        + " " + d1.random_enemy_name(middle_nickname)
                        + " " + d1.random_enemy_name(lastname);
                break;
            case 4:
                name = d1.random_enemy_name(prefix_name)
                        + " " + d1.random_enemy_name(lastname_title);
                break;
            case 5:
                name = d1.random_enemy_name(prefix_title);
                break;
            case 6:
                name = d1.random_enemy_name(prefix_title)
                        + " " + d1.random_enemy_name(lastname);
                break;
            case 7:
                name = d1.random_enemy_name(lastname);
                break;
            case 8:
                name = d1.random_enemy_name(lastname)
                        + " " + d1.random_enemy_name(middle_connector)
                        + " " + d1.random_enemy_name(lastname_place);
                break;
            default:
                generate_enemy_name();
        }
        return name;
    }

    public int random_loot_chance(int max) {
        return d1.manualDiceRoll(max);
    }

    /**
     * * *
     * ------------> RANDOM LOOT ITEMS <------------------- *
                                                        * * *
                                                            */

    // These all return a COPY, not the registry instance

    public Altar return_random_altar_item() { return new Altar(pick_random(ALTAR.values())); }

    public Armour return_random_armour_item() { return new Armour(pick_random(ARMOUR.values())); }

    public Weapon return_random_weapon() { return new Weapon(pick_random(WEAPON.values())); }

    public Weapon return_random_weapon_up_to(int max_damage) {
        return new Weapon(pick_random(WEAPON.values().stream().filter(weapon -> weapon.getDamage().highest() <= max_damage).toList()));
    }

    public Armour return_random_armour_up_to(int defence_rating) {
        return new Armour(pick_random(ARMOUR.values().stream().filter(armour -> armour.getDefence_rating() <= defence_rating).toList()));
    }

    public Ingredient return_random_ingredient() { return new Ingredient(pick_random(INGREDIENT.values())); }

    public Shield return_random_shield() { return new Shield(pick_random(SHIELD.values())); }

    public Item generate_random_normal_item() { return new Item(pick_random(NORMAL_ITEM.values())); }

    public Item generate_food_item() { return new Item(pick_random(FOOD.values())); }

    public Item return_random_healing_item() {
        List<Item> healing_values = ITEM.values()
                .stream()
                .filter(item -> item.getHealingAmount() > 0)
                .toList();
        assert !healing_values.isEmpty();

        return new Item(pick_random(healing_values));
    }

    public Item return_random_valuable_item() {
        List<Item> values = ITEM.values()
                .stream()
                .filter(item -> item.getValue() > highValue)
                .toList();
        return new Item(pick_random(values));
    }

    private <T> T pick_random(Collection<T> values) {
        return new ArrayList<>(values).get(d1.manualDiceRoll(values.size()) - 1);
    }
}
