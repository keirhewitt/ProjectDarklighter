package com.company;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A fight between the player and one enemy
 *
 * Whoever wins the initiative roll goes first. If that's the enemy, it attacks before the player can respond.
 * Each round the enemy shows its next move, then the player acts, then the enemy does what it showed.
 * Somebody who is off balance is likely to take a critical hit next turn, and the player can't block while they are.
 * Whoever lands a feint acts next, so they can use the opening. The turn order carries on from there.
 * Enemies get used to what the player keeps doing. They only remember the last few moves, so mixing things up helps.
 * A kick does little damage, but if it lands the enemy forgets the other attacks it has seen, unless it was guarding.
 * Throwing something takes a turn, and it ends up on the ground. Heavy things can knock the enemy off balance, but not
 * if it's guarding. Oil and fire get past a guard: anything alight sets the enemy on fire, and oil makes it burn longer.
 * Both sides stand on the same tile, so whatever burns on the ground there hurts the player too.
 * Nothing is certain: a feint looks exactly like a quick attack, and every answer to a move has its own odds.
 */
public class Fight {

    public enum EnemyMove { QUICK_ATTACK, FEINT, WIND_UP, HEAVY_ATTACK, FAKE_HEAVY_ATTACK, GUARD, HEAL, FLEE, OFF_BALANCE }

    public enum PlayerMove { ATTACK, BLOCK, FEINT, HEAL, CHANGE_WEAPON, THROW, FLEE }

    // How long to wait, in milliseconds. Turn these up or down to change the pace of a fight
    public static final int SUSPENSE = 700;                     // Between an action and its result
    private static final int BETWEEN_ACTIONS = 1000;
    private static final int BETWEEN_ROUNDS = 1200;

    // How hard attacks hit, compared to a normal one
    public static final double BLOCKED = 0.25;
    public static final double HEAVY = 2.0;
    public static final double CRITICAL = 1.5;                  // These also ignore defence

    public static final double CRITICAL_CHANCE = 0.85;          // Against somebody off balance, otherwise it's a normal attack
    // Attacks can always miss. The attacker's Attack makes it less likely, and the defender's Dexterity makes it likelier
    static final double USUAL_MISS_CHANCE = 0.10;       // When those are equal
    private static final double MISS_CHANCE_PER_POINT = 0.02;
    public static final double LOWEST_MISS_CHANCE = 0.02;       // Critical hits always use this
    public static final double HIGHEST_MISS_CHANCE = 0.30;

    public static final double STOP_HEAVY_CHANCE = 0.75;        // When blocking one, otherwise it breaks through
    public static final double FEINT_AT_GUARD_CHANCE = 0.6;     // To work, otherwise the player is the one left off balance
    public static final double PLAYER_FEINT_CHANCE = 0.3;       // To make an enemy block, if it wasn't guarding
    static final double LOWEST_FEINT_CHANCE = 0.05;             // However used to it the enemy is
    // That something the player throws knocks the enemy off balance, if it hits
    static final double HEAVY_ENOUGH = 1;                       // Anything lighter never does
    static final double UNBALANCE_CHANCE_PER_WEIGHT = 0.2;
    static final double MOST_UNBALANCE_CHANCE = 0.6;
    public static final double SAFE_FLEE_CHANCE = 0.9;          // When the enemy isn't about to attack
    public static final double RISKY_FLEE_CHANCE = 0.5;

    // Each time the player made a move recently, the enemy gets better at dealing with it. How much depends on its stats
    static final int MOVES_REMEMBERED = 5;
    static final double LEARNED_PER_POINT = 0.02;               // Of intelligence, strength or initiative, for each time
    static final double DODGE_LEARNED_PER_POINT = 0.01;         // Of dexterity. Less, because attacking is the only way to win
    static final double MOST_LEARNED = 0.4;

    // That an enemy winding up or guarding strikes instead, which gets likelier when it's badly wounded
    static final int LASH_OUT_PERCENT = 2;
    private static final int[] DESPERATE_BELOW_PERCENT = {25, 20, 15, 10, 5};       // Adds LASH_OUT_PERCENT for each one

    // How well the player reads people. Each point of intelligence above the minimum makes it likelier
    public static final int INTELLIGENCE_TO_RECOGNISE = 4;
    private static final double RECOGNISE_CHANCE = 0.40;
    private static final double RECOGNISE_CHANCE_PER_POINT = 0.08;
    private static final double STUDY_CHANCE = 0.70;            // The minimum for this is Combat Profile's requirement
    private static final double STUDY_CHANCE_PER_POINT = 0.03;
    private static final double BEST_CHANCE = 0.95;             // Nobody is ever certain

