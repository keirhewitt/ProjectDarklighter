package com.company;

import com.company.Fight.EnemyMove;
import com.company.Fight.PlayerMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules for reading enemies, which takes intelligence and luck:
 *  1. When a fight starts, a clever enough player has a chance to recognise the enemy's race, and its size
 *  2. Combat Profile has a good chance to tell a feint from a real strike
 *  3. It can be used once per fight, only when a strike might be a feint, and the player can still act afterwards
 *  4. More intelligence means better chances, but never certainty
 */
class IntelligenceTest extends GameTest {

    private static final int MANY_TIMES = 1000;
    private static final int USUALLY = MANY_TIMES / 2;      // At least this many times
    private static final int GENIUS = 1000;
    private static final String STUDY = "7";                // Combat Profile's number in the menu

    private static final String FEINT_REVEALED = "it's a feint!";
    private static final String STRIKE_REVEALED = "the strike is real!";
    private static final String STUDY_FAILED = "you can't read them";

    private Enemy goblin;
    private Fight fight;
    private int enough_to_recognise;
    private int enough_to_study;

    @BeforeEach
    void start_a_fight_with_a_small_goblin() {
        enough_to_recognise = Fight.INTELLIGENCE_TO_RECOGNISE;
        enough_to_study = player.combat_profile.getStat_requirement();
        meet_a_small_goblin();
    }

    // ---------------------------------------------------------------- 1. Recognising enemies

    @Test
    void the_player_knows_nothing_about_an_enemy_until_they_recognise_it() {
        assertEquals("unknown", goblin.looks());
    }

    @Test
    void a_clever_enough_player_sometimes_recognises_an_enemys_race() {
        set_intelligence(enough_to_recognise);

        assertSometimesButNotAlways(times_recognised(() -> goblin.is_race_known()));
    }

    @Test
    void a_clever_enough_player_sometimes_recognises_an_enemys_size() {
        set_intelligence(enough_to_recognise);

        assertSometimesButNotAlways(times_recognised(() -> goblin.is_size_known()));
    }

    @Test
    void the_player_can_recognise_the_race_without_the_size() {
        set_intelligence(enough_to_recognise);

        assertSometimesButNotAlways(times_recognised(() -> goblin.is_race_known() && !goblin.is_size_known()));
    }

    @Test
    void a_player_who_is_not_clever_enough_never_recognises_anything() {
        set_intelligence(enough_to_recognise - 1);

        assertEquals(0, times_recognised(() -> goblin.is_race_known() || goblin.is_size_known()));
    }

    @Test
    void the_player_is_only_told_what_they_recognised() {
        goblin.reveal_race();
        assertEquals("goblin, size unknown", goblin.looks());

        goblin.reveal_size();
        assertEquals("small goblin", goblin.looks());
    }

    @Test
    void an_average_size_is_only_pointed_out_when_the_race_is_unknown() {
        goblin.set_looks(Trait.GOBLIN, Trait.MEDIUM);

        goblin.reveal_size();
        assertEquals("average size, race unknown", goblin.looks());

        goblin.reveal_race();
        assertEquals("goblin", goblin.looks());
    }

    @Test
    void an_enemy_stays_recognised_if_the_player_fights_it_again() {
        goblin.reveal_race();
        set_intelligence(enough_to_recognise - 1);

        new Fight(player, goblin).recognise_enemy();

        assertTrue(goblin.is_race_known());
    }

    // ---------------------------------------------------------------- 2. Combat Profile

    @Test
    void combat_profile_usually_spots_a_feint() throws IOException {
        set_intelligence(enough_to_study);

        assertUsuallyButNotAlways(times_studying_shows(FEINT_REVEALED, EnemyMove.FEINT));
    }

    @Test
    void combat_profile_usually_spots_a_real_strike() throws IOException {
        set_intelligence(enough_to_study);

        assertUsuallyButNotAlways(times_studying_shows(STRIKE_REVEALED, EnemyMove.QUICK_ATTACK));
    }

    @Test
    void combat_profile_never_gives_the_wrong_answer() throws IOException {
        set_intelligence(enough_to_study);

        assertEquals(0, times_studying_shows(STRIKE_REVEALED, EnemyMove.FEINT));
        assertEquals(0, times_studying_shows(FEINT_REVEALED, EnemyMove.QUICK_ATTACK));
    }

    @Test
    void the_player_is_told_when_combat_profile_fails() throws IOException {
        set_intelligence(enough_to_study);

        assertSometimesButNotAlways(times_studying_shows(STUDY_FAILED, EnemyMove.FEINT));
    }

