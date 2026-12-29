package com.company;

/**
 * A river flows across the middle of this room, between the door the player came in by and the one opposite
 * It can only be crossed at the bridge in the centre, where there is always an encounter
 */
public class RoomRiver extends Room {

    /**
     * When the way in is from the south or north:
     *
     * 0,0     0,1     0,2     0,3     0,4     0,5     0,6
     * < >     < >     < >     |__|    < >     < >     < >
     *
     * ...
     *
     * 3,0     3,1     3,2     3,3     3,4     3,5     3,6
     *  #       #       #      | |      #       #       #
     *
     * ...
     *
     * 6,0     6,1     6,2     6,3     6,4     6,5     6,6
     * < >     < >     < >     |``|    < >     < >     < >
     *
     * When it is from the west or east, the river is 0,3 to 6,3 instead
     */
    public RoomRiver(Player player, Direction way_in) {
        super(player, way_in);
    }

    /**
     * The only one in the room is on the bridge
     */
    @Override
    protected double encounter_chance(int x, int y) { return is_bridge(x, y) ? CERTAIN : 0; }

    private static boolean is_bridge(int x, int y) { return x == MIDDLE && y == MIDDLE; }

    private boolean is_river(int x, int y) {
        return (way_in.is_north_or_south() ? x : y) == MIDDLE && !is_bridge(x, y);
    }

    @Override
    public boolean can_go(Direction way) {
        int x = player.getCurrent_pos_x();
        int y = player.getCurrent_pos_y();
        if (is_river(x + way.move_x, y + way.move_y)) {
            return can_move(false, is_bridge(x, y) ? "is on a bridge, with a flowing river on either side!"
                    : "cannot cross the river, except at the bridge!");
        }
        return super.can_go(way);
    }

    /**
     * Enemies don't cross the bridge either
     */
    @Override
    protected boolean can_walk_on(int x, int y) { return !is_river(x, y) && !is_bridge(x, y) && super.can_walk_on(x, y); }

    /**
     * Anything landing in the river is swept away, unless it lands on the bridge
     */
    @Override
    protected boolean sweeps_away_items_at(int x, int y) { return is_river(x, y); }

    @Override
    protected String controls_line() {
        return "|    Movement:  'w','a','s','d'   |      Inventory: 'i'          |";
    }

    @Override
    protected boolean has_fog_of_war() { return false; }

    @Override
    protected void print_tile(int x, int y, boolean player_here) {
        Object tile = is_river(x, y) ? "░" : check_tile(x, y);
        if (player_here) {
            System.out.print("< "+StyleHelper.YELLOW +"X"+StyleHelper.RESET +" > ");
        } else if (!can_see(x, y)) {
            System.out.print("< "+StyleHelper.BLACK +"#"+StyleHelper.RESET + " > ");
        } else if (is_bridge(x, y)) {
            System.out.print("| " + tile_symbol(x, y, tile) + item_mark(x, y, tile) + "| ");
        } else {
            System.out.print("< " + tile_symbol(x, y, tile) + item_mark(x, y, tile) + "> ");
        }
    }

    public String toString() {
        return "Part of this room's roof has caved in, where the moonlight shines through - it flickers off the\n" +
                "Ripples in the river that flows through the middle of the room. There is a small bridge at\nThe centre of this river " +
                "where a Sphinx guards...\nHow will you fight a Sphinx?";
    }
}
