package com.company;

public class IngredientDefinitions {

    public static void registerAll() {
        /**
         * Healing
         */
        DB_.registerIngredient("Glowing Nettle", new Ingredient("Glowing Nettle", "A nettle which emits a strange," +
                " bright sheen.", 0.01, 15, IngredientType.HEALING_HERB));
        DB_.registerIngredient("Comfrey Root", new Ingredient("Comfrey Root", "An extremely" +
                " rare plant with healing properties.", 0.005, 54, IngredientType.HEALING_HERB));
        DB_.registerIngredient("Ember Flowers", new Ingredient("Ember Flowers", "Scarcely found, and beautiful in " +
                "appearance - filled with healing properties.", 0.004, 46, IngredientType.HEALING_HERB));


        /**
         * Creature Part
         */
        DB_.registerIngredient("Rat's Tail", new Ingredient("Rat's Tail", "Extremely popular in ritualistic alchemy, " +
                "rat's tails are widely used in various potions.", 0.019, 8, IngredientType.CREATURE_PART));
        DB_.registerIngredient("Troll Skull", new Ingredient("Troll Skull","The remains of a long passed Troll, whomever ran " +
                "into this beast must not have made it out without a scratch.",2.2,25, IngredientType.CREATURE_PART));
        DB_.registerIngredient("Wolf Pelt", new Ingredient("Wolf Pelt","The pelt of a wolf, skinned by a hunter.",1.67,
                24, IngredientType.CREATURE_PART));
        DB_.registerIngredient("Horse Hide", new Ingredient("Horse Hide","From a horse that has perhaps served it's purpose",
                3.20, 30, IngredientType.CREATURE_PART));
        DB_.registerIngredient("Fox Claws", new Ingredient("Fox Claws","Smaller claws than most you see in this " +
                "place. Thankfully.",0.23, 10, IngredientType.CREATURE_PART));
        DB_.registerIngredient("Bear Fat", new Ingredient("Bear Fat","Scavenged from a black bears remains.", 0.21,
                29, IngredientType.CREATURE_PART));
        DB_.registerIngredient("Boar Tusk", new Ingredient("Boar Tusk","Sharp silver tusk.", 0.14, 13,
                IngredientType.CREATURE_PART));


        /**
         * Unique
         */
        DB_.registerIngredient("Graymold", new Ingredient("Graymold","Slimy and dark gray mold, most often found " +
                "underground - particularly potent for healing remedies.",0.025, 40, IngredientType.UNIQUE_HERB));
        DB_.registerIngredient("Mandrake", new Ingredient("Mandrake","This root is teeming with supernatural energy " +
                "which, properly treated, can be used to create powerful concoctions.",0.0014, 70, IngredientType.UNIQUE_HERB));
        DB_.registerIngredient("Bunchweed", new Ingredient("Bunchweed","Common weed found near water, distinct for it's whitened stem.",
                0.007, 13, IngredientType.UNIQUE_HERB));
        DB_.registerIngredient("Toadstools", new Ingredient("Toadstools","One variety of poisonous mushroom",0.03,
                12, IngredientType.UNIQUE_HERB));


        /**
         * Spiritual
         */
        DB_.registerIngredient("Viruscea", new Ingredient("Viruscea","Tall, bamboo-esque stalked flowers - cultivated by many farmers " +
                "due to their scent driving off wild animals... allegedly.", 0.086, 8, IngredientType.SPIRITUAL_HERB));
        DB_.registerIngredient("Holly", new Ingredient("Holly","Small, green, thorned plant with red berries - " +
                "popular in naturalistic rituals and alchemy.",0.003, 20, IngredientType.SPIRITUAL_HERB));
        DB_.registerIngredient("Crypt Shrooms", new Ingredient("Crypt Shrooms","Rare type of mushroom.",0.034,
                17, IngredientType.SPIRITUAL_HERB));
        DB_.registerIngredient("Asptongue Mold", new Ingredient("Asptongue Mold","Hard to find, and dangerous mold.",
                0.05, 23, IngredientType.SPIRITUAL_HERB));


        /**
         * Energetic
         */
        DB_.registerIngredient("Eyk De Velle Blossom", new Ingredient("Eyk De Velle Blossom","A scarcely found plant " +
                "only found in the neighbouring region, particulary on hills.", 0.0023, 45, IngredientType.ENERGETIC_HERB));
        DB_.registerIngredient("Tsuebell", new Ingredient("Tsuebell","Large purple flower with an amber hue lining the edges.",
                0.003, 29, IngredientType.ENERGETIC_HERB));
        DB_.registerIngredient("Ashblossom", new Ingredient("Ashblossom","Bright red flower with a yellow-ish center, " +
                "found in humid environments",0.002, 10,IngredientType.ENERGETIC_HERB));
        DB_.registerIngredient("Wormgrass", new Ingredient("Wormgrass","Has a harsh looking appearance, defends itself " +
                "with numerous sharp edges.", 0.003, 14, IngredientType.ENERGETIC_HERB));

        /**
         * Materials
         */
        DB_.registerIngredient("Dram Soot", new Ingredient("Dram Soot","Soot gathered from items forged in Dram. Particularly " +
                "shiny compared to regular soot.", 0.023, 49, IngredientType.MATERIAL));
        DB_.registerIngredient("Dram", new Ingredient("Dram","Dark grey metal, used largely for forging domestic items due to it's " +
                "high heat and rust tolerance.", 0.06, 20, IngredientType.MATERIAL));
        DB_.registerIngredient("Cadmia", new Ingredient("Cadmia", "An oxide of zinc, usually found on the " +
                "sides of furnaces where copper or brass has been smelted.", 0.02, 7, IngredientType.MATERIAL));
        DB_.registerIngredient("Chalk", new Ingredient("Chalk", "Rock composite of calcium carbonate.", 0.02,
                3, IngredientType.MATERIAL));


        /**
         * Magics
         */
        DB_.registerIngredient("Tess Essence", new Ingredient("Tess Essence","Magical essence which was scattered across the " +
                "region's landscape after a priests tower nearby suffered an explosive event.", 0.0, 32, IngredientType.MAGIC));
        DB_.registerIngredient("Kohllden", new Ingredient("Kohllden","Metallic in appearance, gaseous in touch. Magical energy surrounds this anomaly.",
                0.34, 103, IngredientType.MAGIC));
        DB_.registerIngredient("Ghostly Matter", new Ingredient("Ghostly Matter","Remains from a reanimated spirit.",
                0.000,23, IngredientType.MAGIC));

        /**
         * Foods
         */
        DB_.registerIngredient("Anise", new Ingredient("Anise", " Anise seeds contain a form of plant estrogen " +
                "- the aromatic tea made from them deepens meditation and focus.",0.0012, 20, IngredientType.FOOD));
        DB_.registerIngredient("Basil", new Ingredient("Basil","A deep green, mint flavoured herb that is best used raw.", 0.000023, 14,
                IngredientType.FOOD));
        DB_.registerIngredient("Caraway Seed", new Ingredient("Caraway Seed","Some use these for protection and to dispel negative energy.",
                0.0042, 37, IngredientType.FOOD));
        DB_.registerIngredient("Cinnamon", new Ingredient("Cinnamon","Regarded as sacred by Dionysus, it is thought to increase spirituality " +
                " and play a role in medicinal ointments.", 0.0, 45, IngredientType.FOOD));
        DB_.registerIngredient("Cloves", new Ingredient("Cloves","Dried flower buds of a coastal tree, cloves are said to help dispel illusions " +
                "and are a potent pain reliever.", 0.0018, 29, IngredientType.FOOD));
        DB_.registerIngredient("Lemon", new Ingredient("Lemon","Lemons are an effective cleaning agent and are used for healing the body of " +
                "toxins.",0.0046, 34, IngredientType.FOOD));
    }
}
