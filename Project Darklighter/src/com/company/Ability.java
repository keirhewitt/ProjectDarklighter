package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * Abilities will be available to the player if they meet the stat requirement
 */
public class Ability implements java.io.Serializable {

    private Stat stat;                              // What Stat the Ability requires to use
    private int stat_requirement;                   // The above Stat requirement level to use Ability
    private int faith_requirement = 0;              // If faith based, faith level requirement to use Ability
    private String name;                            // Name of Ability
    private String description;                     // Description
    private AttackType weapon_type;                 // What kind of Weapon you need equipped to use Ability
    private boolean weapon;                         // If the Ability requires a Weapon
    private boolean shield;                         // If the Ability requires a Shield
    private boolean two_weapons = false;            // If it needs a weapon in each hand
    private Alignment god;                          // If faith based, what Alignment do you need
    private Scripture scripture;                    // If faith based, what Scripture do you need
    private StatusEffect statusEffect;              // If attack has chance to inflict status effect
    private DamageDice own_damage;                  // Rolled instead of the weapon's, or null if it uses the weapon

    // Only for special abilities
    static final int STAT_POINTS_PER_FLAT_BONUS_DAMAGE = 3;                 // To raise the highest bonus by 1
    private Moment best_moment;                     // Null for standard attacks and kicks
    private boolean has_bonus_damage = false;       // Otherwise its traits are what make it worth using
    private int lowest_flat_bonus_damage;           // At that moment
    private int flat_bonus_damage_at_other_times = 0;
    private final List<AbilityTrait> traits = new ArrayList<>();
    private Recharge recharge;

    /**
     * Constructor for regular combat abilities
     * @param name
     * @param stat
     * @param stat_requirement
     * @param weapon
     * @param shield
     * @param weapon_type
     * @param statusEffect
     */
    public Ability(String name, Stat stat, int stat_requirement,
                   boolean weapon, boolean shield, AttackType weapon_type, StatusEffect statusEffect) {
        this.weapon=weapon;
        this.shield=shield;
        this.name=name;
        this.stat=stat;
        this.stat_requirement=stat_requirement;
        this.weapon_type=weapon_type;
        this.statusEffect=statusEffect;
    }

    /**
     * Constructor for faith based combat abilities
     * @param name
     * @param stat
     * @param stat_requirement
     * @param weapon
     * @param shield
     * @param weapon_type
     * @param god
     * @param scripture
     */
    public Ability(String name, Stat stat, int stat_requirement, int faith_requirement,
                   boolean weapon, boolean shield, AttackType weapon_type, StatusEffect statusEffect,
                   Alignment god, Scripture scripture) {
        this.weapon=weapon;
        this.shield=shield;
        this.name=name;
        this.stat=stat;
        this.faith_requirement=faith_requirement;
        this.stat_requirement=stat_requirement;
        this.weapon_type=weapon_type;
        this.statusEffect=statusEffect;
        this.god=god;
        this.scripture=scripture;
    }

    /**
     * Constructor for attacks that don't use the weapon, so they do the same damage whatever is equipped
     */
    public Ability(String name, Stat stat, int stat_requirement, DamageDice own_damage) {
        this(name, stat, stat_requirement, false, false, AttackType.NA, null);
        this.own_damage = own_damage;
    }

    /**
     * Makes this a special ability, which works best at one moment and takes time to come back
     * @param lowest_flat_bonus_damage - at that moment. The highest depends on the stat it needs
     */
    Ability special(Moment best_moment, int lowest_flat_bonus_damage, Recharge recharge) {
        this.has_bonus_damage = true;
        this.lowest_flat_bonus_damage = lowest_flat_bonus_damage;
        return special(best_moment, recharge);
    }

    /**
     * Without any bonus damage, so give it a trait that makes it worth using at that moment
     */
    Ability special(Moment best_moment, Recharge recharge) {
        this.best_moment = best_moment;
        this.recharge = recharge;
        return this;
    }

    Ability with_two_weapons() {
        this.two_weapons = true;
        return this;
    }

    boolean needs_two_weapons() { return two_weapons; }

    public boolean is_special() { return best_moment != null; }

    Moment getBest_moment() { return best_moment; }

    /**
     * To show to the player, like "the enemy is off balance"
     */
    String best_time_to_use() { return best_moment.description; }

    Ability with_trait(AbilityTrait trait) {
        traits.add(trait);
        return this;
    }

    boolean has_trait(AbilityTrait trait) { return traits.contains(trait); }

    List<AbilityTrait> getTraits() { return traits; }

    int highest_damage_percent_increase(Character user) {
        return traits.stream().mapToInt(trait -> trait.highest_damage_percent_increase(user)).sum();
    }

    /**
     * Otherwise it's the same as a standard attack when it isn't its best moment
     */
    Ability with_bonus_damage_at_other_times(int flat_bonus_damage) {
        this.flat_bonus_damage_at_other_times = flat_bonus_damage;
        return this;
    }

    boolean has_bonus_damage_at_other_times() { return flat_bonus_damage_at_other_times > 0; }

    int getFlat_bonus_damage_at_other_times() { return flat_bonus_damage_at_other_times; }

    Recharge getRecharge() { return recharge; }

    int lowest_bonus_damage() { return lowest_flat_bonus_damage; }

    int highest_bonus_damage() {
        return has_bonus_damage ? lowest_flat_bonus_damage + stat.getStat_level() / STAT_POINTS_PER_FLAT_BONUS_DAMAGE : 0;
    }

    boolean has_bonus_damage() { return has_bonus_damage; }

    public int getFaith_requirement() { return faith_requirement; }

    public boolean has_status_effect() { return statusEffect != null; }

    public StatusEffect getStatusEffect() { return statusEffect; }

    /**
     * Some attacks that don't strike with the weapon still do its damage, like a spinning kick
     */
    public boolean rolls_weapon_damage() { return own_damage == null; }

    /**
     * @return - the weapon's name, or the attack's if the weapon isn't what hits them, like "a spinning kick"
     */
    public String what_it_hits_with(String weapon_name) {
        return strikes_with_weapon() ? weapon_name : a_or_an(name) + " " + name.toLowerCase();
    }

    private static String a_or_an(String name) { return "AEIOU".indexOf(name.charAt(0)) >= 0 ? "an" : "a"; }

    private boolean strikes_with_weapon() { return weapon; }

    public DamageDice getOwn_damage() { return own_damage; }

    public int getStat_requirement() {
        return stat_requirement;
    }

    public Stat getStat() {
        return stat;
    }

    public boolean isShield() {
        return shield;
    }

    public String getDescription() {
        return description;
    }

    public String getName() {
        return name;
    }

    public AttackType getWeapon_type() {
        return weapon_type;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

