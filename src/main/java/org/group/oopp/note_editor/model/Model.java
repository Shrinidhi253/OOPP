package org.group.oopp.note_editor.model;

import java.util.List;

/**
 * Holds the note text and the highlighting information derived from it.
 * Notifies registered {@link ModelListener}s
 */
public class Model {

    /**
     * Replaces the note text, recomputes the highlighted text and notifies listeners once.
     * @param text the new full text of the note
     */
    public void setText(String text) {
        //TODO: Implement setText
    }


    /** @return the current text of the note */
    public String getText() {
        //TODO: Implement getText
        return null;
    }


    /**
     * Splits the current text into highlighted parts in order.
     * Pieces that are tags carry their {@link Tag}; all others carry an empty tag.
     *
     * @return the pieces in the text; empty if the text is empty
     */
    public List<HighlightedText> getHighlightedText() {
        //TODO: Implement getHighlightedText
        return null;
    }


    /** @param listener will be notified after every {@link #setText(String)} */
    public void addListener(ModelListener listener) {
        //TODO: Implement addListener
    }
}
