/* (C)2026 */
package org.group.oopp.note_editor.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.group.oopp.note_editor.model.parse.FullParseResult;
import org.group.oopp.note_editor.model.parse.TagParser;
import org.group.oopp.note_editor.model.segment.TextSegment;

/**
 * <p>A single note and its parsed content.</p>
 *
 * <p>A note is either:
 *  <ol>
 *      <li>an unsaved draft</li>
 *      <li>a meeting note which was opened from the user's MeetingNotes directory</li>
 *  </ol>
 *
 * The note owns the segments produced by the {@link TagParser} and the text that
 * was last saved, so that unsaved changes can be detected without involving the views.</p>
 */
public final class Note {
    private final String displayName;
    private final Path path;
    private List<TextSegment> textSegments;
    private String savedText = "";

    private Note(final String displayName, final Path path) {
        this.displayName = displayName;
        this.path = path;
        this.textSegments = new ArrayList<>();
    }

    /**
     * Creates a draft note that is not linked to a file.
     *
     * @param displayName the name of the note shown in the editor
     */
    public Note(final String displayName) {
        this(displayName, null);
    }

    /**
     * Creates a note linked to the given file, named after the file.
     *
     * @param path the path to the note file
     * @return the note linked to the file
     */
    public static Note forFile(final Path path) {
        return new Note(path.getFileName().toString(), path);
    }

    /** Returns the file path if the note is linked to a file. */
    public Optional<Path> getPath() {
        return Optional.ofNullable(path);
    }

    /** Returns the name shown for the note in the editor and sidebar. */
    public String getDisplayName() {
        return displayName;
    }

    /** Returns the parsed segments of the note. */
    public List<TextSegment> getSegments() {
        return textSegments;
    }

    /** Returns the note text rebuilt from its segments. */
    public String getText() {
        StringBuilder sb = new StringBuilder();

        for (TextSegment segment : textSegments) {
            sb.append(segment.getText());
        }

        return sb.toString();
    }

    /**
     * Replaces the note content with the parsed form of the given text.
     *
     * @param text the new text of the note
     */
    public void updateText(final String text) {
        FullParseResult parseResult = TagParser.parse(text);
        textSegments = parseResult.segments;
    }

    /**
     * Records the text that was last saved to or opened from the note's file.
     *
     * @param text the saved text
     */
    public void markSaved(final String text) {
        savedText = text;
    }

    /** Returns true if the note has changed since the last saved state. */
    public boolean hasUnsavedChanges() {
        return !getText().equals(savedText);
    }
}
