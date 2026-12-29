package com.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * How the game tells the player what happens:
 *  1. Every kind of message looks different, and always looks the same. Green is the player and red is an enemy, for
 *     their names and the symbol before their actions. The rest of an action is plain
 *  2. Messages of the same kind stay together, with a gap before a different kind. Results stay with their cause
 *  3. Each message waits a moment, and longer before a different kind. Nothing waits right after the player answers
 *  4. There is always a gap before a list of choices, and before each turn of a fight
 *  5. In a fight, both sides' actions, their results, warnings and fire each use their own kind. The player is always
 *     called by their name, never "you", so it can be coloured
 *  6. The amount of damage is always bold, whatever caused it
 */
class MessageTest extends GameTest {

    private static final String YOU = "(?i).*\\byour?\\b.*";
    private static final String LINE = System.lineSeparator();
    private static final String GAP = LINE + LINE;

    private final List<Integer> waits = new ArrayList<>();      // In milliseconds

    @BeforeEach
    void remember_every_wait() { Darklighter.pauser = waits::add; }

    // ---------------------------------------------------------------- 1. Looks

    @Test
    void every_kind_of_message_looks_different() {
        Set<String> looks = new HashSet<>();
        for (Message kind : Message.values()) { looks.add(kind.styled("the same words")); }

        assertEquals(Message.values().length, looks.size());
    }

    @Test
    void every_kind_can_be_told_apart_without_colour() {
        Set<String> looks = new HashSet<>();
        for (Message kind : Message.values()) { looks.add(without_colour(kind.styled("the same words"))); }

        assertEquals(Message.values().length, looks.size());
    }

    @Test
    void the_symbol_before_an_action_is_green_for_the_player_and_red_for_an_enemy() {
        assertTrue(Message.action_by(player).styled("").contains(StyleHelper.GREEN));
        assertTrue(Message.action_by(rat()).styled("").contains(StyleHelper.RED));
    }

    @Test
    void the_words_of_an_action_and_its_result_are_plain() {
        for (Message kind : List.of(Message.PLAYER_ACTION, Message.ENEMY_ACTION, Message.RESULT)) {
            assertTrue(kind.styled("words").endsWith((kind == Message.RESULT ? "    " : StyleHelper.RESET) + "words" + StyleHelper.RESET));
        }
    }

    @Test
    void in_an_attack_the_players_name_is_green_and_the_enemys_is_red_whoever_attacks() {
        leave_nothing_to_chance();
        Enemy rat = rat();
        String green_name = StyleHelper.GREEN + PLAYER_NAME + StyleHelper.RESET;
        String red_name = StyleHelper.RED + "Rat" + StyleHelper.RESET;

        player.attack(rat, player.kick, 1, false);
        assertTrue(printed_in_colour().contains(green_name + " kicks " + red_name + "!"));

        rat.attack(player, player.kick, 1, false);
        assertTrue(printed_in_colour().contains(red_name + " kicks " + green_name + "!"));
    }

    @Test
    void names_keep_their_colour_in_a_warning_which_is_yellow_around_them() {
        Enemy rat = rat();

        String warning = Message.INTENT.styled(new Fight(player, rat).warning(Fight.EnemyMove.GUARD));

        assertTrue(warning.contains(StyleHelper.RED + "Rat" + StyleHelper.RESET + StyleHelper.YELLOW));
    }

    // ---------------------------------------------------------------- 2. Gaps

    @Test
    void messages_of_the_same_kind_stay_together() {
        Message.WORLD.show("first");
        Message.WORLD.show("second");

        assertTrue(printed().endsWith("~ first" + LINE + "~ second" + LINE));
    }

    @Test
    void there_is_a_gap_before_a_different_kind_of_message() {
        Message.PLAYER_ACTION.show("first");
        Message.ENEMY_ACTION.show("second");

        assertTrue(printed().endsWith("> first" + GAP + "< second" + LINE));
    }

    @Test
    void a_result_is_indented_under_what_caused_it_without_a_gap() {
        Message.PLAYER_ACTION.show("cause");
        Message.RESULT.show("result");

        assertTrue(printed().endsWith("> cause" + LINE + "    result" + LINE));
    }

    // ---------------------------------------------------------------- 3. Waiting

    @Test
    void every_message_after_the_first_waits_and_waits_longer_before_a_different_kind() {
        Message.PLAYER_ACTION.show("cause");
        Message.RESULT.show("result");
        Message.ENEMY_ACTION.show("another kind");

        assertEquals(List.of(Message.BETWEEN_MESSAGES, Message.BETWEEN_KINDS), waits);
        assertTrue(Message.BETWEEN_KINDS > Message.BETWEEN_MESSAGES);
    }

    @Test
    void the_first_message_after_the_player_answers_does_not_wait() {
        Message.ENEMY_ACTION.show("before");
        type(YES);
        IO.read_command();

        Message.PLAYER_ACTION.show("after");

        assertTrue(waits.isEmpty());
        assertTrue(printed().endsWith(GAP + "> after" + LINE));
    }

