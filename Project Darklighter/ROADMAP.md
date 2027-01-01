# Roadmap

Open design questions live in [ProjectInfo.md](ProjectInfo.md). This is the order to build things in.

## The goal

A mix of **simulation/sandbox** and **classic roguelike**.

- **Sandbox:** almost every item can be interacted with, materials combine, and the world reacts to and remembers what happens. Later, the economy, characters, materials and religions are unique to each run and develop emergent behaviour.
- **Roguelike:** a simple loop that resets on death, with no meta progression. Players get further by understanding the game better. Each run goes from nothing to powerful and rich, and tells its own story (Kenshi, Dwarf Fortress).

**Guiding idea:** emergent behaviour comes from a few simple rules that affect each other. A small set of materials that always behave the same way is worth more than hundreds of hand-written items.

**For every new feature, ask:** what happens when the player uses an item on it? Anything new that can be on a tile (a trap, an altar, water, a hidden wall) should react to the items it makes sense to use there. See "Using items on nearby tiles" in step 7.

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
- [x] Enemies are shown on the map, by the first letter of their name, and fire hurts them where they stand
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
- [x] Enemies hit from further away than they can notice the player go to where it was thrown from
- [ ] An enemy that loses track of the player searches the last place it saw them
- [x] Traits (race, size, weapon, armour) change how enemies fight, without ever being explained
- [x] Every weapon rolls its own dice for damage, plus modifiers, and players see the range
- [ ] Better-made weapons with their own modifier, like a +1 sword
- [x] Intelligence gives a chance to recognise an enemy's race and size, and to tell feints from real strikes
- [ ] Traits change more than fighting: what they carry, how they move, who they get along with
- [x] Enemies learn from the player's last few moves, so no single answer always works. Always a gamble,
      hinted at but never explained, and forgotten if the player mixes things up:
  - [x] Intelligence: feints fool them less often, and they may fake a heavy attack if the player has been blocking
  - [x] Strength: likelier to break the guard of a player who blocks a lot
  - [x] Dexterity: likelier to dodge an attack that keeps being repeated
  - [x] Initiative: likelier to lash out at a player who keeps healing when it seems safe
- [x] Players can always kick: weak, but the enemy loses track of their other attacks. Enemies don't need it, as players don't learn to dodge
- [ ] An enemy that sees through a feint could act first, like one that lands a feint does
- [ ] Personalities the player can't see: greedy, cowardly, devout...
- [ ] Enemies follow the player into the next room, so leaving isn't always safe
- [ ] Enemies flee to another room, and come back later with a grudge, still wounded

**Special abilities worth saving for the right moment**

- [x] Each ability has one moment when it does its bonus damage, like while the enemy winds up. At any other time it's no better than a standard attack
- [x] How often they can be used differs: some come back after a few turns, some in the next fight, and others only after exploring new rooms
- [x] Smite is only slightly better than a standard attack until the player is hurt, and deadliest when they're nearly dead. Its highest damage goes up by 15% for every 10% of health lost below 60%
- [x] A shield bash that hits always stops the attack the enemy was about to make, and stopping a heavy one knocks them off balance
- [x] The player can examine their abilities, in a fight or on the map, to learn exactly when to use them and what the bonus is
- [x] Smite and Hermes Rush need faith, and being smitten takes it away for a while
- [x] Enemies have a hidden perceptiveness, which is their chance to notice an opening and choose the ability that suits it
- [ ] More moments that use the world: an enemy that is bleeding, on fire or covered in oil

**Abilities for more ways of fighting**

Every special ability belongs to Strength, Dexterity or Defence. These give each kind of character something of their own, and each has a moment that no other ability uses.

