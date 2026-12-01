/* (C)2026 */
package org.group.oopp.note_editor.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.group.oopp.note_editor.model.Model;
import org.junit.jupiter.api.Test;

class ViewControllerTest {

    @Test
    void onTextChangedUpdatesModelText() {
        Model model = new Model();
        ViewController controller = new ViewController(model);

        controller.onTextChanged("TODO x");

        assertEquals("TODO x", model.getText());
    }
}
