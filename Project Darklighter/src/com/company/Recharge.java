package com.company;

/**
 * How long a special ability takes to come back after it is used
 */
record Recharge(int amount, Unit unit) implements java.io.Serializable {

    enum Unit {
        TURN("turn"),                               // These come back for the next fight too, if it's sooner
        FIGHT("fight"),
        NEW_ROOM("new room");                       // One they haven't been in before

        private final String name;

        Unit(String name) { this.name = name; }
    }

    static Recharge turns(int amount) { return new Recharge(amount, Unit.TURN); }

    static Recharge next_fight() { return new Recharge(1, Unit.FIGHT); }

    static Recharge new_rooms(int amount) { return new Recharge(amount, Unit.NEW_ROOM); }

    boolean comes_back_every_fight() { return unit != Unit.NEW_ROOM; }

    /**
     * i.e. "in 2 turns" or "next fight"
     */
    String when_ready(int amount_left) {
        return unit == Unit.FIGHT ? "next fight" : "in " + number_of_units(amount_left);
    }

    private String number_of_units(int number) { return number + " " + unit.name + (number == 1 ? "" : "s"); }

    /**
     * The whole cooldown, i.e. "2 turns" or "until the next fight"
     */
    @Override
    public String toString() { return unit == Unit.FIGHT ? "until the next fight" : number_of_units(amount); }
}
