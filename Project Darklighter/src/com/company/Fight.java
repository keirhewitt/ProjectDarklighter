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
 * Special abilities work best at one moment each, like while the enemy winds up, and take time to come back. See Moment.
 * Nothing is certain: a feint looks exactly like a quick attack, and every answer to a move has its own odds.
 */
public class Fight {

    public enum EnemyMove { QUICK_ATTACK, FEINT, WIND_UP, HEAVY_ATTACK, FAKE_HEAVY_ATTACK, GUARD, HEAL, FLEE, OFF_BALANCE }

    public enum PlayerMove { ATTACK, BLOCK, FEINT, HEAL, CHANGE_WEAPON, THROW, FLEE }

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
    static final double SPIN_PAST_GUARD_CHANCE = 0.75;          // Pirouette Strike, otherwise the guard stops it as usual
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
    private boolean enemy_just_kicked = false;                  // By the player's last move
    private boolean enemy_just_failed_to_hit = false;           // They missed, or were only feinting
    private boolean player_just_failed_to_hit;                  // The same, this round
    private boolean guard_was_hit;                              // The enemy's, this round
    private boolean waiting_to_catch_attack;                    // This round, instead of attacking
    private boolean attack_prevented;                           // By something that hit the enemy this round
    private boolean player_has_acted = false;
    private boolean enemy_has_acted = false;
    private boolean feint_seen_through = false;
    private boolean enemy_feint_landed = false;                 // So the enemy acts next, before the player
    private boolean has_studied = false;
    private boolean player_fled = false;
    private boolean enemy_fled = false;

    public Fight(Player player, Enemy enemy) {
        this.player = player;
        this.enemy = enemy;
        player.recover_abilities_for_new_fight();
        enemy.recover_abilities_for_new_fight();
    }