    // What an average enemy does when it isn't healing or fleeing. Their traits change these, see Trait
    private static final Map<EnemyMove, Double> USUAL_MOVES = new EnumMap<>(Map.of(
            EnemyMove.QUICK_ATTACK, 0.40,
            EnemyMove.FEINT, 0.20,
            EnemyMove.WIND_UP, 0.25,
            EnemyMove.GUARD, 0.15));

    // Being off balance is a state, so it always looks the same. Green is good for the player, and red is bad
    static final String ENEMY_OFF_BALANCE = StyleHelper.style(" OFF BALANCE ", StyleHelper.BG_GREEN, StyleHelper.BLACK, StyleHelper.BOLD);
    static final String PLAYER_OFF_BALANCE = StyleHelper.style(" OFF BALANCE ", StyleHelper.BG_RED, StyleHelper.WHITE, StyleHelper.BOLD);

    private static final int STUDY = PlayerMove.values().length + 1;            // Doesn't take a turn, so it isn't a move

    private final Player player;
    private final Enemy enemy;
    private final Dice dice = new Dice();

    /**
     * @param attack - the one they used, or null if they did something else
     */
    private record PastMove(PlayerMove move, Ability attack) {}

    private final List<PastMove> recent_moves = new ArrayList<>();          // The player's, oldest first

    EnemyMove enemy_move;
    private Item to_throw;                                      // Chosen along with PlayerMove.THROW
    private boolean player_exposed = false;                     // Fell for a feint, so the next hit they take is critical
    private boolean enemy_exposed = false;
    private boolean feint_seen_through = false;
    private boolean enemy_feint_landed = false;                 // So the enemy acts next, before the player
    private boolean has_studied = false;
    private boolean player_fled = false;
    private boolean enemy_fled = false;

    public Fight(Player player, Enemy enemy) {
        this.player = player;
        this.enemy = enemy;
        player.recover_abilities();
        enemy.recover_abilities();
    }

    /**
     * Fights until somebody dies or runs away
     */
    public void run() throws IOException, InterruptedException {
        recognise_enemy();
        Darklighter.pause(BETWEEN_ACTIONS);

        if (enemy_goes_first()) {
            System.out.println(StyleHelper.style(enemy.getName() + " is quicker, and moves first!", StyleHelper.RED));
            enemy_opens();
        } else {
            System.out.println(StyleHelper.style("You are quicker, and move first!", StyleHelper.GREEN));
            Darklighter.pause(BETWEEN_ACTIONS);
            enemy_move = choose_enemy_move();
        }

        while (!is_over()) {
            status_effects_wear_off(player);
            if (!is_over()) { status_effects_wear_off(enemy); }
            if (is_over()) { break; }

            System.out.println();
            IO.show_combat_information(player, enemy);
            if (enemy_exposed) {
                System.out.println(enemy.getName() + " is " + ENEMY_OFF_BALANCE + ", attack now!");
            }
            if (player_exposed) {
                System.out.println("You are " + PLAYER_OFF_BALANCE + ", you can't block this turn!");
            }
            System.out.println(warning(enemy_move));
            Darklighter.pause(SUSPENSE);

            play_round(choose_player_move(), enemy_move);
            start_next_round();
        }

        if (enemy.hasDied()) {
            player.getCurrent_room().drop_loot(enemy, player.getCurrent_pos_x(), player.getCurrent_pos_y());
            Darklighter.enemy_defeated(enemy);
        }
    }

    /**
     * The enemy decides what to do next. If the player just fell for its feint, it does that before they can act
     */
    void start_next_round() {
        enemy_move = next_enemy_move();
        Darklighter.pause(BETWEEN_ROUNDS);

        if (enemy_feint_landed && !is_over()) {
            System.out.println();
            System.out.println("You are " + PLAYER_OFF_BALANCE + ", and " + enemy.getName() + " moves first!");
            enemy_acts(null);
            enemy_move = next_enemy_move();
            Darklighter.pause(BETWEEN_ROUNDS);
        }
        enemy_feint_landed = false;
    }

    private boolean enemy_goes_first() {
        return enemy.roll_stat(enemy.getInitiative().getStat_level()) > player.roll_stat(player.getInitiative().getStat_level());
    }