*Dual wielding (Dexterity)*
- [x] *Start with:* holding a light weapon in the off-hand. Below 5 Dexterity every attack has to roll twice to hit, which the player is never told. There is no space for a shield then
- [x] **Akimbo Rush**, when the enemy's last attack missed or was a feint: strikes with both weapons, and each can hit or miss. If both hit, an extra 1d6 is rolled for each weapon and added to the final damage
- [x] **Crossed Blades**, when a quick attack is coming: catches it and cuts back. If it was only a feint, the player is left off balance
- [x] Enemies that carry two weapons can hold both. They rush when the player fails to hit, and cut back at whoever hits their guard
- [x] Or they can be weapon masters, who swap to the weapon that suits an opening

*Two-handed weapons (Strength)*
- [ ] Heavy weapons that need both hands, so there is no space for a shield or a second weapon
- [ ] They hit harder than any one-handed weapon, to make up for it
- [ ] An ability of their own, with a moment no other ability uses
- [ ] Enemies can use them too
- [ ] *To decide:* whether some weapons can be held in one hand or both, and what being too weak for one does

*Other builds*
- [ ] **Counterblow** (Defence), after a block stops an attack: the damage it would have done goes back to the enemy, along with any status effects it would have caused
- [ ] **Disarm** (unarmed), when the enemy is off balance: knocks their weapon to the floor, where either side can pick it up
    - [ ] Enemies can disarm the player too. A perceptive one then tries to pick the weapon up and keep it
- [ ] **Preventative Strike** (Initiative), when the player changed weapon last turn: hits before the enemy can react
- [ ] **Find the Gap** (Intelligence), when the player has read the enemy this fight: ignores armour
- [ ] **Penance** (Faith), at full health: costs some of the player's own health for a big hit, and brings them closer to a strong Smite
- [ ] **Devotion** (Faith): the player prays for a turn and can't do anything else. For the rest of the fight, every attack does an extra 1d4 of Light damage
- [ ] **Open the Wound** (Intelligence), when the enemy is bleeding or poisoned: makes those effects last longer or do more. After status effects can build up

**More weapons**

There are 16 weapons, and the best does 3-7 damage. An enemy can carry any of them from level 20, so there is nothing better to find after that.

- [ ] *Start with:* stronger weapons that only appear in later rooms, for stabbing, slashing and crushing alike
- [ ] More stabbing weapons. There are only three, and the best does 1-4 damage
- [ ] Better materials for later rooms, which also react to the world in their own way (see step 2)
- [ ] More light weapons for the off-hand that are still worth holding later on
- [ ] Finding a stronger weapon is a choice, not always an upgrade: heavier, less reliable, or a different kind of attack

*Unique weapons*
- [ ] Only one of each in a run, with a name. They come from dangerous enemies, bosses and events, not from the floor
- [ ] Each has something no other weapon does: a trait, a move of its own, or a use outside of fights. Traits are shared code, like the ones special abilities have
- [ ] An enemy that carries one uses it against the player first, so they see what it does before they can win it
- [ ] The player can examine one for a hint about what it does. How clear it is depends on Intelligence

*Ideas for unique weapons* (none decided yet)
- A blade that never goes out: lights the room and sets things alight, but enemies always see its owner coming
- A dagger that does more to somebody who hasn't noticed its owner yet
- A hammer that can break down hidden walls and locked doors, and knocks enemies off balance
- A spear that can be thrown and comes back, most of the time
- A sword that heals its owner a little when it kills, but takes some of their health to pick up
- A staff that uses Faith instead of Strength for its damage
- A chained hook that can pull items from nearby tiles, or a weapon out of an enemy's hand

**Momentum in a fight**

Every move shifts the fight's momentum towards one side. The more it favours somebody, the likelier their attacks and abilities are to work.

- [ ] *Start with:* which moves shift it, how far, and how the player sees it
- [ ] The effect is slight, so a fight is never decided early
- [ ] There are ways to break the enemy's momentum quickly, and even turn it around
- [ ] Check with simulated fights that whoever gets ahead first doesn't usually win because of it

