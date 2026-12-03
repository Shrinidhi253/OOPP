/* (C)2026 */
package org.group.oopp.note_editor.controller;

import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.model.HighlightedPiece;
import org.group.oopp.note_editor.model.Model;
import org.group.oopp.note_editor.model.ModelListener;
import org.group.oopp.note_editor.view.TagStyle;

/**
 * <p>The controller receives plain text from the view and forwards it to the {@link Model}
 */
public class TextAreaController implements ModelListener {

    private final Model model;
    private final TagStyle style;
    private final InlineCssTextArea textArea;

    /**
     * Connects the text area to the model: edits in the area are forwarded to the model,
     * and the model notifies this controller when the area needs to be restyled.
     *
     * @param model    the model whose text this controller keeps up to date
     * @param style    decides which colour each tag is displayed with
     * @param textArea the text area the user types in
     */
    public TextAreaController(
            final Model model, final TagStyle style, final InlineCssTextArea textArea) {
        this.model = model;
        this.style = style;
        this.textArea = textArea;

        model.addListener(this);
        textArea.textProperty().addListener((obs, oldText, newText) -> onTextChanged(newText));
    }

    /**
     * Forwards the current text of the editor to the model.
     *
     * @param newText the full text of the note as it currently appears in the view
     */
    public void onTextChanged(String newText) {
        model.setText(newText); // Model will handle parsing tags when setText is called
    }

    /**
     * Updates the visible text and highlighting when the model changes.
     */
    @Override
    public void modelChanged() {
        // Show the model's text when a file has been opened.
        String modelText = model.getText();

        if (!textArea.getText().equals(modelText)) {
            textArea.replaceText(modelText);
        }
        int textLength = textArea.getLength();

        for (HighlightedPiece piece : model.getHighlightedPieces()) {
            int start = piece.start();
            int end = Math.min(piece.end(), textLength);

            if (start < end) {
                String css = style.getCssStyle(piece.tag());
                textArea.setStyle(start, end, css);
            }
        }
    }
}
