/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

public class InvalidSegment extends TextSegment {
    public InvalidSegment(final String text) {
        super(text);
    }

    /** Turns a regular TextSegment into an invalid one
    */
    public InvalidSegment(TextSegment seg) {
        super(seg.getText());
    }

    public Optional<Tag> getTag() {
        return Optional.empty();
    }
}
