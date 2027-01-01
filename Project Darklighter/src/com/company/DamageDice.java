package com.company;

/**
 * The dice a weapon rolls for damage. 2d3 + 1 is two dice with 3 sides, then 1 is added, so it does 3-7 damage.
 * Several small dice usually roll near the middle, and one big die rolls anything just as often
 *
 * @param dice     - how many to roll
 * @param sides    - the highest number on each one
 * @param modifier - always added
 */
public record DamageDice(int dice, int sides, int modifier) implements java.io.Serializable {

    public int lowest() { return dice + modifier; }

    public int highest() { return dice * sides + modifier; }

    public int roll(Dice roller) {
        int total = modifier;
        for (int i = 0; i < dice; i++) { total += roller.manualDiceRoll(sides); }
        return total;
    }

    public DamageDice plus(int extra) { return new DamageDice(dice, sides, modifier + extra); }

    /**
     * i.e. "2d3+1"
     */
    String as_dice() { return dice + "d" + sides + (modifier == 0 ? "" : "+" + modifier); }

    /**
     * What the player sees, i.e. "3-7"
     */
    @Override
    public String toString() { return lowest() + "-" + highest(); }
}