*To decide:* whether momentum can also be spent. Kicks, blocks and feints would build it, and finishing moves would use it up for a stronger effect. Spending it would also stop whoever is ahead from staying ahead.

**Builds: choosing what to become**

Every level raises all of the stats equally, so every character grows the same way. Players should be able to shape a character around a way of fighting, with what each run happens to offer them.

- [ ] *Start with:* choosing one of three rewards at each level, like a stat, a boon or a trait for one of their abilities. What's offered is random, but the choice is the player's
- [ ] Some rewards change the rules instead of a number, like enemies that are bleeding being unable to heal, or kicks that can knock somebody off balance
- [ ] The strongest rewards come with a drawback, like the altar's bargains
- [ ] Rewards that work well together turn up often enough to build around, but no build can be counted on
- [ ] Check with simulated fights that no reward is always the best choice

**Status effects worth planning around**

Bleeding does about as much as one extra standard attack, and most other effects are over in 2 or 3 turns.

- [ ] *Start with:* bleeding and poison that build up when they are caused again, instead of only lasting longer
- [ ] Effects that make other moves better, like a wound that makes every attack on it hurt more for a few turns
- [ ] Abilities that use up an effect for more damage, like an Upward Slash that does more the worse somebody is bleeding
- [ ] Enemies can do all of this to the player too, and there are ways to stop it, like bandaging a wound

**Chaining attacks**

A few moves already set up others: a kick for a Spinning Kick, and a feint or a bash that stops a heavy attack for a Maul. Every way of fighting should have a chain like that, with an opening, something to build up, and a finish. Chance decides whether each step works, so the player has to adapt.

| Way of fighting | Opening | Building up | Finish |
|---|---|---|---|
| **Slashing** | Pirouette Strike past a guard | Make the bleeding worse | Upward Slash |
| **Crushing** | Shield Bash a heavy attack | Lower their Defence | Maul |
| **Faith** | Take a hit on purpose | Stay badly hurt, without dying | Smite |

- [ ] *Start with:* one full chain, once status effects build up
- [ ] Chains for stabbing weapons and for fighting unarmed
- [ ] Dangerous enemies can chain attacks too, and the player can see it coming and break it

**Enemies that ask different questions**

Stronger enemies mostly have bigger numbers. They should punish a habit instead, so that no single way of fighting beats everybody.

- [ ] *Start with:* stabbing, slashing and crushing being better or worse against different armour and races. Resistances exist on every character, but nothing uses them yet
- [ ] The difference is noticeable but small, about 25% at first, so a fight is never decided by the weapon alone
- [ ] Carrying a second weapon is worth the turn it takes to change to it
- [ ] Enemies that react to one habit, like an orc who is enraged when the player keeps blocking, or a dwarf whose guard has to be broken first. Hinted at but never explained
- [ ] Optional dangerous enemies, who the player can recognise and avoid, guarding a better reward

## 5. Event log
- [x] *Start with:* a `WorldEvent` list, printed as "the story of your run" on death ("Turn 84: Bob burned down room 3")
- [ ] Characters, factions and gods react to the same log

## 6. Religion, factions and economy
- [ ] **Religion:** gods generated each run, who like and dislike certain events (builds on altars and alignment)
- [ ] **Factions:** remember what you did to them, using the event log
- [ ] **Economy:** start with one merchant whose prices depend on what's scarce (burn the cloth, and cloth costs more)

## 7. Events and exploration
Moving around is dull: half of what the player comes across is now an event with choices, but most of the rest only offers an item, and most items are worth avoiding, as only healing helps.

