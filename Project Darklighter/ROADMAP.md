# Roadmap

Open design questions live in [ProjectInfo.md](ProjectInfo.md). This is the order to build things in.

## The goal

A mix of **simulation/sandbox** and **classic roguelike**.

- **Sandbox:** almost every item can be interacted with, materials combine, and the world reacts to and remembers what happens. Later, the economy, characters, materials and religions are unique to each run and develop emergent behaviour.
- **Roguelike:** a simple loop that resets on death, with no meta progression. Players get further by understanding the game better. Each run goes from nothing to powerful and rich, and tells its own story (Kenshi, Dwarf Fortress).

**Guiding idea:** emergent behaviour comes from a few simple rules that affect each other. A small set of materials that always behave the same way is worth more than hundreds of hand-written items.

---
# Build order

**Suggested path:** step 1 (done), then fire from step 3 (done), then the event log from step 5 (done), then the rest of step 4. That shows whether the sandbox is fun before investing in religions and economies, which need a world with things happening in it to react to.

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
- [x] Rooms the player has left keep taking turns, so poison and fire carry on. The player is rewarded for deaths there once they are free to move around
- [ ] Burning things in the inventory burn up
- [ ] Wet things dry out (`Item.dry()` exists, but nothing uses it)
- [ ] Soak or light one item at a time, not the whole stack
- [ ] Use up the liquid when soaking
- [ ] Torches burn out
- [ ] Food rots

> Example to aim for: throw a lit torch at an enemy standing on oil-soaked cloth, and lose the loot you wanted to the fire.

## 4. Enemies who live in the world
- [x] *Start with:* creating the enemy when the room is made, and dropping its inventory when it dies
- [x] Enemies are shown on the map (`E`), and fire hurts them where they stand
- [x] Thrown items stop at an enemy instead of flying past
- [x] Enemies move around the room: they wander until the player is close, then hunt them, and keep out of fire
- [x] The player can wait for a turn (`z`), and throwing something takes one, so enemies can come to them
- [x] Enemies show their next move in a fight, so the player can block, feint, heal or flee at the right time
- [x] Special abilities can be used once per fight, with a standard attack that never runs out
- [x] Every attack can miss: Attack is accuracy, and Dexterity avoids it
- [x] Use the room in a fight: throw oil, torches and other items
- [x] Thrown potions affect who they hit, good or bad, the same as drinking them. They break and are wasted if they miss
- [x] Poison takes a percentage of full health each turn, and faith can ease it slightly
- [x] Potions, oil and fire thrown from a distance do the same to the enemy they hit as in a fight, and can miss
- [ ] Enemies hit from further away than they can notice the player should come looking for them
- [x] Traits (race, size, weapon, armour) change how enemies fight, without ever being explained
- [x] Every weapon rolls its own dice for damage, plus modifiers, and players see the range
- [ ] Better-made weapons with their own modifier, like a +1 sword
- [x] Intelligence gives a chance to recognise an enemy's race and size, and to tell feints from real strikes
- [ ] Resistances exist on every character but nothing uses them yet, they could depend on race
- [ ] Traits change more than fighting: what they carry, how they move, who they get along with
- [x] Enemies learn from the player's last few moves, so no single answer always works. Always a gamble,
      hinted at but never explained, and forgotten if the player mixes things up:
  - [x] Intelligence: feints fool them less often, and they may fake a heavy attack if the player has been blocking
  - [x] Strength: likelier to break the guard of a player who blocks a lot
  - [x] Dexterity: likelier to dodge an attack that keeps being repeated
  - [x] Initiative: likelier to lash out at a player who keeps healing when it seems safe
- [x] Players can always kick: weak, but the enemy loses track of their other attacks. Enemies don't need it, as players don't learn to dodge
- [ ] An enemy that sees through a feint could act first, like one that lands a feint does
- [ ] Check how fast enemies level up per room, as ones 4 levels above the player usually win
- [ ] Personalities the player can't see: greedy, cowardly, devout...
- [ ] Enemies follow the player into the next room, so leaving isn't always safe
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
- [ ] **A seed for each run:** same seed, same world. Also makes bugs easy to reproduce (every roll now comes from the one `Random` in `Dice`, so that is what needs the seed)
- [ ] **Pressure:** hunger, light or a growing threat, so players can't safely try everything
- [ ] **Choices over random rewards:** let players see or smell what's ahead, and decide whether to risk it

---
# Presentation

The player should be able to follow every event as it happens, and tell what kind of message it is at a glance.

- [ ] **Group messages by type, each with its own consistent style.** Most text is printed directly wherever it happens, so this comes first: spacing and pauses can then be decided once for each type
  - [x] *Start with:* one place that prints every message, given its type, and move fights over to it (`Message`)
  - [x] Things that happen in the world (fire spreading, items landing)
  - [x] What an enemy is about to do in a fight
  - [x] What the player does in a fight
  - [x] What an enemy does in a fight
  - [ ] Examining items
  - [ ] Dialogue
  - [ ] Anything else that turns up, like prompts, mistakes and rewards
- [ ] **Stagger messages** so they flow naturally, and the player can follow each event without missing any
  - [x] In fights
  - [ ] Everywhere else, like finding items, altars and doors
- [ ] **Space between groups of text**, so they aren't jumbled together
  - [x] In fights
  - [ ] Everywhere else, like finding items, altars and doors
- [x] **Every menu can be cancelled, always with `x`,** and that never costs a turn
- [x] **Colour items by type** in inventory menus (weapons, armour, healing, ingredients...), and use the same colours wherever items are named (`Item.shown_name`)

---
# Tools for development

- [ ] **A sandbox to test things by hand:** start the game in a scenario set up in code, instead of playing through random rooms to reach the thing being tested. Kept apart from the real game and its save
  - [x] *Start with:* throwing (run `Sandbox`, next to the tests). A single room with an enemy in the middle, no fog of war, and a player carrying all kinds of throwable items
  - [x] Choose a scenario from a list when starting, and restart it quickly
  - [x] The same thing happens every time, as it always uses the same seed (`Dice.use_seed`, which "A seed for each run" above can use too)
  - [ ] Add a scenario along with each new feature, like fire, fights and enemies that move

---
# Small fixes to pick up along the way

- [x] Soaking something flammable crashed the game
- [x] A new game started in the room you died in
- [x] Saving crashed the game, and loading never found the save
- [x] "Rooms encountered" always showed 0, as nothing added to it
- [x] Enemies gained 8 levels per room, and levelling up gave the player nothing
- [x] Enemies below 20% health always healed or fled, and never attacked
- [x] Fleeing from combat wasn't built yet
- [x] The dice never rolled their highest number, so starting stats stopped at 9 instead of 10
- [x] Truer Strike Oil did nothing for almost every weapon
- [x] Bleeding never did any damage
- [x] Getting the same stat effect twice changed the stat forever
- [ ] Smite's effect does nothing. It is meant to paralyse faith, which now eases poison
- [x] Weed-Brain Draught did nothing to enemies. Now it makes them slower to learn
- [ ] Nothing ever causes Confuse, Singe, Freeze or Contaminate
- [x] Status effects stood still between fights, so poison waited for the next one
- [x] Tests couldn't choose what the dice rolled, so they could only count how often something happened
- [ ] Some enemy names have a stray space, as in "Fox , Knight of Solace Harbor", and "throws a punch !" does too
- [ ] The boss room isn't built yet, and the player can't move in it
- [ ] The Sphinx encounter isn't built yet, and the bridge gives a new encounter every time
- [x] Debug text still showed after crafting