    /**
     * Fights until somebody dies or runs away
     */
    public void run() throws IOException, InterruptedException {
        recognise_enemy();

        if (enemy_goes_first()) {
            Message.NOTICE.show(enemy.shown_name() + " is quicker, and moves first!");
            enemy_opens();
        } else {
            Message.NOTICE.show(player.shown_name() + " is quicker, and moves first!");
            enemy_move = choose_enemy_move();
        }

        while (!is_over()) {
            status_effects_wear_off(player);
            if (!is_over()) { status_effects_wear_off(enemy); }
            if (is_over()) { break; }

            Message.start_section();
            IO.show_combat_information(player, enemy);
            if (enemy_exposed) {
                Message.NOTICE.show(enemy.shown_name() + " is " + ENEMY_OFF_BALANCE + ", attack now!");
            }
            if (player_exposed) {
                Message.NOTICE.show(player.shown_name() + " is " + PLAYER_OFF_BALANCE + ", and can't block this turn!");
            }
            Message.INTENT.show(warning(enemy_move));

            boolean took_turn;
            do {
                took_turn = play_round(choose_player_move(), enemy_move);
            } while (!took_turn);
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

        if (enemy_feint_landed && !is_over()) {
            Message.NOTICE.show(player.shown_name() + " is " + PLAYER_OFF_BALANCE + ", and " + enemy.shown_name() + " moves first!");
            enemy_acts(null);
            enemy_move = next_enemy_move();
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

        Message.NOTICE.show(enemy.is_race_known() || enemy.is_size_known()
                ? player.shown_name() + " sizes up " + enemy.shown_name() + ": " + enemy.looks() + "."
                : player.shown_name() + " can't make out what " + enemy.shown_name() + " is.");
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
        Message.PLAYER_ACTION.show(player.shown_name() + " studies " + enemy.shown_name() + " closely..");
        if (!dice.happens(Gamble.READ_ENEMY, study_chance())) {
            Message.RESULT.show("But " + player.shown_name() + " can't read them.");
        } else if (enemy_move == EnemyMove.FEINT || enemy_move == EnemyMove.FAKE_HEAVY_ATTACK) {
            Message.RESULT.show("Their weight is on the back foot: it's a feint!");
        } else {
            Message.RESULT.show("Their eyes are fixed on " + player.shown_name() + ": the strike is real!");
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
        String name = enemy.shown_name();
        String weapon = enemy.getEquipped_weapon().shown_name();
        switch (move) {
            case QUICK_ATTACK:
            case FEINT:        return name + " draws back their " + weapon + ", ready to strike.";
            case WIND_UP:      return name + " slowly raises their " + weapon + " high, building up to something..";
            case HEAVY_ATTACK:
            case FAKE_HEAVY_ATTACK:
                               return name + " is about to bring their " + weapon + " down with all their strength!";
            case GUARD:        return name + (can_catch_attack_while_guarding() ? " crosses their blades, watching for an attack to catch." : " raises their guard.");
            case HEAL:         return name + " reaches for something to heal with.";
            case FLEE:         return name + " is looking for a way out.";
            default:           return name + " can't do anything this turn.";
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
                Message.MISTAKE.show("Please enter a number from the list!");
                continue;
            }

            PlayerMove move = PlayerMove.values()[choice - 1];
            if (move == PlayerMove.BLOCK && player_exposed) {
                Message.MISTAKE.show(player.shown_name() + " is " + PLAYER_OFF_BALANCE + ", and can't block this turn!");
            } else if (move == PlayerMove.HEAL && !player.has_healing_items()) {
                Message.MISTAKE.show(player.shown_name() + " doesn't have any healing items!");
            } else if (move == PlayerMove.CHANGE_WEAPON && !player.has_weapons()) {
                Message.MISTAKE.show(player.shown_name() + " doesn't have any other weapons!");
            } else if (move == PlayerMove.THROW && player.getInventory().return_inventory().isEmpty()) {
                Message.MISTAKE.show(player.shown_name() + " doesn't have anything to throw!");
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
        Message.RESULT.show(enemy.shown_name() + " stumbles, and loses track of " + player.shown_name() + "'s attacks!");
    }

    private boolean is_attack_except_kick(PastMove past) { return past.attack() != null && past.attack() != player.kick; }

    /**
     * Nobody can guard while they are off balance, so the other moves are likelier
     */
    double chance_of_next_move(EnemyMove move) {
        if (!enemy_exposed) { return chance_of(move, enemy); }
        return move == EnemyMove.GUARD ? 0 : chance_of(move, enemy) / (1 - chance_of(EnemyMove.GUARD, enemy));
    }

    private EnemyMove choose_enemy_move() {
        int choice = enemy.roll_combat_choice();
        if (choice == 3) { return EnemyMove.FLEE; }
        if (choice == 2 && enemy.has_healing_items()) { return EnemyMove.HEAL; }

        double roll = dice.chance_roll();
        for (EnemyMove move : USUAL_MOVES.keySet()) {
            roll -= chance_of_next_move(move);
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
     * @return - false if the player cancelled while choosing an attack or item, so nothing happened
     */
    boolean play_round(PlayerMove player_move, EnemyMove shown_move) {
        enemy_move = shown_move;

        boolean opening = enemy_exposed;                        // Only lasts for one turn
        enemy_exposed = false;
        boolean just_kicked = enemy_just_kicked;
        enemy_just_kicked = false;
        attack_prevented = false;
        waiting_to_catch_attack = false;
        player_just_failed_to_hit = false;
        guard_was_hit = false;
        Ability attack = null;
        boolean cancelled = false;

        switch (player_move) {
            case ATTACK:        attack = player_attacks(opening, just_kicked); cancelled = attack == null; break;
            case FEINT:         player_feints(); break;
            case HEAL:          cancelled = !player.show_player_healing_items(); break;
            case CHANGE_WEAPON: cancelled = !player.show_player_weapons(); break;
            case THROW:         player_throws(IO.take_one(to_throw)); break;
            case FLEE:          player_flees(); break;
            case BLOCK:         Message.PLAYER_ACTION.show(player.shown_name() + " raises their guard."); break;
        }

        if (cancelled) {
            enemy_exposed = opening;                            // They can still use it
            enemy_just_kicked = just_kicked;
            return false;
        }

        player_has_acted = true;
        if (!is_over()) {
            enemy_acts(player_move);
        }
        remember(new PastMove(player_move, attack));
        player.recharge_abilities_after_turn();
        enemy.recharge_abilities_after_turn();
        fire_burns();
        return true;
    }

    private void fire_burns() {
        if (is_over()) { return; }
        Darklighter.fire_burns_fighters(player, enemy);
    }

    /**
     * @return Ability - the attack they chose, or null if they cancelled
     */
    private Ability player_attacks(boolean opening, boolean just_kicked) {
        Ability ability;
        int choice;
        do {
            choice = IO.show_player_attacks();
            if (choice == IO.CANCELLED) { return null; }
            ability = player.compile_active_abilities_and_return().get(choice);
        } while (!player.isAbility(choice));

        boolean critical = opening && lands_critical(player, enemy);
        boolean at_best_moment = is_best_moment_for_player(ability.getBest_moment(), opening, just_kicked);
        if (ability.has_trait(TacticalTrait.CATCHES_QUICK_ATTACKS) && enemy_move == EnemyMove.FEINT) {
            wait_to_catch_attack_that_never_comes(ability);
        } else if (at_best_moment && ability.has_trait(TacticalTrait.STRIKES_WITH_BOTH_WEAPONS)) {
            rush_with_both_weapons(ability, critical);
        } else {
            strike_once(ability, critical, at_best_moment);
        }

        if (enemy.hasDied()) {
            Darklighter.record_kill(player, enemy, ability);
        }
        return ability;
    }

    private void strike_once(Ability ability, boolean critical, boolean at_best_moment) {
        if (misses(player, enemy, ability, ability.getName(), critical, learned_to_dodge(ability))) {
            player_just_failed_to_hit = true;
            return;
        }

        double power_after_guard = power_against_enemys_guard(ability);
        player.attack(enemy, ability, (critical ? CRITICAL : 1) * power_after_guard, critical, at_best_moment);
        if (!enemy.hasDied()) { affect_enemys_next_move(ability); }
    }

    private void rush_with_both_weapons(Ability ability, boolean critical) {
        double power_after_guard = power_against_enemys_guard(ability);
        boolean hit = strike_with_both_weapons(player, enemy, ability, critical ? CRITICAL : 1, power_after_guard, critical, learned_to_dodge(ability));
        player_just_failed_to_hit = !hit;
        if (!hit) { guard_was_hit = false; }
    }

    private double power_against_enemys_guard(Ability ability) {
        double power = power_against_guard(player, enemy, ability, enemy_move == EnemyMove.GUARD);
        guard_was_hit = power < 1;
        return power;
    }

    /**
     * Each weapon can hit or miss, and there is extra damage if both of them hit
     * @param power             - without a guard, which is the only thing that takes away from the extra damage
     * @param power_after_guard - 1 if there isn't one
     * @return - whether either of them hit
     */
    private boolean strike_with_both_weapons(Character attacker, Character defender, Ability ability, double power, double power_after_guard,
                                             boolean critical, double learned_to_dodge) {
        boolean at_best_moment = true;

        boolean first_hits = !misses(attacker, defender, ability, attacker.getEquipped_weapon().shown_name(), critical, learned_to_dodge);
        if (first_hits) { attacker.attack(defender, ability, power * power_after_guard, critical, at_best_moment); }
        if (defender.hasDied()) { return true; }

        boolean second_hits = !misses(attacker, defender, ability, attacker.getOff_hand().shown_name(), critical, learned_to_dodge);
        if (second_hits) { attacker.follow_up_with_off_hand(defender, ability, power * power_after_guard, critical); }
        if (defender.hasDied()) { return true; }

        if (first_hits && second_hits) { attacker.do_extra_damage_for_hitting_with_both_weapons(defender, power_after_guard); }
        return first_hits || second_hits;
    }

    /**
     * See enemy_acts() for what it costs them
     */
    private void wait_to_catch_attack_that_never_comes(Ability ability) {
        player.use_up(ability);
        waiting_to_catch_attack = true;
        Message.PLAYER_ACTION.show(player.shown_name() + " crosses their blades, ready to catch the attack..");
    }

    /**
     * What an attack does besides damage, if it landed
     */
    private void affect_enemys_next_move(Ability ability) {
        if (ability == player.kick && enemy_move != EnemyMove.GUARD) {
            enemy_just_kicked = true;
            forget_attacks_except_kicks();
        }
        if (ability.has_trait(TacticalTrait.STOPS_ATTACKS)) {
            attack_prevented = true;
            if (is_enemy_about_to_attack()) { stop_enemys_attack(); }
        }
        if (ability.has_trait(TacticalTrait.CATCHES_QUICK_ATTACKS) && enemy_move == EnemyMove.QUICK_ATTACK) { stop_enemys_attack(); }
    }

    private boolean is_enemy_about_to_attack() {
        return enemy_move == EnemyMove.QUICK_ATTACK || enemy_move == EnemyMove.FEINT || looks_like_a_heavy_attack();
    }

    /**
     * Even if it was only a feint, as the player can't tell. There is so much force behind a heavy attack that stopping one
     * knocks them off balance too
     */
    private void stop_enemys_attack() {
        boolean was_heavy = looks_like_a_heavy_attack();
        Message.RESULT.show("It stops " + enemy.shown_name() + " before they can strike!" + (was_heavy ? " They are " + ENEMY_OFF_BALANCE : ""));
        knock_enemy_off_balance();
        enemy_exposed = was_heavy;                              // Otherwise they only lose this turn
    }

    private void knock_enemy_off_balance() {
        enemy_exposed = true;
        enemy_move = EnemyMove.OFF_BALANCE;                     // Instead of what they were going to do
    }

    /**
     * A guard stops most of the damage, unless the attack finds a way past it
     */
    private double power_against_guard(Character attacker, Character defender, Ability ability, boolean guarding) {
        if (!guarding) { return 1; }
        if (ability.has_trait(TacticalTrait.GETS_PAST_GUARD) && dice.happens(Gamble.SPINS_PAST_GUARD, SPIN_PAST_GUARD_CHANCE)) {
            Message.action_by(attacker).show(attacker.shown_name() + " spins past " + defender.shown_name() + "'s guard!");
            return 1;
        }
        return BLOCKED;
    }

    /**
     * @param moment - null for attacks that aren't special abilities
     */
    private boolean is_best_moment_for_player(Moment moment, boolean opening, boolean just_kicked) {
        if (moment == null) { return false; }
        switch (moment) {
            case OPPONENT_BUSY:          return enemy_move == EnemyMove.WIND_UP || enemy_move == EnemyMove.HEAL;
            case OPPONENT_GUARDING:      return enemy_move == EnemyMove.GUARD;
            case HEAVY_ATTACK_COMING:    return looks_like_a_heavy_attack();
            case QUICK_ATTACK_COMING:    return enemy_move == EnemyMove.QUICK_ATTACK;
            case OPPONENT_JUST_FAILED_TO_HIT: return enemy_just_failed_to_hit;
            case OPPONENT_JUST_KICKED:   return just_kicked;
            case OPPONENT_OFF_BALANCE:   return opening;
            case OPPONENT_BADLY_WOUNDED: return is_badly_wounded(enemy);
            case FIRST_MOVE:             return !player_has_acted;
            case USER_HURT:              return player.is_hurt();
            default:                     throw new IllegalArgumentException("Nothing says when it is " + moment);
        }
    }

    /**
     * The player never makes heavy attacks, and enemies can't kick
     * @param player_move - this round, or null if the enemy acts before they can
     */
    private boolean is_best_moment_for_enemy(Moment moment, PlayerMove player_move, boolean opening) {
        if (moment == null) { return false; }
        switch (moment) {
            case OPPONENT_BUSY:          return player_move == PlayerMove.HEAL || player_move == PlayerMove.CHANGE_WEAPON || player_move == PlayerMove.THROW;
            case OPPONENT_GUARDING:      return player_move == PlayerMove.BLOCK;
            case OPPONENT_OFF_BALANCE:   return opening;
            case OPPONENT_BADLY_WOUNDED: return is_badly_wounded(player);
            case OPPONENT_JUST_FAILED_TO_HIT: return player_just_failed_to_hit;
            case FIRST_MOVE:             return !enemy_has_acted;
            case USER_HURT:              return enemy.is_hurt();
            default:                     return false;
        }
    }

    private static boolean is_badly_wounded(Character character) {
        return character.has_less_than_percent_of_health(Moment.BADLY_WOUNDED_BELOW_PERCENT);
    }

    private void player_feints() {
        boolean guarding = enemy_move == EnemyMove.GUARD;
        boolean can_react = enemy_move != EnemyMove.OFF_BALANCE;
        Message.PLAYER_ACTION.show(player.shown_name() + " feints..");
        if (can_react && dice.happens(Gamble.ENEMY_FALLS_FOR_FEINT, feint_chance(guarding ? FEINT_AT_GUARD_CHANCE : PLAYER_FEINT_CHANCE))) {
            Message.RESULT.show(enemy.shown_name() + " blocks a strike that never comes! They are " + ENEMY_OFF_BALANCE);
            knock_enemy_off_balance();
        } else if (guarding) {
            String reaction = times_seen(PlayerMove.FEINT) > 0 ? " has seen that before! " : " was waiting for it! ";
            Message.RESULT.show(enemy.shown_name() + reaction + player.shown_name() + " is " + PLAYER_OFF_BALANCE);
            feint_seen_through = true;
            player_just_failed_to_hit = true;
        } else {
            Message.RESULT.show(enemy.shown_name() + " doesn't fall for it.");
            player_just_failed_to_hit = true;
        }
    }

    private void player_throws(Item item) {
        Message.PLAYER_ACTION.show(player.shown_name() + " throws " + IO.item_label(item) + " at " + enemy.shown_name() + "..");

        if (throw_misses(player, enemy, dice)) {
            thrown_item_misses(item);
        } else {
            enemy.get_hit_by(item, player, Message.RESULT::show);
            if (!item.shatters()) { thrown_item_strikes_enemy(item); }
        }
    }

    /**
     * As likely as an attack that isn't critical, from any distance
     */
    static boolean throw_misses(Character thrower, Character target, Dice dice) {
        boolean critical = false;
        return dice.happens(Gamble.MISS, miss_chance(thrower, target, critical));
    }

    private void thrown_item_misses(Item item) {
        if (item.breaks_on_the_ground()) {
            Message.RESULT.show("It misses, breaks on the ground and is wasted!");
        } else {
            Message.RESULT.show("It misses, and lands on the ground.");
            land(item);
        }
    }

    private void thrown_item_strikes_enemy(Item item) {
        if (enemy_move == EnemyMove.GUARD) {
            Message.RESULT.show("It bounces off their guard, and lands on the ground.");
        } else if (knocks_enemy_off_balance(item)) {
            Message.RESULT.show("It hits them hard! They are " + ENEMY_OFF_BALANCE);
            knock_enemy_off_balance();
        } else {
            Message.RESULT.show("It hits them, and falls to the ground.");
        }
        land(item);
    }

    private boolean knocks_enemy_off_balance(Item item) {
        return enemy_move != EnemyMove.OFF_BALANCE && dice.happens(Gamble.THROW_UNBALANCES, unbalance_chance(item));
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
        Message.PLAYER_ACTION.show(player.shown_name() + " makes a run for it..");
        if (dice.happens(Gamble.ESCAPE, is_enemy_about_to_attack() ? RISKY_FLEE_CHANCE : SAFE_FLEE_CHANCE)) {
            player_fled = true;
            Message.RESULT.show(player.shown_name() + " gets away from " + enemy.shown_name() + "!");
            Darklighter.event_log.record(player.getName() + " fled from " + enemy.getName());
        } else {
            Message.RESULT.show(enemy.shown_name() + " cuts off " + player.shown_name() + "'s escape!");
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
        enemy_just_failed_to_hit = false;

        boolean seems_safe = enemy_move == EnemyMove.WIND_UP || enemy_move == EnemyMove.GUARD;
        boolean lashes_out = seems_safe && !player_exposed && !attack_prevented && dice.happens(Gamble.LASH_OUT, lash_out_percent() / 100.0 + expected_heal);
        if (lashes_out) {
            Message.ENEMY_ACTION.show(enemy.shown_name() + (expected_heal > 0
                    ? " was waiting for " + player.shown_name() + " to heal, and lashes out!"
                    : " suddenly lashes out!"));
            enemy_move = EnemyMove.QUICK_ATTACK;
        }

        switch (enemy_move) {
            case QUICK_ATTACK:
                boolean critical = opening && lands_critical(enemy, player);
                enemy_just_failed_to_hit = !enemy_attacks(critical ? CRITICAL : 1, critical, blocking, player_move, opening);
                break;
            case HEAVY_ATTACK:
                boolean stopped = blocking && dice.happens(Gamble.GUARD_HOLDS, STOP_HEAVY_CHANCE - learned_about(PlayerMove.BLOCK, enemy.getStrength()));
                boolean can_be_critical = false;
                boolean still_guarded = false;
                // Even a broken guard takes the extra force out of it
                boolean hit = enemy_attacks(stopped ? HEAVY * BLOCKED : blocking ? 1 : HEAVY, can_be_critical, still_guarded, player_move, opening);
                enemy_just_failed_to_hit = !hit;
                if (!hit || player.hasDied()) { break; }

                if (stopped) {
                    Message.RESULT.show(player.shown_name() + "'s guard holds, and " + enemy.shown_name() + " stumbles back! They are " + ENEMY_OFF_BALANCE);
                    enemy_exposed = true;
                } else if (blocking) {
                    Message.RESULT.show(times_seen(PlayerMove.BLOCK) > 0
                            ? enemy.shown_name() + " knew " + player.shown_name() + " would block, and breaks through their guard!"
                            : "The blow breaks through " + player.shown_name() + "'s guard!");
                }
                break;
            case FEINT:
            case FAKE_HEAVY_ATTACK:
                Message.ENEMY_ACTION.show(enemy.shown_name() + " was only feinting!");
                enemy_just_failed_to_hit = true;
                if (blocking || waiting_to_catch_attack) {
                    Message.RESULT.show(player.shown_name() + (blocking ? " blocked" : " caught") + " nothing, and is now " + PLAYER_OFF_BALANCE);
                    player_exposed = true;
                    enemy_feint_landed = true;
                }
                break;
            case HEAL:
                enemy.check_healing();
                break;
            case FLEE:
                Message.ENEMY_ACTION.show(enemy.shown_name() + " manages to flee!");
                Darklighter.event_log.record(enemy.getName() + " fled from " + player.getName());
                enemy_fled = true;
                break;
            case GUARD:
                if (guard_was_hit && !attack_prevented && can_catch_attack_while_guarding() && enemy_notices_opening()) { cut_back_at_player(); }
                break;
            default:                                            // Winding up or off balance
                break;
        }
    }

    /**
     * Enemies move after the player, so they can only use Crossed Blades by waiting with their guard up
     */
    private boolean can_catch_attack_while_guarding() {
        return enemy.special_abilities().contains(enemy.crossed_blades) && enemy.is_ready(enemy.crossed_blades);
    }

    /**
     * @return - a special ability that suits the moment, or null if there isn't one or the enemy doesn't notice
     */
    private Ability ability_for_noticed_opening(PlayerMove player_move, boolean opening) {
        boolean too_slow = enemy_move != EnemyMove.QUICK_ATTACK;
        if (too_slow) { return null; }

        List<Ability> suited_to_moment = enemy.special_abilities_within_reach().stream()
                .filter(ability -> is_best_moment_for_enemy(ability.getBest_moment(), player_move, opening)).toList();
        if (suited_to_moment.isEmpty() || !enemy_notices_opening()) { return null; }

        Message.ENEMY_ACTION.show(enemy.shown_name() + " sees an opening!");
        Ability ability = suited_to_moment.get(dice.manualDiceRoll(suited_to_moment.size()) - 1);
        if (enemy.swap_weapon_for(ability)) {
            Message.ENEMY_ACTION.show(enemy.shown_name() + " swaps to their " + enemy.getEquipped_weapon().shown_name() + "!");
        }
        return ability;
    }

    private boolean enemy_notices_opening() { return dice.happens(Gamble.NOTICES_OPENING, enemy.chance_to_notice_opening()); }

    private void cut_back_at_player() {
        boolean critical = false;
        boolean at_best_moment = true;
        double full_power = 1;
        enemy_has_acted = true;
        enemy_just_failed_to_hit = misses(enemy, player, enemy.crossed_blades, enemy.crossed_blades.getName(), critical, 0);
        if (enemy_just_failed_to_hit) { return; }

        enemy.attack(player, enemy.crossed_blades, full_power, critical, at_best_moment);
        if (player.hasDied()) { Darklighter.record_kill(enemy, player, enemy.crossed_blades); }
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
     * @param guarded     - whether the player's guard still has to be taken off the damage
     * @param player_move - this round, or null if the enemy acts before they can
     * @param opening     - whether the player is off balance
     * @return boolean - whether it hit
     */
    private boolean enemy_attacks(double power, boolean critical, boolean guarded, PlayerMove player_move, boolean opening) {
        Ability ability = ability_for_noticed_opening(player_move, opening);
        if (ability == null) { ability = enemy.roll_combat_ability(); }
        boolean at_best_moment = is_best_moment_for_enemy(ability.getBest_moment(), player_move, opening);
        enemy_has_acted = true;
        double learned_to_dodge = 0;                            // Only enemies learn
        boolean hit;
        if (at_best_moment && ability.has_trait(TacticalTrait.STRIKES_WITH_BOTH_WEAPONS)) {
            double power_after_guard = power_against_guard(enemy, player, ability, guarded);
            hit = strike_with_both_weapons(enemy, player, ability, power, power_after_guard, critical, learned_to_dodge);
        } else {
            hit = !misses(enemy, player, ability, ability.getName(), critical, learned_to_dodge);
            if (hit) { enemy.attack(player, ability, power * power_against_guard(enemy, player, ability, guarded), critical, at_best_moment); }
        }
        if (player.hasDied()) {
            Darklighter.record_kill(enemy, player, ability);
        }
        return hit;
    }

    /**
     * @param attacks_with - what to call it, like the ability or the weapon
     * @param learned_to_dodge - how much likelier it is to miss, because the defender has seen this attack before
     */
    private boolean misses(Character attacker, Character defender, Ability ability, String attacks_with, boolean critical, double learned_to_dodge) {
        double chance = miss_chance(attacker, defender, critical);
        if (!critical) { chance = Math.min(HIGHEST_MISS_CHANCE, chance + learned_to_dodge); }
        if (!attack_roll_misses(attacker, chance)) { return false; }

        attacker.use_up(ability);
        Message.action_by(attacker).show(
                attacker.shown_name() + " tries to hit " + defender.shown_name() + " with " + attacks_with
                        + (learned_to_dodge > 0 && !critical ? ", but they have seen that before, and dodge it!" : ", but misses!"));
        return true;
    }

    /**
     * Somebody clumsy with two weapons has to roll twice, and misses if either of them does. Nothing tells the player
     */
    private boolean attack_roll_misses(Character attacker, double chance) {
        boolean misses = dice.happens(Gamble.MISS, chance);
        return misses || attacker.is_clumsy_with_two_weapons() && dice.happens(Gamble.MISS, chance);
    }

    static double miss_chance(Character attacker, Character defender, boolean critical) {
        if (critical) { return LOWEST_MISS_CHANCE; }

        int harder_to_hit = defender.getDexterity().getStat_level() - attacker.getAttack().getStat_level();
        double chance = USUAL_MISS_CHANCE + harder_to_hit * MISS_CHANCE_PER_POINT;
        if (attacker.has(Boon.STEADY_HAND)) { chance -= Boon.STEADY_HAND_FLAT_MISS_CHANCE_REDUCTION; }
        if (defender.has(Drawback.EASY_TO_HIT)) { chance -= Drawback.EASY_TO_HIT_FLAT_MISS_CHANCE_REDUCTION; }
        return Math.max(LOWEST_MISS_CHANCE, Math.min(HIGHEST_MISS_CHANCE, chance));
    }

    private boolean lands_critical(Character attacker, Character defender) {
        boolean critical = dice.happens(Gamble.CRITICAL_HIT, CRITICAL_CHANCE);
        Message.action_by(attacker).show(critical
                ? attacker.shown_name() + " takes advantage of the opening!"
                : defender.shown_name() + " recovers just in time!");
        return critical;
    }

    private static void status_effects_wear_off(Character character) {
        character.decrease_active_status_effects();
        character.die_if_out_of_health(Message.RESULT::show);
    }
}