**Events with choices**
- [x] *Start with:* one way to describe any event (`Event`), and three events using it: the hole, the trapped hoard and the altar's bargain
- [x] Every choice has a risk or a cost, and hints at it before the player decides. No choice is always the best
- [x] Choices change the odds and hardly ever decide the outcome, and the details of an event vary, so knowing it isn't enough to beat it
- [x] A high enough stat for the player's level adds an extra choice, which is hidden from everybody else. It can turn out well, or just differently, and isn't always better
- [x] Low stats can add choices too, like robbing an altar
- [x] What the player carries adds choices, like cloth to climb down into the hole, and a light finds more there
- [x] Lasting injuries and boons, shown to the player (`c`, and in fights), like a rolled ankle or an altar's gift
- [x] What happened is remembered in the event log
- [ ] What happened in an event matters later in the run, like the god of a robbed altar holding a grudge
- [x] The same event never happens twice in a row
- [ ] More kinds of trap, boon and drawback, so events stay unpredictable
- [x] Tests choose the event and the roll, and the sandbox has a scenario for picking any event

**Ideas for events** (the first three are built)

| Event | Choices | With the right stat |
|---|---|---|
| **A hole opens underfoot** | Jump clear, and risk rolling an ankle (less Dexterity for a while). Or drop in: take damage, but search the bottom | Dexterity: land safely and climb out with what's down there. Strength: catch the edge, unhurt |
| **The trapped hoard:** great loot on a pressure plate | Leave it. Grab it, and be hurt. Or put something of equal value in its place | Intelligence: spot how the trap works, and turn it on the next enemy. Defence: take the blow on purpose |
| **The altar's bargain** | Accept a boon with a drawback, like stronger attacks but healing does less. Offer an item for a smaller boon. Or refuse | Faith: ask for a different drawback. Low Faith: rob the altar, and be cursed |
| **A wounded enemy begs for its life** | Kill it for its loot. Heal it, and use up a healing item. Or walk away | Intelligence: notice it is faking. Faith: it swears an oath, and returns to help in a later fight |
| **A sealed door with something breathing behind it** | Leave it. Or open it, for a strong enemy guarding better loot | Strength: slam it open, and start with the enemy off balance. Initiative: slip in, take one thing and leave |
| **A gambler with three cups** | Bet an item to win a better one. Or refuse | Dexterity: cheat, but be attacked if caught. Intelligence: see that the game is rigged |
| **A fountain of strange water** | Drink, for a random effect. Fill a vial, to throw or use later. Or leave it | Intelligence: know what it does first. Faith: bless it, so it heals |
| **A body holding something tight** | Take it, and risk disease. Search carefully, which takes a few turns. Or bury it | Faith: burying it earns a blessing. Low Faith: it may rise |

**Weaknesses from very low stats**

A stat of 2 or less comes with its own drawback, for as long as it stays that low. Stats start at 3 or more, so this only happens when something lowers them. Effects that wear off count too, like a rolled ankle or a potion, so the weakness ends when they do.

- [ ] *Start with:* Strength (melee attacks get a minus to their damage roll) and Dexterity (a small chance to fail a trap instantly, before getting to choose)
- [ ] One for every other stat. Ideas, none decided yet:
  - [ ] Attack: a miss can leave the player off balance
  - [ ] Defence: critical hits against them are likelier
  - [ ] Initiative: enemies always get the first move
  - [ ] Intelligence: they can misread what an enemy is about to do, and see the wrong move
  - [ ] Faith: altars offer worse bargains, and poison is never eased
- [ ] The player is told when a stat drops low enough and when it recovers, and the character screen (`c`) shows the weakness
- [ ] Altar bargains that lower a stat for good, by an amount the player is told. The danger is what happens if that stat ever drops to 2, now or later
- [ ] The altar warns the player if a bargain would take a stat that low straight away
- [ ] Enemies get the same weaknesses, so potions and abilities that lower stats are worth using on them

**Items worth finding**
- [ ] Fewer items lying around, and each one has a use: healing, crafting, throwing, trading or an extra choice in an event
- [ ] Remove or merge the items that do nothing, or give them a use
- [ ] Valuables can be spent: offered at altars, bet, traded, or left in place of loot

