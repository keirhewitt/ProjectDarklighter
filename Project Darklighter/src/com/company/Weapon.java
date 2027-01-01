package com.company;


/**
 * Weapon derives from base class Item
 *
 * Specialized properties :
 *   - Damage (the dice it rolls)
 *   - Attack Style
 *   - Applied Formula
 */
public class Weapon extends Item implements java.io.Serializable{

    static final double LIGHT_WEAPON_HIGHEST_WEIGHT = 1.8;          // Light enough to hold in the off-hand

    private Dice d1 = new Dice();

    private final DamageDice damage;        // Without any formula applied
    private AttackType attack_style;        // Slash,crush,stab etc...
    private Formula current_effect;         // Any formula applied to the weapon

    public Weapon(String name,
                  String description,
                  AttackType attack_style,
                  double weight,
                  DamageDice damage,
                  ItemType[] itemTypes) {
        super(name, false, itemTypes);
        super.setDescription(description);
        super.setWeight(weight);
        super.setType("Weapon");
        this.damage=damage;
        this.attack_style=attack_style;
        super.setValue(calculate_weapon_value());
        current_effect = null;
    }

    public Weapon(Weapon other) {
        this(
            other.getName(),
            other.getDescription(),
            other.attack_style,
            other.getWeight(),
            other.damage,
            other.getItemType()
        );
    }

    @Override
    protected String colour() { return StyleHelper.LIGHT_BLUE; }

    public int roll_damage() { return getDamage().roll(d1); }

    /**
     * Includes the extra damage from any formula applied to it
     */
    public DamageDice getDamage() {
        boolean adds_damage = current_effect != null && "+".equals(current_effect.getOperator());
        return adds_damage ? damage.plus((int) current_effect.getItem_mod()) : damage;
    }

    boolean is_light() { return getWeight() <= LIGHT_WEAPON_HIGHEST_WEIGHT; }

    public AttackType getAttack_style() { return attack_style; }

    public int calculate_weapon_value () {
        return 3 * (damage.highest() + (int)(damage.highest()*1.2));
    }

    /**
     * Applies a formula, which lasts until the next hit
     * @param f
     */
    public void add_effect(Formula f) {
        this.current_effect=f;
        this.set_contains_formula();
    }

    public Formula getCurrent_effect() {
        return current_effect;
    }

    public void remove_current_effect() {
        this.current_effect=null;
        this.remove_formula();
    }

}
