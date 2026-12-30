package com.company;

import java.util.List;

/**
 * The highest damage goes up as the user loses health, once they're hurt. The lowest doesn't, so it can still disappoint
 * @param health_percent_per_increase - how much they have to lose each time
 * @param highest_damage_percent_per_increase - how much it goes up each time
 */
record StrongerWhenHurt(int health_percent_per_increase, int highest_damage_percent_per_increase) implements AbilityTrait {

    @Override
    public int highest_damage_percent_increase(Character user) {
        return percent_increase(user.getHealth().getStat_level(), user.getMaxHealth().getStat_level());
    }

    int percent_increase(int health, int max_health) {
        int percent_lost_since_hurt_times_max = Moment.HURT_BELOW_PERCENT * max_health - health * 100;
        int increases = Math.max(0, percent_lost_since_hurt_times_max / (health_percent_per_increase * max_health));
        return increases * highest_damage_percent_per_increase;
    }

    @Override
    public List<String> explain(Character user, Ability ability) {
        return List.of(
                "Stronger the closer you are to death: its highest damage goes up by " + highest_damage_percent_per_increase + "% for every "
                        + health_percent_per_increase + "% of health lost below " + Moment.HURT_BELOW_PERCENT + "%",
                "Right now: +" + highest_damage_percent_increase(user) + "%, so up to " + user.highest_damage_with_traits(ability, user.is_hurt())
                        + " damage before their defence");
    }
}
