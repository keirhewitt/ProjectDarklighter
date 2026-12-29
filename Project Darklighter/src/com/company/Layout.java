package com.company;

import java.io.Serializable;
import java.util.*;

/**
 * Where each room of a dungeon is. Every room has its own square on a grid, next to the room before it, so walking
 * east through a door always leads to the room to the east
 *
 * One route leads all the way through. Side routes fork off it, and end in a dead end
 */
class Layout implements Serializable {

    record Square(int x, int y) implements Serializable {
        Square next(Direction way) { return new Square(x + way.move_x, y + way.move_y); }
    }

    /**
     * @param before - the room that leads here, null for the first room
     * @param depth - how many rooms the player has been through to get here, including this one
     */
    private record Place(RoomType type, Square square, Direction way_in, Place before, int depth) implements Serializable {
        Place next(RoomType next_type, Direction way_on) {
            return new Place(next_type, square.next(way_on), way_on.opposite(), this, depth + 1);
        }
    }

    static final Direction WAY_INTO_DUNGEON = Direction.SOUTH;

    private final Dice dice = new Dice();
    private final List<Place> places = new ArrayList<>();               // In order of room number, once they are all here

    /**
     * @param route - the types of the rooms on the way through, in order
     * @param side_routes - the same for each side route. Any that don't fit anywhere are left out
     */
    Layout(List<RoomType> route, List<List<RoomType>> side_routes) {
        place_route(route, new Place(route.get(0), new Square(0, 0), WAY_INTO_DUNGEON, null, 1));
        List<Place> forks = places_to_fork_from();
        for (List<RoomType> side_route : side_routes) { add_side_route(side_route, forks); }
        number_rooms_by_depth();
    }

    int get_size() { return places.size(); }

    RoomType type_of(int room_number) { return place(room_number).type; }

    Square square_of(int room_number) { return place(room_number).square; }

    Direction way_into(int room_number) { return place(room_number).way_in; }

    int depth_of(int room_number) { return place(room_number).depth; }

    /**
     * The number of the room that leads to this one. The first room doesn't have one
     */
    int room_before(int room_number) { return places.indexOf(place(room_number).before) + 1; }

    private Place place(int room_number) { return places.get(room_number - 1); }

    /**
     * Places the first of these rooms here, and the rest after it. If they end up surrounded, it goes back and tries another way
     * @return - false if they don't fit here
     */
    private boolean place_route(List<RoomType> route, Place place) {
        if (is_taken(place.square)) { return false; }
        places.add(place);
        List<RoomType> rest = route.subList(1, route.size());
        if (rest.isEmpty() || place_route_after(place, rest)) { return true; }
        places.remove(place);
        return false;
    }

    private boolean place_route_after(Place place, List<RoomType> route) {
        for (Direction way_on : in_random_order(place.type.possible_ways_on(place.way_in))) {
            if (place_route(route, place.next(route.get(0), way_on))) { return true; }
        }
        return false;
    }

    private boolean is_taken(Square square) { return places.stream().anyMatch(place -> place.square.equals(square)); }

    /**
     * Any room between the first and last where the player can turn
     */
    private List<Place> places_to_fork_from() {
        return places.subList(1, places.size() - 1).stream().filter(place -> place.type == RoomType.ORDINARY).toList();
    }

    private void add_side_route(List<RoomType> side_route, List<Place> forks) {
        for (Place fork : in_random_order(forks)) {
            if (place_route_after(fork, side_route)) { return; }
        }
    }

    /**
     * Rooms at the same depth are in a random order, so their numbers don't give away which one is on a side route
     */
    private void number_rooms_by_depth() {
        List<Place> ordered = in_random_order(places);
        ordered.sort(Comparator.comparingInt(Place::depth));
        places.clear();
        places.addAll(ordered);
    }

    private <T> List<T> in_random_order(List<T> choices) {
        List<T> left = new ArrayList<>(choices);
        List<T> ordered = new ArrayList<>();
        while (!left.isEmpty()) { ordered.add(left.remove(dice.manualDiceRoll(left.size()) - 1)); }
        return ordered;
    }
}
