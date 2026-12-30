package com.company;

import java.util.List;

/**
 * These change what happens in a round of a fight, instead of how much damage is done. See Fight for how each one works
 */
enum TacticalTrait implements AbilityTrait {
    GETS_PAST_GUARD("It also has a " + Math.round(Fight.SPIN_PAST_GUARD_CHANCE * 100) + "% chance to get past their guard"),
    STOPS_ATTACKS("If it hits, it stops any attack the enemy was about to make. Stopping a heavy one knocks them off balance too"),
    CATCHES_QUICK_ATTACKS("If it hits, it catches the attack before it reaches you. If the enemy was only feinting, you are left off balance"),
    STRIKES_WITH_BOTH_WEAPONS("Then you strike with both weapons, and each can hit or miss. If both hit, roll an extra "
            + Character.AKIMBO_RUSH_EXTRA_DAMAGE_PER_WEAPON.as_dice() + " damage for each weapon");

    private final String explanation;

    TacticalTrait(String explanation) { this.explanation = explanation; }

    @Override
    public List<String> explain(Character user, Ability ability) { return List.of(explanation); }
}
