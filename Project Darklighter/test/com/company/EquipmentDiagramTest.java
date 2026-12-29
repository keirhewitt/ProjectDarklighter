package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for the diagram of the player's equipment:
 *  1. It names what is in each slot, or shows that the slot is empty
 *  2. Each part of the figure has the colour of the item worn there, and is grey without one
 *  3. Armour for the head and chest says how worn it is, in red once it's broken
 *  4. It is next to the room map, and nothing pushes its border out of line
 */
class EquipmentDiagramTest extends GameTest {

    private static final String HEAD_SHAPE = "(   )";
    private static final String CHEST_SHAPE = "|_____|";
    private static final String WEAPON_SHAPE = " -+- ";
    private static final String SHIELD_SHAPE = " ___ ";

    private Armour helmet;
    private Armour chest_armour;
    private Weapon mace;
    private Shield shield;

    @BeforeEach
    void start_with_nothing_equipped() {
        helmet = new Armour(DB_.ARMOUR.get("Iron Helmet"));
        chest_armour = new Armour(DB_.ARMOUR.get("Iron Chain-Body"));
        mace = new Weapon(DB_.WEAPON.get("Iron Mace"));
        shield = new Shield(DB_.SHIELD.values().iterator().next());
        player.unequip_weapon();
        player.unequip_shield();
        player.unequip_head_armour();
        player.unequip_chest_armour();
    }

    // ---------------------------------------------------------------- 1. The names

    @Test
    void every_equipped_item_is_named_next_to_its_slot() {
        equip_everything();

        assertTrue(text_shown_for_slot("Head").contains(helmet.getName()));
        assertTrue(text_shown_for_slot("Chest").contains(chest_armour.getName()));
        assertTrue(text_shown_for_slot("Weapon").contains(mace.getName()));
        assertTrue(text_shown_for_slot("Off-hand").contains(shield.getName()));
    }

    @Test
    void every_slot_is_shown_as_empty_when_the_player_has_nothing_but_their_fists() {
        for (String slot : List.of("Head", "Chest", "Weapon", "Off-hand")) {
            assertEquals(slot + " " + EquipmentDiagram.NOTHING, text_shown_for_slot(slot).replaceAll(" +", " "));
        }
    }

    @Test
    void a_name_too_long_for_its_space_is_cut_short() {
        String name = "Antlered Helm";

        assertEquals("Antlered" + EquipmentDiagram.CUT_SHORT, EquipmentDiagram.shorten(name, "Antlered".length() + 1));
        assertEquals(name, EquipmentDiagram.shorten(name, name.length()));
    }

    // ---------------------------------------------------------------- 2. The figure

    @Test
    void each_part_of_the_figure_has_the_colour_of_the_item_worn_there() {
        equip_everything();

        assertDrawn(helmet.colour() + HEAD_SHAPE);
        assertDrawn(chest_armour.colour() + CHEST_SHAPE);
        assertDrawn(mace.colour() + WEAPON_SHAPE);
        assertDrawn(shield.colour() + SHIELD_SHAPE);
    }

    @Test
    void parts_of_the_figure_with_nothing_worn_there_are_grey() {
        assertDrawn(StyleHelper.GREY + HEAD_SHAPE);
        assertDrawn(StyleHelper.GREY + CHEST_SHAPE);
    }

    @Test
    void a_weapon_is_only_drawn_while_it_is_held() {
        player.setEquipped_weapon(mace);
        assertTrue(without_colour(diagram()).contains(WEAPON_SHAPE));

        player.unequip_weapon();

        assertFalse(without_colour(diagram()).contains(WEAPON_SHAPE));
    }

    @Test
    void a_weapon_in_the_off_hand_is_drawn_as_a_weapon_instead_of_a_shield() {
        player.set_off_hand(mace);

        assertDrawn(mace.colour() + WEAPON_SHAPE);
    }

    // ---------------------------------------------------------------- 3. How worn it is

    @Test
    void armour_says_how_much_of_its_durability_is_left() {
        int damage = 1;
        player.equipHeadArmour(helmet);
        helmet.damage_armour(damage);

        int full = helmet.getMax_armour_durability();
        assertTrue(text_shown_for_slot("Head").endsWith((full - damage) + "/" + full));
    }

    @Test
    void broken_armour_shows_its_durability_in_red() {
        player.equipChestArmour(chest_armour);
        int full = chest_armour.getMax_armour_durability();
        assertFalse(diagram().contains(StyleHelper.RED));

        chest_armour.damage_armour(full);

        assertDrawn(StyleHelper.RED + "0/" + full);
    }

    @Test
    void shields_do_not_show_durability_as_they_never_wear_down() {
        player.equip_shield(shield);

        assertTrue(text_shown_for_slot("Off-hand").endsWith(shield.getName()));
    }

    // ---------------------------------------------------------------- 4. Its place on the screen

    @Test
    void every_line_is_equally_wide_whatever_is_equipped() {
        assertEquals(1, number_of_different_widths(), "With nothing equipped");
        equip_everything();
        assertEquals(1, number_of_different_widths(), "With every slot filled");

        for (Armour armour : DB_.ARMOUR.values()) {
            player.equipHeadArmour(armour);
            assertEquals(1, number_of_different_widths(), armour.getName());
        }
    }

    @Test
    void the_diagram_is_next_to_the_room_map() {
        player.equipHeadArmour(helmet);

        player.getCurrent_room().print_grid();

        List<String> map = player.getCurrent_room().map_lines();
        List<String> diagram = new EquipmentDiagram(player).lines();
        assertEquals(map.size(), diagram.size(), "They should end level with each other");
        for (int i = 0; i < map.size(); i++) {
            assertTrue(printed_in_colour().contains(map.get(i) + ScreenPanels.GAP + diagram.get(i)));
        }
    }

    // ---------------------------------------------------------------- Helpers

    private void equip_everything() {
        player.equipHeadArmour(helmet);
        player.equipChestArmour(chest_armour);
        player.setEquipped_weapon(mace);
        player.equip_shield(shield);
    }

    private String diagram() { return String.join("\n", new EquipmentDiagram(player).lines()); }

    private void assertDrawn(String part) { assertTrue(diagram().contains(part)); }

    /**
     * The line for this slot, without its colours or borders
     */
    private String text_shown_for_slot(String slot) {
        return without_colour(diagram()).lines()
                .map(line -> line.replaceAll("^\\| | \\|$", "").strip())
                .filter(line -> line.startsWith(slot))
                .findFirst().orElseThrow();
    }

    private int number_of_different_widths() {
        return without_colour(diagram()).lines().map(String::length).collect(Collectors.toSet()).size();
    }
}
