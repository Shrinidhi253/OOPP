/* (C)2026 */
package org.group.oopp.note_editor.controller;

import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.model.HighlightedPiece;
import org.group.oopp.note_editor.model.Highlighter;
import org.group.oopp.note_editor.model.TextListener;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.view.TagStyle;

/**
 * <p>The controller receives plain text from the view and forwards it to the {@link Model}
 */
public class TextAreaController implements TextListener {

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

        TextModel.GetModel().AddTextListener(this);
        textArea.textProperty().addListener((obs, oldText, newText) -> OnEditorChanged(newText));
    }

    /**
     * Forwards the current text of the editor to the model.
     *
     * @param newText the full text of the note as it currently appears in the view
     */
    public void OnEditorChanged(String newText) {
        if (newText.equals(getModelText())) {
            return;
        }
        TextModel.GetModel()
                .SetText(newText); // Model will handle parsing tags when setText is called
    }

    /**
     * Restyles the text according to what is retrieved from the model
     */
    @Override
    public void OnTextChanged() {
        String modelText = getModelText();

        if (!textArea.getText().equals(modelText)) {
            textArea.replaceText(modelText);
        }

        int textLength = textArea.getLength();

        for (HighlightedPiece piece : Highlighter.GetHighlightedPieces()) {
            int start = piece.start();
            int end = Math.min(piece.end(), textLength);

            if (start < end) {
                String css = style.getCssStyle(piece.tag());
                textArea.setStyle(start, end, css);
            }
        }
    }

    /**
     * Joins the text segments of the active note.
     *
     * @return the active note's full text
     */
    private String getModelText() {
        StringBuilder text = new StringBuilder();

        for (TextSegment segment : TextModel.GetModel().GetTextSegmentIterable()) {
            text.append(segment.getText());
        }

        return text.toString();
    }
}
