/* (C)2026 */
package org.group.oopp.note_editor.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.view.TagStyle;
import org.junit.jupiter.api.Test;

/** Tests how editor changes reach the active note. */
class TextAreaControllerTest {

    /**
     * Verifies that editing the text area updates the active note.
     *
     * @throws Exception if the JavaFX task fails or does not complete in time
     */
    @Test
    void onTextChangedUpdatesModelText() throws Exception {
        FutureTask<String> editNote = new FutureTask<>(() -> {
            TextModel model = TextModel.getModel();
            model.openNote(model.buildNote("Test note", ""));

            InlineCssTextArea editor = new InlineCssTextArea();
            TextAreaController controller = new TextAreaController(new TagStyle(), editor);
            try {
                editor.replaceText("TODO x");
                return model.getText();
            } finally {
                model.	removeNoteListener(controller);
            }
        });

        Platform.startup(editNote);
        assertEquals("TODO x", editNote.get(10, TimeUnit.SECONDS));
    }
}