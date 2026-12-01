/* (C)2026 */
package org.group.oopp.note_editor.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.group.oopp.note_editor.model.Model;
import org.junit.jupiter.api.Test;

class TextAreaControllerTest {

    @Test
    void onTextChangedUpdatesModelText() {
        Model model = new Model();
        TextAreaController controller = new TextAreaController(model);

        controller.onTextChanged("TODO x");

        assertEquals("TODO x", model.getText());
    }
}
