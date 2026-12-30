package com.company;

/**
 * When a special ability does its bonus damage. At any other time it is the same as a standard attack,
 * or only slightly better for a smite. Traits can do more, at any time. See Fight for when each of these is true.
 * The opponent is whoever the ability is used on, as enemies have the same abilities
 */
enum Moment {
    OPPONENT_BUSY("the enemy is winding up or healing"),
    OPPONENT_GUARDING("the enemy has raised their guard"),
    HEAVY_ATTACK_COMING("the enemy is about to bring down a heavy attack"),
    QUICK_ATTACK_COMING("the enemy is ready to strike, and it isn't a feint"),
    OPPONENT_JUST_FAILED_TO_HIT("the enemy just missed, or was only feinting"),
    OPPONENT_JUST_KICKED("your last move was a kick that landed"),
    OPPONENT_OFF_BALANCE("the enemy is off balance"),
    OPPONENT_BADLY_WOUNDED("the enemy has less than " + Moment.BADLY_WOUNDED_BELOW_PERCENT + "% of their health left"),
    FIRST_MOVE("it is your first move in the fight"),
    USER_HURT("you have less than " + Moment.HURT_BELOW_PERCENT + "% of your health left");

    static final int BADLY_WOUNDED_BELOW_PERCENT = 40;
    static final int HURT_BELOW_PERCENT = 60;

    final String description;

    Moment(String description) { this.description = description; }
}
