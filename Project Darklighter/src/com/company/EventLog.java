package com.company;

import java.util.*;

/**
 * Everything worth remembering from a run, in the order it happened
 * Told to the player as a story when they die. Later, characters, factions and gods can react to it too
 */
public class EventLog implements java.io.Serializable {

    private final List<WorldEvent> events = new ArrayList<>();
    private int turn = 0;

    /**
     * A turn is one step by the player, or one round of a fight
     */
    public void next_turn() { turn += 1; }

    public int getTurn() { return turn; }

    public void record(String what) {
        events.add(new WorldEvent(turn, Darklighter.room_number, what));
    }

    public List<WorldEvent> getEvents() { return Collections.unmodifiableList(events); }

    public void tell_story() {
        System.out.println(StyleHelper.style("The story of your run", StyleHelper.YELLOW, StyleHelper.BOLD));
        System.out.println();
        events.forEach(System.out::println);
    }
}
