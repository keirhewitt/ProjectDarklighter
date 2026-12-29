package com.company;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class Encounter implements java.io.Serializable {

    private final DB_ db_  = new DB_();
    private final Dice d1 = new Dice();
    static final int STASH_PICKED_FROM = 3;                 // The best of this many weapons, or this much armour

    public Enemy generate_enemy(Player player, int room) {
        Trait race = Trait.RACES[d1.manualDiceRoll(Trait.RACES.length) - 1];
        Trait size = Trait.SIZES[d1.manualDiceRoll(Trait.SIZES.length) - 1];

        Enemy enemy = new Enemy(db_.generate_enemy_name(), race.getLooks(), player, room);
        enemy.set_looks(race, size);
        return enemy;
    }

    public Item generate_valuable_item() {
        return db_.return_random_valuable_item();
    }

    public Item generate_random_healing_item() {
        return db_.return_random_healing_item();
    }

    public Weapon generate_random_weapon() { return db_.return_random_weapon(); }

    public Altar generate_random_altar() { return db_.return_random_altar_item(); }

    public Armour generate_random_armour() { return db_.return_random_armour_item(); }

    /**
     * What somebody left at a dead end: a good weapon or piece of armour, and something to heal with
     */
    List<Item> generate_stash() {
        boolean is_weapon = d1.manualDiceRoll(2) == 1;
        Item equipment = is_weapon
                ? best_of(STASH_PICKED_FROM, this::generate_random_weapon, Comparator.comparingInt(weapon -> weapon.getDamage().highest()))
                : best_of(STASH_PICKED_FROM, this::generate_random_armour, Comparator.comparingInt(Armour::getDefence_rating));
        return List.of(equipment, generate_random_healing_item());
    }

    private static <T> T best_of(int how_many, Supplier<T> generator, Comparator<T> comparator) {
        return Collections.max(Stream.generate(generator).limit(how_many).toList(), comparator);
    }

    /**
     * Things made to hold a flame, like a torch, never burn away. Anything else does
     */
    Item generate_lit(String name) {
        Item light = new Item(DB_.NORMAL_ITEM.get(name));
        light.set_alight();
        return light;
    }

    public Item generate_random_item() { return db_.generate_random_normal_item(); }

    public Item generate_food_item() { return db_.generate_food_item(); }
}

