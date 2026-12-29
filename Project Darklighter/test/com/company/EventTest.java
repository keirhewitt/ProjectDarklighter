package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for events:
 *  1. The player chooses what to do. High stats, low stats and what they carry add choices, and the rest are never shown
 *  2. A hole can be jumped, which risks an ankle, or searched, which costs health, cloth or a risky climb
 *  3. A trapped hoard can be grabbed, or swapped for something that weighs the same. Each trap does something different
 *  4. An altar offers a boon and a drawback for the rest of the run. It can be bargained with, paid or robbed
 *  5. Every boon and drawback changes how the game works
 *  6. The player can look at their stats, and everything that affects them
 *  7. Half of what the player comes across is an event, and never the same one twice in a row.
 *     Each only happens once, including the one on a bridge
 *  8. The player can read what happened before the map is shown again
 */
class EventTest extends GameTest {

    private static final int ORDINARY_STAT = Player.LOW_STAT + 1;           // Neither high nor low
    private static final double ROUNDING = 0.000001;

    @BeforeEach
    void start_with_an_ordinary_player_carrying_nothing() {
        make_room_empty();
        leave_nothing_to_chance();
        set_full_health(player, PLENTY_OF_HEALTH);
        for (Stat stat : player.stats_that_grow()) { stat.setStat_level(ORDINARY_STAT); }
        player.unequip_weapon();
        player.unequip_chest_armour();
        player.unequip_head_armour();
        player.getInventory().return_inventory().clear();
    }

    // ---------------------------------------------------------------- 1. Choices

    @Test
    void an_ordinary_player_carrying_nothing_only_gets_the_choices_everybody_has() {
        assertChoices(new Hole(player), "Jump clear", "Drop in");
        assertChoices(new TrappedHoard(player), "Leave it", "Grab it");
        assertChoices(new AltarsBargain(player), "Accept", "Refuse");
    }

    @Test
    void high_stats_add_choices() {
        for (Stat stat : player.stats_that_grow()) { stat.setStat_level(Player.HIGH_STAT); }

        assertChoices(new Hole(player), "Jump clear", "Drop in", "[Dexterity]", "[Strength]");
        assertChoices(new TrappedHoard(player), "Leave it", "Grab it", "[Intelligence]", "[Defence]");
        assertChoices(new AltarsBargain(player), "Accept", "Refuse", "[Faith] Pray");
    }

    @Test
    void low_faith_adds_the_choice_to_rob_an_altar() {
        player.getFaith().setStat_level(Player.LOW_STAT);

        assertChoices(new AltarsBargain(player), "Accept", "Refuse", "[Faith] It's only a rock");
    }

    @Test
    void what_the_player_carries_adds_choices() {
        carry("Cloth");

        assertChoices(new Hole(player), "Jump clear", "Drop in", "Climb down Cloth");
        assertChoices(new TrappedHoard(player), "Leave it", "Grab it", "Swap it");
        assertChoices(new AltarsBargain(player), "Accept", "Refuse", "Offer something");
    }

    @Test
    void a_stat_has_to_be_higher_to_add_choices_once_the_player_has_levelled_up() {
        player.getDexterity().setStat_level(Player.HIGH_STAT - Character.STAT_PER_LEVEL);
        int enough_for_one_level = 50;

        player.add_xp(enough_for_one_level);

        assertEquals(Player.HIGH_STAT, player.getDexterity().getStat_level());
        assertFalse(player.is_high(player.getDexterity()));
    }

    // ---------------------------------------------------------------- 2. The hole

    @Test
    void jumping_clear_of_a_hole_costs_nothing_if_it_works() {
        make_happen(Gamble.JUMPS_CLEAR);

        choose(new Hole(player), "Jump clear");

        assertDamageTaken(0);
        assertEquals(ORDINARY_STAT, player.getDexterity().getStat_level());
    }

