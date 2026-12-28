package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for menus, and for the items in them:
 *  1. The same key cancels every menu, and the menu says so. Anything else that isn't a choice is asked for again.
 *     Capitals never matter, except in names and notes
 *  2. Cancelling while choosing an attack, weapon or healing item in a fight never costs the player their turn
 *  3. Cancelling an item's options goes back to the inventory, and cancelling the inventory goes back to the map
 *  4. Leaving alchemy always works the first time, and gives back the ingredients
 *  5. Each kind of item has its own colour wherever it's named, and never the player's or an enemy's
 */
class MenuTest extends GameTest {

    private static final String FIRST_CHOICE = "1";
    private static final String NOT_A_CHOICE = "banana";
    private static final int WOUNDED_HEALTH = 5;

    private Enemy rat;
    private Fight fight;

    @BeforeEach
    void start_a_fight_with_one_thing_of_each_kind_to_choose() {
        make_room_empty();
        leave_nothing_to_chance();
        player.getInventory().return_inventory().clear();
        player.add_to_inventory(spare_weapon());
        player.add_to_inventory(healing_item());
        rat = rat();
        set_full_health(player, PLENTY_OF_HEALTH);
        set_full_health(rat, PLENTY_OF_HEALTH);
        fight = new Fight(player, rat);
    }

    // ---------------------------------------------------------------- 1. The same key everywhere

    @Test
    void a_menu_says_how_to_cancel_it() {
        IO.print_menu_with_cancel("Something");

        assertTrue(printed().contains(CANCEL + ". Cancel"));
    }

    @Test
    void commands_mean_the_same_in_capitals_or_lowercase_and_with_spaces_around_them() {
        for (String typed : List.of("inventory", "INVENTORY", "Inventory", "  inventory  ")) {
            type(typed);

            assertEquals("inventory", IO.read_command());
        }
    }

    @Test
    void names_and_notes_keep_their_capitals() {
        String name = "Sir Tester";
        type(name);

        assertEquals(name, IO.read_text());
    }

    @Test
    void anything_that_is_not_a_choice_is_asked_for_again() {
        String too_high = "2";
        type(NOT_A_CHOICE, too_high, FIRST_CHOICE);

        assertEquals(1, IO.read_choice_or_cancel(1));
    }

    @Test
    void picking_something_up_can_be_cancelled() {
        drop(item("Cheese"));
        drop(item("Bread"));
        int carried = player.getInventory().return_inventory().size();
        type(CANCEL);

        IO.pick_up_items();

        assertEquals(carried, player.getInventory().return_inventory().size());
        assertEquals(2, items_here().size());
    }

    @Test
    void quitting_can_be_cancelled_without_saving_or_leaving_the_game() throws Exception {
        type(CANCEL);

        IO.player_quit();                                       // This test only finishes if the game is still running

        assertFalse(printed().contains("Game state saved."));
    }

    // ---------------------------------------------------------------- 2. In a fight

    @Test
    void cancelling_an_attack_a_weapon_or_healing_does_not_use_up_the_turn() {
        for (PlayerMove move : List.of(PlayerMove.ATTACK, PlayerMove.CHANGE_WEAPON, PlayerMove.HEAL)) {
            type(CANCEL);

            boolean took_turn = fight.play_round(move, EnemyMove.HEAVY_ATTACK);

            assertFalse(took_turn, move + " should be cancelled");
            assertEquals(PLENTY_OF_HEALTH, health_of(player), "Rat should not attack after cancelling " + move);
        }
    }

    @Test
    void changing_weapon_in_a_fight_uses_up_the_players_turn() {
        String spare_weapon = FIRST_CHOICE;
        type(spare_weapon);

        boolean took_turn = fight.play_round(PlayerMove.CHANGE_WEAPON, EnemyMove.WIND_UP);

        assertTrue(took_turn);
    }

    @Test
    void cancelling_an_attack_does_not_waste_the_chance_of_a_critical_hit() {
        make_happen(Gamble.ENEMY_FALLS_FOR_FEINT);
        fight.play_round(PlayerMove.FEINT, EnemyMove.GUARD);
        assertTrue(fight.is_enemy_exposed());
        type(CANCEL);

        fight.play_round(PlayerMove.ATTACK, EnemyMove.WIND_UP);

        assertTrue(fight.is_enemy_exposed());
    }

    @Test
    void after_cancelling_the_player_chooses_another_move_against_the_same_enemy_move() throws Exception {
        make_quicker(player, rat);
        make_happen(Gamble.ESCAPE);
        type(ATTACK, CANCEL, HEAL, CANCEL, FLEE);

        fight.run();

        assertTrue(fight.player_fled());
        assertEquals(PLENTY_OF_HEALTH, health_of(player));
    }

    @Test
    void cancelling_healing_keeps_the_item() {
        player.getHealth().setStat_level(WOUNDED_HEALTH);
        type(CANCEL);

        assertFalse(player.show_player_healing_items());

        assertEquals(WOUNDED_HEALTH, health_of(player));
        assertTrue(player.has_healing_items());
    }

    // ---------------------------------------------------------------- 3. The inventory

    @Test
    void cancelling_an_items_options_goes_back_to_the_inventory_and_cancelling_that_leaves_it() throws Exception {
        type(FIRST_CHOICE, CANCEL, CANCEL);

        IO.show_player_inventory(player);

        String inventory_prompt = "Choose an item";
        assertEquals(2, printed().split(inventory_prompt, -1).length - 1);
        assertFalse(printed().contains("Going back to inventory"), "There is nothing new to read, so it shouldn't wait");
    }

