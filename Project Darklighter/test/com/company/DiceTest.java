package com.company;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules that Dice adds to Java's own random numbers, which don't need testing here:
 *  1. The highest number in a range can be rolled too
 *  2. Rolling with nothing to roll gives 0
 *  3. A gamble with no chance never happens
 */
class DiceTest extends GameTest {

    private final Dice dice = new Dice();

    @Test
    void the_highest_number_is_included_so_a_roll_between_3_and_3_is_3() {
        assertEquals(3, dice.manualDiceRollBetween(3, 3));
    }

    @Test
    void rolling_with_nothing_to_roll_gives_0() {
        assertEquals(0, dice.manualDiceRoll(0));
        assertEquals(0, dice.manualDiceRoll(-1));
    }

    @Test
    void a_gamble_with_no_chance_never_happens_however_lucky_the_roll() {
        double no_chance = 0;
        make_happen(Gamble.CRITICAL_HIT);

        assertFalse(dice.happens(Gamble.CRITICAL_HIT, no_chance));
    }
}
