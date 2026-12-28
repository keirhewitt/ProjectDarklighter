package com.company;

/**
 * Characters will have HashMap's of Debuffs <Debuff, Integer> => Debuff, Num of turns affected
 * These HashMaps will be called every combat loop and the Num of turns affected will be reduced each time
 */
public class StatusEffect implements java.io.Serializable {

    private String name;
    private Stat stat_affected;
    private int amount;      // What this means depends on the type, see StatusEffectType
    private int duration_in_turns;
    private StatusEffectType type;

    public StatusEffect(String name, StatusEffectType type, Stat stat_affected, int amount, int duration_in_turns) {
        this.name=name;
        this.type=type;
        this.stat_affected=stat_affected;
        this.amount=amount;
        this.duration_in_turns=duration_in_turns;
    }

    public int getDuration_in_turns() {
        return duration_in_turns;
    }

    public Stat getStat_affected() {
        return stat_affected;
    }

    public String getName() {
        return name;
    }

    public int getAmount() {
        return amount;
    }

    public StatusEffectType getType() {
        return type;
    }
}
