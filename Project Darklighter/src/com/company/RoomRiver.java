package com.company;

public class RoomRiver extends Room {

    private String[][] alt_tiles = new String[7][7];
    private boolean bridge_encounter_completed = false;
    /**
     * 0,0     0,1     0,2     0,3     0,4     0,5     0,6
     * < >     < >     < >     |__|    < >     < >     < >
     *
     * 1,0     1,1     1,2     1,3     1,4     1,5     1,6
     * < >     < >     < >     < >     < >     < >     < >
     *
     * 2,0     2,1     2,2     2,3     2,4     2,5     2,6
     * < >     < >     < >     < >     < >     < >     < >
     *
     * 3,0     3,1     3,2     3,3     3,4     3,5     3,6
     *  #       #       #      | |      #       #       #
     *
     * 4,0     4,1     4,2     4,3     4,4     4,5     4,6
     * < >     < >     < >     < >     < >     < >     < >
     *
     * 5,0     5,1     5,2     5,3     5,4     5,5     5,6
     * < >     < >     < >     < >     < >     < >     < >
     *
     * 6,0     6,1     6,2     6,3     6,4     6,5     6,6
     * < >     < >     < >     |``|    < >     < >     < >
     *
     * @param player
     */
    public RoomRiver(Player player) {
        super(player);
        create_river_grid();
        player.set_current_position(6, 3);
    }

    public int check_tile(int x, int y) {
        if (is_bridge(x, y)) {
            return bridge_encounter_completed ? 0 : 3;
        } else if ((x==0 || x==6) && y==3) {
            return 2;
        }
        return 0;
    }

    @Override
    public boolean is_encounter(int x, int y) {
        return check_tile(x, y) == 3;
    }

    /**
     * The only one in the room is on the bridge, and it only happens once
     */
    @Override
    public void encounter_completed(int x, int y) {
        super.encounter_completed(x, y);
        if (is_bridge(x, y)) {
            bridge_encounter_completed = true;
            alt_tiles[x][y] = "0";
        }
    }

    private static boolean is_bridge(int x, int y) { return x == 3 && y == 3; }

    @Override
    public boolean check_north() {
        return !river_blocks(player.getCurrent_pos_x() - 1) && player.getCurrent_pos_x() >= 1;
    }

    @Override
    public boolean check_south() {
        return !river_blocks(player.getCurrent_pos_x() + 1) && player.getCurrent_pos_x() <= 5;
    }

    /**
     * River located at x=3, it can only be crossed at the bridge (3,3)
     */
    private boolean river_blocks(int next_x) {
        if (next_x == 3 && player.getCurrent_pos_y() != 3) {
            Message.MISTAKE.show(player.shown_name() + " cannot cross the river, except at the bridge!");
            return true;
        }
        return false;
    }

    @Override
    public boolean check_east() {
        return can_leave_bridge()
                && can_move(player.getCurrent_pos_y() <= 5, "cannot move any further East.");
    }

    @Override
    public boolean check_west() {
        return can_leave_bridge()
                && can_move(player.getCurrent_pos_y() >= 1, "cannot move any further West.");
    }

    private boolean can_leave_bridge() {
        boolean on_bridge = is_bridge(player.getCurrent_pos_x(), player.getCurrent_pos_y());
        return can_move(!on_bridge, "is on a bridge, with a flowing river on either side!");
    }

    /**
     * Create the room, river across the middle with bridge in the centre
     */
    public void create_river_grid() {
        for (int i = 0; i < alt_tiles.length; i++) {
            for (int j = 0; j < alt_tiles[0].length; j++) {
                alt_tiles[i][j] = "0";
                if (i == 3) {
                    alt_tiles[i][j] = "░";
                }
                if (i==3 && j==3) {
                    alt_tiles[i][j] = "3";
                }
            }
        }
        // Door will always be this position for these rooms
        alt_tiles[0][3] = "2";
        alt_tiles[6][3] = "2";
    }

    @Override
    protected boolean can_walk_on(int x, int y) { return x != 3 && super.can_walk_on(x, y); }

    /**
     * Anything landing in the river is swept away, unless it lands on the bridge
     */
    @Override
    protected boolean sweeps_away_items_at(int x, int y) { return x == 3 && y != 3; }

    @Override
    protected String controls_line() {
        return "|    Movement:  'w','a','s','d'   |      Inventory: 'i'          |";
    }

    @Override
    protected boolean is_visible(int x, int y) { return true; }

    @Override
    protected void print_tile(int x, int y, boolean player_here) {
        if (player_here) {
            System.out.print("< "+StyleHelper.YELLOW +"X"+StyleHelper.RESET +" > ");
        } else if (!is_visible(x, y)) {
            System.out.print("< "+StyleHelper.BLACK +"#"+StyleHelper.RESET + " > ");
        } else if (is_bridge(x, y)) {
            System.out.print("| " + tile_symbol(x, y, alt_tiles[x][y]) + item_mark(x, y, alt_tiles[x][y]) + "| ");
        } else {
            System.out.print("< " + tile_symbol(x, y, alt_tiles[x][y]) + item_mark(x, y, alt_tiles[x][y]) + "> ");
        }
    }

    public String toString() {
        return "Part of this room's roof has caved in, where the moonlight shines through - it flickers off the\n" +
                "Ripples in the river that flows through the middle of the room. There is a small bridge at\nThe centre of this river " +
                "where a Sphinx guards...\nHow will you fight a Sphinx?";
    }
}
