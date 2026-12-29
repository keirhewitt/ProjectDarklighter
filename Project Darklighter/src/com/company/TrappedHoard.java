package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * Something good, on a slab that sets off a trap. Which trap it is changes each time, and there is always a clue
 */
class TrappedHoard extends Event {

    enum Trap {
        DARTS("Rows of tiny holes line the walls.", "Darts fly out of the walls!", 10),
        BLADES("Thin slits run along the floor.", "Blades spring up through the floor!", 25),
        FLAMES("The air smells of oil.", "Flames pour from the walls!", 10);

        final String clue;
        final String springs;
        final int damage_percent_of_max_health;

        Trap(String clue, String springs, int damage_percent_of_max_health) {
            this.clue = clue;
            this.springs = springs;
            this.damage_percent_of_max_health = damage_percent_of_max_health;
        }
    }

    static final double BASE_CHANCE_TO_DODGE = 0.2;
    static final double CHANCE_TO_DODGE_PER_DEXTERITY_POINT = 0.05;
    static final double BASE_CHANCE_TO_DISARM = 0.45;
    static final double CHANCE_TO_DISARM_PER_INTELLIGENCE_POINT = 0.05;
    static final double FRACTION_OF_DAMAGE_WHEN_BRACED = 0.5;

    // How much heavier or lighter an item can be, and still feel about the same
    static final double WEIGHT_DIFFERENCE_THAT_IS_HARD_TO_FEEL = 0.25;

    final Trap trap;
    final Item loot;

    TrappedHoard(Player player) {
        super(player);
        trap = Trap.values()[dice.manualDiceRoll(Trap.values().length) - 1];
        loot = generate_loot();
    }

    private Item generate_loot() {
        switch (dice.manualDiceRoll(3)) {
            case 1:  return Darklighter.encounter.generate_random_armour();
            case 2:  return Darklighter.encounter.generate_random_weapon();
            default: return Darklighter.encounter.generate_valuable_item();
        }
    }

    @Override
    protected void describe() {
        tell(player.shown_name() + " finds " + loot.shown_name() + ", resting on a stone slab. It looks too easy. " + trap.clue);
    }

    @Override
    List<Choice> choices() {
        List<Choice> choices = new ArrayList<>();
        choices.add(Choice.that_ends_event("Leave it alone", this::leave_it));
        choices.add(Choice.that_ends_event("Grab it and run", this::grab_it));
        if (!player.getInventory().return_inventory().isEmpty()) {
            choices.add(new Choice("Swap it for something that weighs the same, and lose that instead", this::swap_it));
        }
        if (player.is_high(player.getIntelligence())) {
            choices.add(Choice.because_of(player.getIntelligence(), "Take the trap apart. If it goes wrong, the slab will sink", this::disarm_it));
        }
        if (player.is_high(player.getDefence())) {
            choices.add(Choice.because_of(player.getDefence(), "Brace for the blow, and take it anyway", this::brace_for_it));
        }
        return choices;
    }

    private void leave_it() { player_does("backs away. Somebody else can have it."); }

    private void grab_it() {
        player_does("grabs " + loot.shown_name() + " and runs..");
        double chance = chance_with(player.getDexterity(), BASE_CHANCE_TO_DODGE, CHANCE_TO_DODGE_PER_DEXTERITY_POINT);
        if (dice.happens(Gamble.DODGES_TRAP, chance)) {
            result(trap.springs + " They are already gone.");
        } else {
            trap_hits_player();
        }
        take_loot_if_alive();
    }

    private void brace_for_it() {
        player_does("sets their feet, and lifts " + loot.shown_name() + " off the slab.");
        result(trap.springs);
        hurt_by_trap((int) (trap.damage_percent_of_max_health * FRACTION_OF_DAMAGE_WHEN_BRACED));
        take_loot_if_alive();
    }

    private void disarm_it() {
        player_does("studies how the slab moves, and reaches underneath it..");
        double chance = chance_with(player.getIntelligence(), BASE_CHANCE_TO_DISARM, CHANCE_TO_DISARM_PER_INTELLIGENCE_POINT);
        if (dice.happens(Gamble.DISARMS_TRAP, chance)) {
            Item part = part_of_the_trap();
            result("Something clicks, and the trap falls apart. " + part.shown_name() + " was inside it.");
            remember("took a trap apart");
            IO.take_or_leave(part);
            take_loot_if_alive();
        } else {
            result("The slab sinks into the floor, and takes " + loot.shown_name() + " with it!");
            trap_hits_player();
        }
    }

    /**
     * @return - false if they change their mind
     */
    private boolean swap_it() {
        Message.before_menu();
        player.getInventory().show_all_items();
        Item swapped = IO.choose_from_table("Swap it for", player.getInventory()::choose_item);
        if (swapped == null || !IO.confirm_action(how_heavy_it_feels(swapped) + " Swap them?")) { return false; }

        player_does("slides " + swapped.shown_name() + " onto the slab, and " + loot.shown_name() + " off it..");
        IO.take_one(swapped);
        if (dice.happens(Gamble.TRAP_NOTICES_SWAP, chance_trap_notices(swapped))) {
            trap_hits_player();
        } else {
            result("The slab doesn't move.");
        }
        take_loot_if_alive();
        return true;
    }

    /**
     * The slab only cares about weight, so the bigger the difference, the likelier it is to move
     */
    double chance_trap_notices(Item swapped) { return keep_uncertain(weight_difference(swapped)); }

    /**
     * From 0 if they weigh the same, to 1 if one of them weighs nothing next to the other
     */
    private double weight_difference(Item swapped) {
        double heaviest = Math.max(swapped.getWeight(), loot.getWeight());
        return heaviest == 0 ? 0 : Math.abs(swapped.getWeight() - loot.getWeight()) / heaviest;
    }

    private String how_heavy_it_feels(Item swapped) {
        String compared = weight_difference(swapped) <= WEIGHT_DIFFERENCE_THAT_IS_HARD_TO_FEEL ? "about as heavy as"
                : swapped.getWeight() < loot.getWeight() ? "lighter than" : "heavier than";
        return swapped.shown_name() + " looks " + compared + " " + loot.shown_name() + ".";
    }

    private void trap_hits_player() {
        result(trap.springs);
        hurt_by_trap(trap.damage_percent_of_max_health);
        if (player.hasDied()) { return; }

        switch (trap) {
            case DARTS:
                result("The darts are poisoned!");
                player.add_status_effect(player.menial_p);
                break;
            case BLADES:
                result("The cuts are deep, and won't stop bleeding!");
                player.add_status_effect(player.bleed);
                break;
            case FLAMES:
                result(player.shown_name() + " catches fire!");
                player.set_on_fire();
                break;
        }
    }

    private void hurt_by_trap(int percent_of_max_health) { hurt_player(percent_of_max_health, "was killed by a trap"); }

    private void take_loot_if_alive() {
        if (player.hasDied()) { return; }
        remember("took " + loot.getName() + " from a trapped slab");
        IO.take_or_leave(loot);
    }

    /**
     * Something to use on the next enemy
     */
    private Item part_of_the_trap() {
        switch (trap) {
            case DARTS:  return Alchemy.bottle(player.get_alchemy().menial_poison, new Item(DB_.NORMAL_ITEM.get("Vial")));
            case BLADES: return new Weapon(DB_.getWeapon("Steel Dagger"));
            default:     return new Item(DB_.NORMAL_ITEM.get("Oil"));
        }
    }
}
