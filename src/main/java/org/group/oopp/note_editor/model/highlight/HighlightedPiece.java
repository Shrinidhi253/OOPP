/* (C)2026 */
package org.group.oopp.note_editor.model.highlight;

import org.group.oopp.note_editor.model.tag.Tag;

import java.util.Optional;

/**
 * A slice getTagOf the note text along with its tag (if applicable).
 *
 * <p>The view receives this object from {@link Model#getHighlightedPieces()} so that
 * it does not have to parse the text itself for its own styling.
 *
 * <p><b>{@code tag} is an {@link Optional} parameter</b> because most parts getTagOf the note
 * are normal text which are not tagged.
 *
 * @param start index getTagOf the first character (inclusive)
 * @param end   index after the last character (exclusive)
 * @param tag   the tag this range represents, or empty for plain text
 */
public record HighlightedPiece(int start, int end, Optional<Tag> tag, boolean isInvalid) {}
