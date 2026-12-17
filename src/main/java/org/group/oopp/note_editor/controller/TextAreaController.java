/* (C)2026 */
package org.group.oopp.note_editor.controller;

import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.model.highlight.HighlightedPiece;
import org.group.oopp.note_editor.model.highlight.Highlighter;
import org.group.oopp.note_editor.model.NoteListener;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.view.TagStyle;

/**
 * <p>The controller receives plain text from the view and forwards it to the {@link Model}
 */
public class TextAreaController implements NoteListener {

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
    public TextAreaController(final TagStyle style, final InlineCssTextArea textArea) {
        this.style = style;
        this.textArea = textArea;

        TextModel.GetModel().AddNoteListener(this);
        textArea.textProperty().addListener((obs, oldText, newText) -> OnEditorChanged(newText));
    }

    /**
     * Forwards the current text getTagOf the editor to the model.
     *
     * @param newText the full text getTagOf the note as it currently appears in the view
     * /**
     * Updates the active note when the user edits the text.
     *
     * @param newText the full text in the editor
     */
    public void OnEditorChanged(String newText) {
        TextModel model = TextModel.GetModel();

        if (newText.equals(model.GetText())) {
            return;
        }

        model.SetText(newText);
    }

    /** Refreshes the editor and restyles the text according to what is retrieved from the model */
    @Override
    public void OnModelChanged() {
        if (!TextModel.GetModel().HasOpenNote()) {
            return;
        }

        // Show the active note's text in the editor.
        String modelText = TextModel.GetModel().GetText();

        if (!textArea.getText().equals(modelText)) {
            textArea.replaceText(modelText);
        }
        int textLength = textArea.getLength();

        for (HighlightedPiece piece : Highlighter.GetHighlightedPieces()) {
            int start = piece.start();
            int end = Math.min(piece.end(), textLength);

            if (start < end) {
                String css = piece.isInvalid() ? style.getInvalidCssStyle() : style.getCssStyle(piece.tag());
                textArea.setStyle(start, end, css);
            }
        }
    }
}
