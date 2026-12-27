# Roadmap

Open design questions live in [ProjectInfo.md](ProjectInfo.md). This is the order to build things in.

## The goal

A mix of **simulation/sandbox** and **classic roguelike**.

- **Sandbox:** almost every item can be interacted with, materials combine, and the world reacts to and remembers what happens. Later, the economy, characters, materials and religions are unique to each run and develop emergent behaviour.
- **Roguelike:** a simple loop that resets on death, with no meta progression. Players get further by understanding the game better. Each run goes from nothing to powerful and rich, and tells its own story (Kenshi, Dwarf Fortress).

**Guiding idea:** emergent behaviour comes from a few simple rules that affect each other. A small set of materials that always behave the same way is worth more than hundreds of hand-written items.

---
# Build order

**Suggested path:** step 1 (done), then fire from step 3 (done), then the event log from step 5 (done). That shows whether the sandbox is fun before investing in religions and economies, which need a world with things happening in it to react to.

## 1. Rooms that remember
- [x] Items stay on the tile where they are dropped
- [x] Throwing items in a direction, with walls and the river getting in the way
- [x] Pick up command (`p`), and items shown on the map (`*`)
- [x] Loot you turn down stays on the floor
- [ ] Other things on tiles: bodies, fire, puddles

## 2. Reactions based on materials, not names
- [ ] *Start with:* a `Material` enum (cloth, glass, wood, metal, paper), with the rules in `IO.splits()` moved onto it
- [ ] Glass shatters, wood burns, cloth soaks and tears
- [ ] Make `HITS` + `SHAPES` do something (hammer and metal)
- [ ] Splitting paper, wooden bowls, quills and baskets (currently does nothing)
- [ ] Use the same rules everywhere: combining, throwing, fighting and fire

## 3. A world that takes turns
- [x] *Start with:* a `room.tick()` after each move that only handles fire
- [x] Fire spreads to anything flammable on the floor, and burns things up
- [x] Fire hurts the player when they step in it, and both sides when they fight in it
- [x] Anything soaked in oil burns, even if it normally wouldn't
- [ ] Burning things in the inventory burn up
- [ ] Wet things dry out (`Item.dry()` exists, but nothing uses it)
- [ ] Soak or light one item at a time, not the whole stack
- [ ] Use up the liquid when soaking
- [ ] Torches burn out
- [ ] Food rots

> Example to aim for: throw a lit torch at an enemy standing on oil-soaked cloth, and lose the loot you wanted to the fire.

## 4. Enemies who live in the world
- [ ] *Start with:* creating the enemy when the room is made, and dropping its inventory when it dies
- [ ] One or two traits each: greedy, cowardly, devout...
- [ ] Enemies flee to another room, and come back later with a grudge, still wounded

## 5. Event log
- [x] *Start with:* a `WorldEvent` list, printed as "the story of your run" on death ("Turn 84: Bob burned down room 3")
- [ ] Characters, factions and gods react to the same log

## 6. Religion, factions and economy
- [ ] **Religion:** gods generated each run, who like and dislike certain events (builds on altars and alignment)
- [ ] **Factions:** remember what you did to them, using the event log
- [ ] **Economy:** start with one merchant whose prices depend on what's scarce (burn the cloth, and cloth costs more)

---
# Keeping it a roguelike

- [ ] **Randomise what players work out:** which ingredient does what, which god hates what. The rules stay the same, so knowledge still carries over between runs
- [ ] **A seed for each run:** same seed, same world. Also makes bugs easy to reproduce (`Dice` objects each make their own `Random`, and `manualDiceRollBetween` uses `Math.random()`)
- [ ] **Pressure:** hunger, light or a growing threat, so players can't safely try everything
- [ ] **Choices over random rewards:** let players see or smell what's ahead, and decide whether to risk it

---
# Small fixes to pick up along the way

- [x] Soaking something flammable crashed the game
- [x] A new game started in the room you died in
- [x] Saving crashed the game, and loading never found the save
- [x] "Rooms encountered" always showed 0, as nothing added to it
- [ ] Enemies below 20% health always heal or flee, never attack (`< 52` in `Enemy.roll_combat_choice()` looks like it should be `< 0.52`)
- [ ] Fleeing from combat isn't built yet (it prints "Test Later")
- [ ] The boss room isn't built yet, and the player can't move in it
- [ ] The Sphinx encounter isn't built yet, and the bridge gives a new encounter every time
- [ ] Debug text still shows: the "Healing items" list, and the lines after crafting
