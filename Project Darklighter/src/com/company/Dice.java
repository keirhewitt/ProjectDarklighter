package com.company;
import java.util.Random;
import java.util.function.BiPredicate;
import java.util.function.IntBinaryOperator;

/**
 * Every random thing in the game comes from here
 */
public class Dice implements java.io.Serializable {

    private static final Random RANDOM = new Random();

    // How to roll. Tests replace these to choose what happens, see GameTest
    static final IntBinaryOperator RANDOM_NUMBER = (min, max) -> min + RANDOM.nextInt(max - min + 1);
    static final BiPredicate<Gamble, Double> RANDOM_GAMBLE = (gamble, chance) -> RANDOM.nextDouble() < chance;
    static IntBinaryOperator number_roller = RANDOM_NUMBER;
    static BiPredicate<Gamble, Double> gambler = RANDOM_GAMBLE;

    /**
     * From now on everything random happens in the same order each time, for the same seed
     */
    static void use_seed(long seed) { RANDOM.setSeed(seed); }

    public Dice() {
        // Default constructor
    }

    // Return num between 1 - 6
    public int diceRoll() { return manualDiceRoll(6); }

    // Manual dice roll, return num between 1 - (max)
    public int manualDiceRoll(int max) {
        if (max <= 0) {
            return 0;
        }
        return manualDiceRollBetween(1, max);
    }

    // Return random num between min-max, including both of them
    public int manualDiceRollBetween(int min, int max) { return number_roller.applyAsInt(min, max); }

    // Return random num between 0.00 - 1.00 * 3
    public double decimalDiceRoll() {
        return RANDOM.nextDouble() * 3.00;
    }

    // Return double 0.00 - 1.00
    public double chance_roll() { return RANDOM.nextDouble(); }

    /**
     * Rolls for whether something happens
     * @param chance - from 0 to 1. Something with no chance never happens, whatever is rolled
     */
    public boolean happens(Gamble gamble, double chance) { return chance > 0 && gambler.test(gamble, chance); }

    // Used for generating the tiles in each room
    // Returns either a 1 or 0
    public int tile_spawn() {
        double tile_chance = chance_roll();
        if (tile_chance < 0.14) {
            return 1;
        }
        return 0;
    }

    public String random_enemy_name(String[] arr) {
        return arr[manualDiceRoll(arr.length)-1];
    }

    // Encounters for 1's at Room tiles
    public String encounter() {
        if (chance_roll() < 0.3) {
            return "You encounter enemy!";
        }
        return "You encounter some treasure..";
    }
}
