/* (C)2026 */
package org.group.oopp.note_editor.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import org.group.oopp.note_editor.model.parse.FullParseResult;
import org.group.oopp.note_editor.model.parse.TagParser;
import org.group.oopp.note_editor.model.segment.TextSegment;

public class TextModel {
    public class Note {
        private ArrayList<TextSegment> textSegments;

        // tag info
        private Boolean[] tags;
        private Optional<LocalDate> dueDate;

        protected Note() {
            this.textSegments = new ArrayList<TextSegment>();
            this.tags = new Boolean[Tag.values().length];
            this.dueDate = Optional.empty();
        }
    }

    public class SegmentCursor {
        public TextSegment segment;
        public int internalCursor;

        protected SegmentCursor(TextSegment segment, int internalCursor) {
            this.segment = segment;
            this.internalCursor = internalCursor;
        }
    }

    private ArrayList<Note> notes;
    private Optional<Note> currentNote;

    // This works on the currentNote
    private Optional<SegmentCursor> CursorToSegmentCursor(int cursor) {
        int length = 0;
        Note note = currentNote.get();
        for (TextSegment segment : note.textSegments) {
            if (length + segment.getLength() > cursor) {
                length += segment.getLength();
                continue;
            }
            return Optional.of(new SegmentCursor(segment, cursor - length));
        }
        return Optional.empty();
    }

    public TextModel() {
        this.notes = new ArrayList<Note>();
        this.currentNote = Optional.empty();
    }

    // TODO(TeYo): handle the case where the cursor is out of bounds
    // TODO(TeYo): handle the case where no note is open
    // Writes a single character to the current note
    public void AddCharacter(int cursor, char ch) {
        Note note = currentNote.get();
        SegmentCursor segCursor = CursorToSegmentCursor(cursor).get();
        segCursor.segment.setText(
                new StringBuilder(segCursor.segment.getText())
                        .insert(segCursor.internalCursor, ch)
                        .toString());
    }

    public void AddString(int cursor, final String text) {
        Note note = currentNote.get();
        SegmentCursor segCursor = CursorToSegmentCursor(cursor).get();
        segCursor.segment.setText(
                new StringBuilder(segCursor.segment.getText())
                        .insert(segCursor.internalCursor, text)
                        .toString());
    }

    public void RemoveCharacter(int cursor) {
        RemoveString(cursor, 1);
    }

    public void RemoveString(int cursor, int length) {
        Note note = currentNote.get();
        SegmentCursor segCursor = CursorToSegmentCursor(cursor).get();
        segCursor.segment.setText(
                new StringBuilder(segCursor.segment.getText())
                        .delete(segCursor.internalCursor, segCursor.internalCursor + length)
                        .toString());
    }

    public Optional<Note> GetNote(int noteIndex) {
        assert (noteIndex > 0);
        if (noteIndex >= notes.size()) {
            return Optional.empty();
        }
        return Optional.of(notes.get(noteIndex));
    }

    // TODO(TeYo): Add handling of special notes, or figure out a nice way to do it
    public Note BuildNote(final String text) {
        Note note = new Note();
        FullParseResult parseResult = TagParser.Parse(text);

        note.textSegments = parseResult.segments;
        for (Tag tag : parseResult.tags) {
            note.tags[tag.index()] = true;
        }
        notes.add(note);
        return note;
    }

    public TextSegment GetTextSegment(int index) {
        return currentNote.get().textSegments.get(index);
    }

    // In case someone wants to iterate over the segments
    public Iterable<TextSegment> GetTextSegmentIterable() {
        return currentNote.get().textSegments;
    }

    // TODO(TeYo): Ensure the note is within the notes ArrayList
    public Note OpenNote(Note note) {
        currentNote = Optional.of(note);
        return note;
    }

    public void CloseNote(Note note) {
        currentNote = Optional.empty();
    }
}
