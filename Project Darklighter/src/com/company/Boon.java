package com.company;

/**
 * Something good that lasts for the rest of the run
 */
enum Boon {

    FIREPROOF("No fire will ever harm you.", "can't be hurt by fire"),
    POISON_PROOF("No poison will ever take hold in you.", "can't be poisoned"),
    BLOODTHIRST("Every death will feed you.", "heals whenever they kill"),
    STEADY_HAND("Your hand will never shake.", "misses less often");

    static final int BLOODTHIRST_HEALING_PERCENT_OF_MAX_HEALTH_PER_KILL = 20;
    static final double STEADY_HAND_FLAT_MISS_CHANCE_REDUCTION = 0.08;

    final String promise;           // What the altar says
    final String effect;            // Follows the player's name

    Boon(String promise, String effect) {
        this.promise = promise;
        this.effect = effect;
    }
}
