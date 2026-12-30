package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for traits, which are the things a special ability does besides its bonus damage and status effect:
 *  1. Any ability can be given one, and then it does what the trait says and explains it to the player
 *  2. An ability that is stronger when hurt can do more damage, the more health its user has lost
 * What each ability does with its own traits in a fight is in SpecialAbilityTest
 */
class AbilityTraitTest extends GameTest {

    private static final int HEALTH_PERCENT_PER_INCREASE = 10;
    private static final int DAMAGE_PERCENT_PER_INCREASE = 50;
    private static final StrongerWhenHurt STRONGER_WHEN_HURT = new StrongerWhenHurt(HEALTH_PERCENT_PER_INCREASE, DAMAGE_PERCENT_PER_INCREASE);
    private static final int FULL_HEALTH = 100;
    private static final int HEALTH_AFTER_TWO_INCREASES = Moment.HURT_BELOW_PERCENT - 2 * HEALTH_PERCENT_PER_INCREASE;

    @BeforeEach
    void start_with_full_health() { set_full_health(player, FULL_HEALTH); }

    // ---------------------------------------------------------------- 1. Any ability

    @Test
    void an_ability_only_has_the_traits_it_was_given() {
        assertTrue(player.pirouette_strike.has_trait(TacticalTrait.GETS_PAST_GUARD));
        assertTrue(player.shield_bash.has_trait(TacticalTrait.STOPS_ATTACKS));
        assertFalse(player.shield_bash.has_trait(TacticalTrait.GETS_PAST_GUARD));
        assertTrue(player.maul.getTraits().isEmpty());
    }

    @Test
    void every_trait_an_ability_is_given_is_explained() {
        player.maul.with_trait(TacticalTrait.STOPS_ATTACKS).with_trait(STRONGER_WHEN_HURT);

        String explanation = String.join("\n", new AbilityExplanation(player, player.maul).lines());

        for (AbilityTrait trait : player.maul.getTraits()) {
            for (String line : trait.explain(player, player.maul)) { assertTrue(explanation.contains(line), line); }
        }
    }

    // ---------------------------------------------------------------- 2. Stronger when hurt

    @Test
    void highest_damage_goes_up_each_time_enough_health_is_lost_below_the_hurt_threshold() {
        int hurt_below = Moment.HURT_BELOW_PERCENT;

        assertEquals(0, STRONGER_WHEN_HURT.percent_increase(FULL_HEALTH, FULL_HEALTH));
        assertEquals(0, STRONGER_WHEN_HURT.percent_increase(hurt_below - HEALTH_PERCENT_PER_INCREASE + 1, FULL_HEALTH));
        assertEquals(DAMAGE_PERCENT_PER_INCREASE, STRONGER_WHEN_HURT.percent_increase(hurt_below - HEALTH_PERCENT_PER_INCREASE, FULL_HEALTH));
        assertEquals(2 * DAMAGE_PERCENT_PER_INCREASE, STRONGER_WHEN_HURT.percent_increase(HEALTH_AFTER_TWO_INCREASES, FULL_HEALTH));
    }

    @Test
    void any_ability_given_the_trait_can_do_more_damage_when_its_user_is_hurt() {
        boolean at_best_moment = true;
        player.getHealth().setStat_level(HEALTH_AFTER_TWO_INCREASES);
        int highest_without_the_trait = player.highest_damage_with_traits(player.maul, at_best_moment);

        player.maul.with_trait(STRONGER_WHEN_HURT);

        int percent_increase = 2 * DAMAGE_PERCENT_PER_INCREASE;
        assertEquals(highest_without_the_trait * (100 + percent_increase) / 100, player.highest_damage_with_traits(player.maul, at_best_moment));
    }
}