    @Test
    void landing_badly_rolls_an_ankle_until_it_heals() {
        choose(new Hole(player), "Jump clear");
        assertEquals(ORDINARY_STAT - Character.ROLLED_ANKLE_FLAT_DEXTERITY_REDUCTION, player.getDexterity().getStat_level());

        for (int turn = 0; turn < Character.ROLLED_ANKLE_DURATION_IN_TURNS; turn++) { player.decrease_active_status_effects(); }
        assertEquals(ORDINARY_STAT, player.getDexterity().getStat_level());
    }

    @Test
    void dexterity_makes_it_likelier_to_jump_clear() {
        choose(new Hole(player), "Jump clear");

        assertEquals(Hole.BASE_CHANCE_TO_JUMP_CLEAR + ORDINARY_STAT * Hole.CHANCE_TO_JUMP_CLEAR_PER_DEXTERITY_POINT,
                last_chance_of(Gamble.JUMPS_CLEAR), ROUNDING);
    }

    @Test
    void dropping_into_a_hole_hurts_but_the_player_can_find_something() {
        make_happen(Gamble.FINDS_SOMETHING_IN_THE_DARK);

        choose(new Hole(player), "Drop in");

        assertDamageTaken(player.percent_of_max_health(Hole.FALL_PERCENT_OF_MAX_HEALTH));
        assertEquals(1, items_carried().size());
    }

    @Test
    void a_light_always_finds_what_is_at_the_bottom_of_a_hole() {
        Item torch = carry("Torch");
        torch.set_alight();

        choose(new Hole(player), "Drop in");

        assertEquals(2, items_carried().size());                   // The torch, and what they found
    }

    @Test
    void climbing_down_cloth_is_safe_but_uses_it_up() {
        carry("Cloth");

        choose(new Hole(player), "Climb down Cloth");

        assertDamageTaken(0);
        assertTrue(items_carried().isEmpty());
    }

    @Test
    void falling_can_kill_and_is_remembered() {
        set_full_health(player, 1);

        choose(new Hole(player), "Drop in");

        assertTrue(player.hasDied());
        assertRemembered("Bob fell to their death");
    }

    @Test
    void slipping_while_climbing_down_or_holding_on_is_as_bad_as_dropping_in() {
        player.getDexterity().setStat_level(Player.HIGH_STAT);
        player.getStrength().setStat_level(Player.HIGH_STAT);
        int damage_from_falling = player.percent_of_max_health(Hole.FALL_PERCENT_OF_MAX_HEALTH);

        choose(new Hole(player), "[Dexterity]");
        assertDamageTaken(damage_from_falling);

        choose(new Hole(player), "[Strength]");
        assertDamageTaken(damage_from_falling * 2);
    }

    // ---------------------------------------------------------------- 3. The trapped hoard

    @Test
    void leaving_a_hoard_alone_costs_nothing() {
        choose(new TrappedHoard(player), "Leave it");

        assertDamageTaken(0);
        assertTrue(items_carried().isEmpty());
    }

    @Test
    void grabbing_a_hoard_without_dodging_hurts_but_the_player_still_gets_it() {
        TrappedHoard hoard = new TrappedHoard(player);

        choose(hoard, "Grab it");

        assertDamageTaken(player.percent_of_max_health(hoard.trap.damage_percent_of_max_health));
        assertCarrying(hoard.loot);
    }

    @Test
    void dodging_the_trap_gets_the_hoard_for_free() {
        make_happen(Gamble.DODGES_TRAP);
        TrappedHoard hoard = new TrappedHoard(player);

        choose(hoard, "Grab it");

        assertDamageTaken(0);
        assertCarrying(hoard.loot);
    }

    @Test
    void each_trap_has_its_own_effect() {
        choose(hoard_with(TrappedHoard.Trap.DARTS), "Grab it");
        assertTrue(player.getActive_status_effects().containsKey(player.menial_p));

        choose(hoard_with(TrappedHoard.Trap.BLADES), "Grab it");
        assertTrue(player.getActive_status_effects().containsKey(player.bleed));

        choose(hoard_with(TrappedHoard.Trap.FLAMES), "Grab it");
        assertTrue(player.is_on_fire());
    }

