package com.company;

/**
 * Boss room - not implemented yet, so nothing is drawn and the player cannot move
 */
public class RoomBoss extends Room {

    public RoomBoss(Player player) {
        super(player);
    }

    @Override
    public void print_grid() { }

    @Override
    public boolean check_north() { return false; }

    @Override
    public boolean check_east() { return false; }

    @Override
    public boolean check_west() { return false; }

    @Override
    public boolean check_south() { return false; }
}
