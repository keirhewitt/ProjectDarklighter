package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for how the inventory is listed. MenuTest has the ones for choosing from it:
 *  1. Items are sorted by category, and then by name from A to Z
 *  2. The number next to an item always chooses that item, even if sorting has just moved it
 *  3. Items the player gained since they last opened the inventory have an asterisk, until they have opened it
 */
class InventoryTest extends GameTest {

    private static final String NEW = Inventory.NEW_ITEM_MARK;
    private static final int COLUMN_WIDTH = 20;

    private Inventory inventory;

    @BeforeEach
    void start_with_an_empty_inventory() {
        inventory = player.getInventory();
        inventory.return_inventory().clear();
    }

    // ---------------------------------------------------------------- 1. The order

    @Test
    void items_are_listed_by_category_starting_with_what_the_player_needs_in_a_fight() {
        Item gold = new Currency(1);
        Item hammer = item("Hammer");
        Item holly = new Ingredient(DB_.getIngredient("Holly"));
        Item vial = new Item(DB_.NORMAL_ITEM.get("Vial"));
        Item potion = new Formula(new Ingredient[]{}, "Potion", 1, "A test potion.", Consistency.LIQUID, "health", 1, 1, "+", vial);
        Item apple = new Item(DB_.FOOD.get("Apple"));
        Item shield = DB_.SHIELD.values().iterator().next();
        Item helmet = new Armour(DB_.ARMOUR.get("Iron Helmet"));
        Item mace = new Weapon(DB_.WEAPON.get("Iron Mace"));
        for (Item item : List.of(gold, hammer, holly, potion, apple, shield, helmet, mace)) { inventory.addToInventory(item); }

        assertEquals(List.of(mace, helmet, shield, apple, potion, holly, hammer, gold), inventory.in_order());
    }

    @Test
    void items_in_the_same_category_are_listed_by_name_from_a_to_z_ignoring_capitals() {
        carry("Torch", "cloth", "Hammer", "Bone");

        assertEquals(List.of("Bone", "cloth", "Hammer", "Torch"), names_in_order());
    }

    @Test
    void an_oiled_weapon_keeps_its_name_in_the_inventory() {
        Weapon sword = new Weapon(DB_.getWeapon("Steel Short-Sword"));
        player.add_to_inventory(sword);
        sword.set_contains_formula();

        player.getInventory().display_inventory();

        assertTrue(printed().contains("Steel Short-Sword (oil)"));
    }

    @Test
    void an_ingredient_moves_to_its_place_in_the_list_once_the_player_discovers_its_name() {
        Ingredient basil = new Ingredient(DB_.getIngredient("Basil"));
        Ingredient holly = new Ingredient(DB_.getIngredient("Holly"));
        basil.known = true;
        holly.known = false;                                // So its name is "? ? ?", which comes before any letter
        inventory.addToInventory(basil);
        inventory.addToInventory(holly);
        assertEquals(List.of(holly, basil), inventory.in_order());

        holly.known = true;

        assertEquals(List.of(basil, holly), inventory.in_order());
    }

    // ---------------------------------------------------------------- 2. Choosing by number

    @Test
    void the_number_next_to_an_item_chooses_it_after_the_inventory_is_sorted() {
        carry("Torch", "Bone");
        int number_of_bone = 1;

        inventory.show_all_items();

        assertEquals("Bone", inventory.choose_item(number_of_bone).getName());
    }

    @Test
    void the_number_next_to_an_item_throws_it_in_a_fight_after_the_inventory_is_sorted() {
        carry("Torch", "Bone");
        String number_of_bone = "1";
        type(number_of_bone);

        assertEquals("Bone", IO.choose_item_to_throw().getName());
    }

    // ---------------------------------------------------------------- 3. New items

    @Test
    void a_new_item_has_an_asterisk_the_first_time_the_inventory_is_opened_but_not_the_second() {
        carry("Torch");

        assertTrue(opened_inventory().contains("Torch" + NEW));
        assertFalse(opened_inventory().contains(NEW));
    }

    @Test
    void only_items_gained_since_the_inventory_was_last_opened_have_an_asterisk() {
        carry("Torch");
        opened_inventory();
        carry("Bone");

        String shown = opened_inventory();

        assertTrue(shown.contains("Bone" + NEW));
        assertFalse(shown.contains("Torch" + NEW));
    }

    @Test
    void gaining_more_of_an_item_the_player_already_carries_marks_it_as_new() {
        carry("Torch");
        opened_inventory();
        carry("Torch");

        assertTrue(opened_inventory().contains("Torch" + NEW));
    }

    @Test
    void an_item_that_replaces_another_is_new() {
        Item cloth = item("Cloth");
        inventory.addToInventory(cloth);
        opened_inventory();

        inventory.replace_with(item("Rags"), cloth);

        assertTrue(opened_inventory().contains("Rags" + NEW));
    }

    @Test
    void choosing_what_to_offer_or_swap_does_not_count_as_opening_the_inventory() {
        carry("Torch");

        inventory.show_all_items();

        assertTrue(opened_inventory().contains("Torch" + NEW));
    }

    @Test
    void nothing_the_player_starts_the_game_with_is_new() {
        type(PLAYER_NAME);
        assertThrows(NoSuchElementException.class, Darklighter::newGame);           // It stops at the first command

        List<Item> starting_items = Darklighter.player.getInventory().return_inventory();

        assertFalse(starting_items.isEmpty());
        assertTrue(starting_items.stream().noneMatch(Item::is_new));
    }

    @Test
    void the_name_of_a_new_item_is_as_wide_in_its_column_as_any_other() {
        Item torch = item("Torch");
        assertEquals("Torch" + " ".repeat(COLUMN_WIDTH - "Torch".length()), name_cell(torch));

        torch.set_new(true);

        assertEquals("Torch" + NEW + " ".repeat(COLUMN_WIDTH - ("Torch" + NEW).length()), name_cell(torch));
    }

    // ---------------------------------------------------------------- Helpers

    private void carry(String... names) {
        for (String name : names) { inventory.addToInventory(item(name)); }
    }

    private List<String> names_in_order() { return inventory.in_order().stream().map(Item::getName).toList(); }

    private String opened_inventory() {
        int already_printed = printed().length();
        inventory.display_inventory();
        return printed().substring(already_printed);
    }

    private static String name_cell(Item item) { return without_colour(Inventory.name_cell(item, COLUMN_WIDTH)); }
}
