/* (C)2026 */
package org.group.oopp.note_editor.model;

import java.util.ArrayList;
import java.util.List;
import org.group.oopp.note_editor.model.parse.FullParseResult;
import org.group.oopp.note_editor.model.parse.TagParser;
import org.group.oopp.note_editor.model.segment.TextSegment;

/**
 * Holds the note text and the highlighting information derived from it.
 * Notifies registered {@link ModelListener}s
 */
public class Model {
    private String text = "";
    private List<HighlightedPiece> highlightedPieces = new ArrayList<>();
    private List<ModelListener> listeners = new ArrayList<>();

    /**
     * Replaces the note text, recomputes the highlighted piece and notifies listeners once.
     * @param text the new full text of the note
     */
    public void setText(String text) {
        if (!text.equals(this.text)) {
            // update the text
            this.text = text;

            // update the highlighted pieces
            highlightedPieces = computeHighlightedPieces(this.text);

            // Notify all listeners that the text has been updated
            for (ModelListener listener : listeners) {
                listener.modelChanged();
            }
        }
    }

    /** @return the current text of the note */
    public String getText() {
        return text;
    }

    /**
     * Splits the current text into highlighted parts in order.
     * Pieces that are tags carry their {@link Tag}; all others carry an empty tag.
     *
     * @return the pieces in the text; empty if the text is empty
     */
    public List<HighlightedPiece> getHighlightedPieces() {
        return highlightedPieces;
    }

    /** @param listener will be notified after every {@link #setText(String)} */
    public void addListener(ModelListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /** @param listener will no longer be notified */
    public void removeListener(ModelListener listener) {
        listeners.remove(listener);
    }

    // --------------------------- Helpers -----------------------------------
    /**
     * Calls {@link TagParser#Parse(String)} to parse the current note text.
     *
     * @return the list of {@link HighlightedPiece}s in the text
     */
    private List<HighlightedPiece> computeHighlightedPieces(String text) {
        List<HighlightedPiece> result = new ArrayList<>();
        FullParseResult parsed = TagParser.Parse(text);

        int offset = 0; // the start index of the pieces

        for (TextSegment textSegment : parsed.segments) {
            int end = offset + textSegment.getLength(); // the end index of the pieces

            // Create HighlightedPiece object with the correct start, end, tag
            HighlightedPiece highlightedPiece =
                    new HighlightedPiece(offset, end, textSegment.getTag());
            result.add(highlightedPiece);

            offset = end;
        }
        return result;
    }
}
