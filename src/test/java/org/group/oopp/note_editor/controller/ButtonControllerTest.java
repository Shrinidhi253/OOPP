/* (C)2026 */
package org.group.oopp.note_editor.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.group.oopp.note_editor.model.Model;
import org.group.oopp.note_editor.persistence.FileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests saving and opening notes through the button controller.
 */
class ButtonControllerTest {

    /**
     * Checks that saving writes the model's current text to a file.
     *
     * @param directory the temporary test folder
     * @throws IOException if a test file cannot be written or read
     */
    @Test
    void savesCurrentNote(@TempDir Path directory) throws IOException {
        Model model = new Model();
        String text = "TODO Buy milk";
        model.setText(text);

        ButtonController controller = new ButtonController(model, new FileService());
        Path file = directory.resolve("notes.txt");

        controller.saveFile(file);

        assertEquals(text, Files.readString(file));
    }

    /**
     * Checks that opening a file replaces the text in the model.
     *
     * @param directory the temporary test folder
     * @throws IOException if a test file cannot be written or read
     */
    @Test
    void opensFileInModel(@TempDir Path directory) throws IOException {
        Model model = new Model();
        model.setText("Old note");

        ButtonController controller = new ButtonController(model, new FileService());
        Path file = directory.resolve("notes.txt");
        String text = "TODO Prepare presentation";
        Files.writeString(file, text);

        controller.openFile(file);

        assertEquals(text, model.getText());
    }

    /**
     * Checks that a failed open leaves the current note unchanged.
     *
     * @param directory the temporary test folder
     */
    @Test
    void missingFileKeepsCurrentNote(@TempDir Path directory) {
        Model model = new Model();
        model.setText("Original note");

        ButtonController controller = new ButtonController(model, new FileService());
        Path file = directory.resolve("missing.txt");

        assertThrows(IOException.class, () -> controller.openFile(file));

        assertEquals("Original note", model.getText());
    }
}
