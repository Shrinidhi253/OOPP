/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

/** A tag keyword found in the text. */
public class TagSegment extends TextSegment {
    private Tag tag;

    public TagSegment(Tag tag, final String text) {
        super(text);
        this.tag = tag;
    }

    /** Returns the tag this segment was matched to. */
    public Optional<Tag> getTag() {
        return Optional.of(tag);
    }
}
