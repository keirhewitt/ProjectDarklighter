package com.company;

public class ArmourDefinitions {

    public static void registerAll() {

        DB_.registerArmour("tunic",
                new Armour("Tunic",
                        "Torn cloth rags, these won't protect against anything.",
                        1.2, 3, 0, 1, 0.00,
                        false, true,
                        new ItemType[]{ItemType.ABSORBS}));

        DB_.registerArmour("studded_leather_body",
                new Armour("Studded Leather Body",
                        "Tough animal hide, crafted for protection.",
                        2.4, 20, 3, 10, 1.025,
                        false, true,
                        new ItemType[]{ItemType.ABSORBS}));

        DB_.registerArmour("bronze_body",
                new Armour("Bronze Plated Body Armour",
                        "Forged bronze armour, made for battle.",
                        4.75, 45, 5, 30, 1.28,
                        false, true,
                        new ItemType[]{ItemType.SHAPES}));

         DB_.registerArmour("Sheepskin Hat",
                new Armour("Sheepskin Hat",
                        "Provides some protection, against the wind",
                        0.9, 6, 1,3, 1.012,
                        true, false,
                        new ItemType[]{ItemType.ABSORBS}));

        DB_.registerArmour("Iron Chain-Body",
                new Armour("Iron Chain-Body",
                        "Iron link armour - mitigates effects of attacks from sharp weapons",
                        2.7, 34, 5, 24, 1.07, false,
                        true,
                        new ItemType[]{ItemType.SHAPES}));

        DB_.registerArmour("Bronze Helm",
                new Armour("Bronze Helm",
                        "War helmet, cast in bronze",
                        2.1, 23, 4, 17, 1.085, true,
                        false,
                        new ItemType[]{ItemType.SHAPES}));

        DB_.registerArmour("Wynswood-Bark Cuirass",
                new Armour("Wynswood-Bark Cuirass",
                        "Tough bark, native to the region - fastened into a sturdy armour",
                        3.2, 38, 5,28, 1.027, false,
                        true,
                        new ItemType[]{ItemType.ABSORBS}));

        DB_.registerArmour("Hunter's Leather Coat",
                new Armour("Hunter's Leather Coat",
                        "Designed for a rough life in the wilderness",
                        1.8, 12, 2, 8, 1.03, false,
                        true,
                        new ItemType[]{ItemType.ABSORBS}));

        DB_.registerArmour("Mail Coif",
                new Armour("Mail Coif",
                        "Chain link headress, protecting from dangerous slashes",
                        1.9, 21, 3, 17, 1.05,
                        true, false,
                        new ItemType[]{ItemType.ABSORBS}));

        DB_.registerArmour("Plate Brigandine",
                new Armour("Plated Brigandine",
                        "Tough, battle-ready armour for withstanding the throes of war",
                        5.2, 56, 6, 38, 1.32,
                        false, true,
                        new ItemType[]{ItemType.SHAPES}));

        DB_.registerArmour("Scale Aventail",
                new Armour("Scale Aventail",
                        "Scaled armour piece safeguards the neck and head",
                        1.7, 16, 2, 12, 1.055,
                        true, false,
                        new ItemType[]{ItemType.ABSORBS}));

        DB_.registerArmour("Troll Hide Gambeson",
                new Armour("Troll Hide Gambeson",
                        "Coated armour made from resilient troll's hide",
                        2.8, 30, 4, 30, 1.015,
                        false, true,
                        new ItemType[]{ItemType.ABSORBS}));

        DB_.registerArmour("Iron Helmet",
                new Armour("Iron Helmet",
                        "Cast Iron head armour, durable and rigid",
                        2.0, 29, 5, 23, 1.065,
                        true, false,
                        new ItemType[]{ItemType.SHAPES}));

        DB_.registerArmour("Wynswood-Bark Antlered Helm",
                new Armour("Wynswood-Bark Antlered Helm",
                        "War helmet with giant antlers, made from Wynswood-Bark. Robust and long-lasting.",
                        1.9, 30, 4, 30, 1.15,
                        true, false,
                        new ItemType[]{ItemType.ABSORBS}));

        // Shields
        DB_.registerShield(new Shield("Steel Round Shield", "A sturdy shield made from steel.", 2.3,
                38, 4, 20, 8.0));
        DB_.registerShield(new Shield("Bronze Buckler", "Small and reliable bronze shield.", 1.85,
                22, 2, 15, 2.5));
        DB_.registerShield(new Shield("Iron Kite Shield", "Relaible kite-shield, made from iron.", 2.3,
                30, 3, 18, 4.0));
        DB_.registerShield(new Shield("Iron Buckler", "Small iron buckler, great for movement.", 1.9,
                32, 4, 15, 4.5));
        DB_.registerShield(new Shield("Wynswood Kite-Shield", "Resilient Wynswood fashioned into a kite-shield",  2.5,
                46, 6, 30, 9.5));
    }
}
