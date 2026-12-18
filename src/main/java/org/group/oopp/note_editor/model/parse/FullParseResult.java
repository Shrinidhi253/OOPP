/* (C)2026 */
package org.group.oopp.note_editor.model.parse;

import java.util.ArrayList;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.segment.TextSegment;

/**
 * What the parser found in a piece of text, i.e. the tags and the segments that make up the text.
 *
 * <p>This is the packet passed from the {@link TagParser} to the model. It is called
 * {@code FullParseResult} rather than {@code ParseResult} in case partial parses are added
 * later.</p>
 */
public class FullParseResult {
    /** All tags found in the text, in the order they appear. */
    public ArrayList<Tag> tags;

    /** Every segment of the text, in order, covering the whole text. */
    public ArrayList<TextSegment> segments;

    /** Creates an empty result. */
    public FullParseResult() {
        this.tags = new ArrayList<>();
        this.segments = new ArrayList<>();
    }
}
