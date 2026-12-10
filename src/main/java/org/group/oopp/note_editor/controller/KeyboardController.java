/* (C)2026 */
package org.group.oopp.note_editor.controller;

import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import org.fxmisc.richtext.InlineCssTextArea;

/** Handles Ctrl+S or Cmd+S in the note editor. */
public class KeyboardController {
    private static final KeyCombination SAVE_SHORTCUT =
            new KeyCodeCombination(KeyCode.S, KeyCombination.SHORTCUT_DOWN);

    /**
     * Binds the Save shortcut to the editor.
     *
     * @param textArea the note editor
     * @param saveButton the button to trigger
     */
    public KeyboardController(InlineCssTextArea textArea, Button saveButton) {
        textArea.addEventFilter(
                KeyEvent.KEY_PRESSED,
                event -> {
                    if (SAVE_SHORTCUT.match(event)) {
                        event.consume();
                        saveButton.fire();
                    }
                });
    }
}