    /**
     * The enemy attacks before the player has done anything, then decides what to do next.
     * It's always an attack, because winding up or feinting would waste the turn it won
     */
    private void enemy_opens() {
        enemy_move = EnemyMove.QUICK_ATTACK;
        enemy_acts(null);
        fire_burns();
        enemy_move = next_enemy_move();
        Darklighter.pause(BETWEEN_ROUNDS);
    }

    public boolean is_over() { return player.hasDied() || enemy.hasDied() || player_fled || enemy_fled; }

    public boolean player_fled() { return player_fled; }

    public boolean is_player_exposed() { return player_exposed; }

    public boolean is_enemy_exposed() { return enemy_exposed; }

    /**
     * Rolls to recognise the enemy's race and size, unless the player already knows them from an earlier fight
     */
    void recognise_enemy() {
        double chance = recognise_chance(player.getIntelligence().getStat_level());
        if (dice.happens(Gamble.RECOGNISE_RACE, chance)) { enemy.reveal_race(); }
        if (dice.happens(Gamble.RECOGNISE_SIZE, chance)) { enemy.reveal_size(); }

        System.out.println(enemy.is_race_known() || enemy.is_size_known()
                ? "You size up " + enemy.getName() + ": " + enemy.looks() + "."
                : "You can't make out what " + enemy.getName() + " is.");
    }

    static double recognise_chance(int intelligence) {
        if (intelligence < INTELLIGENCE_TO_RECOGNISE) { return 0; }
        return Math.min(BEST_CHANCE, RECOGNISE_CHANCE + (intelligence - INTELLIGENCE_TO_RECOGNISE) * RECOGNISE_CHANCE_PER_POINT);
    }

    /**
     * Combat Profile only helps when the player can't tell what's coming, so it's only offered then
     */
    boolean can_study() {
        boolean could_be_a_feint = enemy_move == EnemyMove.QUICK_ATTACK || enemy_move == EnemyMove.FEINT
                || looks_like_a_heavy_attack() && fake_heavy_chance() > 0;
        return could_be_a_feint && !player_exposed && !has_studied && study_chance() > 0;
    }

    /**
     * Combat Profile - tries to tell a feint from a real strike
     */
    private void study_enemy() {
        has_studied = true;
        System.out.println("You study " + enemy.getName() + " closely..");
        Darklighter.pause(SUSPENSE);
        if (!dice.happens(Gamble.READ_ENEMY, study_chance())) {
            System.out.println("But you can't read them.");
        } else if (enemy_move == EnemyMove.FEINT || enemy_move == EnemyMove.FAKE_HEAVY_ATTACK) {
            System.out.println(StyleHelper.style("Their weight is on the back foot: it's a feint!", StyleHelper.GREEN));
        } else {
            System.out.println(StyleHelper.style("Their eyes are fixed on you: the strike is real!", StyleHelper.RED));
        }
    }

    double study_chance() {
        int points_above_minimum = player.getIntelligence().getStat_level() - player.combat_profile.getStat_requirement();
        if (points_above_minimum < 0) { return 0; }
        return Math.min(BEST_CHANCE, STUDY_CHANCE + points_above_minimum * STUDY_CHANCE_PER_POINT);
    }

    /**
     * What the player can see the enemy is about to do
     */
    String warning(EnemyMove move) {
        String name = enemy.getName();
        String weapon = enemy.getEquipped_weapon().getName();
        switch (move) {
            case QUICK_ATTACK:
            case FEINT:        return StyleHelper.style(name + " draws back their " + weapon + ", ready to strike.", StyleHelper.YELLOW);
            case WIND_UP:      return StyleHelper.style(name + " slowly raises their " + weapon + " high, building up to something..", StyleHelper.CYAN);
            case HEAVY_ATTACK:
            case FAKE_HEAVY_ATTACK:
                               return StyleHelper.style(name + " is about to bring their " + weapon + " down with all their strength!", StyleHelper.RED);
            case GUARD:        return StyleHelper.style(name + " raises their guard.", StyleHelper.CYAN);
            case HEAL:         return StyleHelper.style(name + " reaches for something to heal with.", StyleHelper.CYAN);
            case FLEE:         return StyleHelper.style(name + " is looking for a way out.", StyleHelper.CYAN);
            default:           return StyleHelper.style(name + " can't do anything this turn.", StyleHelper.GREEN);
        }
    }

