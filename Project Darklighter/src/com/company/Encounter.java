package com.company;

public class Encounter implements java.io.Serializable {

    private final DB_ db_  = new DB_();
    private final Dice d1 = new Dice();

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

    public Item generate_random_item() { return db_.generate_random_normal_item(); }

    public Item generate_food_item() { return db_.generate_food_item(); }
}

