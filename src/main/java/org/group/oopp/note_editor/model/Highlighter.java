package org.group.oopp.note_editor.model;

import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.model.HighlightedPiece;

import java.util.List;
import java.util.ArrayList;

public class Highlighter
{
    public static ArrayList<HighlightedPiece> GetHighlightedPieces() {
        ArrayList<HighlightedPiece> result = new ArrayList<>();
        int offset = 0;
        for (TextSegment segment : TextModel.GetModel().GetTextSegmentIterable()) {
            int end = offset + segment.getLength(); // the end index of the pieces

            // Create HighlightedPiece object with the correct start, end, tag
            HighlightedPiece highlightedPiece =
                    new HighlightedPiece(offset, end, segment.getTag());
            result.add(highlightedPiece);

            offset = end;
        }
        return result;
    }
}

