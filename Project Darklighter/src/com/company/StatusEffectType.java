package com.company;

/**
 * What a status effect's amount means
 */
public enum StatusEffectType {

    FLAT_DAMAGE_PER_TURN,               // Loses this much health every turn
    PERCENT_OF_MAX_HEALTH_PER_TURN,     // Loses this percentage of their full health every turn, like poison
    FLAT_GAIN_PER_TURN,                 // The stat goes up by this much every turn
    FLAT_STAT_REDUCTION,                // The stat goes down by this much once, and is put back when the effect ends
    FLAT_STAT_INCREASE,                 // The stat goes up by this much once, and is put back when the effect ends
    DISABLE;                            // Something the character can do is disabled until the effect ends
}
