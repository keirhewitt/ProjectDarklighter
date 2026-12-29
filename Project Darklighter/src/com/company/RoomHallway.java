package com.company;

/**
 * This type of Room contains a single hallway which the player must walk through
 * The hallway may contain an encounter.
 */
public class RoomHallway extends Room {

    public String[][] tiles = new String[7][7];

    /**
              0,0     0,1     0,2     0,3     0,4     0,5     0,6
              <░>     <░>     <░>     |..|    <░>     <░>     <░>

              1,0     1,1     1,2     1,3     1,4     1,5     1,6
              <░>     <░>     <░>     | |     <░>     <░>     <░>

              2,0     2,1     2,2     2,3     2,4     2,5     2,6
              <░>     <░>     <░>     | |     <░>     <░>     <░>

              3,0     3,1     3,2     3,3     3,4     3,5     3,6
              <░>     <░>     <░>     | |     <░>     <░>     <░>

              4,0     4,1     4,2     4,3     4,4     4,5     4,6
              <░>     <░>     <░>     | |     <░>     <░>     <░>

              5,0     5,1     5,2     5,3     5,4     5,5     5,6
              <░>     <░>     <░>     | |     <░>     <░>     <░>

              6,0     6,1     6,2     6,3     6,4     6,5     6,6
              <░>     <░>     <░>    |``|     <░>     <░>     <░>

     * @param player
     */
    public RoomHallway(Player player) {
        super(player);
        create_hallway_room();
        player.set_current_position(6, 3);
        tiles[0][3] = String.valueOf(2);                // Door will always be 0,3 in this room
    }

    /**
     * Return integer value of tile
     * @param x - x co-ord
     * @param y - y co-ord
     * @return
     */
    public int check_tile(int x, int y) {
        return Integer.parseInt(tiles[x][y]);
    }

    @Override
    public void encounter_completed(int x, int y) {
        tiles[x][y] = "0";
    }

    @Override
    protected boolean is_open(int x, int y) {
        return super.is_open(x, y) && y == 3;       // Brick walls on both sides
    }

    @Override
    protected boolean is_visible(int x, int y) { return true; }

    @Override
    protected void print_tile(int x, int y, boolean player_here) {
        if (player_here) {
            System.out.print("| "+StyleHelper.YELLOW +"X"+StyleHelper.RESET +" | ");
        } else if (y == 3 && !is_visible(x, y)) {
            System.out.print("| "+StyleHelper.BLACK +"#"+StyleHelper.RESET + " | ");
        } else if (y == 3) {
            System.out.print("| " + tile_symbol(x, y, tiles[x][y]) + item_mark(x, y, tiles[x][y]) + "| ");
        } else {
            System.out.print("< "+StyleHelper.BLACK +"#"+StyleHelper.RESET + " > ");
        }
    }

    public void create_hallway_room() {
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[0].length; j++) {
                tiles[i][j] = "░";
                if (j == 3) {
                    if (d1.chance_roll() < 0.05) {
                        tiles[i][j] = "1";      // 5% chance for encounter on each tile
                    } else {
                        tiles[i][j] = "0";
                    }
                }
            }
        }

        tiles[6][3] = "2";                      // Door will always be this position for these rooms
    }

    @Override
    public boolean check_north() {
        return can_move(player.getCurrent_pos_x() >= 1, "needs to go through the door to move North!");
    }

    @Override
    public boolean check_south() {
        return can_move(player.getCurrent_pos_x() <= 5, "needs to go through the door to move South!");
    }

    @Override
    public boolean check_east() {
        return can_move(false, "is in a narrow brick hallway, and can move neither East nor West.");
    }

    @Override
    public boolean check_west() {
        return check_east();
    }

    public String toString() {
        return "Before you is a long and narrow hallway, the bricks are old and mossy and\n" +
                "You are unable to see the other side though it\n" +
                "Must end somewhere. As the door shuts behind you,\nIts' echo " +
                "travels along the dark recess in front of you.";
    }
}
