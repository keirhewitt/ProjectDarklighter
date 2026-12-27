package com.company;

public class ItemDefinitions {
    public static void registerAll() {
        DB_.registerItem(
                "Rags",
                new Item("Rags", "Sufficient for a desparate situation.",0.11,
                        6, true,3,
                        new ItemType[]{ ItemType.FUEL,ItemType.ABSORBS, ItemType.WRITABLE, ItemType.SPLITS, ItemType.POUCH })
        );
        DB_.registerItem(
                "Bandage",
                new Item("Bandage", "Simple bandage for healing wounds", 0.12,
                        20, true, 3,new ItemType[]{ItemType.FUEL,ItemType.ABSORBS,ItemType.WRITABLE,ItemType.SPLITS,ItemType.POUCH})
        );
        DB_.registerItem(
                "Salve",
                new Item("Salve", "Particularly potent healing ointment", 0.06,
                        35, true, 5,new ItemType[]{ItemType.NA})
        );
        DB_.registerItem(
                "Tourniquet",
                new Item("Tourniquet", "Provides more healing than a common bandage", 0.18,
                        28, true, 6,new ItemType[]{ItemType.FUEL,ItemType.ABSORBS,ItemType.WRITABLE,ItemType.POUCH})
        );
        DB_.registerItem(
                "Sage",
                new Item("Sage", "...", 0.03, 34, true,
                        5,new ItemType[]{ItemType.NA})
        );

        DB_.registerItem(
                "Brooch",
                new Item("Silver Brooch", "An aristocrat's adornment.", 0.14,
                        120, false, 0,new ItemType[]{ItemType.NA})
        );
        DB_.registerItem(
                "Sapphire",
                new Item("Sapphire", "A precious gem.", 0.21,
                        145, false, 0,new ItemType[]{ItemType.SPLITS})
        );
        DB_.registerItem(
                "Warrant",
                new Item("Royal Warrant", "The Baron hereby declares, the party in possession of this warrant is to be granted a temporary easement within (certain place)",
                        0.03, 160, false, 0,new ItemType[]{ItemType.FUEL,ItemType.PAPYRUS,ItemType.WRITABLE,ItemType.SPLITS})
        );
        DB_.registerItem(
                "Antique Plate",
                new Item("Antique Plate", "Very expensive dining equipment.", 0.19,
                        115, false, 0,new ItemType[]{ItemType.SPLITS})
        );
        DB_.registerItem(
                "Amethyst",
                new Item("Amethyst Gem", "Piercing purple glow emanates from this gem.", 0.11,
                        235, false, 0,new ItemType[]{ItemType.SPLITS})
        );
        DB_.registerItem(
                "Inscribed Ring",
                new Item("Inscribed Ring", "The inscription has faded over time, though the value of this artefact will have risen",
                        0.06, 95, false, 0,new ItemType[]{ItemType.NA})
        );
        DB_.registerItem(
                "Painted Jug",
                new Item("Painted Jug", "Perhaps an ancient ritualistic ceremony item..", 0.25,
                        190, false, 0,new ItemType[]{ItemType.CONTAINER,ItemType.SPLITS})
        );
        DB_.registerItem(
                "Stitched Cloth",
                new Item("Stitched Vicuna Cloth", "Extremely rare cloth, sought after by even the richest of individuals",
                        0.05, 300, false, 0,new ItemType[]{ItemType.FUEL,ItemType.ABSORBS,ItemType.WRITABLE,ItemType.POUCH})
        );
        DB_.registerItem(
                "Gniousch Wine",
                new Item("Gniousch Wine", "High-Brow wine, consumed by the upper class.", 0.7,
                        135, false, 0,new ItemType[]{ItemType.SOAKS})
        );
        DB_.registerItem(
                "Antique Coin",
                new Item("Antique Coin", "Etched with the image of Plutus.", 0.08,
                        180, false, 0,new ItemType[]{ItemType.NA})
        );
        DB_.registerItem(
                "Emerald",
                new Item("Emerald", "Bright polished jewel", 0.10, 180,
                        false, 0,new ItemType[]{ItemType.SPLITS})
        );

        // Normal items
        DB_.registerNormalItem(new Item("Vial","Glass vial for holding liquid solution samples.", 0.12,
                12, false, 0,new ItemType[]{ItemType.CONTAINER,ItemType.SPLITS}));
        DB_.registerNormalItem(new Item("Scrap of Paper","Mostly for scribbling notes.", 0.004,
                5, false, 0,new ItemType[]{ItemType.FUEL,ItemType.PAPYRUS,ItemType.WRITABLE,ItemType.SPLITS}));
        DB_.registerNormalItem(new Item("Cloth","Used widely for common clothing and washing, also for lining " +
                "armoured plates.", 0.002, 14, false, 0,new ItemType[]{ItemType.SPLITS,ItemType.ABSORBS,ItemType.WRITABLE,ItemType.FUEL}));
        DB_.registerNormalItem(new Item("Dull Knife","A used knife with a dulled edge, still capable of cutting " +
                "relatively fragile items", 0.21, 3, false, 0, new ItemType[]{ItemType.CUTTER}));
        DB_.registerNormalItem(new Item("Tea","A small, metallic container of tea leaves.", 0.09,
                20, false, 0,new ItemType[]{ItemType.SOAKS}));
        DB_.registerNormalItem(new Item("Oil","A flask of lamp oil. Whatever soaks it up will burn.", 0.3,
                16, false, 0,new ItemType[]{ItemType.SOAKS,ItemType.FUEL}));
        DB_.registerNormalItem(new Item("Fork","What's a fork doing here?",0.093,
                2, false, 0,new ItemType[]{ItemType.CUTTER}));
        DB_.registerNormalItem(new Item("Wooden Bowl","Belongs in a kitchen.", 0.11,
                4, false, 0,new ItemType[]{ItemType.FUEL,ItemType.SPLITS,ItemType.CONTAINER,ItemType.WRITABLE}));
        DB_.registerNormalItem(new Item("Lockpick","This should ease the process of kleptomania, as long as you don't get caught.",0.016,
                14, false, 0,new ItemType[]{ItemType.NA}));
        DB_.registerNormalItem(new Item("Saw", "Very useful tool in specific scenarios.",0.32,
                19, false, 0,new ItemType[]{ItemType.CUTTER}));
        DB_.registerNormalItem(new Item("Hammer","For bending and shaping metal",1.4,
                23, false, 0,new ItemType[]{ItemType.HITS}));
        DB_.registerNormalItem(new Item("Basket","Accessible storage, or for decoration.",1.1,
                22, false, 0,new ItemType[]{ItemType.FUEL,ItemType.POUCH,ItemType.SPLITS}));
        DB_.registerNormalItem(new Item("Candlestick","This won't provide too much light, better to get a torch for exploring ruins.",0.084,
                4, false, 0,new ItemType[]{ItemType.FLAME,ItemType.FUEL}));
        DB_.registerNormalItem(new Item("Torch","Emanates a large glow, lighting up your immediate surroundings.", 0.14,
                20, false, 0,new ItemType[]{ItemType.FLAME,ItemType.FUEL}));
        DB_.registerNormalItem(new Item("Quill", "Writing tool made from a moulted flight feather, some surfaces can be written on, and perhaps there are things better remembered.", 0.085,
                26, false, 0, new ItemType[]{ItemType.FUEL,ItemType.WRITES,ItemType.SPLITS}));
        DB_.registerNormalItem(new Item("Inkwell","small jar made of pewter, used for holding ink in a place convenient for the person who is writing.",0.011,
                31, false, 0, new ItemType[]{ItemType.SOAKS,ItemType.CONTAINER}));

        // Food
        DB_.registerFood(new Item("Apple","A small red apple.",0.08,
                9, true, 3,new ItemType[]{ItemType.SPLITS}));
        DB_.registerFood(new Item("Peach","Freshly ripened peach.",0.04,
                13, true, 5,new ItemType[]{ItemType.SPLITS}));
        DB_.registerFood(new Item("Half Loaf","Common half loaf of rye bread.", 0.17,
                20, true, 6,new ItemType[]{ItemType.ABSORBS,ItemType.SPLITS}));
        DB_.registerFood(new Item("Pjioure Fruit","White fruit encased in green leaves - delicacy found in the surrounding regions.",
                0.04, 17, true, 4,new ItemType[]{ItemType.SPLITS}));
        DB_.registerFood(new Item("Vension","Raw venison meat, full of fat and protein.",1.18,
                30, true, 10,new ItemType[]{ItemType.ABSORBS,ItemType.SPLITS}));
        DB_.registerFood(new Item("Apple pie","This has been sitting out for some time, but it's still edible.",
                1.33, 24, true, 7,new ItemType[]{ItemType.SPLITS}));
    }
}
