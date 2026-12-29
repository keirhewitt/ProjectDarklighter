package com.company;

/**
 * This type of Room contains a single hallway which the player must walk through
 * It runs straight from the door they came in by to the one opposite, so it can go north to south or west to east
 * The hallway may contain an encounter.
 */
public class RoomHallway extends Room {

    private static final double ENCOUNTER_CHANCE = 0.05;        // On each tile of the hallway

    /**
     * When the way in is from the south or north:
     *
              0,0     0,1     0,2     0,3     0,4     0,5     0,6
              <░>     <░>     <░>     |..|    <░>     <░>     <░>

              1,0     1,1     1,2     1,3     1,4     1,5     1,6
              <░>     <░>     <░>     | |     <░>     <░>     <░>

              ...

              6,0     6,1     6,2     6,3     6,4     6,5     6,6
              <░>     <░>     <░>    |``|     <░>     <░>     <░>

     * When it is from the west or east, the hallway is 3,0 to 3,6 instead
     */
    public RoomHallway(Player player, Direction way_in) {
        super(player, way_in);
    }

    @Override
    protected double encounter_chance(int x, int y) { return is_open(x, y) ? ENCOUNTER_CHANCE : 0; }

    /**
     * There are brick walls on both sides
     */
    @Override
    protected boolean is_open(int x, int y) {
        return super.is_open(x, y) && (way_in.is_north_or_south() ? y : x) == MIDDLE;
    }

    @Override
    protected boolean has_fog_of_war() { return false; }

    @Override
    protected void print_tile(int x, int y, boolean player_here) {
        if (player_here) {
            System.out.print("| "+StyleHelper.YELLOW +"X"+StyleHelper.RESET +" | ");
        } else if (!is_open(x, y)) {
            System.out.print("< "+StyleHelper.BLACK +"#"+StyleHelper.RESET + " > ");
        } else if (!can_see(x, y)) {
            System.out.print("| "+StyleHelper.BLACK +"#"+StyleHelper.RESET + " | ");
        } else {
            System.out.print("| " + tile_symbol(x, y, check_tile(x, y)) + item_mark(x, y, check_tile(x, y)) + "| ");
        }
    }

    @Override
    public boolean can_go(Direction way) {
        boolean along_the_hallway = way.is_north_or_south() == way_in.is_north_or_south();
        if (!along_the_hallway) {
            String walls = way.is_north_or_south() ? "neither North nor South" : "neither East nor West";
            return can_move(false, "is in a narrow brick hallway, and can move " + walls + ".");
        }
        return can_move(is_inside_after_moving(way), "needs to go through the door to move " + way.label + "!");
    }

    public String toString() {
        return "Before you is a long and narrow hallway, the bricks are old and mossy and\n" +
                "You are unable to see the other side though it\n" +
                "Must end somewhere. As the door shuts behind you,\nIts' echo " +
                "travels along the dark recess in front of you.";
    }
}