    @Test
    void every_kind_of_item_has_options_that_can_be_cancelled() throws Exception {
        for (Item item : one_of_each_kind()) {
            type(CANCEL, CANCEL);

            IO.item_options(item, player);
        }

        assertEquals(one_of_each_kind().size(), printed().split(CANCEL + "\\. Cancel", -1).length - 1);
    }

    @Test
    void cancelling_combining_leaves_both_items_as_they_were() throws Exception {
        String combine = "1";
        Item cloth = item("Cloth", ItemType.ABSORBS);
        Item oil = item("Oil", ItemType.SOAKS);
        player.add_to_inventory(cloth);
        player.add_to_inventory(oil);
        type(combine, CANCEL);

        IO.use_general_item(cloth);

        List<Item> carried = player.getInventory().return_inventory();
        assertTrue(carried.contains(cloth));
        assertTrue(carried.contains(oil));
        assertEquals("Cloth", cloth.getName(), "Soaking it would add to its name");
    }

    // ---------------------------------------------------------------- 4. Alchemy

    @Test
    void leaving_alchemy_works_the_first_time_even_after_mistakes() throws Exception {
        type(NOT_A_CHOICE, NOT_A_CHOICE, CANCEL);

        assertFalse(IO.open_alchemy_crafting());
    }

    @Test
    void leaving_alchemy_works_the_first_time_after_choosing_something_that_cannot_hold_the_potion() throws Exception {
        String craft = "z";
        put_a_recipe_in_the_slots();
        type(craft, FIRST_CHOICE, CANCEL);                      // The first item is a weapon

        assertFalse(IO.open_alchemy_crafting());

        assertTrue(printed().contains("Cannot store"));
        assertNull(player.get_alchemy().getIngredient(1), "The ingredients should be taken out again");
    }

    @Test
    void choosing_an_ingredient_can_be_cancelled() throws Exception {
        player.add_to_inventory(ingredient());
        String first_slot = "1";
        type(first_slot, CANCEL, CANCEL);

        IO.open_alchemy_crafting();

        assertEquals(1, printed().split("Select an ingredient", -1).length - 1);
    }

    // ---------------------------------------------------------------- 5. Item colours

    @Test
    void each_kind_of_item_has_its_own_colour() {
        Set<String> colours = new HashSet<>();
        for (Item item : one_of_each_kind()) { colours.add(item.colour()); }

        assertEquals(one_of_each_kind().size(), colours.size());
    }

    @Test
    void no_item_has_the_colour_of_the_player_or_an_enemy() {
        for (Item item : one_of_each_kind()) {
            assertNotEquals(StyleHelper.GREEN, item.colour(), item.getName());
            assertNotEquals(StyleHelper.RED, item.colour(), item.getName());
        }
    }

    @Test
    void items_have_their_colour_in_the_inventory_and_in_messages() {
        Item food = healing_item();
        String coloured_name = food.colour() + food.getName();

        player.display_inventory();
        assertTrue(printed_in_colour().contains(coloured_name));

        assertTrue(IO.item_label(food).contains(coloured_name));
    }

    @Test
    void ingredients_have_their_colour_in_the_alchemy_slots() {
        Ingredient holly = ingredient();
        player.get_alchemy().setIngredient(1, holly);

        player.get_alchemy().alchemy_crafting_UI();

        assertTrue(printed_in_colour().contains(holly.colour() + holly.getName()));
    }

    @Test
    void colours_do_not_push_the_columns_of_the_inventory_out_of_line() {
        one_of_each_kind().forEach(player::add_to_inventory);
        int before = printed().length();

        player.display_inventory();

        Set<Integer> widths = new HashSet<>();
        printed().substring(before).lines().forEach(line -> widths.add(line.length()));
        assertEquals(1, widths.size(), "Every line of the table should be as wide as the others");
    }

    // ---------------------------------------------------------------- Helpers

    private static List<Item> one_of_each_kind() {
        Item vial = new Item(DB_.NORMAL_ITEM.get("Vial"));
        Formula potion = new Formula(new Ingredient[]{}, "Potion", 1, "A test potion.", Consistency.LIQUID, "health", 1, 1, "+", vial);
        return List.of(spare_weapon(), new Armour(DB_.ARMOUR.get("Iron Helmet")), DB_.SHIELD.values().iterator().next(),
                healing_item(), ingredient(), potion, new Currency(1), item("Hammer"));
    }

    private static Weapon spare_weapon() { return new Weapon(DB_.WEAPON.get("Iron Mace")); }

    private static Item healing_item() {
        double weight = 0.1;
        int value = 1;
        int healing_amount = 1;
        return new Item("Apple", "A test item.", weight, value, true, healing_amount, new ItemType[]{ItemType.NA});
    }

    private static Ingredient ingredient() { return new Ingredient(DB_.getIngredient("Holly")); }

    private void put_a_recipe_in_the_slots() {
        Alchemy alchemy = player.get_alchemy();
        Ingredient[] recipe = alchemy.menial_poison.getRecipe();
        for (int i = 0; i < recipe.length; i++) { alchemy.setIngredient(i + 1, recipe[i]); }
    }

    private void drop(Item item) { player.getCurrent_room().place_item(item, players_tile().x(), players_tile().y()); }

    private List<Item> items_here() { return player.getCurrent_room().items_at(players_tile().x(), players_tile().y()); }
}
