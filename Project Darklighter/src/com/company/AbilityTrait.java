package com.company;

import java.util.List;

/**
 * Something a special ability does besides its bonus damage and status effect, that any ability can be given with
 * Ability.with_trait(). To add another, implement this. Nothing that explains abilities or rolls their damage has to change
 */
interface AbilityTrait extends java.io.Serializable {

    /**
     * What to tell the player about it, one line each
     * @param user - whose weapon and health may change how strong it is
     */
    List<String> explain(Character user, Ability ability);

    /**
     * How much higher the most damage the ability can do is at the moment
     */
    default int highest_damage_percent_increase(Character user) { return 0; }
}
