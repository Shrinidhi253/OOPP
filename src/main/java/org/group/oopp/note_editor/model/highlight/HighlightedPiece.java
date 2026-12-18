/* (C)2026 */
package org.group.oopp.note_editor.model.highlight;

import java.util.Optional;
import org.group.oopp.note_editor.model.tag.Tag;

/**
 * A slice of the note text together with the tag that applies to it, if any.
 *
 * <p>{@link Highlighter} produces these so the editor can style the text without parsing
 * it again.</p>
 *
 * @param start index of the first character (inclusive)
 * @param end index after the last character (exclusive)
 * @param tag the tag this range belongs to, or empty for plain text
 * @param isInvalid true if the parser marked this slice as invalid
 */
public record HighlightedPiece(int start, int end, Optional<Tag> tag, boolean isInvalid) {}
