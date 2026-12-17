/* (C)2026 */
package org.group.oopp.note_editor.model.parse;

import java.util.ArrayList;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.segment.TextSegment;

// This is an interface packet between the TagParser and the TextModel, DO NOT CHANGE.
// The reason why this is called FullParseResult and not just ParseResult is because partial parses
// might be added later
public class FullParseResult {
    public ArrayList<Tag> tags;
    public ArrayList<TextSegment> segments;

    public FullParseResult() {
        this.tags = new ArrayList<Tag>();
        this.segments = new ArrayList<TextSegment>();
    }
}