**Crafting**

Common loot should be worth picking up because of what it can become. Potions are the only thing the player can really make now: cloth and vials can be cut into rags, strands and glass shards, but nothing uses those.

- [ ] *Start with:* combining two items to make a new one, and a few recipes that use the rags, strands and glass shards there already are
- [ ] Recipes ask for a kind of item (something sharp, cloth, wood, metal), not a name, so whatever the player finds can work. Uses the materials from step 2
- [ ] New common items to craft with, like wood, nails, string, wire and leather. Only add one if several recipes use it
- [ ] New items worth making: weapons, armour, light sources, traps, things to throw, and tools for events
- [ ] What it's made from changes the result, like a better blade or cloth soaked in oil
- [ ] Breaking down weapons, armour and other loot for their materials
- [ ] Players find recipes by trying things, and a failed attempt gives a hint. Books in the library could teach some
- [ ] Intelligence or Dexterity gives a chance of making something better than usual (see "To decide: a stat for making things")
- [ ] A list of what the player has learned to make, and what they are missing

**Ideas for things to make** (none decided yet)

| Made from | Result |
|---|---|
| Cloth or strands, tied together | Rope, to climb with in events |
| Wood, cloth and oil | A torch that burns for longer |
| Vial, oil and a rag | A fire bomb to throw |
| Glass shards and cloth | A crude knife, or shards to scatter so enemies bleed when they step on them |
| Rags and sage | A better bandage |
| Something sharp, wood and string | A spear, or an arrow trap for a doorway |
| Metal and a hammer | Patches that improve armour |

**To decide: a stat for making things** (provisional)

Keep this in mind whenever crafting, brewing or food is expanded. Use Intelligence until it's decided, as it already sets how well the player reads an enemy.

A new stat, like Survival or Crafting, is only worth adding if enough things need it that players would want to raise it. Add to this list as they come up:

- How clear the hints are while food cooks
- The quality of what the player crafts, and the chance of making something better than usual
- Brewing potions
- Finding food and ingredients
- Judging how good an item is before using it

**For:** a character could be built around making things. **Against:** one more stat to balance, and Intelligence would have less to do.

**Using items on nearby tiles**

The player can use an item on their own tile or one next to it, instead of having to pick things up first.

- [ ] *Start with:* choosing an item and a direction. If there is something on that tile, the two are combined by the same rules as in the inventory. If there are several things there, the player chooses one
- [ ] A torch on the wall can light whatever is held to it, burn it away or roast it
- [ ] Roasting food makes it better, and leaving it too long burns it
  - [ ] Food cooks a little each turn the player waits, and they decide when to take it off
  - [ ] Each turn they get a hint about how it's going. A low stat gives vague ones ("It smells of something"), and a high one makes them clear ("Nearly done. One more turn, and it will burn")
  - [ ] Uses Intelligence for now, see "To decide: a stat for making things"
- [ ] If the tile is empty, the item is put down there. This could be its own `put` command, so the player can lay things out, like a line of cloth to burn
- [ ] It takes a turn, like throwing does
- [ ] Using an item on things that aren't items: soaking cloth in a river, giving something to an altar, wedging a door, disarming a trap, or feeding an enemy
- [ ] If nothing happens, the player is told why, or given a hint

**Light sources**

Carrying a light should be a decision: it helps the player see, but also helps things see them.

