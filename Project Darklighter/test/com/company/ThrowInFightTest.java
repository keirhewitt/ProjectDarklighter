package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for throwing things in a fight:
 *  1. It takes the player's turn, and what they threw ends up on the ground. Changing their mind costs nothing
 *  2. It can miss, as easily as an attack
 *  3. Something heavy can knock the enemy off balance, and the heavier the likelier. A guard stops that
 *  4. Something alight sets the enemy on fire, even if it's guarding. It burns every turn until the flames go out
 *  5. Oil covers the enemy, so they burn for longer. The flask is used up if it hits
 *  6. Both sides stand on the same tile, so a fire on the ground there hurts the player too
 *  7. A potion does the same to the enemy as to somebody who drinks it, good or bad. It's used up even if it misses
 *
 * Nothing is left to chance here: nobody misses or loses their balance unless the test says so.
 */
class ThrowInFightTest extends GameTest {

    private static final double ROUNDING = 0.0001;
    private static final EnemyMove HARMLESS = EnemyMove.WIND_UP;       // So only fire can hurt anybody
    private static final String FIRST_ITEM = "1";

    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_a_fight_with_nothing_to_throw() {
        make_room_empty();
        leave_nothing_to_chance();
        player.unequip_weapon();
        player.getInventory().return_inventory().clear();
        rat = rat();
        set_full_health(player, PLENTY_OF_HEALTH);
        set_full_health(rat, PLENTY_OF_HEALTH);
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. Taking a turn

    @Test
    void the_enemy_still_attacks_a_player_who_throws_something_light() {
        throw_at_rat(item_weighing(Fight.HEAVY_ENOUGH / 2), EnemyMove.HEAVY_ATTACK);

        assertTrue(health_of(player) < PLENTY_OF_HEALTH);
    }

    @Test
    void something_thrown_lands_on_the_ground_where_they_are_fighting() {
        Item cheese = item("Cheese");

        throw_at_rat(cheese, HARMLESS);

        assertTrue(is_on_the_ground(cheese));
        assertFalse(player.getInventory().return_inventory().contains(cheese));
    }

    @Test
    void only_one_of_a_stack_is_thrown() {
        int cheeses = 3;
        Item cheese = item("Cheese");
        cheese.increaseQuantity(cheeses - 1);

        throw_at_rat(cheese, HARMLESS);

        assertEquals(cheeses - 1, cheese.getQuantity());
    }

    @Test
    void throwing_an_equipped_weapon_leaves_the_player_without_it() {
        Weapon club = new Weapon(DB_.getWeapon("Stone Cudgel"));
        player.setEquipped_weapon(club);

        throw_at_rat(club, HARMLESS);

        assertNotSame(club, player.getEquipped_weapon());
        assertTrue(is_on_the_ground(club));
    }

    @Test
    void a_player_who_changes_their_mind_can_choose_another_move() throws Exception {
        player.add_to_inventory(item("Cheese"));
        type(THROW, CANCEL, BLOCK);

        assertEquals(PlayerMove.BLOCK, fight.choose_player_move());
        assertEquals(1, player.getInventory().return_inventory().size());
    }

    @Test
    void a_player_with_nothing_to_throw_can_choose_another_move() throws Exception {
        type(THROW, BLOCK);

        assertEquals(PlayerMove.BLOCK, fight.choose_player_move());
    }

    // ---------------------------------------------------------------- 2. Missing

    @Test
    void a_throw_is_as_likely_to_miss_as_an_attack() {
        throw_at_rat(item("Cheese"), HARMLESS);

        assertEquals(Fight.miss_chance(player, rat, false), last_chance_of(Gamble.MISS), ROUNDING);
    }

    @Test
    void something_alight_that_misses_does_not_set_the_enemy_on_fire() {
        make_happen(Gamble.MISS);
        Item torch = lit_torch();

        throw_at_rat(torch, HARMLESS);

        assertFalse(rat.is_on_fire());
        assertTrue(is_on_the_ground(torch));
    }

    @Test
    void oil_that_misses_stays_on_the_ground_where_it_can_burn() {
        make_happen(Gamble.MISS);
        Item oil = oil();

        throw_at_rat(oil, HARMLESS);

        assertFalse(rat.is_covered_in_oil());
        assertTrue(is_on_the_ground(oil));
        assertTrue(oil.can_catch_fire());
    }

    // ---------------------------------------------------------------- 3. Something heavy

    @Test
    void an_enemy_knocked_off_balance_by_something_heavy_loses_this_turn_and_the_next() {
        make_happen(Gamble.THROW_UNBALANCES);

        throw_at_rat(item_weighing(Fight.HEAVY_ENOUGH), EnemyMove.HEAVY_ATTACK);

        assertTrue(fight.is_enemy_exposed());
        assertEquals(PLENTY_OF_HEALTH, health_of(player));
        assertEquals(EnemyMove.OFF_BALANCE, fight.next_enemy_move());
    }

    @Test
    void the_heavier_something_is_the_likelier_it_unbalances_the_enemy_up_to_a_limit() {
        double heavier = Fight.HEAVY_ENOUGH * 2;
        double enormous = 1000;

        assertEquals(Fight.HEAVY_ENOUGH * Fight.UNBALANCE_CHANCE_PER_WEIGHT, unbalance_chance(Fight.HEAVY_ENOUGH), ROUNDING);
        assertEquals(heavier * Fight.UNBALANCE_CHANCE_PER_WEIGHT, unbalance_chance(heavier), ROUNDING);
        assertEquals(Fight.MOST_UNBALANCE_CHANCE, unbalance_chance(enormous), ROUNDING);
    }

    @Test
    void something_light_never_unbalances_the_enemy() {
        assertEquals(0, unbalance_chance(Fight.HEAVY_ENOUGH / 2));
    }

    @Test
    void a_guarding_enemy_is_not_unbalanced_by_something_heavy() {
        make_happen(Gamble.THROW_UNBALANCES);

        throw_at_rat(item_weighing(Fight.HEAVY_ENOUGH), EnemyMove.GUARD);

        assertFalse(fight.is_enemy_exposed());
    }

    @Test
    void an_enemy_that_is_already_off_balance_cannot_be_kept_there_by_throwing_more() {
        make_happen(Gamble.THROW_UNBALANCES);

        throw_at_rat(item_weighing(Fight.HEAVY_ENOUGH), EnemyMove.OFF_BALANCE);

        assertFalse(fight.is_enemy_exposed());
    }

    // ---------------------------------------------------------------- 4. Fire

    @Test
    void a_lit_torch_sets_the_enemy_on_fire_until_the_flames_go_out() {
        throw_at_rat(lit_torch(), HARMLESS);
        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE, health_of(rat));

        do_nothing_for_turns(Character.TURNS_ON_FIRE);          // The first has passed, so this is one more than it lasts

        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE * Character.TURNS_ON_FIRE, health_of(rat));
        assertFalse(rat.is_on_fire());
    }

    @Test
    void a_torch_that_is_not_lit_does_not_set_the_enemy_on_fire() {
        throw_at_rat(torch(), HARMLESS);

        assertFalse(rat.is_on_fire());
    }

    @Test
    void a_guard_does_not_stop_fire() {
        throw_at_rat(lit_torch(), EnemyMove.GUARD);

        assertTrue(rat.is_on_fire());
    }

    @Test
    void an_enemy_that_burns_to_death_ends_the_fight() {
        set_full_health(rat, Room.FIRE_DAMAGE);

        throw_at_rat(lit_torch(), HARMLESS);

        assertTrue(rat.hasDied());
        assertTrue(fight.is_over());
    }

    @Test
    void an_enemy_on_fire_keeps_burning_after_the_player_runs_away() {
        rat.set_on_fire();
        Tile far_away = new Tile(0, 0);
        player.getCurrent_room().place_enemy(rat, far_away.x(), far_away.y());

        player.getCurrent_room().tick_and_move_enemies();

        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE, health_of(rat));
    }

    // ---------------------------------------------------------------- 5. Oil

    @Test
    void oil_covers_the_enemy_and_is_used_up() {
        Item oil = oil();

        throw_at_rat(oil, HARMLESS);

        assertTrue(rat.is_covered_in_oil());
        assertFalse(is_on_the_ground(oil));
        assertEquals(PLENTY_OF_HEALTH, health_of(rat));         // It does nothing without fire
    }

    @Test
    void an_enemy_covered_in_oil_burns_for_longer() {
        throw_at_rat(oil(), HARMLESS);
        throw_at_rat(lit_torch(), HARMLESS);
        do_nothing_for_turns(Character.TURNS_ON_FIRE_IN_OIL);

        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE * Character.TURNS_ON_FIRE_IN_OIL, health_of(rat));
        assertTrue(Character.TURNS_ON_FIRE_IN_OIL > Character.TURNS_ON_FIRE);
    }

    @Test
    void oil_makes_an_enemy_who_is_already_on_fire_burn_for_longer() {
        rat.set_on_fire();

        throw_at_rat(oil(), HARMLESS);

        int turns_already_burnt = 1;
        assertEquals(Character.TURNS_ON_FIRE_IN_OIL - turns_already_burnt, rat.getTurns_left_on_fire());
    }

    @Test
    void lit_oil_covers_the_enemy_and_sets_them_on_fire_in_one_throw() {
        Item oil = oil();
        oil.set_alight();

        throw_at_rat(oil, HARMLESS);

        int turns_already_burnt = 1;
        assertEquals(Character.TURNS_ON_FIRE_IN_OIL - turns_already_burnt, rat.getTurns_left_on_fire());
        assertFalse(is_on_the_ground(oil));
    }

    @Test
    void a_fire_on_the_ground_sets_an_enemy_covered_in_oil_on_fire() {
        rat.cover_in_oil();
        drop(burning_cloth());

        do_nothing_for_turns(1);

        assertTrue(rat.is_on_fire());
    }

    // ---------------------------------------------------------------- 6. Fire on the ground

    @Test
    void only_the_enemy_is_hurt_when_a_torch_lands_on_bare_ground() {
        throw_at_rat(lit_torch(), HARMLESS);
        do_nothing_for_turns(Character.TURNS_ON_FIRE);

        assertEquals(PLENTY_OF_HEALTH, health_of(player));
    }

    @Test
    void a_torch_that_lands_on_something_flammable_starts_a_fire_that_hurts_the_player_too() {
        Item cloth = cloth();
        drop(cloth);

        throw_at_rat(lit_torch(), HARMLESS);
        assertTrue(cloth.alight);
        assertEquals(PLENTY_OF_HEALTH, health_of(player));      // It has only just caught fire

        do_nothing_for_turns(1);
        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE, health_of(player));
    }

    @Test
    void an_enemy_on_fire_who_stands_in_a_fire_is_hurt_by_both() {
        drop(burning_cloth());
        rat.set_on_fire();

        do_nothing_for_turns(1);

        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE * 2, health_of(rat));
        assertEquals(PLENTY_OF_HEALTH - Room.FIRE_DAMAGE, health_of(player));
    }

    // ---------------------------------------------------------------- 7. Potions

    @Test
    void a_poison_that_hits_poisons_the_enemy_and_is_used_up() {
        Formula poison = player.get_alchemy().menial_poison;

        throw_at_rat(poison, HARMLESS);

        assertTrue(rat.getActive_status_effects().containsKey(rat.menial_p));
        assertFalse(is_on_the_ground(poison));
    }

    @Test
    void a_potion_that_would_make_the_player_stronger_makes_the_enemy_stronger_instead() {
        Formula might = player.get_alchemy().elixir_of_might;
        int players_strength = player.getStrength().getStat_level();
        int rats_strength = rat.getStrength().getStat_level();

        throw_at_rat(might, HARMLESS);

        assertEquals(rats_strength + might.getAmount_affected(), rat.getStrength().getStat_level());
        assertEquals(players_strength, player.getStrength().getStat_level());
    }

    @Test
    void a_guard_does_not_stop_a_potion() {
        throw_at_rat(player.get_alchemy().menial_poison, EnemyMove.GUARD);

        assertTrue(rat.getActive_status_effects().containsKey(rat.menial_p));
    }

    @Test
    void a_potion_that_misses_breaks_on_the_ground_and_tells_the_player_it_is_wasted() {
        make_happen(Gamble.MISS);
        Formula poison = player.get_alchemy().menial_poison;

        throw_at_rat(poison, HARMLESS);

        assertTrue(rat.getActive_status_effects().isEmpty());
        assertFalse(is_on_the_ground(poison));
        assertTrue(printed().contains("It misses, breaks on the ground and is wasted!"));
    }

    // ---------------------------------------------------------------- Helpers

    /**
     * Chooses the item from the menu and throws it, while the enemy makes this move
     */
    private void throw_at_rat(Item item, EnemyMove enemy_move) {
        player.getInventory().return_inventory().clear();
        player.add_to_inventory(item);
        type(THROW, FIRST_ITEM);
        try {
            fight.play_round(fight.choose_player_move(), enemy_move);
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        }
    }

    private void do_nothing_for_turns(int turns) {
        for (int turn = 0; turn < turns; turn++) { fight.play_round(PlayerMove.BLOCK, HARMLESS); }
    }

    private static double unbalance_chance(double weight) { return Fight.unbalance_chance(item_weighing(weight)); }

    private static Item item_weighing(double weight) {
        Item item = item("Thing");
        item.setWeight(weight);
        return item;
    }

    private static Item torch() { return new Item(DB_.NORMAL_ITEM.get("Torch")); }

    private static Item lit_torch() {
        Item torch = torch();
        torch.set_alight();
        return torch;
    }

    private static Item oil() { return new Item(DB_.NORMAL_ITEM.get("Oil")); }

    private static Item cloth() { return new Item(DB_.NORMAL_ITEM.get("Cloth")); }

    private static Item burning_cloth() {
        Item cloth = cloth();
        cloth.set_alight();
        return cloth;
    }

    private void drop(Item item) { player.getCurrent_room().place_item(item, players_tile().x(), players_tile().y()); }

    private boolean is_on_the_ground(Item item) {
        return player.getCurrent_room().items_at(players_tile().x(), players_tile().y()).contains(item);
    }
}
