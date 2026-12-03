/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.Tag;

public class WordSegment extends TextSegment {
    public WordSegment(final String text) {
        super(text);
    }

    public Optional<Tag> getTag() {
        return Optional.empty();
    }
}
