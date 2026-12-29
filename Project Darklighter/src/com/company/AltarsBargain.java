package com.company;

import java.util.ArrayList;
import java.util.List;

/**
 * An altar that offers a boon for the rest of the run, for a price that lasts just as long. Both are different each time
 */
class AltarsBargain extends Event {

    static final int OFFERING_FLAT_STAT_INCREASE = 2;
    static final double VALUE_THAT_IS_SURE_TO_PLEASE = 200;
    static final double CHANCE_OF_BEING_CURSED_FOR_ROBBERY = 0.6;

    final Boon boon;
    private Drawback drawback;
    private boolean has_asked_for_another_price = false;

    AltarsBargain(Player player) {
        super(player);
        boon = pick(boons_they_could_have());
        drawback = pick(prices_they_could_pay());
    }

    Drawback getDrawback() { return drawback; }

    /**
     * It has nothing left to offer somebody with every boon, or who has already paid every price
     */
    @Override
    boolean can_happen() { return boon != null && drawback != null; }

    @Override
    protected void describe() {
        tell("An altar hums as " + player.shown_name() + " comes close. A voice speaks from everywhere at once.");
        describe_bargain();
    }

    private void describe_bargain() { result("\"" + boon.promise + " But " + drawback.price + "\""); }

    @Override
    List<Choice> choices() {
        List<Choice> choices = new ArrayList<>();
        choices.add(Choice.that_ends_event("Accept the bargain, for good", this::accept));
        choices.add(Choice.that_ends_event("Refuse", this::refuse));
        if (!player.getInventory().return_inventory().isEmpty()) {
            choices.add(new Choice("Offer something valuable instead, and hope it's enough", this::make_offering));
        }
        if (player.is_high(player.getFaith()) && !has_asked_for_another_price && other_prices().size() > 0) {
            choices.add(new Choice("[" + player.getFaith().getName() + "] Pray for a different price. It may be worse", this::ask_for_another_price));
        }
        if (player.is_low(player.getFaith())) {
            choices.add(Choice.because_of(player.getFaith(), "It's only a rock. Take the offerings left on it", this::rob_it));
        }
        return choices;
    }

    private void accept() {
        player_does("lays a hand on the altar. It's done.");
        player.receive(boon);
        result(player.shown_name() + " " + boon.effect + ".");
        pay_price();
        remember("made a bargain with an altar, and now " + boon.effect + ", but " + drawback.effect);
    }

    private void refuse() { player_does("walks away. The humming stops."); }

    private void pay_price() {
        player.receive(drawback);
        result(player.shown_name() + " " + drawback.effect + ".");
    }

    /**
     * @return - false if they change their mind
     */
    private boolean make_offering() {
        Message.before_menu();
        player.getInventory().show_all_items();
        Item offering = IO.choose_from_table("Offer", player.getInventory()::choose_item);
        if (offering == null) { return false; }

        player_does("leaves " + offering.shown_name() + " on the altar..");
        IO.take_one(offering);
        if (dice.happens(Gamble.OFFERING_PLEASES, chance_it_pleases(offering))) {
            Stat stat = pick(player.stats_that_grow());
            stat.increaseStatLevel(OFFERING_FLAT_STAT_INCREASE);
            result("It crumbles to dust. " + player.shown_name() + "'s " + stat.getName() + " goes up by " + OFFERING_FLAT_STAT_INCREASE + ".");
            remember("pleased an altar with " + offering.getName());
        } else {
            result("It crumbles to dust, and nothing happens. It wasn't enough.");
        }
        return true;
    }

    static double chance_it_pleases(Item offering) { return keep_uncertain(offering.getValue() / VALUE_THAT_IS_SURE_TO_PLEASE); }

    private boolean ask_for_another_price() {
        has_asked_for_another_price = true;
        drawback = pick(other_prices());
        player_does("kneels, and asks for mercy.");
        describe_bargain();
        return false;
    }

    private void rob_it() {
        player_does("sweeps the offerings into their bag.");
        IO.take_or_leave(Darklighter.encounter.generate_valuable_item());
        remember("robbed an altar");
        if (dice.happens(Gamble.CURSED_FOR_ROBBERY, CHANCE_OF_BEING_CURSED_FOR_ROBBERY)) {
            result("\"Then you will pay, and get nothing.\"");
            pay_price();
            remember("was cursed, and now " + drawback.effect);
        } else {
            result("The humming stops. Perhaps it was only a rock.");
        }
    }

    private List<Boon> boons_they_could_have() {
        List<Boon> boons = new ArrayList<>(List.of(Boon.values()));
        boons.removeAll(player.getBoons());
        return boons;
    }

    /**
     * Never one they already pay, or one that the boon makes meaningless
     */
    private List<Drawback> prices_they_could_pay() {
        List<Drawback> prices = new ArrayList<>(List.of(Drawback.values()));
        prices.removeAll(player.getDrawbacks());
        if (boon == Boon.FIREPROOF || player.has(Boon.FIREPROOF)) { prices.remove(Drawback.BURNS_EASILY); }
        return prices;
    }

    private List<Drawback> other_prices() {
        List<Drawback> prices = prices_they_could_pay();
        prices.remove(drawback);
        return prices;
    }

    private <T> T pick(List<T> options) { return options.isEmpty() ? null : options.get(dice.manualDiceRoll(options.size()) - 1); }
}
