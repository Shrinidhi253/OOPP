/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

// TODO(TeYo): add an actual date representation within this type
public class DateSegment extends TextSegment {
    public DateSegment(final String text) {
        super(text);
    }

    public Optional<Tag> getTag() {
        return Optional.empty();
    }
}