    // ---------------------------------------------------------------- 3. When it can be used

    @Test
    void the_player_can_still_act_after_using_combat_profile() throws IOException {
        set_intelligence(enough_to_study);
        fight.enemy_move = EnemyMove.FEINT;
        type(STUDY, BLOCK);

        assertEquals(PlayerMove.BLOCK, fight.choose_player_move());
    }

    @Test
    void combat_profile_can_only_be_used_once_in_a_fight() throws IOException {
        set_intelligence(enough_to_study);
        fight.enemy_move = EnemyMove.FEINT;
        assertTrue(fight.can_study());

        type(STUDY, BLOCK);
        fight.choose_player_move();

        assertFalse(fight.can_study());
    }

    @Test
    void combat_profile_is_back_for_the_next_fight() throws IOException {
        set_intelligence(enough_to_study);
        study_during(EnemyMove.FEINT);

        meet_a_small_goblin();
        fight.enemy_move = EnemyMove.FEINT;

        assertTrue(fight.can_study());
    }

    @Test
    void combat_profile_is_only_offered_when_a_strike_might_be_a_feint() {
        set_intelligence(enough_to_study);
        Set<EnemyMove> might_be_a_feint = EnumSet.of(EnemyMove.QUICK_ATTACK, EnemyMove.FEINT);

        for (EnemyMove move : EnemyMove.values()) {
            fight.enemy_move = move;
            assertEquals(might_be_a_feint.contains(move), fight.can_study(), move.name());
        }
    }

    @Test
    void a_player_who_is_not_clever_enough_cannot_use_combat_profile() throws IOException {
        set_intelligence(enough_to_study - 1);
        fight.enemy_move = EnemyMove.FEINT;
        type(STUDY, BLOCK);

        fight.choose_player_move();

        assertFalse(printed().contains("Combat Profile"));
        assertFalse(printed().contains("You study"));
        assertTrue(printed().contains("Please enter a number from the list!"));
    }

    // ---------------------------------------------------------------- 4. More intelligence

    @Test
    void more_intelligence_makes_recognising_enemies_likelier() {
        assertTrue(Fight.recognise_chance(enough_to_recognise + 1) > Fight.recognise_chance(enough_to_recognise));
    }

    @Test
    void more_intelligence_makes_combat_profile_likelier_to_work() {
        assertTrue(study_chance_with(enough_to_study + 1) > study_chance_with(enough_to_study));
    }

    @Test
    void even_a_genius_is_never_certain() {
        double certain = 1;

        assertTrue(Fight.recognise_chance(GENIUS) < certain);
        assertTrue(study_chance_with(GENIUS) < certain);
    }

    // ---------------------------------------------------------------- Helpers

    private void meet_a_small_goblin() {
        goblin = rat();
        goblin.set_looks(Trait.GOBLIN, Trait.SMALL);
        fight = new Fight(player, goblin);
    }

    private void set_intelligence(int level) { player.getIntelligence().setStat_level(level); }

    private double study_chance_with(int intelligence) {
        set_intelligence(intelligence);
        return fight.study_chance();
    }

    /**
     * Meets a new small goblin many times, and counts how often the player recognises what they should
     */
    private int times_recognised(BooleanSupplier what) {
        int count = 0;
        for (int i = 0; i < MANY_TIMES; i++) {
            meet_a_small_goblin();
            fight.recognise_enemy();
            if (what.getAsBoolean()) { count++; }
        }
        return count;
    }

    /**
     * Uses Combat Profile in many new fights, and counts how often it gives this answer
     */
    private int times_studying_shows(String answer, EnemyMove enemy_move) throws IOException {
        int count = 0;
        for (int i = 0; i < MANY_TIMES; i++) {
            meet_a_small_goblin();
            if (study_during(enemy_move).contains(answer)) { count++; }
        }
        return count;
    }

    private String study_during(EnemyMove enemy_move) throws IOException {
        int already_printed = printed().length();
        fight.enemy_move = enemy_move;
        type(STUDY, BLOCK);
        fight.choose_player_move();
        return printed().substring(already_printed);
    }

    private static void assertUsuallyButNotAlways(int times) {
        assertTrue(times > USUALLY, "It should usually happen, but only did " + times + " of " + MANY_TIMES + " times");
        assertTrue(times < MANY_TIMES, "It should be a gamble, but always happened");
    }

    private static void assertSometimesButNotAlways(int times) {
        assertTrue(times > 0, "It should happen sometimes");
        assertTrue(times < MANY_TIMES, "It should be a gamble, but always happened");
    }
}
