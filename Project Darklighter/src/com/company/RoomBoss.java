package com.company;

/**
 * Boss room - not implemented yet, so nothing is drawn and the player cannot move
 */
public class RoomBoss extends Room {

    public RoomBoss(Player player, Direction way_in) {
        super(player, way_in);
    }

    @Override
    public void print_grid() { }

    @Override
    public boolean can_go(Direction way) { return false; }
}
