package com.company;

/**
 * Everything that either happens or doesn't, depending on a roll (see Dice.happens)
 */
public enum Gamble {
    MISS,                       // Any attack or throw, by either side
    CRITICAL_HIT,               // On somebody off balance
    GUARD_HOLDS,                // When the player blocks a heavy attack
    ENEMY_FALLS_FOR_FEINT,
    THROW_UNBALANCES,           // When something heavy hits an enemy in a fight
    FAKES_HEAVY_ATTACK,         // An enemy that expects the player to block it
    ESCAPE,                     // When the player flees
    SPINS_PAST_GUARD,           // Pirouette Strike, on somebody guarding
    NOTICES_OPENING,            // An enemy with an ability that suits the moment
    BECOMES_WEAPON_MASTER,      // An enemy that could also hold two weapons
    LASH_OUT,                   // An enemy that seemed safe attacks
    RECOGNISE_RACE,
    RECOGNISE_SIZE,
    READ_ENEMY,                 // With Combat Profile
    STATUS_EFFECT,              // From a special ability that has one
    FAITH_EASES_POISON,         // Each turn somebody is poisoned
    ENEMY_HEALS,
    ENEMY_RUNS_AWAY,
    ENEMY_WANDERS,              // Around the room, when it hasn't noticed the player

    LIGHT_SOURCE_APPEARS,       // On a tile, when the dungeon is made

    // Events
    EVENT_HAS_CHOICES,          // Instead of just finding something
    JUMPS_CLEAR,                // Of a hole, without rolling an ankle
    CLIMBS_DOWN,
    HOLDS_ON,                   // To the edge of a hole
    FINDS_SOMETHING_IN_THE_DARK,
    DODGES_TRAP,
    DISARMS_TRAP,
    TRAP_NOTICES_SWAP,
    OFFERING_PLEASES,
    CURSED_FOR_ROBBERY
}
