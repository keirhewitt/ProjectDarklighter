package com.company;

import java.util.function.BooleanSupplier;

/**
 * Something the player can do about an event
 * @param what_it_does - returns false if the event isn't over, so the player has to choose again
 */
record Choice(String description, BooleanSupplier what_it_does) {

    static Choice that_ends_event(String description, Runnable what_it_does) {
        return new Choice(description, () -> {
            what_it_does.run();
            return true;
        });
    }

    /**
     * One that is only there because of the player's stats, which are named so they know why
     */
    static Choice because_of(Stat stat, String description, Runnable what_it_does) {
        return that_ends_event("[" + stat.getName() + "] " + description, what_it_does);
    }
}
