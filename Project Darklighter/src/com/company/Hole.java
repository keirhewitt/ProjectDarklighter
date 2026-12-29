package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * The floor gives way. The player can try to avoid it, or search the bottom
 */
class Hole extends Event {

    static final int FALL_PERCENT_OF_MAX_HEALTH = 20;

    static final double BASE_CHANCE_TO_JUMP_CLEAR = 0.35;
    static final double CHANCE_TO_JUMP_CLEAR_PER_DEXTERITY_POINT = 0.05;
    static final double BASE_CHANCE_TO_CLIMB_DOWN = 0.5;
    static final double CHANCE_TO_CLIMB_DOWN_PER_DEXTERITY_POINT = 0.05;
    static final double BASE_CHANCE_TO_HOLD_ON = 0.5;
    static final double CHANCE_TO_HOLD_ON_PER_STRENGTH_POINT = 0.05;
    static final double CHANCE_TO_FIND_SOMETHING_IN_THE_DARK = 0.7;

    Hole(Player player) { super(player); }

    @Override
    protected void describe() {
        tell("The floor cracks and gives way under " + player.shown_name() + "! It's a long way down.");
    }

    @Override
    List<Choice> choices() {
        List<Choice> choices = new ArrayList<>();
        choices.add(Choice.that_ends_event("Jump clear, and hope to land well", this::jump_clear));
        choices.add(Choice.that_ends_event("Drop in, and see what's down there. The landing will hurt", this::drop_in));

        Item cloth = cloth_to_climb_down();
        if (cloth != null) {
            choices.add(Choice.that_ends_event("Climb down " + cloth.shown_name() + ", and leave it behind", () -> climb_down_cloth(cloth)));
        }
        if (player.is_high(player.getDexterity())) {
            choices.add(Choice.because_of(player.getDexterity(), "Climb down the crumbling wall", this::climb_down_wall));
        }
        if (player.is_high(player.getStrength())) {
            choices.add(Choice.because_of(player.getStrength(), "Catch the edge, and pull back up", this::catch_the_edge));
        }
        return choices;
    }

    private void jump_clear() {
        player_does("jumps for solid ground..");
        double chance = chance_with(player.getDexterity(), BASE_CHANCE_TO_JUMP_CLEAR, CHANCE_TO_JUMP_CLEAR_PER_DEXTERITY_POINT);
        if (dice.happens(Gamble.JUMPS_CLEAR, chance)) {
            result("They land safely, as the floor falls away behind them.");
        } else {
            result("They make it, but land badly and roll their ankle!");
            player.add_status_effect(player.rolled_ankle);
            remember("rolled their ankle jumping over a hole");
        }
    }

    private void drop_in() {
        player_does("lets go, and falls into the dark..");
        fall();
    }

    private void climb_down_cloth(Item cloth) {
        player_does("ties " + cloth.shown_name() + " to a broken beam, and climbs down.");
        IO.take_one(cloth);
        search_the_bottom();
    }

    private void climb_down_wall() {
        player_does("feels for a foothold, and starts to climb down..");
        double chance = chance_with(player.getDexterity(), BASE_CHANCE_TO_CLIMB_DOWN, CHANCE_TO_CLIMB_DOWN_PER_DEXTERITY_POINT);
        if (dice.happens(Gamble.CLIMBS_DOWN, chance)) {
            result("They reach the bottom without a scratch.");
            search_the_bottom();
        } else {
            result("The wall crumbles in their hands!");
            fall();
        }
    }

    private void catch_the_edge() {
        player_does("catches the edge with one hand..");
        double chance = chance_with(player.getStrength(), BASE_CHANCE_TO_HOLD_ON, CHANCE_TO_HOLD_ON_PER_STRENGTH_POINT);
        if (dice.happens(Gamble.HOLDS_ON, chance)) {
            result("They haul themselves back up.");
        } else {
            result("The edge breaks off, and they fall with it!");
            fall();
        }
    }

    private void fall() {
        hurt_player(FALL_PERCENT_OF_MAX_HEALTH, "fell to their death");
        if (!player.hasDied()) { search_the_bottom(); }
    }

    /**
     * It's dark down there, so anybody carrying a light always finds what there is
     */
    private void search_the_bottom() {
        remember("searched the bottom of a hole");
        boolean has_light = player.carries_a_light();
        if (has_light) { result("Their light reaches every corner."); }

        if (has_light || dice.happens(Gamble.FINDS_SOMETHING_IN_THE_DARK, CHANCE_TO_FIND_SOMETHING_IN_THE_DARK)) {
            Item found = what_is_down_there();
            result("Somebody fell in here before them, and left " + found.shown_name() + " behind.");
            IO.take_or_leave(found);
        } else {
            result("They feel around in the dark, but find nothing but bones.");
        }
        result("It's a slow climb back up.");
    }

    private Item what_is_down_there() {
        switch (dice.manualDiceRoll(3)) {
            case 1:  return Darklighter.encounter.generate_random_healing_item();
            case 2:  return Darklighter.encounter.generate_random_weapon();
            default: return Darklighter.encounter.generate_valuable_item();
        }
    }

    /**
     * The least valuable cloth they have, or null
     */
    private Item cloth_to_climb_down() {
        Item cheapest = null;
        for (Item item : player.getInventory().return_inventory()) {
            if (item.is_cloth() && !item.alight && (cheapest == null || item.getValue() < cheapest.getValue())) { cheapest = item; }
        }
        return cheapest;
    }
}
