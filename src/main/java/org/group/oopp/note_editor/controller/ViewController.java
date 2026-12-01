/* (C)2026 */
package org.group.oopp.note_editor.controller;

import org.group.oopp.note_editor.model.Model;

/**
 * <p>The controller receives plain text from the view and forwards it to the {@link Model}
 */
public class ViewController {

    private final Model model;

    /**
     * @param model the model whose text this controller keeps up to date
     */
    public ViewController(final Model model) {
        this.model = model;
    }

    /**
     * Forwards the current text of the editor to the model.
     *
     * @param newText the full text of the note as it currently appears in the view
     */
    public void onTextChanged(String newText) {
        model.setText(newText); //Model will handle parsing tags when setText is called
    }
}
