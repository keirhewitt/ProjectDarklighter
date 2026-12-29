package com.company;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Alchemy implements java.io.Serializable {

    private ArrayList<Formula> known_recipes = new ArrayList<>();
    private ArrayList<Formula> unknown_recipes = new ArrayList<>();
    public String leftAlignFormat = "| %-13s | %s |%n";
    public String middleAlign = "| %-71s |";

    public static final int SLOTS = 5;
    private final Ingredient[] ingredients = new Ingredient[SLOTS];     // Empty slots are null
    public Formula the_formula = null;

    // Formula Ingredient lists
    public Ingredient[] mini_health_plus = new Ingredient[2];
    public Ingredient[] weapon_damage_oil_plus = new Ingredient[3];
    public Ingredient[] mini_poison = new Ingredient[2];
    public Ingredient[] potent_poison = new Ingredient[3];
    public Ingredient[] mini_defence_plus = new Ingredient[3];
    public Ingredient[] mini_defence_minus = new Ingredient[3];
    public Ingredient[] mini_intelligence_plus = new Ingredient[2];
    public Ingredient[] mini_intelligence_minus = new Ingredient[3];
    public Ingredient[] mini_dexterity_plus = new Ingredient[3];
    public Ingredient[] mini_dexterity_minus = new Ingredient[3];
    public Ingredient[] mini_strength_plus = new Ingredient[3];
    public Ingredient[] mini_strength_minus = new Ingredient[3];



    /*
        --Formula Objects
     When these are crafted, the function that handles that will create a new object the same as these
     ... and will replace the 'null' with the container and the Player will gain this Formula in their
     ... inventory
     These objects are created here initially so that each property for a Formula only has to be entered
     ... once and I can just call these values when creating each ^usable instance

     ^usable in the sense that the Player will interact with them
     */
    public Formula mini_health_elixir =
            new Formula(mini_health_plus, "Mini Health Elixir", 45,
                    "The mixture revitalises the consumer a small amount", Consistency.LIQUID,
                    "health",25,0, "+",null);    // Increase health
    public Formula truer_strike_oil =
            new Formula(weapon_damage_oil_plus, "Truer Strike Oil", 50,
                    "Gives the applied weapon an edge against humanoids.", Consistency.LIQUID,
                    1, "+",null);   // Increased weapon damage

    public Formula menial_poison =
            new Formula(mini_poison, "Menial Poison", 32,
                    "Applies sickly disposition to targeted creature.", Consistency.LIQUID,
                     "health", Character.MENIAL_POISON_PERCENT_OF_MAX_HEALTH_PER_TURN, Character.MENIAL_POISON_DURATION_IN_TURNS, "-",null);   // Lesser poison, percent of full health

    public Formula vigorous_poison =
            new Formula(potent_poison, "Vigorous Poison", 75,
                    "Potent poisonous concoction, inducing convulsions and extreme nausea.", Consistency.LIQUID,
                     "health", Character.VIGOROUS_POISON_PERCENT_OF_MAX_HEALTH_PER_TURN, Character.VIGOROUS_POISON_DURATION_IN_TURNS, "-",null);   // More potent poison, percent of full health

    public Formula discernment_essence =
            new Formula(mini_intelligence_plus, "Discernment Essence", 38,
                    "Sanctions more astute observations, temporarily.", Consistency.POWDER,
                    "intelligence", Character.DISCERNMENT_FLAT_INTELLIGENCE_INCREASE, Character.DISCERNMENT_DURATION_IN_TURNS, "+",null);   // Increased intelligence

    public Formula weed_brain =
            new Formula(mini_intelligence_minus, "Weed-Brain Draught", 43,
                    "When the grass grows around the brain.", Consistency.POWDER,
                    "intelligence", Character.WEED_BRAIN_FLAT_INTELLIGENCE_REDUCTION, Character.WEED_BRAIN_DURATION_IN_TURNS, "-",null);   // Decreased intelligence

    public Formula fleet_foot_elixir =
            new Formula(mini_dexterity_plus, "Fleet-Foot Elixir", 30,
                    "Elixir that quickens movement, ensures nimbleness.", Consistency.LIQUID,
                    "dexterity", Character.FLEET_FOOT_FLAT_DEXTERITY_INCREASE, Character.FLEET_FOOT_DURATION_IN_TURNS, "+",null);   // Increase dexterity

    public Formula club_foot_concoction =
            new Formula(mini_dexterity_minus, "Club-Foot Concoction", 36,
                    "Ensure your foe remains grounded and sluggish.", Consistency.LIQUID,
                    "dexterity", Character.CLUB_FOOT_FLAT_DEXTERITY_REDUCTION, Character.CLUB_FOOT_DURATION_IN_TURNS, "-",null);   // Decreased dexterity

    public Formula potion_of_thick_skin =
            new Formula(mini_defence_plus, "Potion of Thick-Skin", 43,
                    "Improves one's defensive capabilities.", Consistency.LIQUID,
                    "defence", Character.THICK_SKIN_FLAT_DEFENCE_INCREASE, Character.THICK_SKIN_DURATION_IN_TURNS, "+",null);   // Increased defense

    public Formula draught_of_frailty =
            new Formula(mini_defence_minus, "Draught of Frailty", 52,
                    "Spicy ale mixture which lessens the hardiness of your target.", Consistency.LIQUID,
                    "defence", Character.FRAILTY_FLAT_DEFENCE_REDUCTION, Character.FRAILTY_DURATION_IN_TURNS, "-",null);   // Decreased defence

    public Formula elixir_of_might =
            new Formula(mini_strength_plus, "Elixir of Might", 58,
                    "Makes the consumer a more powerful force.", Consistency.LIQUID,
                    "strength", Character.MIGHT_FLAT_STRENGTH_INCREASE, Character.MIGHT_DURATION_IN_TURNS, "+",null);   // Increased strength

    public Formula potion_of_diminutive_size =
            new Formula(mini_strength_minus, "Potion of Diminutive Size", 64,
                    "Decrease your foe's power.", Consistency.LIQUID,
                    "strength", Character.DIMINUTIVE_SIZE_FLAT_STRENGTH_REDUCTION, Character.DIMINUTIVE_SIZE_DURATION_IN_TURNS, "-",null);   // Decreased strength



    public Alchemy() { init_formulas();}    // Constructor just initializes the formulas

    /**
     * Initializes all Ingredients for Formulas
     *
     * Adds formulas to the recipe lists
     */
    public void init_formulas() {

        /**
         * ================ RECIPES ======================
         */
        mini_health_plus[0]=        DB_.getIngredient("Comfrey Root");
        mini_health_plus[1]=        DB_.getIngredient("Rat's Tail");

        weapon_damage_oil_plus[0]=  DB_.getIngredient("Holly");
        weapon_damage_oil_plus[1]=  DB_.getIngredient("Cadmia");
        weapon_damage_oil_plus[2]=  DB_.getIngredient("Dram Soot");

        mini_defence_plus[0]=       DB_.getIngredient("Viruscea");
        mini_defence_plus[1]=       DB_.getIngredient("Dram Soot");
        mini_defence_plus[2]=       DB_.getIngredient("Chalk");

        mini_defence_minus[0]=      DB_.getIngredient("Crypt Shrooms");
        mini_defence_minus[1]=      DB_.getIngredient("Dram");
        mini_defence_minus[2]=      DB_.getIngredient("Wormgrass");

        potent_poison[0]=           DB_.getIngredient("Toadstools");
        potent_poison[1]=           DB_.getIngredient("Bear Fat");
        potent_poison[2]=           DB_.getIngredient("Cadmia");

        mini_poison[0]=             DB_.getIngredient("Glowing Nettle");
        mini_poison[1]=             DB_.getIngredient("Cloves");

        mini_intelligence_plus[0]=  DB_.getIngredient("Asptongue Mold");
        mini_intelligence_plus[1]=  DB_.getIngredient("Tess Essence");

        mini_intelligence_minus[0]= DB_.getIngredient("Asptongue Mold");
        mini_intelligence_minus[1]= DB_.getIngredient("Tess Essence");
        mini_intelligence_minus[2]= DB_.getIngredient("Anise");

        mini_dexterity_plus[0]=     DB_.getIngredient("Lemon");
        mini_dexterity_plus[1]=     DB_.getIngredient("Eyk De Velle Blossom");
        mini_dexterity_plus[2]=     DB_.getIngredient("Cinnamon");

        mini_dexterity_minus[0]=    DB_.getIngredient("Caraway Seed");
        mini_dexterity_minus[1]=    DB_.getIngredient("Tsuebell");
        mini_dexterity_minus[2]=    DB_.getIngredient("Glowing Nettle");

        mini_strength_plus[0]=      DB_.getIngredient("Eyk De Velle Blossom");
        mini_strength_plus[1]=      DB_.getIngredient("Ghostly Matter");
        mini_strength_plus[2]=      DB_.getIngredient("Mandrake");

        mini_strength_minus[0]=     DB_.getIngredient("Bunchweed");
        mini_strength_minus[1]=     DB_.getIngredient("Graymold");
        mini_strength_minus[2]=     DB_.getIngredient("Tess Essence");

        // viruscea, dram soot + chalk          > + mini defence@   ###
        // crypt shrooms, dram, wormgrass       > - mini defence@  ###
        // toadstools, bear fat, cadmia         > potent poison@   ##
        // glowing nettle, cloves               > mini poison@   ##
        // asptongue mold, tess essence         > + mini intelligence@  ##
        // asptongue mold, tess essence, anise  > - mini intelligence@  ##
        // lemon, EDV blossom, cinnamon         > + mini dexterity@  ###
        // carraway seed, tsuebell, g nettles   > - mini dexterity@  ###
        // EDV blossom, ghostly m, mandrake     > + mini strength@
        // bunchweed, graymold, tess essence    > - mini strength

        /**
         * ===============================================
         */

        unknown_recipes.add(truer_strike_oil);
        unknown_recipes.add(mini_health_elixir);
        unknown_recipes.add(menial_poison);
        unknown_recipes.add(vigorous_poison);
        unknown_recipes.add(discernment_essence);
        unknown_recipes.add(weed_brain);
        unknown_recipes.add(potion_of_diminutive_size);
        unknown_recipes.add(potion_of_thick_skin);
        unknown_recipes.add(elixir_of_might);
        unknown_recipes.add(fleet_foot_elixir);
        unknown_recipes.add(draught_of_frailty);
        unknown_recipes.add(club_foot_concoction);

    }

    List<Formula> every_recipe() { return Collections.unmodifiableList(unknown_recipes); }

    public void discover_formula(Formula formula) {
        known_recipes.add(formula);
    }

    /**
     * Returns true if the formula is in the 'known_recipes' arraylist
     * @param formula
     * @return
     */
    public boolean is_formula_known(Formula formula) {
        return known_recipes.contains(formula);
    }

    /**
     * Add all ingredients that aren't null to an arraylist and convert to an array
     *
     * Pass this array through 'is_formula()' and return true/false
     *
     * @return true/false
     */
    public boolean check_formula() {
        ArrayList<String> names = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            if (ingredient != null) { names.add(ingredient.real_name()); }
        }

        return is_formula(names.toArray(new String[0]));    // This will also set 'the_formula'
    }

    /**
     * Container will be prompted for in IO as well as final checks
     * This method will create the formula and return it
     * @param container
     * @return Formula
     */
    public Formula craft_formula(Item container) {

        if (container == null || !check_formula() || !can_store(container, the_formula.getGroup())) {
            return null;
        }

        return bottle(the_formula, container);
    }

    /**
     * A new potion of this kind, ready to use
     */
    static Formula bottle(Formula the_formula, Item container) {
        if (the_formula.isStat_formula()) {             // Stat altering formula
            return new Formula(the_formula.getRecipe(),
                    the_formula.getName(),
                    the_formula.getValue(),
                    the_formula.getDescription(),
                    the_formula.getGroup(),
                    the_formula.getStat_affected(),
                    the_formula.getAmount_affected(),
                    the_formula.getTurns_stat_affected(),
                    the_formula.getOperator(),
                    container);
        }

        return new Formula(the_formula.getRecipe(),     // Item altering formula
                the_formula.getName(),
                the_formula.getValue(),
                the_formula.getDescription(),
                the_formula.getGroup(),
                the_formula.getItem_mod(),
                the_formula.getOperator(),
                container);
    }

    /**
     * CONTAINER items can hold anything except SOLID
     * POUCH items can hold SALVE, POWDER or SOLID
     */
    private boolean can_store(Item container, Consistency group) {
        if (container.has_item_type(ItemType.CONTAINER)) {
            return group != Consistency.SOLID;
        }
        return container.has_item_type(ItemType.POUCH)
                && (group == Consistency.SALVE
                || group == Consistency.POWDER
                || group == Consistency.SOLID);
    }

    /**
     * Returns true if the list given is a recipe for a Formula object
     *
     * @param i_list
     * @return true/false
     */
    public boolean is_formula(String[] i_list) {
        String[] chosen = i_list.clone();
        Arrays.sort(chosen);                                // Sort both lists, so order doesn't matter

        for (Formula f: unknown_recipes) {                  // Loop through all unknown recipes (it has every recipe)
            String[] recipe = Arrays.stream(f.getRecipe()).map(Item::real_name).sorted().toArray(String[]::new);

            if (Arrays.equals(chosen, recipe)) {
                the_formula = f;                            // Set this var to the formula
                return true;
            }
        }
        the_formula = null;
        return false;
    }

    /**
     * Presents a UI for the Player to add ingredients
     *
     */
    public void alchemy_crafting_UI() {

        String formula;                   // Shows the name if the Player has found a formula

        if (the_formula != null) {        // If formula has been found, display the name
            formula = the_formula.shown_name()+"  <<  Enter ["+StyleHelper.YELLOW+"Z"+StyleHelper.RESET+"] to craft!";
        } else {
            formula = StyleHelper.RED+"? ? ?"+StyleHelper.RESET;
        }


        System.out.println("\n\n\n\n\n\n\n\n\n");
        System.out.println("+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄+");
        System.out.println("|                       ALCHEMY CRAFTING                         |");
        System.out.println("+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄+");
        for (int slot = 1; slot <= SLOTS; slot++) {
            Ingredient ingredient = getIngredient(slot);
            System.out.format(leftAlignFormat,
                    StyleHelper.BLUE+"Ingredient "+slot+StyleHelper.RESET,
                    ingredient == null ? String.format("%-47s", " - ") : ingredient.shown_name(47));
            System.out.println("+ -------------+------------------------------------------------ +");
        }
        System.out.println("|  > Enter up to 5 ingredients                                   |");
        System.out.println("+ -------------------------------------------------------------- +");
        System.out.format(middleAlign,formula);
        System.out.println();
        System.out.println("+►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►+◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►◄►+");


    }

    /**
     * Getting and setting Ingredients
     * @param slot - 1 to SLOTS, as shown to the player
     */
    public Ingredient getIngredient(int slot) {
        return ingredients[slot - 1];
    }

    public void setIngredient(int slot, Ingredient ingredient) {
        ingredients[slot - 1] = ingredient;
    }

    /**
     * Called once a formula has been crafted, takes one of each ingredient used from the player
     */
    public void use_up_ingredients(Player player) {
        for (Ingredient ingredient : ingredients) {
            if (ingredient != null) { player.has_used(ingredient); }
        }
        reset_ingredients();
    }

    /**
     * Resets all ingredients back to null
     *
     */
    public void reset_ingredients() {
        Arrays.fill(ingredients, null);
        the_formula = null;
    }
}
