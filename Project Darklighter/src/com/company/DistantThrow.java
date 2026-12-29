package com.company;

/**
 * Something the player throws across the room, at the first enemy in the way. It does the same to them as in a fight,
 * except that it's too far away to knock them off balance.
 * What happened is shown under the map, next to where it landed
 */
class DistantThrow {

    private final Player player;
    private final Room room;
    private final Item item;
    private final int distance;             // How far it goes, in tiles
    private final int landing_x;
    private final int landing_y;
    private final Enemy enemy;              // On the tile where it lands, or null

    /**
     * @param direction - 'w', 'a', 's' or 'd'
     */
    DistantThrow(Player player, Item item, String direction) {
        this.player = player;
        this.room = player.getCurrent_room();
        this.item = item;

        int move_x = direction.equals("w") ? -1 : direction.equals("s") ? 1 : 0;
        int move_y = direction.equals("a") ? -1 : direction.equals("d") ? 1 : 0;
        int from_x = player.getCurrent_pos_x();
        int from_y = player.getCurrent_pos_y();
        distance = room.throw_distance(from_x, from_y, move_x, move_y, IO.throw_range(item));
        landing_x = from_x + move_x * distance;
        landing_y = from_y + move_y * distance;
        enemy = room.enemy_at(landing_x, landing_y);
    }

    void resolve() {
        if (hits_an_enemy()) {
            hit_enemy();
        } else if (room.sweeps_away_items_at(landing_x, landing_y)) {
            tell(" splashes into the river and is swept away.");
        } else if (item.breaks_on_the_ground()) {
            tell(who_it_missed(",") + (hit_the_wall() ? " breaks against the wall" : " breaks on the ground") + " and is wasted!");
        } else {
            fall_to_the_ground();
        }
    }

    private boolean hits_an_enemy() { return enemy != null && !Fight.throw_misses(player, enemy, room.d1); }

    private boolean hit_the_wall() { return distance == 0; }

    private void hit_enemy() {
        if (!item.shatters()) {
            tell(" hits " + enemy.shown_name() + " and falls at their feet.");
            room.place_item(item, landing_x, landing_y);
        }
        enemy.get_hit_by(item, player, room::add_news);
        if (!enemy.hasDied()) { room.search_for_player(enemy); }
    }

    private void fall_to_the_ground() {
        room.place_item(item, landing_x, landing_y);
        if (enemy != null) {
            tell(who_it_missed("") + " and falls at their feet.");
        } else if (hit_the_wall()) {
            tell(" hits the wall and falls at " + player.shown_name() + "'s feet.");
        } else {
            tell(" lands " + distance + (distance == 1 ? " step" : " steps") + " away.");
        }
    }

    private String who_it_missed(String punctuation) {
        return enemy == null ? "" : " misses " + enemy.shown_name() + punctuation;
    }

    private void tell(String what_it_does) { room.add_news(IO.item_label(item) + what_it_does); }
}