    @Test
    void news_under_the_map_does_not_wait_as_the_map_stays_on_the_screen() {
        player.getCurrent_room().add_news("first");
        player.getCurrent_room().add_news("second");

        player.getCurrent_room().print_grid();

        assertTrue(waits.isEmpty());
        assertTrue(printed().endsWith(GAP + "~ first" + LINE + "~ second" + LINE));
    }

    // ---------------------------------------------------------------- 4. Choices and turns

    @Test
    void there_is_a_gap_between_the_enemys_warning_and_the_players_choices() throws Exception {
        type(FLEE);
        Message.INTENT.show("Rat is up to something");

        IO.combat_message("", false);

        assertTrue(printed().contains("! Rat is up to something" + GAP + "1. Attack"));
    }

    @Test
    void a_new_turn_waits_so_the_player_can_read_how_the_last_one_ended() {
        Message.WORLD.show("the last thing that happened");

        Message.start_section();

        assertEquals(List.of(Message.BETWEEN_KINDS), waits);
        assertTrue(printed().endsWith("happened" + GAP));
    }

    // ---------------------------------------------------------------- 5. In a fight

    @Test
    void both_sides_actions_and_what_fire_does_are_shown_in_separate_groups() {
        make_room_empty();
        leave_nothing_to_chance();
        Enemy rat = rat();
        set_full_health(rat, PLENTY_OF_HEALTH);
        rat.set_on_fire();

        new Fight(player, rat).play_round(Fight.PlayerMove.BLOCK, Fight.EnemyMove.FEINT);

        assertTrue(printed().endsWith(
                "> Bob raises their guard." + GAP
                + "< Rat was only feinting!" + LINE
                + "    Bob blocked nothing, and is now  OFF BALANCE " + GAP
                + "~ Rat is on fire, and burns for " + Room.FIRE_DAMAGE + " damage!" + LINE));
    }

    @Test
    void whatever_happens_in_a_fight_the_player_is_called_by_their_name() {
        make_room_empty();
        roll_highest_numbers();
        List<Fight.PlayerMove> moves = List.of(Fight.PlayerMove.BLOCK, Fight.PlayerMove.FEINT, Fight.PlayerMove.FLEE);

        for (boolean gambles_happen : List.of(true, false)) {
            if (gambles_happen) { make_happen(Gamble.values()); } else { prevent(Gamble.values()); }

            for (Fight.EnemyMove enemy_move : Fight.EnemyMove.values()) {
                for (Fight.PlayerMove move : moves) {
                    Enemy rat = rat();
                    set_full_health(rat, PLENTY_OF_HEALTH);
                    set_full_health(player, PLENTY_OF_HEALTH);
                    Fight fight = new Fight(player, rat);
                    fight.recognise_enemy();
                    fight.play_round(move, enemy_move);
                    fight.start_next_round();
                }
            }
        }

        assertTrue(printed().contains(PLAYER_NAME));
        printed().lines().forEach(line -> assertFalse(line.matches(YOU), line));
    }

    // ---------------------------------------------------------------- 6. Damage

    @Test
    void the_damage_an_attack_does_is_bold() {
        leave_nothing_to_chance();
        Enemy rat = rat_without_armour();

        player.attack(rat, player.kick, 1, false);

        int damage_done = PLENTY_OF_HEALTH - health_of(rat);
        assertTrue(printed_in_colour().contains("deals " + bold(damage_done) + " damage"));
    }

    @Test
    void the_damage_armour_deflects_is_bold() {
        double deflects_half = 1.5;
        int damage = 10;
        int deflected = 5;
        Enemy rat = rat_without_armour();
        rat.equipChestArmour(new Armour("Test Armour", "A test item.", 1, 1, 0, PLENTY_OF_HEALTH, deflects_half, false, true, new ItemType[]{}));

        player.return_damage_after_armour_defense(damage, rat);

        assertTrue(printed_in_colour().contains("deflects " + bold(deflected) + " points of damage"));
    }

    @Test
    void the_damage_poison_does_is_bold() {
        prevent(Gamble.FAITH_EASES_POISON);
        player.process_status_effects(player.menial_p);

        assertTrue(printed_in_colour().contains("takes " + bold(player.poison_damage_per_turn(player.menial_p))));
    }

    @Test
    void the_damage_fire_does_is_bold() {
        make_room_empty();
        set_full_health(player, PLENTY_OF_HEALTH);
        player.set_on_fire();

        player.getCurrent_room().burn(player);
        player.getCurrent_room().print_news();

        assertTrue(printed_in_colour().contains("burns for " + bold(Room.FIRE_DAMAGE)));
    }

    private static String bold(int amount) { return StyleHelper.BOLD + amount + StyleHelper.RESET; }

    private Enemy rat_without_armour() {
        Enemy rat = rat();
        rat.unequip_chest_armour();
        rat.unequip_head_armour();
        set_full_health(rat, PLENTY_OF_HEALTH);
        return rat;
    }
}
