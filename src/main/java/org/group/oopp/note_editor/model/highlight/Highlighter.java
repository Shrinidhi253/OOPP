package org.group.oopp.note_editor.model.highlight;

import java.util.ArrayList;

import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.model.segment.InvalidSegment;

/** Turns the open note's segments into ranges the editor can colour. */
public class Highlighter {

    /**
     * Builds one highlighted piece for every segment in the open note.
     * The start and end positions are character offsets into the note text.
     *
     * @return the highlighted pieces in the order they appear in the note
     */
    public static ArrayList<HighlightedPiece> getHighlightedPieces() {
        ArrayList<HighlightedPiece> result = new ArrayList<>();
        int offset = 0;

        for (TextSegment segment : TextModel.getModel().getTextSegmentIterable()) {
            int end = offset + segment.getLength(); // end index of this piece

            // Create HighlightedPiece object with the correct start, end, tag
            HighlightedPiece highlightedPiece = new HighlightedPiece(offset, end, segment.getTag(), segment instanceof InvalidSegment);
            result.add(highlightedPiece);

            offset = end;
        }
        return result;
    }
}
