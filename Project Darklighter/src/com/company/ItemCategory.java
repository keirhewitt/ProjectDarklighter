package com.company;

import java.util.Comparator;

/**
 * The kinds of item, in the order they are listed: what the player may need in a fight comes first.
 * Each one has its own colour, see Item.colour
 */
enum ItemCategory {
    WEAPON,
    ARMOUR,
    SHIELD,
    HEALING,                    // Food too, as it does the same
    POTION,
    INGREDIENT,
    OTHER,
    GOLD;

    /**
     * By category, and then by the name the player sees, from A to Z
     */
    static final Comparator<Item> INVENTORY_ORDER = Comparator.comparing(ItemCategory::of)
            .thenComparing(Item::getName, String.CASE_INSENSITIVE_ORDER);

    static ItemCategory of(Item item) {
        if (item instanceof Weapon) { return WEAPON; }
        if (item instanceof Shield) { return SHIELD; }          // Before armour, as a shield is a kind of armour
        if (item instanceof Armour) { return ARMOUR; }
        if (item instanceof Formula) { return POTION; }
        if (item instanceof Ingredient) { return INGREDIENT; }
        if (item instanceof Currency) { return GOLD; }
        return item.isHealing_item() ? HEALING : OTHER;
    }
}
