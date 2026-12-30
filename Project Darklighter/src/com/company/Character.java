package com.company;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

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
    private final HashMap<Ability, Integer> recharging_abilities = new HashMap<>();     // How much longer each needs, see Recharge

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
    static final double FRACTION_OF_POISON_DAMAGE_EASED_BY_FAITH = 0.25;     // How much less a turn of poison does
    static final double CHANCE_TO_EASE_POISON_PER_FAITH_POINT = 0.04;     // Rolled every turn
    static final double HIGHEST_CHANCE_TO_EASE_POISON = 0.5;

    private final Set<Boon> boons = EnumSet.noneOf(Boon.class);                 // Both last for the rest of the run
    private final Set<Drawback> drawbacks = EnumSet.noneOf(Drawback.class);

    private boolean died = false;

    // ---- How strong each status effect is, and how many turns it lasts
    //      FLAT_DAMAGE_PER_TURN and PERCENT_OF_MAX_HEALTH_PER_TURN take health every turn
    //      FLAT_..._REDUCTION and FLAT_..._INCREASE change a stat once, and it's put back when the effect ends

    // Harmful
    static final int BLEED_FLAT_DAMAGE_PER_TURN = 1;
    static final int BLEED_DURATION_IN_TURNS = 3;
    static final int CONFUSE_FLAT_INTELLIGENCE_REDUCTION = 5;
    static final int CONFUSE_DURATION_IN_TURNS = 3;
    static final int SMITE_FLAT_FAITH_REDUCTION = 0;     // It only disables faith, instead of lowering it
    static final int SMITE_DURATION_IN_TURNS = 4;
    static final int CRIPPLE_FLAT_DEXTERITY_REDUCTION = 5;
    static final int CRIPPLE_DURATION_IN_TURNS = 2;
    static final int SINGE_FLAT_DAMAGE_PER_TURN = 1;
    static final int SINGE_DURATION_IN_TURNS = 2;
    static final int FREEZE_FLAT_DAMAGE_PER_TURN = 1;
    static final int FREEZE_DURATION_IN_TURNS = 2;
    static final int CONTAMINATE_FLAT_DAMAGE_PER_TURN = 1;
    static final int CONTAMINATE_DURATION_IN_TURNS = 2;

    // From events
    static final int ROLLED_ANKLE_FLAT_DEXTERITY_REDUCTION = 3;
    static final int ROLLED_ANKLE_DURATION_IN_TURNS = 30;

    // From abilities
    static final int SHIELD_BASH_FLAT_DEFENCE_REDUCTION = 3;
    static final int SHIELD_BASH_DURATION_IN_TURNS = 2;
    static final int SPINNING_KICK_FLAT_DEFENCE_REDUCTION = 2;
    static final int SPINNING_KICK_DURATION_IN_TURNS = 2;
    static final int HAYMAKER_FLAT_DEFENCE_REDUCTION = 4;
    static final int HAYMAKER_DURATION_IN_TURNS = 2;

    // How much extra damage special abilities do at their best moment. This is the least, see Ability.highest_bonus_damage
    static final int LUNGING_STAB_LOWEST_FLAT_BONUS_DAMAGE = 6;
    static final int PIROUETTE_STRIKE_LOWEST_FLAT_BONUS_DAMAGE = 5;
    static final int SHIELD_BASH_LOWEST_FLAT_BONUS_DAMAGE = 4;
    static final int SPINNING_KICK_LOWEST_FLAT_BONUS_DAMAGE = 7;
    static final int MAUL_LOWEST_FLAT_BONUS_DAMAGE = 7;
    static final int HAYMAKER_LOWEST_FLAT_BONUS_DAMAGE = 8;
    static final int UPWARD_SLASH_LOWEST_FLAT_BONUS_DAMAGE = 10;
    static final int HERMES_RUSH_LOWEST_FLAT_BONUS_DAMAGE = 8;
    static final int SMITE_LOWEST_FLAT_BONUS_DAMAGE = 6;
    static final int CROSSED_BLADES_LOWEST_FLAT_BONUS_DAMAGE = 4;
    static final DamageDice AKIMBO_RUSH_EXTRA_DAMAGE_PER_WEAPON = new DamageDice(1, 6, 0);     // If both of them hit

    static final int DEXTERITY_TO_FIGHT_WELL_WITH_TWO_WEAPONS = 5;          // The player is never told

    // Smite gets stronger as whoever uses it loses health
    static final int SMITE_FLAT_BONUS_DAMAGE_AT_OTHER_TIMES = 1;         // So it's always slightly better than a standard attack
    static final int SMITE_HEALTH_PERCENT_PER_INCREASE = 10;
    static final int SMITE_HIGHEST_DAMAGE_PERCENT_INCREASE = 15;        // For each of those

    static final double STATUS_EFFECT_CHANCE = 0.6;                     // From a special ability, at its best moment

    // Poisons, which take a percentage of full health each turn, see poison_damage_per_turn
    static final int MENIAL_POISON_PERCENT_OF_MAX_HEALTH_PER_TURN = 10;
    static final int MENIAL_POISON_DURATION_IN_TURNS = 3;
    static final int VIGOROUS_POISON_PERCENT_OF_MAX_HEALTH_PER_TURN = 15;
    static final int VIGOROUS_POISON_DURATION_IN_TURNS = 4;

    // Potions that weaken
    static final int WEED_BRAIN_FLAT_INTELLIGENCE_REDUCTION = 4;
    static final int WEED_BRAIN_DURATION_IN_TURNS = 4;
    static final int CLUB_FOOT_FLAT_DEXTERITY_REDUCTION = 4;
    static final int CLUB_FOOT_DURATION_IN_TURNS = 5;
    static final int FRAILTY_FLAT_DEFENCE_REDUCTION = 4;
    static final int FRAILTY_DURATION_IN_TURNS = 3;
    static final int DIMINUTIVE_SIZE_FLAT_STRENGTH_REDUCTION = 4;
    static final int DIMINUTIVE_SIZE_DURATION_IN_TURNS = 3;

    // Potions that strengthen
    static final int DISCERNMENT_FLAT_INTELLIGENCE_INCREASE = 4;
    static final int DISCERNMENT_DURATION_IN_TURNS = 5;
    static final int FLEET_FOOT_FLAT_DEXTERITY_INCREASE = 5;
    static final int FLEET_FOOT_DURATION_IN_TURNS = 5;
    static final int THICK_SKIN_FLAT_DEFENCE_INCREASE = 3;
    static final int THICK_SKIN_DURATION_IN_TURNS = 3;
    static final int MIGHT_FLAT_STRENGTH_INCREASE = 4;
    static final int MIGHT_DURATION_IN_TURNS = 3;

    /**
         Status Effects
                            */
    /*      Negative        */
    public StatusEffect bleed = new StatusEffect("Bleed", StatusEffectType.FLAT_DAMAGE_PER_TURN, health, BLEED_FLAT_DAMAGE_PER_TURN, BLEED_DURATION_IN_TURNS);
    public StatusEffect confuse = new StatusEffect("Confuse", StatusEffectType.FLAT_STAT_REDUCTION, intelligence, CONFUSE_FLAT_INTELLIGENCE_REDUCTION, CONFUSE_DURATION_IN_TURNS);
    public StatusEffect smite_effect = new StatusEffect("Smite", StatusEffectType.DISABLE, faith, SMITE_FLAT_FAITH_REDUCTION, SMITE_DURATION_IN_TURNS);
    public StatusEffect cripple = new StatusEffect("Cripple", StatusEffectType.FLAT_STAT_REDUCTION, dexterity, CRIPPLE_FLAT_DEXTERITY_REDUCTION, CRIPPLE_DURATION_IN_TURNS);
    public StatusEffect singe = new StatusEffect("Singe", StatusEffectType.FLAT_DAMAGE_PER_TURN, health, SINGE_FLAT_DAMAGE_PER_TURN, SINGE_DURATION_IN_TURNS);
    public StatusEffect freeze = new StatusEffect("Freeze", StatusEffectType.FLAT_DAMAGE_PER_TURN, health, FREEZE_FLAT_DAMAGE_PER_TURN, FREEZE_DURATION_IN_TURNS);
    public StatusEffect contaminate = new StatusEffect("Contaminate", StatusEffectType.FLAT_DAMAGE_PER_TURN, health, CONTAMINATE_FLAT_DAMAGE_PER_TURN, CONTAMINATE_DURATION_IN_TURNS);

    public StatusEffect rolled_ankle = new StatusEffect("Rolled Ankle", StatusEffectType.FLAT_STAT_REDUCTION, dexterity, ROLLED_ANKLE_FLAT_DEXTERITY_REDUCTION, ROLLED_ANKLE_DURATION_IN_TURNS);

    // -- From Alchemy
    public StatusEffect menial_p = new StatusEffect("Menial Poison", StatusEffectType.PERCENT_OF_MAX_HEALTH_PER_TURN, health, MENIAL_POISON_PERCENT_OF_MAX_HEALTH_PER_TURN, MENIAL_POISON_DURATION_IN_TURNS);
    public StatusEffect vigorous_p = new StatusEffect("Vigorous Poison", StatusEffectType.PERCENT_OF_MAX_HEALTH_PER_TURN, health, VIGOROUS_POISON_PERCENT_OF_MAX_HEALTH_PER_TURN, VIGOROUS_POISON_DURATION_IN_TURNS);
    public StatusEffect weed_brain = new StatusEffect("Weed-Brain Draught", StatusEffectType.FLAT_STAT_REDUCTION, intelligence, WEED_BRAIN_FLAT_INTELLIGENCE_REDUCTION, WEED_BRAIN_DURATION_IN_TURNS);
    public StatusEffect c_foot_con = new StatusEffect("Club-Foot Concoction", StatusEffectType.FLAT_STAT_REDUCTION, dexterity, CLUB_FOOT_FLAT_DEXTERITY_REDUCTION, CLUB_FOOT_DURATION_IN_TURNS);
    public StatusEffect d_frailty = new StatusEffect("Draught of Frailty", StatusEffectType.FLAT_STAT_REDUCTION, defence, FRAILTY_FLAT_DEFENCE_REDUCTION, FRAILTY_DURATION_IN_TURNS);
    public StatusEffect p_dim_size = new StatusEffect("Potion of Diminutive Size", StatusEffectType.FLAT_STAT_REDUCTION, strength, DIMINUTIVE_SIZE_FLAT_STRENGTH_REDUCTION, DIMINUTIVE_SIZE_DURATION_IN_TURNS);

    /*      Positive        */

    // -- From Alchemy
    public StatusEffect discernment_e = new StatusEffect("Discernment Essence", StatusEffectType.FLAT_STAT_INCREASE, intelligence, DISCERNMENT_FLAT_INTELLIGENCE_INCREASE, DISCERNMENT_DURATION_IN_TURNS);
    public StatusEffect f_foot_elixir = new StatusEffect("Fleet-Foot Elixir", StatusEffectType.FLAT_STAT_INCREASE, dexterity, FLEET_FOOT_FLAT_DEXTERITY_INCREASE, FLEET_FOOT_DURATION_IN_TURNS);
    public StatusEffect p_thick_skin = new StatusEffect("Potion of Thick Skin", StatusEffectType.FLAT_STAT_INCREASE, defence, THICK_SKIN_FLAT_DEFENCE_INCREASE, THICK_SKIN_DURATION_IN_TURNS);
    public StatusEffect e_might = new StatusEffect("Elixir of Might", StatusEffectType.FLAT_STAT_INCREASE, strength, MIGHT_FLAT_STRENGTH_INCREASE, MIGHT_DURATION_IN_TURNS);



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

    // Special abilities, see Moment for when each one works best

    Ability lunging_stab = new Ability("Lunging Stab", dexterity, 4, true, false, AttackType.STAB, null)
            .special(Moment.OPPONENT_BUSY, LUNGING_STAB_LOWEST_FLAT_BONUS_DAMAGE, Recharge.turns(3));

    Ability pirouette_strike = new Ability("Pirouette Strike", dexterity, 6, true, false, AttackType.SLASH , null)
            .special(Moment.OPPONENT_GUARDING, PIROUETTE_STRIKE_LOWEST_FLAT_BONUS_DAMAGE, Recharge.turns(3))
            .with_trait(TacticalTrait.GETS_PAST_GUARD);

    Ability shield_bash = new Ability("Shield Bash", defence, 5, false, true,AttackType.SHIELD, stat_debuff(defence, SHIELD_BASH_FLAT_DEFENCE_REDUCTION, SHIELD_BASH_DURATION_IN_TURNS))
            .special(Moment.HEAVY_ATTACK_COMING, SHIELD_BASH_LOWEST_FLAT_BONUS_DAMAGE, Recharge.turns(4))
            .with_trait(TacticalTrait.STOPS_ATTACKS);

    Ability spinning_kick = new Ability("Spinning Kick", dexterity, 7, false, false, AttackType.NA, stat_debuff(defence, SPINNING_KICK_FLAT_DEFENCE_REDUCTION, SPINNING_KICK_DURATION_IN_TURNS))
            .special(Moment.OPPONENT_JUST_KICKED, SPINNING_KICK_LOWEST_FLAT_BONUS_DAMAGE, Recharge.next_fight());

    Ability maul = new Ability("Maul", strength, 5, true, false, AttackType.CRUSH, this.cripple)
            .special(Moment.OPPONENT_OFF_BALANCE, MAUL_LOWEST_FLAT_BONUS_DAMAGE, Recharge.next_fight());

    Ability haymaker = new Ability("Haymaker", strength, 6, true, false, AttackType.UNARMED, stat_debuff(defence, HAYMAKER_FLAT_DEFENCE_REDUCTION, HAYMAKER_DURATION_IN_TURNS))
            .special(Moment.OPPONENT_OFF_BALANCE, HAYMAKER_LOWEST_FLAT_BONUS_DAMAGE, Recharge.next_fight());

    Ability upward_slash = new Ability("Upward Slash", strength, 7, true, false, AttackType.SLASH, this.bleed)
            .special(Moment.OPPONENT_BADLY_WOUNDED, UPWARD_SLASH_LOWEST_FLAT_BONUS_DAMAGE, Recharge.new_rooms(2));

    Ability hermes_rush = new Ability("Hermes Rush", dexterity, 8, 6, true, false, AttackType.STAB, null, Alignment.GREEKS, null)
            .special(Moment.FIRST_MOVE, HERMES_RUSH_LOWEST_FLAT_BONUS_DAMAGE, Recharge.new_rooms(2));

    Ability smite = new Ability("Smite", strength, 7, 7, true, false, AttackType.CRUSH, this.smite_effect, Alignment.GOD, null)
            .special(Moment.USER_HURT, SMITE_LOWEST_FLAT_BONUS_DAMAGE, Recharge.new_rooms(3))
            .with_bonus_damage_at_other_times(SMITE_FLAT_BONUS_DAMAGE_AT_OTHER_TIMES)
            .with_trait(new StrongerWhenHurt(SMITE_HEALTH_PERCENT_PER_INCREASE, SMITE_HIGHEST_DAMAGE_PERCENT_INCREASE));

    Ability crossed_blades = new Ability("Crossed Blades", dexterity, DEXTERITY_TO_FIGHT_WELL_WITH_TWO_WEAPONS, true, false, AttackType.NA, null)
            .with_two_weapons()
            .special(Moment.QUICK_ATTACK_COMING, CROSSED_BLADES_LOWEST_FLAT_BONUS_DAMAGE, Recharge.turns(3))
            .with_trait(TacticalTrait.CATCHES_QUICK_ATTACKS);

    Ability akimbo_rush = new Ability("Akimbo Rush", dexterity, 7, false, false, AttackType.NA, null)
            .with_two_weapons()
            .special(Moment.OPPONENT_JUST_FAILED_TO_HIT, Recharge.next_fight())
            .with_trait(TacticalTrait.STRIKES_WITH_BOTH_WEAPONS);

    Ability combat_profile = new Ability("Combat Profile", intelligence, 6, false, false, AttackType.NA, null);
    // Not an attack, but a chance to see what the opponent is about to do. See Fight.study_enemy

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

    public boolean is_unarmed() { return equipped_weapon == fists; }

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
        return item == chest || item == head || item == equipped_weapon || item == getOff_hand();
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
        if (is_only_one_in_both_hands()) { off_hand = null; }
    }

    /**
     * Only next to another weapon. Anything already in the off-hand is put away
     */
    boolean can_hold_in_off_hand(Weapon weapon) {
        boolean is_another_weapon = weapon != equipped_weapon || weapon.getQuantity() > 1;
        return weapon.is_light() && !is_unarmed() && is_another_weapon && weapon != getOff_hand();
    }

    /**
     * Anybody can hold two weapons, but without the Dexterity for it every attack is likelier to miss
     */
    boolean is_clumsy_with_two_weapons() { return is_holding_two_weapons() && !is_dexterous_enough_for_two_weapons(); }

    boolean is_dexterous_enough_for_two_weapons() { return dexterity.getStat_level() >= DEXTERITY_TO_FIGHT_WELL_WITH_TWO_WEAPONS; }

    boolean is_holding_two_weapons() { return !is_unarmed() && getOff_hand() instanceof Weapon; }

    public void setLevel(int level) { this.level.setStat_level(level); }

    /**
     * Identical weapons are one stack, which can be in both hands. If only one is left, like after throwing the other, the
     * off-hand is empty
     */
    public Item getOff_hand() { return is_only_one_in_both_hands() ? null : off_hand; }

    private boolean is_only_one_in_both_hands() { return off_hand == equipped_weapon && equipped_weapon.getQuantity() < 2; }

    /**
     * Makes the character stronger by a number of levels, the same for the player and for enemies
     * Adds up to one level in calculate_level(), as the level itself counts too
     */
    protected void grow(int levels) {
        for (Stat stat : stats_that_grow()) { stat.increaseStatLevel(levels * STAT_PER_LEVEL); }
        maxHealth.increaseStatLevel(levels * HEALTH_PER_LEVEL);
        restore_to_full_health();
    }

    List<Stat> stats_that_grow() { return List.of(attack, defence, strength, initiative, intelligence, dexterity, faith); }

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

    boolean has(Boon boon) { return boons.contains(boon); }

    boolean has(Drawback drawback) { return drawbacks.contains(drawback); }

    Set<Boon> getBoons() { return Collections.unmodifiableSet(boons); }

    Set<Drawback> getDrawbacks() { return Collections.unmodifiableSet(drawbacks); }

    void receive(Boon boon) { boons.add(boon); }

    void receive(Drawback drawback) {
        boolean is_new = drawbacks.add(drawback);
        if (is_new && drawback == Drawback.FRAIL) { wither(); }
    }

    private void wither() {
        maxHealth.decreaseStatLevel(percent_of_max_health(Drawback.FRAIL_MAX_HEALTH_REDUCTION_PERCENT));
        if (has_more_than_full_health()) { restore_to_full_health(); }
    }

    int damage_from_fire(int usual_damage) {
        if (has(Boon.FIREPROOF)) { return 0; }
        return has(Drawback.BURNS_EASILY) ? usual_damage * Drawback.BURNS_EASILY_FIRE_DAMAGE_MULTIPLIER : usual_damage;
    }

    /**
     * How much this much healing does for them. Always at least 1, unless there was none
     */
    int healing_received(int amount) {
        if (!has(Drawback.SLOW_TO_HEAL) || amount <= 0) { return amount; }
        return Math.max(1, (int) (amount * Drawback.SLOW_TO_HEAL_FRACTION_OF_HEALING));
    }

    /**
     * Always at least 1
     */
    int percent_of_max_health(int percent) {
        return Math.max(1, (int) Math.round(maxHealth.getStat_level() * percent / 100.0));
    }

    /**
     * Their name in a message, coloured so it's easy to see who does something to whom
     */
    public String shown_name() {
        return StyleHelper.style(getName(), this instanceof Player ? StyleHelper.GREEN : StyleHelper.RED);
    }

    public void loseHealth(int amount) { loseHealth(amount, Message.RESULT::show); }

    /**
     * @param tell - how to tell the player, if it kills them
     */
    void loseHealth(int amount, Consumer<String> tell) {
        health.decreaseStatLevel(amount);
        if (has_no_health_left()) { kill_character(tell); }
    }

    private boolean has_no_health_left() { return health.getStat_level() <= 0; }

    private void kill_character(Consumer<String> tell) {
        health.setStat_level(0);
        died = true;
        tell.accept(shown_name() + StyleHelper.style(" has died!", StyleHelper.BOLD));
    }

    /**
     * Some status effects take health each turn, which can kill
     */
    void die_if_out_of_health(Consumer<String> tell) {
        if (has_no_health_left() && !hasDied()) {
            kill_character(tell);
            Darklighter.event_log.record(getName() + " died of their wounds");
        }
    }

    public Armour getChestArmour() {
        return chest;
    }

    public Armour getHeadArmour() {
        return head;
    }

    public void gainHealth(int amount) {
        health.increaseStatLevel(healing_received(amount));
        if (has_more_than_full_health()) { restore_to_full_health(); }
    }

    private boolean has_more_than_full_health() { return health.getStat_level() > maxHealth.getStat_level(); }

    private void restore_to_full_health() { health.setStat_level(maxHealth.getStat_level()); }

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
            feel_effects_of(formula, Message.RESULT::show);
            inventory.replace_with(formula.getContainer(), formula);
        }
    }

    /**
     * Potions do the same to whoever they touch, whether they drink it or are hit by it
     * @param tell - how to tell the player what happens
     */
    private void feel_effects_of(Formula potion, Consumer<String> tell) {
        StatusEffect effect = get_effect_from_alchemy(potion);
        if (effect != null) {
            add_status_effect(effect, tell);
        } else if ("health".equals(potion.getStat_affected())) {            // Health potions heal straight away
            gainHealth(potion.getAmount_affected());
            tell.accept(shown_name() + " healed for " + healing_received(potion.getAmount_affected()) + " hp!");
        }
    }

    /**
     * What something thrown does to whoever it hits, besides knocking them off balance. It's the same from any distance
     * @param tell - how to tell the player what happens
     */
    void get_hit_by(Item thrown, Character thrower, Consumer<String> tell) {
        if (thrown.is_oil()) {
            get_splashed_with_oil(tell);
        } else if (thrown.shatters()) {
            get_splashed_with_potion((Formula) thrown, thrower, tell);
        }
        if (thrown.alight) { catch_fire_from(thrower, tell); }
    }

    private void get_splashed_with_oil(Consumer<String> tell) {
        tell.accept("The flask shatters, and covers " + shown_name() + " in oil!");
        cover_in_oil();
        if (is_on_fire()) { tell.accept("The flames on them flare up!"); }
    }

    private void get_splashed_with_potion(Formula potion, Character thrower, Consumer<String> tell) {
        tell.accept(potion.shown_name() + " shatters, and splashes all over " + shown_name() + "!");
        Darklighter.event_log.record(thrower.getName() + " threw " + potion.getName() + " at " + getName());
        feel_effects_of(potion, tell);
    }

    private void catch_fire_from(Character thrower, Consumer<String> tell) {
        set_on_fire();
        tell.accept(shown_name() + " catches fire!");
        Darklighter.event_log.record(thrower.getName() + " set " + getName() + " on fire");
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
    public void add_status_effect(StatusEffect statusEffect) { add_status_effect(statusEffect, Message.RESULT::show); }

    private void add_status_effect(StatusEffect statusEffect, Consumer<String> tell) {
        if (is_poison(statusEffect) && has(Boon.POISON_PROOF)) {
            tell.accept(statusEffect.getName() + " does nothing to " + shown_name() + ".");
            return;
        }

        boolean already_affected = active_status_effects.put(statusEffect, statusEffect.getDuration_in_turns()) != null;
        if (already_affected) {
            tell.accept(shown_name() + "'s " + statusEffect.getName() + " will last longer.");
            return;
        }

        if (statusEffect.getType() == StatusEffectType.FLAT_STAT_INCREASE) {
            process_static_status_effects(statusEffect);
            tell.accept(shown_name() + " has increased their "+ statusEffect.getStat_affected().getName() + " by "
                    + statusEffect.getAmount()
                    + " points due to " +StyleHelper.PURPLE + statusEffect.getName() +StyleHelper.RESET + "."
            );
        } else if (statusEffect.getType() == StatusEffectType.FLAT_STAT_REDUCTION) {
            process_static_status_effects(statusEffect);
            tell.accept(shown_name() + " has had their "+ statusEffect.getStat_affected().getName() + " reduced by "
                    + statusEffect.getAmount()
                    + " points due to " +StyleHelper.RED + statusEffect.getName() +StyleHelper.RESET + "."
            );
        }
    }

    /**
     * Decreases all active status effects values by 1
     * If value == 0, remove the status effects
     *
     * This is called every round of a fight, and every turn outside of one
     */
    public void decrease_active_status_effects() { decrease_active_status_effects(Message.WORLD::show); }

    void decrease_active_status_effects(Consumer<String> tell) {
        if (!active_status_effects.isEmpty()) {
            // Loop over a copy, since expired effects are removed as we go
            for (Map.Entry<StatusEffect, Integer> set : new ArrayList<>(active_status_effects.entrySet())) {
                process_status_effects(set.getKey(), tell);                                    // Process the status effect, unless it's static
                set.setValue(set.getValue() - 1);                                        // Reduce the num of turns by 1
                if (set.getValue() == 0) {                                               // If the num of turns = 0, remove status effect
                    if (set.getKey().getType() == StatusEffectType.FLAT_STAT_REDUCTION
                     || set.getKey().getType() == StatusEffectType.FLAT_STAT_INCREASE) {        // Process static status effects
                        reset_stat_static_effect(set.getKey());                          // Reset affected stat
                    }
                    tell.accept(shown_name() + "'s " + StyleHelper.style(set.getKey().getName(), StyleHelper.RED) + " has expired.");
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
        change_affected_stat(statusEffect, statusEffect.getType() != StatusEffectType.FLAT_STAT_REDUCTION);
    }

    /**
     * After STATIC StatusEffect expires, do the opposite to reset the stat to the original value
     */
    public void reset_stat_static_effect(StatusEffect statusEffect) {
        change_affected_stat(statusEffect, statusEffect.getType() == StatusEffectType.FLAT_STAT_REDUCTION);
    }

    private void change_affected_stat(StatusEffect statusEffect, boolean increase) {
        for (Stat s: this.stats) {
            if (s.getName().equalsIgnoreCase(statusEffect.getStat_affected().getName())) {
                if (increase) {
                    s.increaseStatLevel(statusEffect.getAmount());
                } else {
                    s.decreaseStatLevel(statusEffect.getAmount());
                }
            }
        }
    }

    /**
     * Processes each status effect << Called by decrease_active_status_effects() every turn
     *
     * @param statusEffect
     */
    public void process_status_effects(StatusEffect statusEffect) { process_status_effects(statusEffect, Message.WORLD::show); }

    private void process_status_effects(StatusEffect statusEffect, Consumer<String> tell) {
        for (Stat s: this.stats) {
            if (s.getName().
                    equalsIgnoreCase(statusEffect.getStat_affected()
                            .getName())) {

                if (statusEffect.getType() == StatusEffectType.FLAT_DAMAGE_PER_TURN) {
                    s.decreaseStatLevel(statusEffect.getAmount());
                    tell.accept(shown_name() + " takes "
                            + StyleHelper.damage(statusEffect.getAmount())
                            + " damage due to " + statusEffect.getName() + "."
                    );

                } else if (statusEffect.getType() == StatusEffectType.PERCENT_OF_MAX_HEALTH_PER_TURN) {
                    suffer_from_poison(statusEffect, tell);

                } else if (statusEffect.getType() == StatusEffectType.FLAT_GAIN_PER_TURN) {
                    s.increaseStatLevel(statusEffect.getAmount());
                    tell.accept(shown_name() + " increases " + statusEffect.getStat_affected().getName() + " by "
                            + statusEffect.getAmount()
                            + " due to " + statusEffect.getName() +"."
                    );
                }

            }
        }
    }

    private void suffer_from_poison(StatusEffect poison, Consumer<String> tell) {
        int damage = poison_damage_per_turn(poison);
        int eased_damage = eased_by_faith(damage);
        boolean eased = eased_damage < damage && d1.happens(Gamble.FAITH_EASES_POISON, faith_eases_poison_chance());
        if (eased) { damage = eased_damage; }

        health.decreaseStatLevel(damage);
        tell.accept(shown_name() + " takes " + StyleHelper.damage(damage) + " damage due to " + poison.getName()
                + (eased ? ", eased by their faith." : "."));
    }

    private static boolean is_poison(StatusEffect effect) { return effect.getType() == StatusEffectType.PERCENT_OF_MAX_HEALTH_PER_TURN; }

    /**
     * A share of their full health, so poison is as dangerous to the strong as to the weak. Always at least 1
     */
    int poison_damage_per_turn(StatusEffect poison) {
        return percent_of_max_health(poison.getAmount());
    }

    /**
     * Takes at least 1 off the damage, but always leaves at least 1
     */
    private static int eased_by_faith(int damage) {
        int amount_eased = Math.max(1, (int) Math.round(damage * FRACTION_OF_POISON_DAMAGE_EASED_BY_FAITH));
        return Math.max(1, damage - amount_eased);
    }

    double faith_eases_poison_chance() {
        if (is_faith_disabled()) { return 0; }
        return Math.min(HIGHEST_CHANCE_TO_EASE_POISON, faith.getStat_level() * CHANCE_TO_EASE_POISON_PER_FAITH_POINT);
    }

    /**
     * Creates custom StatusEffect for stat debuff
     * Stat is reduced to [amount] for [num_turns] turns
     * @param amount
     * @param num_turns
     * @return StatusEffect
     */
    public StatusEffect stat_debuff(Stat stat, int amount, int num_turns) {
        return new StatusEffect(stat.getName() + " Debuff", StatusEffectType.FLAT_STAT_REDUCTION, stat, amount, num_turns);
    }

    /**
     * Creates custom StatusEffect for stat debuff
     * Stat is increased to [amount] for [num_turns] turns
     * @param amount
     * @param num_turns
     * @return StatusEffect
     */
    public StatusEffect stat_buff(Stat stat, int amount, int num_turns) {
        return new StatusEffect(stat.getName() + " Buff", StatusEffectType.FLAT_STAT_INCREASE, stat, amount, num_turns);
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
        crossed_blades.setDescription("Catch their weapon between both of yours, and cut back.");
        akimbo_rush.setDescription("Rush in with a weapon in each hand, before they can recover.");
        shield_bash.setDescription("Thrust your shield into your opponent, dazing them momentarily.");
        combat_profile.setDescription("Study your foe, and try to tell a feint from a real strike.");
        spinning_kick.setDescription("Unleash an impressive spinning kick, knocking your opponent back.");
        haymaker.setDescription("Throw a hook at your opponent's head, stunning them for a short time.");
        smite.setDescription("Crush your enemy and paralyze their faith. The closer you are to death, the harder it hits.");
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
        abilities.put(crossed_blades, false);
        abilities.put(akimbo_rush, false);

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
     * The standard attack is always first, then anything else that never runs out, then the special abilities that are ready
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
            if (is_ready(ability)) {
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

    /**
     * The abilities this character is skilled enough for with what they have equipped, used or not
     */
    List<Ability> special_abilities() { return special_abilities_with(equipped_weapon); }

    /**
     * The ones they could use if they held this weapon
     */
    List<Ability> special_abilities_with(Weapon weapon) {
        return abilities.keySet().stream()
                .filter(ability -> ability.is_special() && meet_ability_req(ability, weapon))
                .sorted(Comparator.comparing(Ability::getStat_requirement).thenComparing(Ability::getName))
                .toList();
    }

    boolean is_ready(Ability ability) { return !recharging_abilities.containsKey(ability); }

    /**
     * i.e. "in 2 turns", for a special ability that has been used
     */
    String when_ready(Ability ability) { return ability.getRecharge().when_ready(recharging_abilities.get(ability)); }

    /**
     * Special abilities take time to come back, whether they hit or miss
     */
    public void use_up(Ability ability) {
        if (ability.is_special()) { recharging_abilities.put(ability, ability.getRecharge().amount()); }
    }

    /**
     * Except for the ones with a cooldown in new rooms, which only come back by exploring
     */
    public void recover_abilities_for_new_fight() {
        recharging_abilities.keySet().removeIf(ability -> ability.getRecharge().comes_back_every_fight());
    }

    void make_every_ability_ready() { recharging_abilities.clear(); }

    void recharge_abilities_after_turn() { recharge_abilities(Recharge.Unit.TURN); }

    void recharge_abilities_in_new_room() { recharge_abilities(Recharge.Unit.NEW_ROOM); }

    private void recharge_abilities(Recharge.Unit unit) {
        recharging_abilities.replaceAll((ability, left) -> ability.getRecharge().unit() == unit ? left - 1 : left);
        recharging_abilities.values().removeIf(left -> left <= 0);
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
                    + (set.getValue() == standard_attack() ? " (standard attack)"
                    : set.getValue().is_special() ? "" : " (weak, but never runs out)"));
        }
        for (Ability ability : special_abilities()) {
            if (!is_ready(ability)) {
                System.out.println(StyleHelper.style("    [-] " + ability.getName() + " (ready " + when_ready(ability) + ")", StyleHelper.ITALIC));
            }
        }
    }

    /**
     * Finds the given Ability Stat in Character's stats and checks if Character meet's the requirement to use it
     * @param ability - Ability to check
     * @param character - Character
     * @return true/false
     */
    public boolean meet_ability_req(Ability ability, Weapon weapon) {
        if (!has_faith_for(ability)) { return false; }
        if (ability.needs_two_weapons() && !is_holding_two_weapons()) { return false; }
        for (Stat s: stats) {
            if (s.equals(ability.getStat())) {

                // Does character stat level match?
                if (s.getStat_level() >= ability.getStat_requirement())     {

                    // Is the attack_type an attack?
                    if (ability.getWeapon_type() != AttackType.NA)     {

                        // Does the weapon attack style match?
                        if (weapon.getAttack_style() == ability.getWeapon_type()) {
                                return true;

                        // If Shield ATTACK ability, do they have a shield?
                        } else if (ability.isShield() && off_hand instanceof Shield) {
                            return true;
                        } else  {
                            return false;
                        }

                        // Otherwise only Shield DEFENCE abilities need anything equipped
                    } else {
                        return !ability.isShield() || off_hand instanceof Shield;
                    }
                }
            }
        }
        return false;
    }

    private boolean has_faith_for(Ability ability) {
        if (ability.getFaith_requirement() == 0) { return true; }
        return !is_faith_disabled() && faith.getStat_level() >= ability.getFaith_requirement();
    }

    /**
     * After being smitten
     */
    boolean is_faith_disabled() {
        return getActive_status_effects().keySet().stream()
                .anyMatch(effect -> effect.getType() == StatusEffectType.DISABLE && effect.getStat_affected().getName().equals(faith.getName()));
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
        if (statusEffect.getType().equals(StatusEffectType.FLAT_STAT_REDUCTION) || statusEffect.getType().equals(StatusEffectType.FLAT_DAMAGE_PER_TURN)
                || statusEffect.getType().equals(StatusEffectType.PERCENT_OF_MAX_HEALTH_PER_TURN)) {
            Message.RESULT.show(attacker.shown_name()
                    +" inflicts "
                    + statusEffect.getName()
                    + " on "
                    + defender.shown_name()
                    +" for "
                    + statusEffect.getDuration_in_turns()
                    + " turns.");
            defender.add_status_effect(statusEffect);
        } else if (statusEffect.getType().equals(StatusEffectType.FLAT_STAT_INCREASE) || statusEffect.getType().equals(StatusEffectType.FLAT_GAIN_PER_TURN)) {
            Message.RESULT.show(attacker.shown_name()
                    + " increases their "
                    + statusEffect.getStat_affected().getName()
                    + " for "
                    + statusEffect.getDuration_in_turns()
                    + " turns.");
            attacker.add_status_effect(statusEffect);
        } else if (statusEffect.getType() == StatusEffectType.DISABLE) {
            Message.RESULT.show(defender.shown_name() + " can't call on their " + statusEffect.getStat_affected().getName().toLowerCase()
                    + " for " + statusEffect.getDuration_in_turns() + " turns.");
            defender.add_status_effect(statusEffect);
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
        attack(defender, attack_type, power, ignores_defence, false);
    }

    /**
     * @param at_best_moment - for the ability, see Moment
     */
    void attack(Character defender, Ability attack_type, double power, boolean ignores_defence, boolean at_best_moment) {
        use_up(attack_type);
        Message.action_by(this).show(shown_name() + attack_text(attack_type, this, defender));
        strike_with(equipped_weapon, defender, attack_type, power, ignores_defence, at_best_moment);
    }

    /**
     * The second strike of an attack that uses both weapons
     */
    void follow_up_with_off_hand(Character defender, Ability attack_type, double power, boolean ignores_defence) {
        Weapon weapon = (Weapon) off_hand;
        boolean at_best_moment = false;                         // Only the first strike does any bonus damage
        Message.action_by(this).show(shown_name() + " follows up with their " + weapon.shown_name() + "!");
        strike_with(weapon, defender, attack_type, power, ignores_defence, at_best_moment);
    }

    /**
     * Nothing takes away from this, except for a guard
     */
    void do_extra_damage_for_hitting_with_both_weapons(Character defender, double power) {
        int damage = AKIMBO_RUSH_EXTRA_DAMAGE_PER_WEAPON.roll(d1) + AKIMBO_RUSH_EXTRA_DAMAGE_PER_WEAPON.roll(d1);
        Message.action_by(this).show("Both weapons find their mark!");
        deal_damage(this, defender, (int) (damage * power), "both weapons");
    }

    private void strike_with(Weapon weapon, Character defender, Ability attack_type, double power, boolean ignores_defence, boolean at_best_moment) {
        Character attacker = this;
        StatusEffect statusEffect = null;

        int damage = (attack_type.rolls_weapon_damage() ? weapon.roll_damage() : attack_type.getOwn_damage().roll(d1))
                + attacker.strength_modifier()
                - (ignores_defence ? 0 : roll_defence(defender, attack_type));

        if (damage > 0) {
            damage += roll_bonus_damage(attack_type, at_best_moment) + roll_extra_damage_from_traits(attack_type, at_best_moment);

            if (at_best_moment && attack_type.has_status_effect() && d1.happens(Gamble.STATUS_EFFECT, STATUS_EFFECT_CHANCE)) {
                statusEffect = attack_type.getStatusEffect();
            }
        }

        damage = (int) (damage * power);

        // If armour is present and has > 0 durability, block some damage
        if (damage > 0) {
            damage = return_damage_after_armour_defense(damage, defender);
        }

        deal_damage(attacker, defender, damage, attack_type.what_it_hits_with(weapon.shown_name()));
        if (defender.hasDied()) {
            return;                         // Nothing else can affect them, so a weapon keeps its coating too
        }
        if (statusEffect != null) {         // Process statusEffects, if attack rolled for it
            attack_status_effects_processing(statusEffect, attacker, defender);
        }

        // If weapon has Formula applied, apply it to defender and remove it from the Weapon
        Formula formula = attack_type.rolls_weapon_damage() ? weapon.getCurrent_effect() : null;
        if (formula != null) {
            StatusEffect formula_effect = get_effect_from_alchemy(formula);
            if (formula_effect != null) {                   // Weapon oils only affect damage
                attack_status_effects_processing(formula_effect, attacker, defender);
            }
            Message.RESULT.show(attacker.shown_name() + " applies " + formula.shown_name() + " to " + defender.shown_name() + "!");
            weapon.remove_current_effect(); // Remove formula from Weapon once used
        }
    }

    /**
     * Attacks without a weapon are hard to defend against, so only half of the roll counts. Otherwise most would do nothing
     */
    private static int roll_defence(Character defender, Ability attack) {
        int roll = defender.roll_stat(defender.getDefence().getStat_level() / 2);
        return attack.rolls_weapon_damage() ? roll : roll / 2;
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
            case "Crossed Blades":   return " crosses their blades, and cuts back at " + target + "!";
            case "Akimbo Rush":      return " rushes at " + target + " with a weapon in each hand!";
            case "Hermes Rush":      return " darts forward with godly might and thrusts their " + weapon + " into " + target + "!";
            default: throw new IllegalArgumentException("No attack text for " + ability.getName());
        }
    }

    /**
     * Special abilities do a lot more damage at their best moment. The rest of the time, most are the same as any other attack
     */
    private int roll_bonus_damage(Ability ability, boolean at_best_moment) {
        if (!ability.is_special() || !at_best_moment) { return ability.getFlat_bonus_damage_at_other_times(); }
        return d1.manualDiceRollBetween(ability.lowest_bonus_damage(), ability.highest_bonus_damage());
    }

    /**
     * Raises the most that the ability can do, but not the least
     */
    private int roll_extra_damage_from_traits(Ability ability, boolean at_best_moment) {
        int most_extra_damage = highest_damage_with_traits(ability, at_best_moment) - highest_damage_without_traits(ability, at_best_moment);
        return d1.manualDiceRollBetween(0, most_extra_damage);
    }

    /**
     * Before the defender's defence and armour
     */
    int highest_damage_with_traits(Ability ability, boolean at_best_moment) {
        return highest_damage_without_traits(ability, at_best_moment) * (100 + ability.highest_damage_percent_increase(this)) / 100;
    }

    private int highest_damage_without_traits(Ability ability, boolean at_best_moment) {
        DamageDice damage = ability.rolls_weapon_damage() ? equipped_weapon.getDamage() : ability.getOwn_damage();
        int highest_bonus = at_best_moment ? ability.highest_bonus_damage() : ability.getFlat_bonus_damage_at_other_times();
        return damage.highest() + strength_modifier() + highest_bonus;
    }

    boolean is_hurt() { return has_less_than_percent_of_health(Moment.HURT_BELOW_PERCENT); }

    boolean has_less_than_percent_of_health(int percent) { return health.getStat_level() * 100 < maxHealth.getStat_level() * percent; }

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
