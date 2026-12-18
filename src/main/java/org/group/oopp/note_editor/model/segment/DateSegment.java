/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

/** The text that follows a DEADLINE tag until the end of the line. */
public class DateSegment extends TextSegment {
    public DateSegment(final String text) {
        super(text);
    }

    /** A date is not a tag itself, so it has no tag. */
    public Optional<Tag> getTag() {
        return Optional.empty();
    }
}
