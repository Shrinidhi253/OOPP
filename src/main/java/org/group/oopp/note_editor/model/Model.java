package org.group.oopp.note_editor.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the note text and the highlighting information derived from it.
 * Notifies registered {@link ModelListener}s
 */
public class Model {
    private String text = "";
    private List<HighlightedText> highlightedTexts = new ArrayList<>();
    private List<ModelListener> listeners = new ArrayList<>();

    /**
     * Replaces the note text, recomputes the highlighted text and notifies listeners once.
     * @param text the new full text of the note
     */
    public void setText(String text) {
        if (!text.equals(this.text)) {
            //update the text
            this.text = text;

            //update the highlighted texts
            highlightedTexts = computeHighlightedTexts(this.text);

            //Notify all listeners that the text has been updated
            for (ModelListener listener : listeners) {
                listener.modelChanged();
            }
        }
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

    //--------------------------- Helpers -----------------------------------
    /**
     * Calls {@link TagParser#Parse(String)} to parse the current note text.
     *
     * @return the list of {@link HighlightedText}s in the text
     */
    private List<HighlightedText> computeHighlightedTexts(String text) {
        List<HighlightedText> result = new ArrayList<>();
        TagParser.FullParseResult parsed = TagParser.Parse(text);

        int offset = 0; //the start index of the pieces

        for (TextSegment textSegment : parsed.segments) {
            int end = offset + textSegment.getLength();

            //Create HighlightedText object with the correct start, end, tag
            HighlightedText highlightedText = new HighlightedText(offset, end, textSegment.getTag());
            result.add(highlightedText);

            offset = end;
        }
        return result;
    }
}
