/* (C)2026 */
package org.group.oopp.note_editor.model;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.group.oopp.note_editor.model.parse.FullParseResult;
import org.group.oopp.note_editor.model.parse.TagParser;
import org.group.oopp.note_editor.model.segment.TextSegment;

public class TextModel {
    public class Note {
        private String name;
        private ArrayList<TextSegment> textSegments;
        private Path path;
        private String savedText = "";

        // tag info
        private Set<Tag> tags;
        private Optional<LocalDate> dueDate;

        protected Note(final String name) {
            this.name = name;
            this.textSegments = new ArrayList<TextSegment>();
            this.tags = new HashSet<>();
            this.dueDate = Optional.empty();
        }

        public void clear() {
            textSegments.clear();
            tags.clear();
            dueDate = Optional.empty();
        }

        /** Returns the file path if the note is linked to a file. */
        public Optional<Path> GetPath() {
            return Optional.ofNullable(path);
        }

        public String GetName() {
            return name;
        }
    }

    private static TextModel self = new TextModel();

    private ArrayList<Note> notes;
    private Optional<Note> currentNote;
    private Optional<List<Note>> folderNotes = Optional.empty();
    private ArrayList<NoteListener> noteListeners;

    private TextModel() {
        this.notes = new ArrayList<Note>();
        this.currentNote = Optional.empty();
        this.noteListeners = new ArrayList<>();
    }

    public static TextModel GetModel() {
        return self;
    }

    // TODO(TeYo): handle occurances where no note is opened

    /**
     * Updates the text of the currently open note and notifies listeners.
     *
     * @param text the new text of the open note
     */
    public void SetText(final String text) {
        SetNoteText(currentNote.orElseThrow(), text);
        UpdateTempListeners();
    }

    private void SetNoteText(Note note, String text) {
        FullParseResult parseResult = TagParser.Parse(text);
        note.clear();
        note.textSegments = parseResult.segments;

        for (Tag tag : parseResult.tags) {
            note.tags.add(tag);
        }
    }

    public String GetText() {
        Note note = currentNote.get();
        StringBuilder sb = new StringBuilder();
        for (TextSegment segment : note.textSegments) {
            sb.append(segment.getText());
        }
        return sb.toString();
    }

    public boolean HasOpenNote() {
        return currentNote.isPresent();
    }

    /**
     * Returns the currently open note.
     *
     * @return the active note, or empty if no note is open
     */
    public Optional<Note> GetCurrentNote() {
        return currentNote;
    }

    /** Returns whether the current note differs from the text last opened or saved. */
    public boolean HasUnsavedChanges() {
        return currentNote.isPresent() && !GetText().equals(currentNote.orElseThrow().savedText);
    }

    /** Opens a blank draft with no file attached. */
    public void NewDraft() {
        OpenNote(new Note("Untitled"));
    }

    public String GetName() {
        Note note = currentNote.get();
        return note.name;
    }

    public Iterable<Note> GetNoteIterable() {
        return notes;
    }

    /** Returns the notes in the selected folder, if a folder has been selected. */
    public Optional<List<Note>> GetFolderNotes() {
        return folderNotes;
    }

    /**
     * Updates the selected folder's notes and notifies the views.
     *
     * @param notes the notes loaded from the selected folder
     */
    public void SetFolderNotes(List<Note> notes) {
        folderNotes = Optional.of(List.copyOf(notes));
        UpdateTempListeners();
    }

    // TODO(TeYo): Add handling of special notes, or figure out a nice way to do it
    public Note BuildNote(final String name, final String text) {
        Note note = new Note(name);
        FullParseResult parseResult = TagParser.Parse(text);

        note.textSegments = parseResult.segments;
        for (Tag tag : parseResult.tags) {
            note.tags.add(tag);
        }
        notes.add(note);
        UpdateTempListeners();
        return note;
    }

    /**
     * Registers a note for the given file or updates the note already linked to it.
     *
     * @param path the path to the note file
     * @param text the text read from or saved to the file
     * @return the note linked to the file
     */
    public Note RegisterFileNote(Path path, String text) {
        Path normalizedPath = path.toAbsolutePath().normalize();

        for (Note note : notes) {
            if (normalizedPath.equals(note.path)) {
                SetNoteText(note, text);
                note.savedText = text;
                return note;
            }
        }

        Note note = new Note(normalizedPath.getFileName().toString());
        note.path = normalizedPath;
        SetNoteText(note, text);
        note.savedText = text;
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
        UpdateTempListeners();
        return note;
    }

    public void AddTempListener(NoteListener listener) {
        noteListeners.add(listener);
    }

    private void UpdateTempListeners() {
        for (NoteListener listener : noteListeners) {
            listener.OnModelChanged();
        }
    }
}
