/* (C)2026 */
package org.group.oopp.note_editor.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.group.oopp.note_editor.model.TextModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Verifies saving and opening meeting notes through the controller. */
class ButtonControllerTest {

    @TempDir
    Path temporaryHome;

    private final TextModel model = TextModel.getModel();
    private ButtonController controller;
    private Path notesDirectory;
    private String originalUserHome;

    /**
     * Creates a temporary MeetingNotes folder for each test.
     *
     * @throws IOException if the folder cannot be created
     */
    @BeforeEach
    void setUp() throws IOException {
        originalUserHome = System.setProperty("user.home", temporaryHome.toString());
        notesDirectory = Files.createDirectory(temporaryHome.resolve("MeetingNotes"));
        controller = new ButtonController();
    }

    /** Restores the original home directory after each test. */
    @AfterEach
    void restoreUserHome() {
        if (originalUserHome == null) {
            System.clearProperty("user.home");
        } else {
            System.setProperty("user.home", originalUserHome);
        }
    }

    /**
     * Verifies that saving writes the current note's text to a file.
     *
     * @throws IOException if the file cannot be saved or read
     */
    @Test
    void savesCurrentNote() throws IOException {
        String text = "TODO Buy milk";
        model.openNote(model.buildNote("Test note", text));
        Path file = notesDirectory.resolve("notes.mnote");

        controller.saveFile(file);

        assertEquals(text, Files.readString(file));
    }

    /**
     * Verifies that opening a saved note loads its text into the model.
     *
     * @throws IOException if the test file cannot be written or opened
     */
    @Test
    void opensFileInModel() throws IOException {
        model.openNote(model.buildNote("Old note", "Old text"));
        Path file = notesDirectory.resolve("notes.mnote");
        String text = "TODO Prepare presentation";
        Files.writeString(file, text);

        controller.openFile(file);

        assertEquals(text, model.getText());
    }

    /** Verifies that opening a missing file leaves the current note intact. */
    @Test
    void missingFileKeepsCurrentNote() {
        String text = "Original note";
        model.openNote(model.buildNote("Test note", text));
        Path file = notesDirectory.resolve("missing.mnote");

        assertThrows(IOException.class, () -> controller.openFile(file));

        assertEquals(text, model.getText());
    }
}