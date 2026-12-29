package com.company;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Dungeon will hold all of the rooms and determine which type of Room will be generated
 * This class will create the 'route' - which determines what Rooms will be placed in what order
 *
 * Dungeon example (initialised at beginning of program):
 *  - Maybe 3 standard rooms and then 1 alt room i.e. 3-1-3-1
 *  - Alt rooms could reveal more of the story?
 *     '+' = Standard Room
 *     'o' = alt room ?
 *
 *
 *
 */
public class Dungeon implements Serializable {

    static final int OUTSIDE = 0;                           // Where the first door leads, instead of to a room
    private static final int SMALL = 7;
    private static final int MEDIUM = 12;
    private static final int LARGE = 20;
    private static final int ROOMS_BETWEEN_RIVERS = 3;
    private static final double HALLWAY_CHANCE = 0.4;

    private ArrayList<Room> dungeon = new ArrayList<>();
    private Dice d1 = new Dice();
    private Player player = null;
    final Layout layout;
    private Class<? extends Event> last_event = null;       // So the same one never happens twice in a row

    public Dungeon(Player player) {
        this.player = player;
        List<RoomType> types = choose_room_types(choose_size());
        layout = new Layout(types);
        create_rooms(types);
        connect_rooms();
        spawn_enemies();
    }

    private int choose_size() {
        if (d1.chance_roll() < 0.33) { return SMALL; }
        return d1.chance_roll() < 0.66 ? MEDIUM : LARGE;
    }

    /**
     * There is a river every few rooms, and never two hallways in a row
     * The first two rooms are always ordinary, and so is the last, as the others only lead somewhere else
     */
    private List<RoomType> choose_room_types(int size) {
        List<RoomType> types = new ArrayList<>(List.of(RoomType.ORDINARY, RoomType.ORDINARY));
        while (types.size() < size - 1) {
            boolean after_hallway = types.get(types.size() - 1) == RoomType.HALLWAY;
            if (types.size() % ROOMS_BETWEEN_RIVERS == 0) {
                types.add(RoomType.RIVER);
            } else {
                types.add(!after_hallway && d1.chance_roll() < HALLWAY_CHANCE ? RoomType.HALLWAY : RoomType.ORDINARY);
            }
        }
        types.add(RoomType.ORDINARY);
        return types;
    }

    private void create_rooms(List<RoomType> types) {
        for (RoomType type : types) { dungeon.add(type.create(player, layout.way_into(dungeon.size() + 1))); }
    }

    /**
     * Going through a door and back again always leads to where the player started
     */
    private void connect_rooms() {
        get_room(1).add_door(Layout.WAY_INTO_DUNGEON, OUTSIDE);
        for (int room_number = 1; room_number < get_size(); room_number++) {
            Direction way_on = layout.way_on_from(room_number);
            get_room(room_number).add_door(way_on, room_number + 1);
            get_room(room_number + 1).add_door(way_on.opposite(), room_number);
        }
    }

    private void spawn_enemies() {
        for (int room_number = 1; room_number <= get_size(); room_number++) {
            get_room(room_number).spawn_enemies(room_number);
        }
    }

    boolean has_visited(int room_number) { return room_number != OUTSIDE && get_room(room_number).has_visited(); }

    String describe_way_to(int room_number) {
        if (room_number == OUTSIDE) { return "the way into the dungeon, now shut"; }
        return has_visited(room_number) ? "leads back to room " + room_number : "not explored yet";
    }

    /**
     * A random event that can happen to the player now
     */
    Event next_event() {
        List<Event> events = new ArrayList<>(List.of(new Hole(player), new TrappedHoard(player), new AltarsBargain(player)));
        events.removeIf(event -> event.getClass() == last_event || !event.can_happen());
        Event next = events.get(d1.manualDiceRoll(events.size()) - 1);
        last_event = next.getClass();
        return next;
    }

    /**
     * Nothing happens in a room until the player has been there
     */
    void rooms_the_player_left_take_a_turn() {
        for (Room room : dungeon) {
            if (room.has_visited() && room != player.getCurrent_room()) { room.take_turn_without_player(); }
        }
    }

    /**
     * Tells the player who died in rooms they have left, and rewards them for it
     */
    void reward_deaths_in_rooms_the_player_left() {
        for (int room_number = 1; room_number <= dungeon.size(); room_number++) {
            for (Enemy enemy : get_room(room_number).take_unrewarded_deaths()) {
                player.getCurrent_room().add_news(enemy.shown_name() + " died in room " + room_number + "!");
                Darklighter.enemy_defeated(enemy);
            }
        }
    }

    public Room get_room(int room_num) {
        return dungeon.get(room_num-1);
    }

    public int get_size() { return dungeon.size(); }

}
