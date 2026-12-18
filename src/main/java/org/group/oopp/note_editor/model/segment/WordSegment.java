/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

/** A run of text with no whitespace in it that was not recognised as a tag or a date. */
public class WordSegment extends TextSegment {
    public WordSegment(final String text) {
        super(text);
    }

    /** Word segments are never tagged. */
    public Optional<Tag> getTag() {
        return Optional.empty();
    }
}