    @Test
    void something_that_weighs_the_same_is_least_likely_to_set_off_the_trap() {
        TrappedHoard hoard = new TrappedHoard(player);
        Item same_weight = item("Same weight");
        same_weight.setWeight(hoard.loot.getWeight());
        Item half_the_weight = item("Half the weight");
        half_the_weight.setWeight(hoard.loot.getWeight() / 2);

        assertEquals(Event.LOWEST_CHANCE, hoard.chance_trap_notices(same_weight), ROUNDING);
        assertEquals(0.5, hoard.chance_trap_notices(half_the_weight), ROUNDING);
    }

    @Test
    void swapping_the_hoard_for_something_loses_that_item() {
        Item hammer = carry("Hammer");
        TrappedHoard hoard = new TrappedHoard(player);

        String first_item = "1";
        choose(hoard, "Swap it", first_item, YES);

        assertDamageTaken(0);
        assertFalse(items_carried().contains(hammer));
        assertCarrying(hoard.loot);
    }

    @Test
    void changing_their_mind_about_a_swap_lets_the_player_choose_again() {
        Item hammer = carry("Hammer");
        TrappedHoard hoard = new TrappedHoard(player);

        choose(hoard, "Swap it", CANCEL, number_of_choice(hoard, "Leave it"));

        assertEquals(List.of(hammer), items_carried());
    }

    @Test
    void taking_a_trap_apart_gets_the_hoard_and_something_to_use_on_an_enemy() {
        player.getIntelligence().setStat_level(Player.HIGH_STAT);
        make_happen(Gamble.DISARMS_TRAP);
        TrappedHoard hoard = hoard_with(TrappedHoard.Trap.DARTS);

        choose(hoard, "[Intelligence]");

        assertDamageTaken(0);
        assertEquals(List.of("Menial Poison", hoard.loot.getName()), names_of_items_carried());
    }

    @Test
    void failing_to_take_a_trap_apart_loses_the_hoard() {
        player.getIntelligence().setStat_level(Player.HIGH_STAT);
        TrappedHoard hoard = new TrappedHoard(player);

        choose(hoard, "[Intelligence]");

        assertDamageTaken(player.percent_of_max_health(hoard.trap.damage_percent_of_max_health));
        assertTrue(items_carried().isEmpty());
    }

    @Test
    void bracing_for_a_trap_takes_half_the_damage_and_nothing_worse() {
        player.getDefence().setStat_level(Player.HIGH_STAT);
        TrappedHoard hoard = hoard_with(TrappedHoard.Trap.DARTS);

        choose(hoard, "[Defence]");

        assertDamageTaken(player.percent_of_max_health(hoard.trap.damage_percent_of_max_health) / 2);
        assertTrue(player.getActive_status_effects().isEmpty());
        assertCarrying(hoard.loot);
    }

    @Test
    void a_player_killed_by_a_trap_does_not_get_the_hoard() {
        set_full_health(player, 1);

        choose(new TrappedHoard(player), "Grab it");

        assertTrue(items_carried().isEmpty());
        assertRemembered("Bob was killed by a trap");
    }

    // ---------------------------------------------------------------- 4. The altar

    @Test
    void accepting_a_bargain_gives_both_the_boon_and_the_drawback() {
        AltarsBargain bargain = new AltarsBargain(player);

        choose(bargain, "Accept");

        assertTrue(player.has(bargain.boon));
        assertTrue(player.has(bargain.getDrawback()));
    }

    @Test
    void refusing_a_bargain_changes_nothing() {
        choose(new AltarsBargain(player), "Refuse");

        assertUnchangedByAltars();
    }

    @Test
    void a_valuable_offering_is_likelier_to_please_and_is_always_lost() {
        Item offering = carry("Hammer");

        String first_item = "1";
        choose(new AltarsBargain(player), "Offer", first_item);

        assertEquals(offering.getValue() / AltarsBargain.VALUE_THAT_IS_SURE_TO_PLEASE, last_chance_of(Gamble.OFFERING_PLEASES), ROUNDING);
        assertTrue(items_carried().isEmpty());
        assertUnchangedByAltars();
    }

