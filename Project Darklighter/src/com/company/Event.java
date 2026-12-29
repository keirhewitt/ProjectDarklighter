package com.company;

import java.util.List;

/**
 * Something that happens to the player when they explore, and that they choose how to deal with.
 *
 *  - Every choice has a risk or a cost, and its description hints at it
 *  - Choices change the odds, and hardly ever decide what happens. The details are different each time too
 *  - High or low stats, and what the player carries, add more choices. Those aren't always better
 *
 * To add an event, extend this and add it to Dungeon.next_event()
 */
abstract class Event {

    // However good or bad the player is at something, it could still go either way
    static final double LOWEST_CHANCE = 0.05;
    static final double HIGHEST_CHANCE = 0.95;

    protected final Player player;
    protected final Dice dice = new Dice();

    protected Event(Player player) { this.player = player; }

    protected abstract void describe();

    /**
     * Everything the player could do about it now, in the order they are shown
     */
    abstract List<Choice> choices();

    boolean can_happen() { return true; }

    /**
     * Waits for the player at the end, so they can read what happened before the map is shown again
     */
    void happen() {
        describe();
        boolean over = false;
        while (!over) { over = ask_for_choice().what_it_does().getAsBoolean(); }
        IO.enter_continue();
    }

    private Choice ask_for_choice() {
        List<Choice> choices = choices();
        Message.before_menu();
        IO.print_menu(choices.stream().map(Choice::description).toArray(String[]::new));
        return choices.get(IO.read_choice(choices.size()) - 1);
    }

    // ---------------------------------------------------------------- For telling the player what happens

    protected void tell(String what) { Message.NOTICE.show(what); }

    protected void player_does(String what) { Message.PLAYER_ACTION.show(player.shown_name() + " " + what); }

    protected void result(String what) { Message.RESULT.show(what); }

    protected void remember(String what) { Darklighter.event_log.record(player.getName() + " " + what); }

    // ---------------------------------------------------------------- For deciding what happens

    /**
     * @param base_chance - for somebody with none of this stat
     */
    protected static double chance_with(Stat stat, double base_chance, double chance_per_point) {
        return keep_uncertain(base_chance + stat.getStat_level() * chance_per_point);
    }

    protected static double keep_uncertain(double chance) {
        return Math.max(LOWEST_CHANCE, Math.min(HIGHEST_CHANCE, chance));
    }

    /**
     * @param how_they_died - for the story of the run, if it kills them
     */
    protected void hurt_player(int percent_of_max_health, String how_they_died) {
        int damage = player.percent_of_max_health(percent_of_max_health);
        result(player.shown_name() + " takes " + StyleHelper.damage(damage) + " damage!");
        player.loseHealth(damage);
        if (player.hasDied()) { remember(how_they_died); }
    }
}
