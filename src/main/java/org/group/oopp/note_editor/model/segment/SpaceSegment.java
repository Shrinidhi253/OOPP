/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

public class SpaceSegment extends TextSegment {
    public SpaceSegment(final String text) {
        super(text);
    }

    public Optional<Tag> getTag() {
        return Optional.empty();
    }
}