- [ ] *Start with:* an equipment slot for a light source, like a torch or candlestick. Only a lit one in that slot counts, and it can be lit and put out there
- [x] Lit torches and candlesticks can be found in any room. Anything burning lights up the tiles around it
- [x] The map shows which tiles are in the light, and draws the ones the player can only just see in grey
- [x] Enemies can't see a player in the dark from a distance, but notice one standing in the light from further away. The same goes for the player spotting them
- [ ] Sneaking up on an enemy that hasn't noticed the player gives them the first move, or a better first hit
- [ ] Some enemies see better in the dark, or worse in the light, so what the player knows about them matters
- [ ] Events use it instead of anything lit in the inventory, as searching the bottom of a hole does now, and hint that light would help
- [ ] It lights up more of any room, so the player sees further through fog of war. Some lights could reach further than others
- [ ] Enemies afraid of fire keep their distance
- [ ] Carrying a light means always being in the light, so other enemies notice from further away and come looking
- [ ] Traps look like any other event on the map now. Light gives a better chance to spot one and tell it apart before stepping on it
- [ ] Lights burn out (see "Torches burn out" in step 3), so the player has to choose when to use them
- [ ] *To decide:* whether holding a light takes up the off-hand, so it can't be used with a shield

**A dungeon players can find their way around** (before the new rooms, as they all depend on it)

Doors connect, so walking east always leads to the room to the east. Side routes fork off the way through, and end in a dead end with something good in it.

- [x] *Start with:* doors that connect. Leaving by the east door leads to the west door of the next room, and going back leads to the door the player left by
- [x] Each room has a place on a grid when the dungeon is made, so rooms never overlap and directions always add up
- [x] Any type of room can have its doors on any side. A hallway or river turns to fit, so entering a hallway from the west means walking east
- [x] The room says which way the player came in, and its doors are always in the same place
- [x] Tests walk through every door of a dungeon and back, and end up where they started
- [ ] Something at the end of the way through. It's an ordinary dead end for now, so the player can't tell they have reached it
- [x] Rooms with more than one way on, so there is a route to choose and dead ends worth finding
- [x] A map that fills in as the player explores (`m`)
- [ ] *To decide:* whether the player should have to find the map first, or a way to reveal more of it, such as in the library

**Balancing a whole run**

Players used to fall behind even if they explored everything. Enemies gained a level with every room further in, but after the first two rooms, about 6 in 10 rooms had no enemy to gain experience from. By the end of a long dungeon, enemies were about 6 levels ahead. An enemy 4 levels ahead wins about 4 in 10 fights, and one at the player's own level fewer than 1 in 10.

Now, for a player who wins every fight:

| Rooms in | Average enemy level | Player's level, every room cleared |
|---|---|---|
| 5 | 9 | 10 |
| 10 | 13 | 14 |
| 15 | 16 | 18 |
| 20 | 19 | 22 |

- [x] No two rooms in a row without an enemy. Ordinary rooms and rivers always have at least one, and only hallways can be empty
- [x] Enemies usually gain 3 levels for every 4 rooms, instead of one for every room
- [x] Enemies vary: up to 2 levels weaker than usual, or 1 stronger
- [x] There is always another level to reach, instead of only 11
- [x] A test that plays through many dungeons, and fails if the player falls too far behind
- [ ] Gain experience from more than fights: events, crafting, finding hidden things
- [ ] A rare, much stronger enemy, and the player is warned before they have to fight it
- [ ] The start of a run is the riskiest part for a new player: about 1 in 10 first fights is lost, before they have gained a level
- [ ] *To decide:* whether enemies should ever depend on the player's own level

**Rooms worth exploring**

**Every room should leave the player with something that helps them keep up** with later enemies and events: a level, better loot, a boon or knowledge. What it is, and what it costs, differs from room to room.

- [ ] *Start with:* one way to describe a type of room: its layout, its own events, how likely each kind of loot and enemy is, and any rule that applies to everybody in it. Then the shrine and the crypt, as both mostly use events that already work
- [ ] The dungeon picks from all the room types, with some rarer or only found deeper, instead of the same pattern every run
- [ ] Hints about what's on a tile before stepping on it, so choosing a path is a decision