    /**
     * Keeps asking until the player chooses something they can do, so a mistake never costs them their turn
     */
    PlayerMove choose_player_move() throws IOException {
        while (true) {
            int choice = IO.combat_message("Select your move > ", can_study());
            if (choice == STUDY && can_study()) {
                study_enemy();
                continue;
            }
            if (choice < 1 || choice > PlayerMove.values().length) {
                System.out.println("Please enter a number from the list!");
                continue;
            }

            PlayerMove move = PlayerMove.values()[choice - 1];
            if (move == PlayerMove.BLOCK && player_exposed) {
                System.out.println("You are " + PLAYER_OFF_BALANCE + ", you can't block this turn!");
            } else if (move == PlayerMove.HEAL && !player.has_healing_items()) {
                System.out.println("You don't have any healing items!");
            } else if (move == PlayerMove.CHANGE_WEAPON && !player.has_weapons()) {
                System.out.println("You don't have any other weapons!");
            } else if (move == PlayerMove.THROW && player.getInventory().return_inventory().isEmpty()) {
                System.out.println("You don't have anything to throw!");
            } else if (move == PlayerMove.THROW) {
                to_throw = IO.choose_item_to_throw();
                if (to_throw != null) { return move; }
            } else {
                return move;
            }
        }
    }

    EnemyMove next_enemy_move() {
        if (enemy_move == EnemyMove.WIND_UP) {
            return dice.happens(Gamble.FAKES_HEAVY_ATTACK, fake_heavy_chance()) ? EnemyMove.FAKE_HEAVY_ATTACK : EnemyMove.HEAVY_ATTACK;
        }
        if (enemy_move == EnemyMove.HEAVY_ATTACK && enemy_exposed) { return EnemyMove.OFF_BALANCE; }
        if (player_exposed) { return EnemyMove.QUICK_ATTACK; }
        return choose_enemy_move();
    }

    private boolean looks_like_a_heavy_attack() {
        return enemy_move == EnemyMove.HEAVY_ATTACK || enemy_move == EnemyMove.FAKE_HEAVY_ATTACK;
    }

    /**
     * There's no point in faking one unless the player might block it
     */
    private double fake_heavy_chance() { return learned_about(PlayerMove.BLOCK, enemy.getIntelligence()); }

    private double feint_chance(double usual_chance) {
        return Math.max(LOWEST_FEINT_CHANCE, usual_chance - learned_about(PlayerMove.FEINT, enemy.getIntelligence()));
    }

    /**
     * How used to one of the player's moves the enemy has become. It has learned nothing until it has seen it once
     */
    private double learned_about(PlayerMove move, Stat stat) {
        return Math.min(MOST_LEARNED, times_seen(move) * stat.getStat_level() * LEARNED_PER_POINT);
    }

    /**
     * How much likelier the enemy is to dodge this attack. Any other attack still surprises it
     */
    private double learned_to_dodge(Ability attack) {
        long times_seen = recent_moves.stream().filter(past -> past.attack() == attack).count();
        return Math.min(MOST_LEARNED, times_seen * enemy.getDexterity().getStat_level() * DODGE_LEARNED_PER_POINT);
    }

    private long times_seen(PlayerMove move) {
        return recent_moves.stream().filter(past -> past.move() == move).count();
    }

    private void remember(PastMove move) {
        recent_moves.add(move);
        if (recent_moves.size() > MOVES_REMEMBERED) { recent_moves.remove(0); }
    }

    /**
     * It still remembers kicks, so they can't be repeated forever either
     */
    private void forget_attacks_except_kicks() {
        boolean remembers_any = recent_moves.stream().anyMatch(this::is_attack_except_kick);
        if (!remembers_any) { return; }

        recent_moves.replaceAll(past -> is_attack_except_kick(past) ? new PastMove(past.move(), null) : past);
        System.out.println(StyleHelper.style(enemy.getName() + " stumbles, and loses track of your attacks!", StyleHelper.GREEN));
    }

    private boolean is_attack_except_kick(PastMove past) { return past.attack() != null && past.attack() != player.kick; }

    private EnemyMove choose_enemy_move() {
        int choice = enemy.roll_combat_choice();
        if (choice == 3) { return EnemyMove.FLEE; }
        if (choice == 2 && enemy.has_healing_items()) { return EnemyMove.HEAL; }

        double roll = dice.chance_roll();
        for (EnemyMove move : USUAL_MOVES.keySet()) {
            roll -= chance_of(move, enemy);
            if (roll < 0) { return move; }
        }
        return EnemyMove.QUICK_ATTACK;
    }

