/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

/** A word the parser marked as invalid, for example after an extra tag on the same line. */
public class InvalidSegment extends TextSegment {
    /** Turns a regular TextSegment into an invalid one. */
    public InvalidSegment(TextSegment seg) {
        super(seg.getText());
    }

    /** Invalid segments have no tag. */
    public Optional<Tag> getTag() {
        return Optional.empty();
    }
}
