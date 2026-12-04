/* (C)2026 */
package org.group.oopp.note_editor.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ButtonControllerTest {
    /** Checks that saving writes the active note to a file. */
    @Test
    void savesCurrentNote(@TempDir Path directory) throws IOException {
        TextModel model = TextModel.GetModel();
        String text = "TODO Buy milk";
        model.OpenNote(model.BuildNote(text));

        ButtonController controller = new ButtonController(model);
        Path file = directory.resolve("notes.txt");

        controller.saveFile(file);

        assertEquals(text, Files.readString(file));
    }

    /** Checks that opening a file makes its text the active note. */
    @Test
    void opensFileInModel(@TempDir Path directory) throws IOException {
        TextModel model = TextModel.GetModel();
        model.OpenNote(model.BuildNote("Old note"));

        ButtonController controller = new ButtonController(model);
        Path file = directory.resolve("notes.txt");
        String text = "TODO Prepare presentation";
        Files.writeString(file, text);

        controller.openFile(file);

        StringBuilder actualText = new StringBuilder();
        for (TextSegment segment : model.GetTextSegmentIterable()) {
            actualText.append(segment.getText());
        }

        assertEquals(text, actualText.toString());
    }

    /** Checks that a failed open leaves the active note unchanged. */
    @Test
    void missingFileKeepsCurrentNote(@TempDir Path directory) {
        TextModel model = TextModel.GetModel();
        model.OpenNote(model.BuildNote("Original note"));

        ButtonController controller = new ButtonController(model);
        Path file = directory.resolve("missing.txt");

        assertThrows(IOException.class, () -> controller.openFile(file));

        StringBuilder actualText = new StringBuilder();
        for (TextSegment segment : model.GetTextSegmentIterable()) {
            actualText.append(segment.getText());
        }

        assertEquals("Original note", actualText.toString());
    }
}