    @Test
    void an_offering_that_pleases_the_altar_raises_a_stat_without_a_drawback() {
        carry("Hammer");
        make_happen(Gamble.OFFERING_PLEASES);
        int total_before = total_of_stats();

        String first_item = "1";
        choose(new AltarsBargain(player), "Offer", first_item);

        assertEquals(total_before + AltarsBargain.OFFERING_FLAT_STAT_INCREASE, total_of_stats());
        assertUnchangedByAltars();
    }

    @Test
    void praying_changes_the_price_but_only_once() {
        player.getFaith().setStat_level(Player.HIGH_STAT);
        AltarsBargain bargain = new AltarsBargain(player);
        Drawback first_price = bargain.getDrawback();

        choose(bargain, "[Faith] Pray", number_of_choice(bargain, "Refuse"));

        assertNotEquals(first_price, bargain.getDrawback());
        assertChoices(bargain, "Accept", "Refuse");
    }

    @Test
    void robbing_an_altar_can_bring_its_curse_without_the_boon() {
        player.getFaith().setStat_level(Player.LOW_STAT);
        make_happen(Gamble.CURSED_FOR_ROBBERY);
        AltarsBargain bargain = new AltarsBargain(player);

        choose(bargain, "[Faith]");

        assertEquals(1, items_carried().size());
        assertTrue(player.has(bargain.getDrawback()));
        assertTrue(player.getBoons().isEmpty());
    }

    @Test
    void an_altar_never_offers_a_boon_the_player_already_has() {
        for (Boon boon : List.of(Boon.FIREPROOF, Boon.POISON_PROOF, Boon.BLOODTHIRST)) { player.receive(boon); }
        assertEquals(Boon.STEADY_HAND, new AltarsBargain(player).boon);

        player.receive(Boon.STEADY_HAND);
        assertFalse(new AltarsBargain(player).can_happen());
    }

    // ---------------------------------------------------------------- 5. Boons and drawbacks

