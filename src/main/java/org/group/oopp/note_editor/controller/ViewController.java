package org.group.oopp.note_editor.controller;

import javafx.fxml.FXML;
import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.model.Model;
import org.group.oopp.note_editor.model.ModelListener;
import org.group.oopp.note_editor.model.HighlightedPiece;
import org.group.oopp.note_editor.view.TagStyle;

import java.lang.annotation.Documented;

/**
 * <p>The controller receives plain text from the view and forwards it to the {@link Model}
 */
public class ViewController implements ModelListener {

    private final Model model;
    private final TagStyle style;

    @FXML
    private InlineCssTextArea textArea;   //this one is whatever ID we give to the element in the fxml file

    public ViewController(final Model model, final TagStyle style) {
        this.model = model;
        this.style = style;
    }

    /** Called by JavaFX after the FXML is loaded and specialArea is injected. */
    @FXML
    private void initialize() {
        model.addListener(this);
        textArea.textProperty().addListener((obs, oldText, newText) -> onTextChanged(newText));
    }

    public void onTextChanged(String newText) {
        model.setText(newText);
    }

    /** Restyles the text according to what is retrieved from the model */
    @Override
    public void modelChanged() {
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
