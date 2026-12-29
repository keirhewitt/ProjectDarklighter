package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for how the tiles of a room are drawn. LightTest has the ones for light and fog of war:
 *  1. A free tile is a quiet symbol, the same one as in the legend
 *  2. Anything on a free tile is drawn instead of that symbol
 */
class RoomMapTest extends GameTest {

    private Room room;

    @BeforeEach
    void start_in_an_empty_room() {
        room = new Room(player);
        room.enter_room();
        make_room_empty();
    }

    @Test
    void a_free_tile_is_drawn_with_the_symbol_that_the_legend_explains() {
        assertEquals(Room.FREE_TILE_SYMBOL, symbol_beside_player());

        room.print_grid();
        assertTrue(printed().contains(Room.FREE_TILE_SYMBOL + " → FREE TILE"));
    }

    @Test
    void an_item_is_drawn_instead_of_the_free_tile_it_lies_on() {
        place_beside_player(item("Cheese"));

        assertEquals("*", symbol_beside_player());
    }

    @Test
    void a_fire_is_drawn_instead_of_the_free_tile_it_burns_on() {
        Item cloth = item("Cloth", ItemType.FUEL);
        cloth.set_alight();
        place_beside_player(cloth);

        assertEquals("^", symbol_beside_player());
    }

    // ---------------------------------------------------------------- Helpers

    private Tile beside_player() { return players_tile().north(); }

    private void place_beside_player(Item item) { room.place_item(item, beside_player().x(), beside_player().y()); }

    /**
     * Without its colour
     */
    private String symbol_beside_player() {
        Tile tile = beside_player();
        return room.tile_symbol(tile.x(), tile.y(), room.check_tile(tile.x(), tile.y())).replaceAll("\u001B\\[[0-9;]*m", "");
    }
}