    /**
     * How likely an enemy is to choose this move, when it isn't healing or fleeing
     */
    static double chance_of(EnemyMove move, Enemy enemy) {
        double total = 0;
        for (EnemyMove each : USUAL_MOVES.keySet()) {
            total += USUAL_MOVES.get(each) * enemy.liking_for(each);
        }
        return USUAL_MOVES.get(move) * enemy.liking_for(move) / total;
    }

    /**
     * The player acts, then the enemy does what it was about to, unless the player stopped it
     */
    void play_round(PlayerMove player_move, EnemyMove shown_move) {
        enemy_move = shown_move;

        boolean opening = enemy_exposed;                        // Only lasts for one turn
        enemy_exposed = false;
        Ability attack = null;

        switch (player_move) {
            case ATTACK:        attack = player_attacks(opening); break;
            case FEINT:         player_feints(); break;
            case HEAL:          player.show_player_healing_items(); break;
            case CHANGE_WEAPON: player.show_player_weapons(); break;
            case THROW:         player_throws(IO.take_one(to_throw)); break;
            case FLEE:          player_flees(); break;
            case BLOCK:         System.out.println("You raise your guard."); break;
        }

        if (!is_over()) {
            enemy_acts(player_move);
        }
        remember(new PastMove(player_move, attack));
        fire_burns();
    }

    private void fire_burns() {
        if (is_over()) { return; }
        if (enemy.is_on_fire() || player.getCurrent_room().is_dangerous(player.getCurrent_pos_x(), player.getCurrent_pos_y())) {
            Darklighter.pause(BETWEEN_ACTIONS);
        }
        Darklighter.fire_burns_fighters(player, enemy);
    }

    /**
     * @return Ability - the attack they chose
     */
    private Ability player_attacks(boolean opening) {
        Ability ability;
        int choice;
        do {
            choice = IO.show_player_attacks();
            ability = player.compile_active_abilities_and_return().get(choice);
        } while (!player.isAbility(choice));

        boolean critical = opening && lands_critical(player, enemy);
        double power = (critical ? CRITICAL : 1) * (enemy_move == EnemyMove.GUARD ? BLOCKED : 1);
        if (!misses(player, enemy, ability, critical, learned_to_dodge(ability))) {
            player.attack(enemy, ability, power, critical);
            if (ability == player.kick && enemy_move != EnemyMove.GUARD && !enemy.hasDied()) { forget_attacks_except_kicks(); }
        }
        if (enemy.hasDied()) {
            Darklighter.record_kill(player, enemy);
        }
        return ability;
    }

    private void player_feints() {
        boolean guarding = enemy_move == EnemyMove.GUARD;
        boolean can_react = enemy_move != EnemyMove.OFF_BALANCE;
        if (can_react && dice.happens(Gamble.ENEMY_FALLS_FOR_FEINT, feint_chance(guarding ? FEINT_AT_GUARD_CHANCE : PLAYER_FEINT_CHANCE))) {
            System.out.println(StyleHelper.style("You feint, and " + enemy.getName() + " blocks a strike that never comes! They are ", StyleHelper.GREEN) + ENEMY_OFF_BALANCE);
            enemy_exposed = true;
            enemy_move = EnemyMove.OFF_BALANCE;                 // They blocked instead of what they were going to do
        } else if (guarding) {
            String reaction = times_seen(PlayerMove.FEINT) > 0 ? " has seen that before! You are " : " was waiting for it! You are ";
            System.out.println(StyleHelper.style("You feint, but " + enemy.getName() + reaction, StyleHelper.RED) + PLAYER_OFF_BALANCE);
            feint_seen_through = true;
        } else {
            System.out.println("You feint, but " + enemy.getName() + " doesn't fall for it.");
        }
    }