    @Test
    void fire_does_not_hurt_somebody_fireproof_and_hurts_twice_as_much_if_they_burn_easily() {
        Enemy rat = rat();
        set_full_health(rat, PLENTY_OF_HEALTH);
        player.receive(Boon.FIREPROOF);
        rat.receive(Drawback.BURNS_EASILY);
        player.set_on_fire();
        rat.set_on_fire();

        player.getCurrent_room().burn(player);
        player.getCurrent_room().burn(rat);

        assertDamageTaken(0);
        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE * Drawback.BURNS_EASILY_FIRE_DAMAGE_MULTIPLIER, health_of(rat));
    }

    @Test
    void somebody_poison_proof_cannot_be_poisoned() {
        player.receive(Boon.POISON_PROOF);

        player.add_status_effect(player.vigorous_p);

        assertTrue(player.getActive_status_effects().isEmpty());
    }

    @Test
    void a_bloodthirsty_player_heals_when_they_kill() {
        player.receive(Boon.BLOODTHIRST);
        set_full_health(player, Character.STARTING_HEALTH);
        player.getHealth().setStat_level(1);
        int healing = player.percent_of_max_health(Boon.BLOODTHIRST_HEALING_PERCENT_OF_MAX_HEALTH_PER_KILL);

        player.feed_on_death();
        assertEquals(1 + healing, health_of(player));

        Darklighter.enemy_defeated(rat());                          // May level them up too, which heals them fully
        assertEquals(2, printed().split("feeds on the death, and heals for " + healing + " hp", -1).length - 1);
    }

    @Test
    void a_steady_hand_misses_less_and_somebody_easy_to_hit_is_missed_less() {
        boolean critical = false;
        Enemy rat = rat();
        rat.setDexterity(ORDINARY_STAT);
        double usual_chance = Fight.miss_chance(player, rat, critical);

        player.receive(Boon.STEADY_HAND);
        assertEquals(usual_chance - Boon.STEADY_HAND_FLAT_MISS_CHANCE_REDUCTION, Fight.miss_chance(player, rat, critical), ROUNDING);

        rat.setAttack(ORDINARY_STAT);
        double rats_usual_chance = Fight.miss_chance(rat, player, critical);
        player.receive(Drawback.EASY_TO_HIT);
        assertEquals(rats_usual_chance - Drawback.EASY_TO_HIT_FLAT_MISS_CHANCE_REDUCTION, Fight.miss_chance(rat, player, critical), ROUNDING);
    }

    @Test
    void healing_does_half_as_much_for_somebody_slow_to_heal() {
        player.receive(Drawback.SLOW_TO_HEAL);
        player.getHealth().setStat_level(1);
        int healing = 10;

        player.gainHealth(healing);

        assertEquals(1 + healing / 2, health_of(player));
    }

    @Test
    void somebody_frail_loses_some_of_their_full_health_once() {
        int health_lost = player.percent_of_max_health(Drawback.FRAIL_MAX_HEALTH_REDUCTION_PERCENT);

        player.receive(Drawback.FRAIL);
        player.receive(Drawback.FRAIL);

        assertEquals(PLENTY_OF_HEALTH - health_lost, player.getMaxHealth().getStat_level());
        assertEquals(PLENTY_OF_HEALTH - health_lost, health_of(player));
    }

    // ---------------------------------------------------------------- 6. Seeing what affects them

    @Test
    void the_player_can_see_their_stats_and_what_affects_them() {
        player.receive(Boon.FIREPROOF);
        player.receive(Drawback.EASY_TO_HIT);
        player.add_status_effect(player.rolled_ankle);

        String character = "c";
        play(character, ENTER);

        assertTrue(printed().contains("Faith         | " + ORDINARY_STAT));
        assertTrue(printed().contains("Rolled Ankle (" + Character.ROLLED_ANKLE_DURATION_IN_TURNS + " turns left)"));
        assertTrue(printed().contains("For good: " + Boon.FIREPROOF.effect + ", " + Drawback.EASY_TO_HIT.effect));
    }

    @Test
    void the_player_can_see_their_health_equipment_and_experience() {
        set_full_health(player, Character.STARTING_HEALTH);
        Weapon club = new Weapon(DB_.getWeapon("Wooden Club"));
        player.setEquipped_weapon(club);

        String character = "c";
        play(character, ENTER);

        assertTrue(printed().contains(Character.STARTING_HEALTH + "/" + Character.STARTING_HEALTH));
        assertTrue(printed().contains("Weapon: Wooden Club (" + club.getDamage() + " damage)"));
        assertTrue(printed().contains(player.xp_progress()));
    }

    @Test
    void the_map_and_the_help_say_how_to_see_the_character() {
        String help = "help";
        play(help, ENTER);

        assertTrue(printed().contains("c → CHARACTER"));
        assertTrue(printed().contains("Character (stats, equipment and what affects you)"));
    }

    // ---------------------------------------------------------------- 7. When events happen

    @Test
    void exploring_can_lead_to_an_event() throws Exception {
        make_happen(Gamble.EVENT_HAS_CHOICES);
        roll_lowest_numbers();                                      // Picks the first event, which is the hole
        type("1", ENTER);

        Darklighter.create_encounter();

        assertTrue(printed().contains("The floor cracks"));
        assertEquals(Darklighter.CHANCE_THAT_EVENT_HAS_CHOICES, last_chance_of(Gamble.EVENT_HAS_CHOICES));
    }

    @Test
    void the_same_event_never_happens_twice_in_a_row() {
        roll_lowest_numbers();

        Event first = Darklighter.dungeon.next_event();
        Event second = Darklighter.dungeon.next_event();

        assertNotEquals(first.getClass(), second.getClass());
    }

    @Test
    void the_event_on_a_bridge_only_happens_once() throws Exception {
        make_happen(Gamble.EVENT_HAS_CHOICES);
        new RoomRiver(player, Direction.SOUTH).enter_room();
        Tile bridge = CENTRE_TILE;
        player.set_current_position(bridge.south().x(), bridge.south().y());
        type("1", ENTER);                                           // Any choice

        step_north();
        assertFalse(player.is_encounter());
        step_south();
        step_north();                                               // Would ask for another choice

        assertEquals(bridge, players_tile());
    }

    // ---------------------------------------------------------------- 8. Reading what happened

    @Test
    void the_map_is_not_shown_until_the_player_has_read_what_happened() {
        make_happen(Gamble.EVENT_HAS_CHOICES, Gamble.JUMPS_CLEAR);
        roll_lowest_numbers();                                      // Picks the first event, which is the hole
        Tile bridge = CENTRE_TILE;
        new RoomRiver(player, Direction.SOUTH).enter_room();
        player.set_current_position(bridge.south().x(), bridge.south().y());
        String step_onto_bridge = "w";
        String jump_clear = "1";
        String what_happened = "They land safely";
        String map = "HEALTH - ";

        play(step_onto_bridge, jump_clear);
        assertTrue(printed().contains(what_happened));
        assertTrue(printed().lastIndexOf(map) < printed().indexOf(what_happened));
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * @param later_answers - to anything the choice leads to
     */
    private void choose(Event event, String start_of_choice, String... later_answers) {
        List<String> answers = new ArrayList<>(List.of(number_of_choice(event, start_of_choice)));
        answers.addAll(List.of(later_answers));
        answers.add(ENTER);
        type(answers.toArray(new String[0]));
        event.happen();
    }

    private static String number_of_choice(Event event, String start_of_choice) {
        List<String> descriptions = descriptions_of_choices(event);
        for (int i = 0; i < descriptions.size(); i++) {
            if (descriptions.get(i).startsWith(start_of_choice)) { return String.valueOf(i + 1); }
        }
        throw new AssertionError("There is no choice '" + start_of_choice + "', only " + descriptions);
    }

    private static List<String> descriptions_of_choices(Event event) {
        return event.choices().stream().map(choice -> without_colour(choice.description())).toList();
    }

    private static void assertChoices(Event event, String... start_of_each) {
        List<String> descriptions = descriptions_of_choices(event);
        assertEquals(start_of_each.length, descriptions.size(), "Choices were " + descriptions);
        for (String start : start_of_each) { number_of_choice(event, start); }
    }

    private TrappedHoard hoard_with(TrappedHoard.Trap trap) {
        Dice.number_roller = (lowest, highest) -> trap.ordinal() + 1;           // Also decides what the loot is
        TrappedHoard hoard = new TrappedHoard(player);
        roll_highest_numbers();
        assertEquals(trap, hoard.trap);
        return hoard;
    }

    private Item carry(String name) {
        Item item = new Item(DB_.NORMAL_ITEM.get(name));
        player.add_to_inventory(item);
        return items_carried().get(items_carried().size() - 1);
    }

    private List<Item> items_carried() { return player.getInventory().return_inventory(); }

    private List<String> names_of_items_carried() { return items_carried().stream().map(Item::getName).toList(); }

    private int total_of_stats() { return player.stats_that_grow().stream().mapToInt(Stat::getStat_level).sum(); }

    private void assertCarrying(Item item) { assertTrue(names_of_items_carried().contains(item.getName())); }

    private void assertUnchangedByAltars() {
        assertTrue(player.getBoons().isEmpty());
        assertTrue(player.getDrawbacks().isEmpty());
    }

    private void assertDamageTaken(int damage) { assertEquals(PLENTY_OF_HEALTH - damage, health_of(player)); }

    private static void assertRemembered(String what) {
        assertTrue(Darklighter.event_log.getEvents().stream().anyMatch(event -> event.toString().contains(what)));
    }
}
