package com.company;

public class AltarDefinitions {
    public static void registerAll() {
        DB_.registerAltar("Abel", new Altar("A depiction of a man, looking curiously at another who is making some kind of offering - a lamb on the fire.",Alignment.GOD, null));
        DB_.registerAltar("Regular 1", new Altar("Next to a broken harp, an angel tends to her wounds.",null, null));
        DB_.registerAltar("Regular 2", new Altar("A child attempts to look behind a great mirror, struggles greatly.",null, null));
        DB_.registerAltar("Regular 3",  new Altar("The Temple of Artemis basks in the morning sun, inhabitants scurry around it's great pillars.",Alignment.GREEKS, null));
        DB_.registerAltar("Regular 4", new Altar("",null, null));
        DB_.registerAltar("Regular 5", new Altar("A group of people leading livestock, point towards the distance at a bright light above.. rain approaches", null, null));
        DB_.registerAltar("Hermes", new Altar("A winged man moves swiftly around a small globe.", Alignment.GREEKS, null));
        DB_.registerAltar("Cain", new Altar("One makes a sacrificial offering in toil, another watches - pondering", Alignment.GOD, null));
        DB_.registerAltar("Matthew", new Altar("A devout man sitting in a luxurious bath is fed wine, a more devout man supplies the water he cannot afford to keep",Alignment.GOD, null));
    }
}