    private void player_throws(Item item) {
        System.out.println("You throw " + IO.item_label(item) + " at " + enemy.getName() + "..");
        Darklighter.pause(SUSPENSE);

        if (dice.happens(Gamble.MISS, miss_chance(player, enemy, false))) {
            System.out.println(StyleHelper.attack_miss_message("It misses, and lands on the ground."));
            land(item);
            return;
        }

        if (item.is_oil()) {
            System.out.println(StyleHelper.style("The flask shatters, and covers " + enemy.getName() + " in oil!", StyleHelper.GREEN));
            boolean was_on_fire = enemy.is_on_fire();
            enemy.cover_in_oil();
            if (was_on_fire) { System.out.println(StyleHelper.style("The flames on them flare up!", StyleHelper.RED)); }
        }
        if (item.alight) {
            enemy.set_on_fire();
            System.out.println(StyleHelper.style(enemy.getName() + " catches fire!", StyleHelper.RED));
            Darklighter.event_log.record(player.getName() + " set " + enemy.getName() + " on fire");
        }
        if (item.is_oil()) { return; }                          // Nothing is left of it

        if (enemy_move == EnemyMove.GUARD) {
            System.out.println("It bounces off their guard, and lands on the ground.");
        } else if (enemy_move != EnemyMove.OFF_BALANCE && dice.happens(Gamble.THROW_UNBALANCES, unbalance_chance(item))) {
            System.out.println(StyleHelper.style("It hits them hard! They are ", StyleHelper.GREEN) + ENEMY_OFF_BALANCE);
            enemy_exposed = true;
            enemy_move = EnemyMove.OFF_BALANCE;                 // Instead of what they were going to do
        } else {
            System.out.println("It hits them, and falls to the ground.");
        }
        land(item);
    }

    /**
     * On the tile they are both standing on
     */
    private void land(Item item) {
        player.getCurrent_room().place_item(item, player.getCurrent_pos_x(), player.getCurrent_pos_y());
    }

    static double unbalance_chance(Item item) {
        if (item.getWeight() < HEAVY_ENOUGH) { return 0; }
        return Math.min(MOST_UNBALANCE_CHANCE, item.getWeight() * UNBALANCE_CHANCE_PER_WEIGHT);
    }

    private void player_flees() {
        System.out.println("You make a run for it..");
        Darklighter.pause(SUSPENSE);
        boolean about_to_attack = enemy_move == EnemyMove.QUICK_ATTACK || enemy_move == EnemyMove.FEINT || looks_like_a_heavy_attack();
        if (dice.happens(Gamble.ESCAPE, about_to_attack ? RISKY_FLEE_CHANCE : SAFE_FLEE_CHANCE)) {
            player_fled = true;
            System.out.println("You get away from " + enemy.getName() + "!");
            Darklighter.event_log.record(player.getName() + " fled from " + enemy.getName());
        } else {
            System.out.println(enemy.getName() + " cuts off your escape!");
        }
    }

    /**
     * @param player_move - what the player just did, or null if the enemy moves before they can
     */
    private void enemy_acts(PlayerMove player_move) {
        boolean blocking = player_move == PlayerMove.BLOCK;
        double expected_heal = player_move == PlayerMove.HEAL ? learned_about(PlayerMove.HEAL, enemy.getInitiative()) : 0;

        boolean opening = player_exposed;                       // Only lasts for one turn
        player_exposed = feint_seen_through;
        feint_seen_through = false;

        boolean seems_safe = enemy_move == EnemyMove.WIND_UP || enemy_move == EnemyMove.GUARD;
        boolean lashes_out = seems_safe && !player_exposed && dice.happens(Gamble.LASH_OUT, lash_out_percent() / 100.0 + expected_heal);
        boolean does_nothing = enemy_move == EnemyMove.OFF_BALANCE || seems_safe && !lashes_out;
        if (!does_nothing) {
            Darklighter.pause(BETWEEN_ACTIONS);
        }
        if (lashes_out) {
            System.out.println(StyleHelper.style(enemy.getName() + (expected_heal > 0
                    ? " was waiting for you to heal, and lashes out!"
                    : " suddenly lashes out!"), StyleHelper.RED));
            Darklighter.pause(SUSPENSE);
            enemy_move = EnemyMove.QUICK_ATTACK;
        }

        switch (enemy_move) {
            case QUICK_ATTACK:
                boolean critical = opening && lands_critical(enemy, player);
                enemy_attacks((critical ? CRITICAL : 1) * (blocking ? BLOCKED : 1), critical);
                break;
            case HEAVY_ATTACK:
                boolean stopped = blocking && dice.happens(Gamble.GUARD_HOLDS, STOP_HEAVY_CHANCE - learned_about(PlayerMove.BLOCK, enemy.getStrength()));
                // Even a broken guard takes the extra force out of it
                boolean hit = enemy_attacks(stopped ? HEAVY * BLOCKED : blocking ? 1 : HEAVY, false);
                if (!hit || player.hasDied()) { break; }
                if (blocking) { Darklighter.pause(SUSPENSE); }

                if (stopped) {
                    System.out.println(StyleHelper.style("Your guard holds, and " + enemy.getName() + " stumbles back! They are ", StyleHelper.GREEN) + ENEMY_OFF_BALANCE);
                    enemy_exposed = true;
                } else if (blocking) {
                    System.out.println(StyleHelper.style(times_seen(PlayerMove.BLOCK) > 0
                            ? enemy.getName() + " knew you would block, and breaks through your guard!"
                            : "The blow broke through your guard!", StyleHelper.RED));
                }
                break;
            case FEINT:
            case FAKE_HEAVY_ATTACK:
                if (blocking) {
                    System.out.println(StyleHelper.style("It was a feint! You blocked nothing, and now you are ", StyleHelper.RED) + PLAYER_OFF_BALANCE);
                    player_exposed = true;
                    enemy_feint_landed = true;
                } else {
                    System.out.println(enemy.getName() + " was only feinting.");
                }
                break;
            case HEAL:
                enemy.check_healing();
                break;
            case FLEE:
                System.out.println(enemy.getName() + " manages to flee!");
                Darklighter.event_log.record(enemy.getName() + " fled from " + player.getName());
                enemy_fled = true;
                break;
            default:                                            // Winding up, guarding or off balance
                break;
        }
    }

