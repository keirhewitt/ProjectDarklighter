package com.company;

/**
 * Something worth remembering that happened during a run
 *
 * @param turn        - when it happened
 * @param room_number - where it happened
 * @param what        - a full sentence without the full stop, i.e. "Bob killed Rat with Fists"
 */
public record WorldEvent(int turn, int room_number, String what) implements java.io.Serializable {

    @Override
    public String toString() {
        return "Turn " + turn + ", room " + room_number + " - " + what;
    }
}
