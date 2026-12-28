package com.company;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Character is the base class for all sentient entities
 * Every instance of class Character will have:
 *  - Inventory
 *  - Equipped Weapon (even if it's 'fists')
 *  - Max Health/ health
 *  - Level
 *  - Attack
 *  - Defence
 *  - Strength
 *  - Boolean 'died' variable
 *  - Instance of Dice to roll for actions
 */
public class Character implements Combat, java.io.Serializable  {
    public static final int STAT_PER_LEVEL = 1;
    public static final int STARTING_HEALTH = 20;
    public static final int HEALTH_PER_LEVEL = 2;

    private Dice d1 = new Dice();
    private DB_ db_ = new DB_();



    /**
           ****** RESISTANCES --- YET TO IMPLEMENT *******
                                                                */
    private double fire_resistance = 0.0;         // i.e. If this is 50%, take 50% of potential fire damage
    private double frost_resistance = 0.0;
    private double poison_resistance = 0.0;       // i.e. If this is 90%, take 10% of potential poison damage
    private double spiritual_resistance = 0.0;
    private double bleed_resistance = 0.0;
    private double lightning_resistance = 0.0;

    private Inventory inventory;                  // Inventory is of TYPE 'Inventory'

    /**
       Stat altering effect collections
                                        */
    private HashMap<StatusEffect, Integer> active_status_effects = new HashMap<>();      // Contains status effects and Num of turns affected


    public final ArrayList<Stat> stats = new ArrayList<>();                 // ArrayList of all Stat's
    private final HashMap<Ability, Boolean> abilities = new HashMap<>();    // HashMap of Ability/Boolean - whether they can use them
    private HashMap<Integer, Ability> active_abilities = new HashMap<>();   // HashMap of active Ability's Characters can use
    private final HashSet<Ability> used_abilities = new HashSet<>();        // Can't be used again until the next fight

    private String name;                           // Character's name
    private String type;                           // Human/Goblin/Rat/etc
    private Weapon equipped_weapon;                // Fists or a weapon
    private Scripture active_scripture;            // What current scripture they have active
    private Weapon fists = new Weapon("Fists", "", AttackType.UNARMED, 0.00, new DamageDice(1, 3, 0), new ItemType[]{ItemType.HITS});

    /**
        Stats
                */
    public Stat maxHealth = new Stat("Max Health", "Maximum Health Value.", STARTING_HEALTH);
    public Stat health = new Stat("Health", "Current Health.", STARTING_HEALTH);
    public Stat level = new Stat("Level", "Current Level.", 3);
    public Stat strength = new Stat("Strength", "Melee Power.", d1.manualDiceRollBetween(3,10));
    public Stat attack = new Stat("Attack", "Attack accuracy.", d1.manualDiceRollBetween(3,10));
    public Stat defence = new Stat("Defence", "Defence against attacks.", d1.manualDiceRollBetween(3,10));
    public Stat initiative = new Stat("Initiative", "Combat readiness.", d1.manualDiceRollBetween(3,10));


    // How to increase this?
    // Like RS - doing activities which take time? Rolling successful dexterity checks? +Dexterity XP for failing them?
    public Stat dexterity= new Stat("Dexterity", "Movement capability.", d1.manualDiceRollBetween(3,10));

    // How to increase Intelligence?
    // Reading? Experience? Problem-solving outcomes for tasks?
    public Stat intelligence= new Stat("Intelligence", "Problem-solving prowess.", d1.manualDiceRollBetween(3,10));

    // How to increase Faith?
    // This will affect the Scripture a player can use, anything else?
    // Reading, performing actions which don't directly benefit you, voluntarily taking affliction from someone else's pain?
    public Stat faith = new Stat("Faith", "Devotion in service to ideals.", d1.manualDiceRollBetween(3,10));

    /**
         Body parts
                        */
    private Item off_hand = null;                   // This can either be a Weapon or a Shield (Item main class as standard)
    private Armour chest = null;                    // Null if no Armour is equipped
    private Armour head = null;                     // Null if no Armour is equipped


    // Need to work out the mechanics of this, after the boolean value
    static final int TURNS_ON_FIRE = 2;
    static final int TURNS_ON_FIRE_IN_OIL = 4;
    private boolean covered_in_oil = false;             // Burns for longer
    private int turns_left_on_fire = 0;
    private boolean died = false;

    /**
         Status Effects
                            */
    /*      Negative        */
    public StatusEffect bleed = new StatusEffect("Bleed", StatusEffectType.MINUS_PROGRESSIVE, health, 1, 3);
    public StatusEffect confuse = new StatusEffect("Confuse", StatusEffectType.STATIC_MINUS, intelligence, 5, 3);
    public StatusEffect smite_effect = new StatusEffect("Smite", StatusEffectType.DISABLE, faith, 0, 4);
    public StatusEffect cripple = new StatusEffect("Cripple", StatusEffectType.STATIC_MINUS, dexterity, 5, 2);
    public StatusEffect singe = new StatusEffect("Singe", StatusEffectType.MINUS_PROGRESSIVE, health, 1, 2);
    public StatusEffect freeze = new StatusEffect("Freeze", StatusEffectType.MINUS_PROGRESSIVE, health, 1, 2);
    public StatusEffect contaminate = new StatusEffect("Contaminate", StatusEffectType.MINUS_PROGRESSIVE, health, 1, 2);

    // -- From Alchemy
    public StatusEffect menial_p = new StatusEffect("Menial Poison", StatusEffectType.MINUS_PROGRESSIVE, health, 3, 3);
    public StatusEffect vigorous_p = new StatusEffect("Vigorous Poison",StatusEffectType.MINUS_PROGRESSIVE,health,4,5);
    public StatusEffect weed_brain = new StatusEffect("Weed-Brain Draught",StatusEffectType.STATIC_MINUS,intelligence,4,4);
    public StatusEffect c_foot_con = new StatusEffect("Club-Foot Concoction",StatusEffectType.STATIC_MINUS,dexterity,4,5);
    public StatusEffect d_frailty = new StatusEffect("Draught of Frailty",StatusEffectType.STATIC_MINUS,defence,4,3);
    public StatusEffect p_dim_size = new StatusEffect("Potion of Diminutive Size",StatusEffectType.STATIC_MINUS,strength,4,3);

    /*      Positive        */

    // -- From Alchemy
    public StatusEffect discernment_e = new StatusEffect("Discernment Essence",StatusEffectType.STATIC_PLUS,intelligence,4,5);
    public StatusEffect f_foot_elixir = new StatusEffect("Fleet-Foot Elixir",StatusEffectType.STATIC_PLUS,dexterity,5,5);
    public StatusEffect p_thick_skin = new StatusEffect("Potion of Thick Skin", StatusEffectType.STATIC_PLUS,defence,3,3);
    public StatusEffect e_might = new StatusEffect("Elixir of Might",StatusEffectType.STATIC_PLUS,strength,4,3);



    /**
            Abilities
                            */
    Ability punch = new Ability("Punch", strength, 1, true, false, AttackType.UNARMED, null);

    Ability slash = new Ability("Slash", attack, 1, true, false, AttackType.SLASH, null);
    // Slash - [Damage]

    Ability stab = new Ability("Stab", attack, 1, true, false, AttackType.STAB, null);
    // Stab - [Damage]

    Ability crush = new Ability("Crush", strength, 1, true, false, AttackType.CRUSH, null);
    // Crush - [Damage]

    Ability pirouette_strike = new Ability("Pirouette Strike", dexterity, 6, true, false, AttackType.SLASH , null);
    // Pirouette - [Damage] + [dexterity roll / 2] + [1]

    Ability maul = new Ability("Maul", strength, 5, true, false, AttackType.CRUSH, this.cripple);
    // Maul - [Damage] + [strength roll / 2] + [1]

    Ability lunging_stab = new Ability("Lunging Stab", dexterity, 4, true, false, AttackType.STAB, null);
    // Lunging Stab - [Damage] + [dexterity roll / 3] + [3]

    Ability shield_bash = new Ability("Shield Bash", defence, 5, false, true,AttackType.SHIELD, stat_debuff(defence,3, 2));
    // Shield Bash - [defence roll / 2] + [3] > opponent defence -= 3 for 2 turns

    Ability combat_profile = new Ability("Combat Profile", intelligence, 6, false, false, AttackType.NA, null);
    // Combat Profile - not an attack, but a chance to see what the opponent is about to do. See Fight.study_enemy

    Ability spinning_kick = new Ability("Spinning Kick", dexterity, 7, false, false, AttackType.NA, stat_debuff(defence,2, 2));
    // Spinning Kick - [Damage] + [dexterity roll / 3] + [6] > opponent defence -= 2 for 2 turns

    Ability haymaker = new Ability("Haymaker", strength, 6, true, false, AttackType.UNARMED, stat_debuff(defence,4, 2));
    // Haymaker - [Damage] + [strength roll / 2] + [2] > opponent defence -= 4 for 2 turns

    Ability smite = new Ability("Smite", strength, 7, 7, true, false, AttackType.CRUSH, this.smite_effect, Alignment.GOD, null);
    // Smite - [Damage] + [strength roll / 2] + [6] > opponent religion disabled for 4 turns

    Ability hermes_rush = new Ability("Hermes Rush", dexterity, 8, 6, true, false, AttackType.STAB, null, Alignment.GREEKS, null);
    // Hermes Rush - [Damage] + [dexterity roll / 2] + [4] + [faith roll / 2 + 3]

    Ability upward_slash = new Ability("Upward Slash", strength, 7, true, false, AttackType.SLASH, this.bleed);
    // Upward Slash - [Damage] + [strength roll / 2] + [7]
    // 40% chance to inflict Bleed


    /**
     * Constructor
     * @param name - Character name
     * @param type - Character race -> Will have an effect on properties at some point
     */
    public Character(String name, String type) {
        this.name = name;
        this.type = type;
        inventory = null;
        equipped_weapon = fists;
        active_scripture = null;
        stats.add(attack);
        stats.add(defence);
        stats.add(strength);
        stats.add(initiative);
        stats.add(intelligence);
        stats.add(level);
        stats.add(dexterity);
        stats.add(faith);
        stats.add(maxHealth);
        stats.add(health);
        this.setLevel(calculate_level());
        init_abilities_array();
    }

    public Stat getDefence() {
        return defence;
    }

    public Stat getAttack() {
        return attack;
    }

    public Stat getStrength() {
        return strength;
    }

    public Stat getMaxHealth() { return maxHealth; }

    public Stat getHealth() { return health; }

    public Stat getInitiative() { return initiative; }

    public Stat getDexterity() { return dexterity; }

    public Stat getIntelligence() { return intelligence; }

    public Stat getFaith() { return faith; }

    public Stat getLevel() { return level; }

    public String getName() { return name; }

    public String getType() { return type; }

    public void setDefence(int defence){ this.defence.setStat_level(defence); }

    public void setAttack(int attack){ this.attack.setStat_level(attack); }

    public void setStrength(int strength){ this.strength.setStat_level(strength); }

    public void setMaxHealth(int maxHealth) { this.maxHealth.setStat_level(maxHealth); }

    public void setInitiative(int initiative) {this.initiative.setStat_level(initiative);  }

    public void setDexterity(int dexterity) { this.dexterity.setStat_level(dexterity); }

    public void setIntelligence(int intelligence) { this.intelligence.setStat_level(intelligence); }

    public Weapon getEquipped_weapon() { return equipped_weapon; }

    public void unequip_weapon() {
        this.equipped_weapon = fists;
    }

    public void unequip_head_armour() {
        this.head = null;
    }

    public void equipHeadArmour(Armour head_armour) {
        this.head = head_armour;
    }

    public boolean isEquipped(Item item) {
        return item == chest || item == head || item == equipped_weapon || item == off_hand;
    }

    public void unequip_shield() {  this.off_hand = null;   }

    public void unequip_chest_armour() {
        this.chest = null;
    }

    public void equipChestArmour(Armour chest_armour) {
        this.chest = chest_armour;
    }

    public void equip_shield(Shield shield) { this.off_hand = shield;}

    public void setEquipped_weapon(Weapon weapon) {
        this.equipped_weapon = weapon;
    }

    public void setLevel(int level) { this.level.setStat_level(level); }

    public Item getOff_hand() { return off_hand; }

    /**
     * Makes the character stronger by a number of levels, the same for the player and for enemies
     * Adds up to one level in calculate_level(), as the level itself counts too
     */
    protected void grow(int levels) {
        for (Stat stat : List.of(attack, defence, strength, initiative, intelligence, dexterity, faith)) {
            stat.increaseStatLevel(levels * STAT_PER_LEVEL);
        }
        maxHealth.increaseStatLevel(levels * HEALTH_PER_LEVEL);
        health.setStat_level(maxHealth.getStat_level());
    }

    public int calculate_level() {
        int total = 0;

        for (Stat s: stats) {
            if (!s.getName().equalsIgnoreCase("health")) {
                total += s.getStat_level();
            }
        }

        return total / 10;
    }

    public void set_off_hand(Item item) { this.off_hand = item; }

    public void setType(String type) { this.type = type; }

    /**
     * This will initialise the inventory with option for no. of slots
     */
    public void setInventory(int slots) {
        inventory = new Inventory(slots);
    }

    public Inventory getInventory() { return inventory; }

    public void display_inventory() { inventory.display_inventory(); }

    /**
     * If they are already on fire, it flares up
     */
    public void cover_in_oil() {
        covered_in_oil = true;
        if (is_on_fire()) { set_on_fire(); }
    }

    public boolean is_covered_in_oil() { return covered_in_oil; }

    /**
     * Never makes a fire shorter, if they are already burning
     */
    public void set_on_fire() {
        turns_left_on_fire = Math.max(turns_left_on_fire, covered_in_oil ? TURNS_ON_FIRE_IN_OIL : TURNS_ON_FIRE);
        covered_in_oil = false;                         // The fire uses it up
    }

    public boolean is_on_fire() { return turns_left_on_fire > 0; }

    public int getTurns_left_on_fire() { return turns_left_on_fire; }

    public void burn_for_a_turn() { turns_left_on_fire -= 1; }

    /**
     * Their name in a message, coloured so it's easy to see who does something to whom
     */
    public String shown_name() {
        return StyleHelper.style(getName(), this instanceof Player ? StyleHelper.GREEN : StyleHelper.RED);
    }

    public void loseHealth(int amount) {
        this.health.decreaseStatLevel(amount);
        if (this.health.getStat_level() <= 0) {
            this.health.setStat_level(0);
            this.died = true;
            Message.RESULT.show(shown_name() + " has died!");
        }
    }

    public Armour getChestArmour() {
        return chest;
    }

    public Armour getHeadArmour() {
        return head;
    }

    public void gainHealth(int amount) {
        this.health.increaseStatLevel(amount);
        if (this.health.getStat_level() > this.getMaxHealth().getStat_level()) {
            this.health.setStat_level(this.maxHealth.getStat_level());
        }
    }

    /**
     * Consume a Formula as long as it is not an Item Formula
     * <p>
     * Will return false if Formula is item formula
     *
     * @param formula - Formula to be consumed
     */
    public void consume_formula(Formula formula) {
        if (!formula.isItem_formula()) {
            Message.PLAYER_ACTION.show(shown_name() + " throws their head back and hastily ingests the " +
                    formula.shown_name() +
                    ", grimacing at the taste.");
            StatusEffect effect = get_effect_from_alchemy(formula);
            if (effect != null) {
                add_status_effect(effect);
            } else if ("health".equals(formula.getStat_affected())) {       // Health potions heal straight away
                gainHealth(formula.getAmount_affected());
                Message.RESULT.show(shown_name() + " healed for " + formula.getAmount_affected() + " hp!");
            }
            inventory.replace_with(formula.getContainer(), formula);
        }
    }

    /**
     * Apply Formula to Weapon or Armour item
     *
     * If the item already has Formula applied, method will return false
     *
     * @param formula - Formula to be applied
     * @param item - Item to have Formula applied to
     * @return - boolean
     */
    public boolean apply_formula(Formula formula, Item item) {

        if (item instanceof Weapon) {
            if (((Weapon) item).getCurrent_effect() == null) {
                Message.PLAYER_ACTION.show(shown_name() + " carefully applies the " +
                        formula.shown_name() +
                        " to the aged metal of the " +
                        item.shown_name() +
                        ".");
                ((Weapon) item).add_effect(formula);
                inventory.replace_with(formula.getContainer(), formula);
                return true;
            }
        } else if (item instanceof Armour) {
            if (((Armour) item).getCurrent_effect() == null) {
                Message.PLAYER_ACTION.show(shown_name() + " lavishes the " +
                        formula.shown_name() +
                        " into the crevasses of the " +
                        item.shown_name() +
                        " with no discrimination.");
                ((Armour) item).add_effect(formula);
                inventory.replace_with(formula.getContainer(), formula);
                return true;
            }
        }
        return false;

    }

    public HashMap<StatusEffect, Integer> getActive_status_effects() {
        return active_status_effects;
    }


    /**
     * When a weapon attacks, pass the Formula from it through here to get the StatusEffect it
     * will inflict on the opponent from the Formula
     * @param f - Weapon Formula
     * @return StatusEffect/null
     */
    public StatusEffect get_effect_from_alchemy(Formula f) {

        switch (f.getName()) {
            case "Elixir of Might":             return e_might;
            case "Draught of Frailty":          return d_frailty;
            case "Menial Poison":               return menial_p;
            case "Vigorous Poison":             return vigorous_p;
            case "Discernment Essence":         return discernment_e;
            case "Fleet-Foot Elixir":           return f_foot_elixir;
            case "Club-Foot Concoction":        return c_foot_con;
            case "Potion of Thick-Skin":        return p_thick_skin;
            case "Potion of Diminutive Size":   return p_dim_size;
            case "Weed-Brain Draught":          return weed_brain;
            default:                            return null;
        }
    }

    /**
     * Add a status effect to HashMap
     * If they already have it, it only starts its turns again. The stat isn't changed twice, as it's only put back once
     * @param statusEffect
     */
    public void add_status_effect(StatusEffect statusEffect) {
        boolean already_affected = active_status_effects.put(statusEffect, statusEffect.getNum_of_turns_exists()) != null;
        if (already_affected) {
            Message.RESULT.show(shown_name() + "'s " + statusEffect.getName() + " will last longer.");
            return;
        }

        if (statusEffect.getType() == StatusEffectType.STATIC_PLUS) {               // Set level to this for x turns
            process_static_status_effects(statusEffect);
            Message.RESULT.show(shown_name() + " has increased their "+ statusEffect.getStat_affected().getName() + " by "
                    + statusEffect.getAmount_per_turn()
                    + " points due to " +StyleHelper.PURPLE + statusEffect.getName() +StyleHelper.RESET + "."
            );
        } else if (statusEffect.getType() == StatusEffectType.STATIC_MINUS) {       // Set level to this for x turns
            process_static_status_effects(statusEffect);
            Message.RESULT.show(shown_name() + " has had their "+ statusEffect.getStat_affected().getName() + " reduced by "
                    + statusEffect.getAmount_per_turn()
                    + " points due to " +StyleHelper.RED + statusEffect.getName() +StyleHelper.RESET + "."
            );
        }
    }

    /**
     * Decreases all active status effects values by 1
     * If value == 0, remove the status effects
     *
     * This is called every combat loop to decrease each effect as combat progresses
     */
    public void decrease_active_status_effects() {
        if (!active_status_effects.isEmpty()) {
            // Loop over a copy, since expired effects are removed as we go
            for (Map.Entry<StatusEffect, Integer> set : new ArrayList<>(active_status_effects.entrySet())) {
                process_status_effects(set.getKey());                                    // Process the status effect, unless it's static
                set.setValue(set.getValue() - 1);                                        // Reduce the num of turns by 1
                if (set.getValue() == 0) {                                               // If the num of turns = 0, remove status effect
                    if (set.getKey().getType() == StatusEffectType.STATIC_MINUS
                     || set.getKey().getType() == StatusEffectType.STATIC_PLUS) {        // Process static status effects
                        reset_stat_static_effect(set.getKey());                          // Reset affected stat
                    }
                    Message.WORLD.show(shown_name() + "'s " + StyleHelper.style(set.getKey().getName(), StyleHelper.RED) + " has expired.");
                    active_status_effects.remove(set.getKey(), set.getValue());          // Remove progressive effects

                }
            }
        }
    }

    /**
     * Alters the stat for STATIC status effects
     * This is called during 'add_status_effect' so that the value is only added ONCE.
     */
    public void process_static_status_effects(StatusEffect statusEffect) {
        change_affected_stat(statusEffect, statusEffect.getType() != StatusEffectType.STATIC_MINUS);
    }

    /**
     * After STATIC StatusEffect expires, do the opposite to reset the stat to the original value
     */
    public void reset_stat_static_effect(StatusEffect statusEffect) {
        change_affected_stat(statusEffect, statusEffect.getType() == StatusEffectType.STATIC_MINUS);
    }

    private void change_affected_stat(StatusEffect statusEffect, boolean increase) {
        for (Stat s: this.stats) {
            if (s.getName().equalsIgnoreCase(statusEffect.getStat_affected().getName())) {
                if (increase) {
                    s.increaseStatLevel(statusEffect.getAmount_per_turn());
                } else {
                    s.decreaseStatLevel(statusEffect.getAmount_per_turn());
                }
            }
        }
    }

    /**
     * Processes each status effect << Called by decrease_active_status_effects() every turn
     *
     * @param statusEffect
     */
    public void process_status_effects(StatusEffect statusEffect) {
        for (Stat s: this.stats) {
            if (s.getName().
                    equalsIgnoreCase(statusEffect.getStat_affected()
                            .getName())) {

                if (statusEffect.getType() == StatusEffectType.MINUS_PROGRESSIVE) {
                    s.decreaseStatLevel(statusEffect.getAmount_per_turn());                    // Minus [amount] each turn
                    Message.WORLD.show(shown_name() + " takes "
                            + StyleHelper.damage(statusEffect.getAmount_per_turn())
                            + " damage due to " + statusEffect.getName() + "."
                    );

                } else if (statusEffect.getType() == StatusEffectType.PLUS_PROGRESSIVE) {
                    s.increaseStatLevel(statusEffect.getAmount_per_turn());                    // Add [amount] each turn
                    Message.WORLD.show(shown_name() + " increases " + statusEffect.getStat_affected().getName() + " by "
                            + statusEffect.getAmount_per_turn()
                            + " due to " + statusEffect.getName() +"."
                    );
                }

            }
        }
    }

    /**
     * Creates custom StatusEffect for stat debuff
     * Stat is reduced to [amount] for [num_turns] turns
     * @param amount
     * @param num_turns
     * @return StatusEffect
     */
    public StatusEffect stat_debuff(Stat stat, int amount, int num_turns) {
        return new StatusEffect(stat.getName() + " Debuff", StatusEffectType.STATIC_MINUS, stat, amount, num_turns);
    }

    /**
     * Creates custom StatusEffect for stat debuff
     * Stat is increased to [amount] for [num_turns] turns
     * @param amount
     * @param num_turns
     * @return StatusEffect
     */
    public StatusEffect stat_buff(Stat stat, int amount, int num_turns) {
        return new StatusEffect(stat.getName() + " Buff", StatusEffectType.STATIC_PLUS, stat, amount, num_turns);
    }

    /**
     * Returns status of 'died' variable
     * @return boolean
     */
    public boolean hasDied() {
        return died;
    }

    /**
     * Initialises ability descriptions and adds them to the abilities HashMap
     */
    public void init_abilities_array() {

        slash.setDescription("Swipe your blade across your enemy.");
        stab.setDescription("Extend your weapon point into your foe.");
        crush.setDescription("Swing your weapon from up high, down upon your enemy!");
        pirouette_strike.setDescription("Deft spinning strike, slashing at a unique angle.");
        maul.setDescription("Bring your weapon down upon your foe!");
        lunging_stab.setDescription("Exert your frame, extending your lead leg, dipping down and thrusting your blade into your opponents abdomen.");
        shield_bash.setDescription("Thrust your shield into your opponent, dazing them momentarily.");
        combat_profile.setDescription("Study your foe, and try to tell a feint from a real strike.");
        spinning_kick.setDescription("Unleash an impressive spinning kick, knocking your opponent back.");
        haymaker.setDescription("Throw a hook at your opponent's head, stunning them for a short time.");
        smite.setDescription("Crush your enemy and paralyze their faith for 3 turns.");
        hermes_rush.setDescription("Charge forth with the swiftness of Hermes and " +
                "cast your sword into your foe!");
        upward_slash.setDescription("Drag your sword from stem to stern with immense force.");


        abilities.put(punch, false);
        abilities.put(slash, false);
        abilities.put(stab, false);
        abilities.put(crush, false);
        abilities.put(pirouette_strike, false);
        abilities.put(spinning_kick, false);
        abilities.put(smite, false);
        abilities.put(haymaker, false);
        abilities.put(upward_slash, false);
        abilities.put(hermes_rush, false);
        abilities.put(lunging_stab, false);
        abilities.put(maul, false);
        abilities.put(shield_bash, false);

        // Loop through Abilities and set them to True/False depending on player stat levels.
        for (Map.Entry<Ability, Boolean> set : abilities.entrySet()) {
            int player_stat_level = set.getKey().getStat().getStat_level();
            int level_req = set.getKey().getStat_requirement();
            if (player_stat_level >= level_req) {
                set.setValue(true);
            }
        }

    }

    /**
     * Checks all Abilities against Character Stats and returns those that the Character can use right now
     * The standard attack is always first, then anything else that never runs out, then abilities they haven't used in this fight
     * Returned in HashMap format <Int, Ability>
     *     This is so that it can be displayed in a combat menu as:
     *     (int)1. (ability)Pirouette Strike
     *     (int)2. (ability)Upward Slash
     *     ...etc ..
     * @return HashMap<Integer, Ability>
     */
    public HashMap<Integer, Ability> compile_active_abilities_and_return() {

        active_abilities.clear();
        int i = 1;
        for (Ability attack : unlimited_attacks()) {
            active_abilities.put(i, attack);
            i++;
        }
        for (Ability ability : special_abilities()) {
            if (!used_abilities.contains(ability)) {
                active_abilities.put(i, ability);
                i++;
            }
        }
        return active_abilities;
    }

    /**
     * What this character does when they have nothing better, it can be used as often as they like
     */
    public Ability standard_attack() {
        switch (equipped_weapon.getAttack_style()) {
            case SLASH: return slash;
            case STAB:  return stab;
            case CRUSH: return crush;
            default:    return punch;
        }
    }

    /**
     * Attacks that can be used as often as they like, starting with the standard one
     */
    protected List<Ability> unlimited_attacks() { return List.of(standard_attack()); }

    private boolean is_standard_attack(Ability ability) {
        return ability == slash || ability == stab || ability == crush || ability == punch;
    }

    /**
     * The abilities this character is skilled enough for with what they have equipped, used or not
     */
    private List<Ability> special_abilities() {
        return abilities.keySet().stream()
                .filter(ability -> !is_standard_attack(ability) && meet_ability_req(ability, this))
                .sorted(Comparator.comparing(Ability::getStat_requirement).thenComparing(Ability::getName))
                .toList();
    }

    /**
     * Makes every ability available again, at the start of a fight
     */
    public void recover_abilities() { used_abilities.clear(); }

    /**
     * Special abilities are gone until the next fight, whether they hit or miss
     */
    public void use_up(Ability ability) {
        if (!unlimited_attacks().contains(ability)) {
            used_abilities.add(ability);
        }
    }

    public boolean isAbility(int choice) {
        if (choice > 0 && choice <= active_abilities.size()) {
            return true;
        }
        return false;
    }

    /**
     * Display all active abilities to the console in format:
     * 1. Slash
     * 2. Crush
     * 3. ...etc
     */
    public void show_player_abilities_in_battle() {
        compile_active_abilities_and_return();
        for (Map.Entry<Integer, Ability> set : active_abilities.entrySet()) {
            System.out.println("    ["+set.getKey() + "] " + set.getValue().getName()
                    + (is_standard_attack(set.getValue()) ? " (standard attack)"
                    : unlimited_attacks().contains(set.getValue()) ? " (weak, but never runs out)" : " (once per fight)"));
        }
        for (Ability ability : special_abilities()) {
            if (used_abilities.contains(ability)) {
                System.out.println(StyleHelper.style("    [-] " + ability.getName() + " (used)", StyleHelper.ITALIC));
            }
        }
    }

    /**
     * Finds the given Ability Stat in Character's stats and checks if Character meet's the requirement to use it
     * @param ability - Ability to check
     * @param character - Character
     * @return true/false
     */
    public boolean meet_ability_req(Ability ability, Character character) {
        for (Stat s: character.stats) {
            if (s.equals(ability.getStat())) {

                // Does character stat level match?
                if (s.getStat_level() >= ability.getStat_requirement())     {

                    // Is the attack_type an attack?
                    if (ability.getWeapon_type() != AttackType.NA)     {

                        // Does the weapon attack style match?
                        if (character.getEquipped_weapon().getAttack_style() == ability.getWeapon_type()) {
                                return true;

                        // If Shield ATTACK ability, does character have a shield?
                        } else if (ability.isShield() && character.off_hand instanceof Shield) {
                            return true;
                        } else  {
                            return false;
                        }

                        // Otherwise only Shield DEFENCE abilities need anything equipped
                    } else {
                        return !ability.isShield() || character.off_hand instanceof Shield;
                    }
                }
            }
        }
        return false;
    }

    public Armour return_levelled_armour_item() {
        int max_defence_rating = (int) Math.floor(this.getLevel().getStat_level()/10+5);
        return db_.return_random_armour_up_to(max_defence_rating);
    }

    public Weapon return_levelled_weapon_item() {
        int max_damage_rating = (int) Math.floor(this.getLevel().getStat_level()/10+5);
        return db_.return_random_weapon_up_to(max_damage_rating);
    }

    /**
     * Called during attack function
     *
     * This will calculate how much damage the defender deflects and returns final number
     *
     * @param initial_damage
     * @param defender
     * @return int - final damage
     */
    public int return_damage_after_armour_defense(int initial_damage, Character defender) {
        int damage = absorb_damage(initial_damage, defender, defender.getChestArmour());
        return absorb_damage(damage, defender, defender.getHeadArmour());
    }

    /**
     * Returns the damage left after a single piece of armour has deflected some of it
     */
    private int absorb_damage(int damage, Character defender, Armour armour) {
        if (armour == null || armour.getArmour_durability() <= 0 || armour.getDamage_absorption_modifier() == 0.00) {
            return damage;
        }

        int absorption = (int) Math.floor((damage * armour.getDamage_absorption_modifier()) - damage);
        armour.damage_armour(absorption);

        if (absorption > 0) {
            Message.RESULT.show(defender.shown_name() + "'s " + armour.shown_name() + " deflects " + StyleHelper.damage(absorption) + " points of damage.");
        }
        if (armour.getArmour_durability() <= 0) {
            Message.RESULT.show(defender.shown_name() + "'s " + armour.shown_name() + " has been broken!");
        }
        return damage - absorption;
    }

    /**
     * If one of the characters gains a status effect, prints info to console and adds status effect to them
     *
     * @param statusEffect
     * @param attacker
     * @param defender
     */
    public void attack_status_effects_processing(StatusEffect statusEffect, Character attacker, Character defender) {
        if (statusEffect.getType().equals(StatusEffectType.STATIC_MINUS) || statusEffect.getType().equals(StatusEffectType.MINUS_PROGRESSIVE)) {
            Message.RESULT.show(attacker.shown_name()
                    +" inflicts "
                    + statusEffect.getName()
                    + " on "
                    + defender.shown_name()
                    +" for "
                    + statusEffect.getNum_of_turns_exists()
                    + " turns.");
            defender.add_status_effect(statusEffect);
        } else if (statusEffect.getType().equals(StatusEffectType.STATIC_PLUS) || statusEffect.getType().equals(StatusEffectType.PLUS_PROGRESSIVE)) {
            Message.RESULT.show(attacker.shown_name()
                    + " increases their "
                    + statusEffect.getStat_affected().getName()
                    + " for "
                    + statusEffect.getNum_of_turns_exists()
                    + " turns.");
            attacker.add_status_effect(statusEffect);
        }
    }

    /**
     * Returns any Formula applied to the Weapon, else returns null
     * @return Formula
     */
    public Formula get_weapon_formula() {
        return this.equipped_weapon.getCurrent_effect();
    }


    /**
     * Table of the character's name, stats and level
     */
    protected String stat_table(String name_colour) {
        return  StyleHelper.style(getName().toUpperCase(), name_colour, StyleHelper.BOLD) + '\n' +
                "````````````````````````" + '\n' +
                "Attack        | " + getAttack().getStat_level() + " |" + '\n' +
                "Strength      | " + getStrength().getStat_level() + " |" + '\n' +
                "Defence       | " + getDefence().getStat_level() + " |" + '\n' +
                "Dexterity     | " + getDexterity().getStat_level() + " |" + '\n' +
                "Intelligence  | " + getIntelligence().getStat_level() + " |" + '\n' +
                "Faith         | " + getFaith().getStat_level() + " |" + '\n' +
                "Initiative    | " + getInitiative().getStat_level() + " |" + '\n' +
                "Max Health    | " + getMaxHealth().getStat_level() + " |" + '\n' +
                "------------------------" + '\n' +
                "Level:        | " + getLevel().getStat_level() + " |";
    }

    /**
     * Returns true if the player has any healing items in their inventory
     * False if not
     * @return - true or false
     */
    public boolean has_healing_items() {
        for (Item i: getInventory().return_inventory()) {
            if (i.isHealing_item()) {
                return true;
            }
        }
        return false;
    }

    // Interface methods
    @Override
    public void attack(Character attacker, Weapon weapon, Character defender, Ability attack_type) {
        attack(defender, attack_type, 1, false);
    }

    /**
     * Attacks with the equipped weapon, unless the ability has its own damage
     * @param power - multiplies the damage, i.e. 2 for twice as much
     * @param ignores_defence - when the defender is off balance
     */
    public void attack(Character defender, Ability attack_type, double power, boolean ignores_defence) {
        Character attacker = this;
        use_up(attack_type);
        Weapon weapon = equipped_weapon;
        StatusEffect statusEffect = null;

        int damage = (attack_type.uses_weapon() ? weapon.roll_damage() : attack_type.getOwn_damage().roll(d1))
                + attacker.strength_modifier()
                - (ignores_defence ? 0 : roll_defence(defender, attack_type));

        Message.action_by(attacker).show(attacker.shown_name() + attack_text(attack_type, attacker, defender));

        if (damage > 0) {
            int bonus_damage = roll_bonus_damage(attack_type);
            damage += bonus_damage;

            if (bonus_damage > 0 && d1.happens(Gamble.STATUS_EFFECT, 0.3)) {   // Basic attacks have no bonus or status effect
                statusEffect = attack_type.getStatusEffect();
            }
        }

        damage = (int) (damage * power);

        // If armour is present and has > 0 durability, block some damage
        if (damage > 0) {
            damage = return_damage_after_armour_defense(damage, defender);
        }

        deal_damage(attacker, defender, damage, attack_type.uses_weapon() ? weapon.shown_name() : "a " + attack_type.getName().toLowerCase());
        if (defender.hasDied()) {
            return;                         // Nothing else can affect them, so a weapon keeps its coating too
        }
        if (statusEffect != null) {         // Process statusEffects, if attack rolled for it
            attack_status_effects_processing(statusEffect, attacker, defender);
        }

        // If weapon has Formula applied, apply it to defender and remove it from the Weapon
        Formula formula = attack_type.uses_weapon() ? get_weapon_formula() : null;
        if (formula != null) {
            StatusEffect formula_effect = get_effect_from_alchemy(formula);
            if (formula_effect != null) {                   // Weapon oils only affect damage
                attack_status_effects_processing(formula_effect, attacker, defender);
            }
            Message.RESULT.show(attacker.shown_name() + " applies " + formula.shown_name() + " to " + defender.shown_name() + "!");
            this.equipped_weapon.remove_current_effect(); // Remove formula from Weapon once used
        }
    }

    /**
     * Attacks without a weapon are hard to defend against, so only half of the roll counts. Otherwise most would do nothing
     */
    private static int roll_defence(Character defender, Ability attack) {
        int roll = defender.roll_stat(defender.getDefence().getStat_level() / 2);
        return attack.uses_weapon() ? roll : roll / 2;
    }

    /**
     * Added to the damage of every attack. One more for every 4 points of strength
     */
    int strength_modifier() { return (getStrength().getStat_level() + 2) / 4; }

    private void deal_damage(Character attacker, Character defender, int damage, String hit_with) {
        if (damage <= 0) {
            Message.RESULT.show(attacker.shown_name() + " does no damage to " + defender.shown_name());
            return;
        }

        int health = defender.getHealth().getStat_level();
        if (damage > health) {
            Message.RESULT.show(
                    attacker.shown_name() + " finishes " + defender.shown_name()
                            + " with " + hit_with + "!");
        } else {
            Message.RESULT.show(attacker.shown_name() + " deals " + StyleHelper.damage(damage) + " damage to " + defender.shown_name() + "!");
        }
        defender.loseHealth(Math.min(damage, health));
    }

    /**
     * What is shown when the ability is used, following the attacker's name
     */
    private String attack_text(Ability ability, Character attacker, Character defender) {
        String target = defender.shown_name();
        String weapon = attacker.getEquipped_weapon().shown_name();

        switch (ability.getName()) {
            case "Punch":            return " throws a punch !";
            case "Kick":             return " kicks " + target + "!";
            case "Slash":            return " slashes their blade towards " + target + "!";
            case "Stab":             return " stabs at " + target + "!";
            case "Crush":            return " attempts to crush " + target + "!";
            case "Pirouette Strike": return " skillfully pirouettes into a slashing strike..";
            case "Maul":             return " brings their " + weapon + " down upon " + target + " in a crushing blow!";
            case "Lunging Stab":     return " quickly exerts their body and thrusts their blade towards the midriff of " + target + "!";
            case "Spinning Kick":    return " launches from their standing position and sends a swinging kick towards the head of " + target + "!";
            case "Smite":            return " smites their opponent with " + weapon + "!";
            case "Haymaker":         return " throws a haymaker towards " + target + "!";
            case "Shield Bash":      return " bashes " + target + " with their shield!";
            case "Upward Slash":     return " angles their sword towards " + target + " and slices upwards with great force!";
            case "Hermes Rush":      return " darts forward with godly might and thrusts their " + weapon + " into " + target + "!";
            default: throw new IllegalArgumentException("No attack text for " + ability.getName());
        }
    }

    /**
     * Rolls the extra damage for special attacks, basic attacks return 0
     */
    private int roll_bonus_damage(Ability ability) {
        switch (ability.getName()) {
            case "Pirouette Strike": return d1.manualDiceRoll(dexterity.statRoll())/3 + 1;
            case "Maul":             return d1.manualDiceRoll(strength.statRoll())/3 + 1;
            case "Lunging Stab":     return d1.manualDiceRoll(dexterity.statRoll())/4 + 3;
            case "Spinning Kick":    return d1.manualDiceRoll(dexterity.statRoll()/3) + strength.getStat_level()/3 + 1;
            case "Smite":            return d1.manualDiceRoll(strength.statRoll()/4) + 6;
            case "Haymaker":         return d1.manualDiceRoll(strength.statRoll())/3 + 2;
            case "Shield Bash":      return d1.manualDiceRoll(defence.statRoll())/3 + 2;
            case "Upward Slash":     return d1.manualDiceRoll(strength.statRoll())/4 + 7;
            case "Hermes Rush":      return d1.manualDiceRoll(dexterity.statRoll()/3) + 4 + faith.statRoll()/3;
            default:                 return 0;
        }
    }

    @Override
    public int roll_stat(int stat) { return d1.manualDiceRoll(stat); }

    @Override
    public boolean flee() {
        int rand_num = d1.diceRoll();

        if (rand_num > 3) {
            return true;
        }
        return false;
    }
}