    int lash_out_percent() {
        int health = enemy.getHealth().getStat_level();
        int max_health = enemy.getMaxHealth().getStat_level();
        int percent = LASH_OUT_PERCENT;
        for (int threshold : DESPERATE_BELOW_PERCENT) {
            if (health * 100 < threshold * max_health) { percent += LASH_OUT_PERCENT; }
        }
        return percent;
    }

    /**
     * @return boolean - whether it hit
     */
    private boolean enemy_attacks(double power, boolean critical) {
        Ability ability = enemy.roll_combat_ability();
        if (misses(enemy, player, ability, critical, 0)) { return false; }

        enemy.attack(player, ability, power, critical);
        if (player.hasDied()) {
            Darklighter.record_kill(enemy, player);
        }
        return true;
    }

    /**
     * @param learned_to_dodge - how much likelier it is to miss, because the defender has seen this attack before
     */
    private boolean misses(Character attacker, Character defender, Ability ability, boolean critical, double learned_to_dodge) {
        double chance = miss_chance(attacker, defender, critical);
        if (!critical) { chance = Math.min(HIGHEST_MISS_CHANCE, chance + learned_to_dodge); }
        if (!dice.happens(Gamble.MISS, chance)) { return false; }

        attacker.use_up(ability);
        System.out.println(StyleHelper.attack_miss_message(
                attacker.getName() + " tries to hit " + defender.getName() + " with " + ability.getName()
                        + (learned_to_dodge > 0 && !critical ? ", but they have seen that before, and dodge it!" : ", but misses!")));
        return true;
    }

    static double miss_chance(Character attacker, Character defender, boolean critical) {
        if (critical) { return LOWEST_MISS_CHANCE; }

        int harder_to_hit = defender.getDexterity().getStat_level() - attacker.getAttack().getStat_level();
        double chance = USUAL_MISS_CHANCE + harder_to_hit * MISS_CHANCE_PER_POINT;
        return Math.max(LOWEST_MISS_CHANCE, Math.min(HIGHEST_MISS_CHANCE, chance));
    }

    private boolean lands_critical(Character attacker, Character defender) {
        boolean critical = dice.happens(Gamble.CRITICAL_HIT, CRITICAL_CHANCE);
        System.out.println(StyleHelper.style(critical
                ? attacker.getName() + " takes advantage of the opening!"
                : defender.getName() + " recovers just in time!", StyleHelper.BOLD));
        Darklighter.pause(SUSPENSE);
        return critical;
    }

    /**
     * Some effects take health each turn, which can kill
     */
    private static void status_effects_wear_off(Character character) {
        boolean affected = !character.getActive_status_effects().isEmpty();
        character.decrease_active_status_effects();
        if (affected) {
            Darklighter.pause(SUSPENSE);
        }
        if (character.getHealth().getStat_level() <= 0 && !character.hasDied()) {
            character.loseHealth(0);
            Darklighter.event_log.record(character.getName() + " died of their wounds");
        }
    }
}
