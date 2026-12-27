package com.company;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the player sees when saving or loading goes wrong
 */
class SaveMenuTest extends GameTest {

    private static final String NOT_A_SAVE = "this is not a saved game";

    @Test
    void loading_without_a_save_goes_back_to_the_menu() throws Exception {
        type(ENTER);

        boolean loaded = Darklighter.loadGame();

        assertFalse(loaded);
        assertTrue(printed().contains("There is no saved game to load."));
    }

    @Test
    void loading_an_unreadable_save_goes_back_to_the_menu() throws Exception {
        Files.createDirectories(SAVE_FOLDER);
        Files.writeString(SAVE_FILE, NOT_A_SAVE);
        type(ENTER);

        boolean loaded = Darklighter.loadGame();

        assertFalse(loaded);
        assertTrue(printed().contains("Your saved game could not be loaded"));
    }

    @Test
    void failed_save_returns_to_the_game_instead_of_quitting() throws Exception {
        Files.writeString(SAVE_FOLDER, "a file where the save folder should be");
        type(YES, ENTER);                               // Yes to saving, then Enter after the message

        IO.player_quit();

        assertTrue(printed().contains("Your game could not be saved!"));
        assertFalse(printed().contains("Game state saved."));
    }
}
