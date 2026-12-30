package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * Tells the player exactly when to use a special ability, and what they get for it
 */
class AbilityExplanation {

    private static final String INDENT = "    ";

    private final Character user;
    private final Ability ability;

    /**
     * @param user - whose stats, weapon and health decide how strong it is
     */
    AbilityExplanation(Character user, Ability ability) {
        this.user = user;
        this.ability = ability;
    }

    /**
     * The lines to print
     */
    List<String> lines() {
        List<String> lines = new ArrayList<>();
        lines.add(name_and_description());
        lines.add(INDENT + "Best when: " + ability.best_time_to_use());
        if (ability.has_bonus_damage()) { lines.add(INDENT + "Bonus: " + bonus_damage()); }
        for (AbilityTrait trait : ability.getTraits()) { trait.explain(user, ability).forEach(line -> lines.add(INDENT + line)); }
        if (ability.has_status_effect()) { lines.add(INDENT + "Can cause: " + status_effect()); }
        lines.add(INDENT + "Cooldown: " + cooldown());
        return lines;
    }

    private String name_and_description() {
        return StyleHelper.style(ability.getName(), StyleHelper.BOLD) + " - " + ability.getDescription();
    }

    private String cooldown() {
        return ability.getRecharge() + (user.is_ready(ability) ? "" : ". Now ready " + user.when_ready(ability));
    }

    private String bonus_damage() {
        return ability.lowest_bonus_damage() + "-" + ability.highest_bonus_damage() + " extra damage, but only "
                + (ability.has_bonus_damage_at_other_times() ? ability.getFlat_bonus_damage_at_other_times() + " at other times" : "then");
    }

    private String status_effect() {
        return what_it_does(ability.getStatusEffect()) + " (" + Math.round(Character.STATUS_EFFECT_CHANCE * 100) + "% chance, but only then)";
    }

    static String what_it_does(StatusEffect effect) {
        String duration = " for " + effect.getDuration_in_turns() + " turns";
        switch (effect.getType()) {
            case FLAT_DAMAGE_PER_TURN: return effect.getName() + ", " + effect.getAmount() + " damage a turn" + duration;
            case FLAT_STAT_REDUCTION:  return "-" + effect.getAmount() + " " + effect.getStat_affected().getName() + duration;
            case DISABLE:              return "no " + effect.getStat_affected().getName() + duration;
            default:                   throw new IllegalArgumentException("No special ability causes " + effect.getName());
        }
    }
}
