/* (C)2026 */
package org.group.oopp.note_editor.model.segment;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

public abstract class TextSegment {
    protected String text;

    protected TextSegment(final String text) {
        this.text = text;
    }

    // Returns a Tag if one is associated with the segment type
    public abstract Optional<Tag> getTag();

    // Returns the text contained within the segment
    public String getText() {
        return text;
    }

    public void setText(final String newText) {
        this.text = newText;
    }

    public int getLength() {
        return text.length();
    }
}
