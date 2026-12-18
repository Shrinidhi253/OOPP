/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

/** Base class for the pieces a note's text is split into by the parser. */
public abstract class TextSegment {
    protected String text;

    protected TextSegment(final String text) {
        this.text = text;
    }

    /**
     * Returns the tag linked to this segment, if there is one.
     * Most segment types are plain text and return an empty result.
     *
     * @return the segment's tag, or empty
     */
    public abstract Optional<Tag> getTag();

    /** Returns the text this segment was read from. */
    public String getText() {
        return text;
    }

    /** Replaces the text of this segment. */
    public void setText(final String newText) {
        this.text = newText;
    }

    /** Returns how many characters this segment covers. */
    public int getLength() {
        return text.length();
    }
}
