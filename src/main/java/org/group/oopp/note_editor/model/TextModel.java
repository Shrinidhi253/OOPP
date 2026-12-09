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
        private String name;
        private ArrayList<TextSegment> textSegments;

        // tag info
        private Boolean[] tags;
        private Optional<LocalDate> dueDate;

        protected Note(final String name) {
            this.name = name;
            this.textSegments = new ArrayList<TextSegment>();
            this.tags = new Boolean[Tag.values().length];
            for (int i = 0; i < tags.length; i++) {
                tags[i] = false;
            }
            this.dueDate = Optional.empty();
        }

        public void clear() {
            textSegments.clear();
            tags = new Boolean[Tag.values().length];
            for (int i = 0; i < tags.length; i++) {
                tags[i] = false;
            }
            dueDate = Optional.empty();
        }

        public Boolean HasTag(Tag tag) {
            return tags[tag.index()];
        }

        public String GetName() {
            return name;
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

    private static TextModel self = new TextModel();

    private ArrayList<Note> notes;
    private Optional<Note> currentNote;
    private ArrayList<TextListener> textListeners;
    private ArrayList<NoteListener> noteListeners;
    private ArrayList<TempListener> tempListeners;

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

    private TextModel() {
        this.notes = new ArrayList<Note>();
        this.currentNote = Optional.empty();
        this.textListeners = new ArrayList<TextListener>();
        this.noteListeners = new ArrayList<NoteListener>();
        this.tempListeners = new ArrayList<>();
    }

    public static TextModel GetModel() {
        return self;
    }

    // TODO(TeYo): handle occurances where no note is opened
    public void SetText(final String text) {
        Note note = currentNote.get();
        FullParseResult parseResult = TagParser.Parse(text);
        note.clear();
        note.textSegments = parseResult.segments;
        for (Tag tag : parseResult.tags) {
            note.tags[tag.index()] = true;
        }
        UpdateTempListeners();
    }

    public String GetText() {
        Note note = currentNote.get();
        StringBuilder sb = new StringBuilder();
        for (TextSegment segment : note.textSegments) {
            sb.append(segment.getText());
        }
        return sb.toString();
    }

    public int GetTextLength() {
        Note note = currentNote.get();
        int result = 0;
        for (TextSegment segment : note.textSegments) {
            result += segment.getText().length();
        }
        return result;
    }

    public String GetName() {
        Note note = currentNote.get();
        return note.name;
    }

    /**
     * Updates the active note's name and notifies the views.
     *
     * @param name the new name of the note
     */
    public void SetName(final String name) {
        Note note = currentNote.get();
        note.name = name;
        UpdateTempListeners();
    }

    public Optional<Note> GetNote(int noteIndex) {
        assert (noteIndex > 0);
        if (noteIndex >= notes.size()) {
            return Optional.empty();
        }
        return Optional.of(notes.get(noteIndex));
    }

    public Iterable<Note> GetNoteIterable() {
        return notes;
    }

    // TODO(TeYo): Add handling of special notes, or figure out a nice way to do it
    public Note BuildNote(final String name, final String text) {
        Note note = new Note(name);
        FullParseResult parseResult = TagParser.Parse(text);

        note.textSegments = parseResult.segments;
        for (Tag tag : parseResult.tags) {
            note.tags[tag.index()] = true;
        }
        notes.add(note);
        UpdateTempListeners();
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
        UpdateTempListeners();
        return note;
    }

    public void CloseNote(Note note) {
        currentNote = Optional.empty();
        UpdateTempListeners();
    }

    public void AddTextListener(TextListener listener) {
        textListeners.add(listener);
    }

    public void RemoveTextListener(TextListener listener) {
        textListeners.remove(listener);
    }

    private void UpdateTextListeners() {
        for (TextListener listener : textListeners) {
            listener.OnTextChanged();
        }
    }

    public void AddNoteListener(NoteListener listener) {
        noteListeners.add(listener);
    }

    public void RemoveNoteListener(NoteListener listener) {
        noteListeners.remove(listener);
    }

    private void UpdateNoteListeners() {
        for (NoteListener listener : noteListeners) {
            listener.OnNoteCountChanged();
        }
    }

    public void AddTempListener(TempListener listener) {
        tempListeners.add(listener);
    }

    public void RemoveTempListener(TempListener listener) {
        tempListeners.remove(listener);
    }

    private void UpdateTempListeners() {
        for (TempListener listener : tempListeners) {
            listener.OnModelChanged();
        }
    }
}
