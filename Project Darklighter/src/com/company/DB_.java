package com.company;

import java.util.*;
import java.io.IOException;
import java.util.HashMap;

/**
 * This will contain all of the records of names of enemies/items etc.. which will be pulled from
 * at random when creating these objects
 */
public class DB_  implements java.io.Serializable {

    private Dice d1 = new Dice();
    public static final Map<String, Armour> ARMOUR = new HashMap<>();
    public static final Map<String, Weapon> WEAPON = new HashMap<>();
    public static final Map<String, Ingredient> INGREDIENT = new HashMap<>();
    public static final Map<String, Altar> ALTAR = new HashMap<>();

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

    public static void registerGameResources() {
        ArmourDefinitions.registerAll();
        System.out.println("Loaded armour: " + DB_.allArmourIDs());
        WeaponDefinitions.registerAll();
        System.out.println("Loaded weapons: " + DB_.allWeaponIDs());
        IngredientDefinitions.registerAll();
        System.out.println("Loaded ingredients: " + DB_.allIngredientIDs());
        AltarDefinitions.registerAll();
        System.out.println("Loaded altars: " + DB_.allAltarIDs());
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

    public Altar return_random_altar_item() {
        List<Altar> values = new ArrayList<>(ALTAR.values());
        int index = d1.manualDiceRoll(values.size()) - 1;
        return new Altar(values.get(index)); // ← returns a COPY, not the registry instance
    }

    public Armour return_random_armour_item() {
        List<Armour> values = new ArrayList<>(ARMOUR.values());
        int index = d1.manualDiceRoll(values.size()) - 1;
        return new Armour(values.get(index)); // ← returns a COPY, not the registry instance
    }

    public Item return_random_healing_item() {

        Item[] healing_items = new Item[5];

        Item rags = new Item("Rags", "Sufficient for a desparate situation.",0.11,
                6, true,3,new ItemType[]{ItemType.ABSORBS,ItemType.WRITABLE,ItemType.SPLITS,ItemType.POUCH});
        Item bandage = new Item("Bandage", "Simple bandage for healing wounds", 0.12,
                20, true, 3,new ItemType[]{ItemType.ABSORBS,ItemType.WRITABLE,ItemType.SPLITS,ItemType.POUCH});
        Item salve = new Item("Salve", "Particularly potent healing ointment", 0.06,
                35, true, 5,new ItemType[]{ItemType.NA});
        Item tourniquet = new Item("Tourniquet", "Provides more healing than a common bandage", 0.18,
                28, true, 6,new ItemType[]{ItemType.ABSORBS,ItemType.WRITABLE,ItemType.POUCH});
        Item sage = new Item("Sage", "...", 0.03, 34, true,
                5,new ItemType[]{ItemType.NA});

        healing_items[0]=rags;
        healing_items[1]=bandage;
        healing_items[2]=sage;
        healing_items[3]=salve;
        healing_items[4]=tourniquet;

        return healing_items[(d1.manualDiceRoll(healing_items.length))-1];

    }

    public Weapon return_random_weapon() {
        List<Weapon> values = new ArrayList<>(WEAPON.values());
        int index = d1.manualDiceRoll(values.size()) - 1;
        return new Weapon(values.get(index)); // ← returns a COPY, not the registry instance
    }

    public Ingredient return_random_ingredient() {
        List<Ingredient> values = new ArrayList<>(INGREDIENT.values());
        int index = d1.manualDiceRoll(values.size()) - 1;
        return new Ingredient(values.get(index));
    }

    public Item return_random_valuable_item() {

        Item[] valuable_items = new Item[11];

        Item brooch = new Item("Silver Brooch", "An aristocrat's adornment.", 0.14,
                120, false, 0,new ItemType[]{ItemType.NA});
        Item sapphire = new Item("Sapphire", "A precious gem.", 0.21,
                145, false, 0,new ItemType[]{ItemType.SPLITS});
        Item warrant = new Item("Royal Warrant", "The Baron hereby declares, the party in possession of this warrant is to be granted a temporary easement within (certain place)",
                0.03, 160, false, 0,new ItemType[]{ItemType.PAPYRUS,ItemType.WRITABLE,ItemType.SPLITS});
        Item antique_plate = new Item("Antique Plate", "Very expensive dining equipment.", 0.19,
                115, false, 0,new ItemType[]{ItemType.SPLITS});
        Item amethyst = new Item("Amethyst Gem", "Piercing purple glow emanates from this gem.", 0.11,
                235, false, 0,new ItemType[]{ItemType.SPLITS});
        Item inscribed_ring = new Item("Inscribed Ring", "The inscription has faded over time, though the value of this artefact will have risen",
                0.06, 95, false, 0,new ItemType[]{ItemType.NA});
        Item painted_jug = new Item("Painted Jug", "Perhaps an ancient ritualistic ceremony item..", 0.25,
                190, false, 0,new ItemType[]{ItemType.CONTAINER,ItemType.SPLITS});
        Item stitched_cloth = new Item("Stitched Vicuna Cloth", "Extremely rare cloth, sought after by even the richest of individuals",
                0.05, 300, false, 0,new ItemType[]{ItemType.ABSORBS,ItemType.WRITABLE,ItemType.POUCH});
        Item gniousch_wine = new Item("Gniousch Wine", "High-Brow wine, consumed by the upper class.", 0.7,
                135, false, 0,new ItemType[]{ItemType.SOAKS});
        Item antique_coin = new Item("Antique Coin", "Etched with the image of Plutus.", 0.08,
                180, false, 0,new ItemType[]{ItemType.NA});
        Item emerald = new Item("Emerald", "Bright polished jewel", 0.10, 180,
                false, 0,new ItemType[]{ItemType.SPLITS});


        valuable_items[0]=(brooch);
        valuable_items[1]=(sapphire);
        valuable_items[2]=(warrant);
        valuable_items[3]=(antique_plate);
        valuable_items[4]=(amethyst);
        valuable_items[5]=(inscribed_ring);
        valuable_items[6]=(painted_jug);
        valuable_items[7]=(stitched_cloth);
        valuable_items[8]=(gniousch_wine);
        valuable_items[9]=(antique_coin);
        valuable_items[10]=(emerald);

        return valuable_items[(d1.manualDiceRoll(valuable_items.length))-1];

    }

    public Shield return_random_shield() {

        Shield[] shield_items = new Shield[5];

        Shield steel_round_shield = new Shield("Steel Round Shield", "A sturdy shield made from steel.", 2.3,
                38, 4, 20, 8.0);
        Shield bronze_buckler = new Shield("Bronze Buckler", "Small and reliable bronze shield.", 1.85,
                22, 2, 15, 2.5);
        Shield wynswood_kite_shield = new Shield("Wynswood Kite-Shield", "Resilient Wynswood fashioned into a kite-shield",  2.5,
                46, 6, 30, 9.5);
        Shield iron_kite_shield = new Shield("Iron Kite Shield", "Relaible kite-shield, made from iron.", 2.3,
                30, 3, 18, 4.0);
        Shield iron_buckler = new Shield("Iron Buckler", "Small iron buckler, great for movement.", 1.9,
                32, 4, 15, 4.5);

        shield_items[0]=(steel_round_shield);
        shield_items[1]=(bronze_buckler);
        shield_items[2]=(iron_kite_shield);
        shield_items[3]=(iron_buckler);
        shield_items[4]=(wynswood_kite_shield);

        return shield_items[(d1.manualDiceRoll(shield_items.length))-1];
    }

    public Item generate_random_normal_item() {

        Item[] items_list = new Item[15];

        Item vial = new Item("Vial","Glass vial for holding liquid solution samples.", 0.12,
                12, false, 0,new ItemType[]{ItemType.CONTAINER,ItemType.SPLITS});
        Item scrap_of_paper = new Item("Scrap of Paper","Mostly for scribbling notes.", 0.004,
                5, false, 0,new ItemType[]{ItemType.PAPYRUS,ItemType.WRITABLE,ItemType.SPLITS});
        Item knife = new Item("Dull Knife","A used knife with a dulled edge, still capable of cutting " +
                "relatively fragile items", 0.21, 3, false, 0, new ItemType[]{ItemType.CUTTER});
        Item cloth = new Item("Cloth","Used widely for common clothing and washing, also for lining " +
                "armoured plates.", 0.002, 14, false, 0,new ItemType[]{ItemType.SPLITS,ItemType.ABSORBS,ItemType.WRITABLE,ItemType.FUEL});
        Item tea = new Item("Tea","A small, metallic container of tea leaves.", 0.09,
                20, false, 0,new ItemType[]{ItemType.SOAKS});
        Item fork = new Item("Fork","What's a fork doing here?",0.093,
                2, false, 0,new ItemType[]{ItemType.CUTTER});
        Item wooden_bowl = new Item("Wooden Bowl","Belongs in a kitchen.", 0.11,
                4, false, 0,new ItemType[]{ItemType.FUEL,ItemType.SPLITS,ItemType.CONTAINER,ItemType.WRITABLE});
        Item lockpick = new Item("Lockpick","This should ease the process of kleptomania, as long as you don't get caught.",0.016,
                14, false, 0,new ItemType[]{ItemType.NA});
        Item saw = new Item("Saw", "Very useful tool in specific scenarios.",0.32,
                19, false, 0,new ItemType[]{ItemType.CUTTER});
        Item hammer = new Item("Hammer","For bending and shaping metal",1.4,
                23, false, 0,new ItemType[]{ItemType.HITS});
        Item basket = new Item("Basket","Accessible storage, or for decoration.",1.1,
                22, false, 0,new ItemType[]{ItemType.POUCH,ItemType.SPLITS});
        Item candlestick = new Item("Candlestick","This won't provide too much light, better to get a torch for exploring ruins.",0.084,
                4, false, 0,new ItemType[]{ItemType.FLAME,ItemType.FUEL});
        Item torch = new Item("Torch","Emanates a large glow, lighting up your immediate surroundings.", 0.14,
                20, false, 0,new ItemType[]{ItemType.FLAME,ItemType.FUEL});
        Item quill = new Item("Quill", "Writing tool made from a moulted flight feather, some surfaces can be written on, and perhaps there are things better remembered.", 0.085,
                26, false, 0, new ItemType[]{ItemType.WRITES,ItemType.SPLITS});
        Item inkwell = new Item("Inkwell","small jar made of pewter, used for holding ink in a place convenient for the person who is writing.",0.011,
                31, false, 0, new ItemType[]{ItemType.SOAKS,ItemType.CONTAINER});


        items_list[0]=(vial);
        items_list[1]=(scrap_of_paper);
        items_list[2]=(cloth);
        items_list[3]=(knife);
        items_list[4]=(tea);
        items_list[5]=(fork);
        items_list[6]=(wooden_bowl);
        items_list[7]=(lockpick);
        items_list[8]=(saw);
        items_list[9]=(hammer);
        items_list[10]=(basket);
        items_list[11]=(candlestick);
        items_list[12]=(torch);
        items_list[13]=(quill);
        items_list[14]=(inkwell);

        return items_list[(d1.manualDiceRoll(items_list.length))-1];

    }

    public Item generate_food_item() {

        Item[] food_items = new Item[6];

        Item apple = new Item("Apple","A small red apple.",0.08,
                9, true, 3,new ItemType[]{ItemType.SPLITS});
        Item peach = new Item("Peach","Freshly ripened peach.",0.04,
                13, true, 5,new ItemType[]{ItemType.SPLITS});
        Item half_loaf = new Item("Half Loaf","Common half loaf of rye bread.", 0.17,
                20, true, 6,new ItemType[]{ItemType.ABSORBS,ItemType.SPLITS});
        Item pjioure_fruit = new Item("Pjioure Fruit","White fruit encased in green leaves - delicacy found in the surrounding regions.",
                0.04, 17, true, 4,new ItemType[]{ItemType.SPLITS});
        Item venison = new Item("Vension","Raw venison meat, full of fat and protein.",1.18,
                30, true, 10,new ItemType[]{ItemType.ABSORBS,ItemType.SPLITS});
        Item apple_pie = new Item("Apple pie","This has been sitting out for some time, but it's still edible.",
                1.33, 24, true, 7,new ItemType[]{ItemType.SPLITS});

        food_items[0]=(apple);
        food_items[1]=(peach);
        food_items[2]=(half_loaf);
        food_items[3]=(pjioure_fruit);
        food_items[4]=(venison);
        food_items[5]=(apple_pie);

        return food_items[(d1.manualDiceRoll(food_items.length))-1];
    }


}
