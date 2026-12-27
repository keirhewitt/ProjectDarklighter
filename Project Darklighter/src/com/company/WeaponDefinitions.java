package com.company;

public class WeaponDefinitions {
    public static void registerAll() {
        DB_.registerWeapon("Steel Dagger",
                new Weapon("Steel Dagger",
                        "Well burnished dagger with a small diamond pommel at the foot of the hilt.",
                        AttackType.STAB,
                        1.4, new DamageDice(1, 4, 0),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Bronze Short-Sword",
                new Weapon("Bronze Short-Sword",
                        "Slightly rusted bronze sword - straight cross-guard and leather-wrapped hilt.",
                        AttackType.SLASH,
                        1.8, new DamageDice(1, 4, 1),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Steel Short-Sword",
                new Weapon("Steel Short-Sword",
                        "A staple of many Knights, milled steel fashioned into a 24 inch point with a weighted cross-guard",
                        AttackType.SLASH,
                        1.95, new DamageDice(1, 4, 2),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Iron Flail",
                new Weapon("Iron Flail",
                        "Vicious spiked ball, attached to a wooden handle by a linked chain.",
                        AttackType.CRUSH,
                        2.24, new DamageDice(1, 6, 0),
                        new ItemType[]{ItemType.HITS}));

        DB_.registerWeapon("Stone Cudgel",
                new Weapon("Stone Cudgel",
                        "",
                        AttackType.CRUSH,
                        3.89, new DamageDice(1, 6, 0),
                        new ItemType[]{ItemType.HITS}));

        DB_.registerWeapon("Wooden Club",
                new Weapon("Wooden Club",
                        "",
                        AttackType.CRUSH,
                        1.34, new DamageDice(1, 5, 0),
                        new ItemType[]{ItemType.HITS}));

        DB_.registerWeapon("Iron Falchion",
                new Weapon("Iron Falchion",
                        "Worn iron blade, angled by the finest smiths into an atypical profile.",
                        AttackType.SLASH,
                        1.75, new DamageDice(1, 4, 1),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Steel Tanto",
                new Weapon("Steel Tanto",
                        "",
                        AttackType.SLASH,
                        1.65, new DamageDice(1, 5, 1),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Steel Long-Sword",
                new Weapon("Steel Long-Sword",
                        "",
                        AttackType.SLASH,
                        2.15, new DamageDice(1, 6, 1),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Bone Shiv",
                new Weapon("Bone Shiv",
                        "", AttackType.STAB,
                        1.25, new DamageDice(1, 3, 0),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Bronze Falchion",
                new Weapon("Bronze Falchion",
                        "",
                        AttackType.SLASH,
                        1.60, new DamageDice(1, 4, 1),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Iron Mace",
                new Weapon("Iron Mace",
                        "",
                        AttackType.CRUSH,
                        2.24, new DamageDice(2, 3, 0),
                        new ItemType[]{ItemType.HITS}));

        DB_.registerWeapon("Bronze Mace",
                new Weapon("Bronze Mace",
                        "",
                        AttackType.CRUSH,
                        2.16, new DamageDice(2, 2, 1),
                        new ItemType[]{ItemType.HITS}));

        DB_.registerWeapon("Steel Falchion",
                new Weapon("Steel Falchion",
                        "",
                        AttackType.SLASH,
                        2.25, new DamageDice(2, 3, 1),
                        new ItemType[]{ItemType.CUTTER}));

        DB_.registerWeapon("Bone Cudgel",
                new Weapon("Bone Cudgel",
                        "",
                        AttackType.CRUSH,
                        2.45, new DamageDice(1, 5, 0),
                        new ItemType[]{ItemType.HITS}));

        DB_.registerWeapon("Iron Pickaxe",
                new Weapon("Iron Pickaxe",
                        "",
                        AttackType.STAB,
                        3.50, new DamageDice(1, 2, 1),
                        new ItemType[]{ItemType.CUTTER}));
    }
}
