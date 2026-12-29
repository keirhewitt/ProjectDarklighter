package com.company;

/**
 * Something bad that lasts for the rest of the run
 */
enum Drawback {

    SLOW_TO_HEAL("your wounds will be slow to close.", "only gets half as much from healing"),
    FRAIL("your body will wither.", "has less health"),
    BURNS_EASILY("every flame will hunger for you.", "takes twice as much damage from fire"),
    EASY_TO_HIT("your enemies will always know where to strike.", "is easier to hit");

    static final double SLOW_TO_HEAL_FRACTION_OF_HEALING = 0.5;
    static final int FRAIL_MAX_HEALTH_REDUCTION_PERCENT = 20;
    static final int BURNS_EASILY_FIRE_DAMAGE_MULTIPLIER = 2;
    static final double EASY_TO_HIT_FLAT_MISS_CHANCE_REDUCTION = 0.08;

    final String price;             // What the altar says, after "But"
    final String effect;            // Follows the player's name

    Drawback(String price, String effect) {
        this.price = price;
        this.effect = effect;
    }
}
