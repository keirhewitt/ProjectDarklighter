package com.company;

import com.company.Fight.EnemyMove;

/**
 * Things the player can see about an enemy, which change how it likes to fight
 *
 * The player needs to be clever and lucky to recognise a race or size, see Fight.recognise_enemy
 * The game never says what they do, so players have to work it out by fighting. They are the same in every run, so
 * what a player has learned stays true. Every enemy has a race and a size, and its weapon and armour count too.
 *
 * The numbers multiply how likely each move is, compared to an average enemy. An enemy's traits are all combined.
 */
public enum Trait {

    //                    quick  feint  wind up  guard  flee
    HUMAN("human",        1.0,   1.0,   1.0,     1.0,   1.0),
    GOBLIN("goblin",      1.0,   2.5,   0.5,     0.7,   2.5),
    ORC("orc",            1.1,   0.4,   1.6,     0.5,   0.3),
    DWARF("dwarf",        0.8,   0.5,   1.0,     2.5,   0.5),

    SMALL("small",        1.4,   1.3,   0.4,     1.0,   1.5),
    MEDIUM("",            1.0,   1.0,   1.0,     1.0,   1.0),
    HUGE("huge",          0.8,   0.6,   1.6,     1.0,   0.6),

    STABBING_WEAPON("",   1.0,   1.4,   0.8,     1.0,   1.0),
    SLASHING_WEAPON("",   1.3,   1.0,   1.0,     1.0,   1.0),
    CRUSHING_WEAPON("",   0.9,   0.8,   1.4,     1.0,   1.0),
    ARMOUR("",            1.0,   1.0,   1.0,     1.5,   0.7);

    public static final Trait[] RACES = {HUMAN, GOBLIN, ORC, DWARF};
    public static final Trait[] SIZES = {SMALL, MEDIUM, MEDIUM, HUGE};      // Half of all enemies are medium

    private final String looks;
    private final double quick_attack;
    private final double feint;
    private final double wind_up;
    private final double guard;
    private final double flee;

    Trait(String looks, double quick_attack, double feint, double wind_up, double guard, double flee) {
        this.looks = looks;
        this.quick_attack = quick_attack;
        this.feint = feint;
        this.wind_up = wind_up;
        this.guard = guard;
        this.flee = flee;
    }

    /**
     * What the player calls it, empty if there is nothing to point out
     */
    public String getLooks() { return looks; }

    /**
     * How much likelier this makes the given move, i.e. 2 for twice as likely
     */
    public double liking_for(EnemyMove move) {
        switch (move) {
            case QUICK_ATTACK: return quick_attack;
            case FEINT:        return feint;
            case WIND_UP:      return wind_up;
            case GUARD:        return guard;
            case FLEE:         return flee;
            default:           return 1;
        }
    }
}