**Types of room**
- [ ] **Shrine:** the only place with altars, instead of finding them anywhere. Faith decides which boons, drawbacks and scripture they offer. Joins the old altars and the altar's bargain together
- [ ] **Crypt:** graves and sarcophagi to open, or leave alone. Each may hold loot, or raise a skeleton
- [ ] **Library:** books that may reveal the dungeon's secrets, depending on Intelligence: what a later room holds, how a trap works, a recipe, or where a hidden wall is. Paper burns, so fire is a real danger here
- [ ] **Flooded room:** halves everybody's Dexterity while they are in it, enemies too. Loot that can soak is soaked, so it won't burn until it dries, and fire goes out
- [ ] **Goblin den:** a chance of several goblins at once, and a hoard worth the risk. They fight one at a time to start with, and the next joins when one falls
- [ ] **Merchant:** buys and sells, which gives valuables a use. The first piece of the economy in step 6
- [ ] **Arena:** a circular room with an elite enemy who attacks everybody, other enemies as well as the player
  - [ ] Enemies can fight each other on the map, so the player can lure others to it, watch, or finish off the winner
  - [ ] *To decide:* how the player gets involved. Ideas: slip past while it is busy, throw things from the edge, bring it a victim, or challenge it for a better reward
- [ ] **Bosses instead of the Sphinx:** a set of known characters, each with its own mechanics, traits and behaviour, so players can learn how one fights and prepare for it in later runs. Which boss appears, and in which of certain rooms, changes each run

**Crossing water**

A way over a river without using the bridge, or facing whatever guards it.

- [ ] *Start with:* a player with at least 8 Dexterity can try to cross the river from any tile next to it. It can still fail, and more Dexterity makes that less likely. Anybody else has to use the bridge
- [ ] If they fail, the current carries them some way along the river and throws them out on the side they came from, slightly hurt
- [ ] Everything they carry and wear is soaked, if it can be. Lit things go out, and so does the player if they were on fire or covered in oil
- [ ] Each river has a current in a random direction, along the river: left or right, or up or down once rooms can turn. The player can see which way it flows
- [ ] Things thrown into the river are carried the same way, instead of disappearing
- [ ] Soaked things dry out (see "Wet things dry out" in step 3), and being soaked matters: wet clothes are heavier, and wet cloth or paper can't burn

**Hidden walls**
- [ ] Many types of room can have one, with loot from its own table behind it
- [ ] Its colour is very slightly different from the other walls. The higher the player's Faith, the clearer the difference
- [ ] Rooms need visible walls first, as only the floor tiles are drawn now. The colours need a terminal that can show close shades, and another small clue for anybody who can't tell them apart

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

**A better inventory**

- [x] Items are always sorted by type (the same types as their colours), and then by name from A to Z. What the player may need in a fight comes first
- [x] Items picked up since the player last opened the inventory have an asterisk (`*`) next to their name, the next time they open it

**A diagram of the player's equipment**

- [x] A figure of the character next to the room map, showing everything they have equipped: weapon, off-hand, head and chest. It should have space for more slots, such as the light source in step 7

---
# Tools for development

- [ ] **A sandbox to test things by hand:** start the game in a scenario set up in code, instead of playing through random rooms to reach the thing being tested. Kept apart from the real game and its save
  - [x] *Start with:* throwing (run `Sandbox`, next to the tests). A single room with an enemy in the middle, no fog of war, and a player carrying all kinds of throwable items
  - [x] Choose a scenario from a list when starting, and restart it quickly
  - [x] A scenario for each type of room (ordinary, hallway, river), with doors that never open. Add one for each new type
  - [x] A scenario for testing combat: a still enemy of every level, and a player with every ability and piece of equipment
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
- [ ] The boss room isn't built yet, and the player can't move in it. They can't reach it either, as it comes one after the last room
- [x] The south door of a river room was drawn, but didn't work, so the player couldn't go back
- [x] The bridge gave a new encounter every time the player stepped on it, so loot and events there never ran out
- [ ] The Sphinx was never built, and bosses will replace it (step 7)
- [x] Debug text still showed after crafting
