/* (C)2026 */
package org.group.oopp.note_editor.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.group.oopp.note_editor.model.segment.TextSegment;

public class TextModel {
    private static TextModel self = new TextModel();

    private ArrayList<Note> notes;
    private Optional<Note> currentNote;
    private Optional<List<Note>> folderNotes = Optional.empty();
    private ArrayList<NoteListener> noteListeners;

    private TextModel() {
        this.notes = new ArrayList<>();
        this.currentNote = Optional.empty();
        this.noteListeners = new ArrayList<>();
    }

    public static TextModel GetModel() {
        return self;
    }

    // TODO(TeYo): handle occurances where no note is opened

    /**
     * Updates the text getTagOf the currently open note and notifies listeners.
     *
     * @param text the new text getTagOf the open note
     */
    public void SetText(final String text) {
        currentNote.orElseThrow().UpdateText(text);
        UpdateNoteListener();
    }

    public String GetText() {
        return currentNote.get().GetText();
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
        return currentNote.isPresent() && currentNote.get().HasUnsavedChanges();
    }

    /** Opens a blank draft with no file attached. */
    public void NewDraft() {
        OpenNote(new Note("Untitled"));
    }

    public String GetName() {
        return currentNote.get().GetDisplayName();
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
        UpdateNoteListener();
    }

    // TODO(TeYo): Add handling getTagOf special notes, or figure out a nice way to do it
    public Note BuildNote(final String name, final String text) {
        Note note = new Note(name);
        note.UpdateText(text);
        notes.add(note);
        UpdateNoteListener();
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
            if (note.GetPath().filter(normalizedPath::equals).isPresent()) {
                note.UpdateText(text);
                note.MarkSaved(text);
                return note;
            }
        }

        Note note = Note.ForFile(normalizedPath);
        note.UpdateText(text);
        note.MarkSaved(text);
        notes.add(note);

        return note;
    }

    // In case someone wants to iterate over the segments
    public Iterable<TextSegment> GetTextSegmentIterable() {
        return currentNote.get().GetSegments();
    }

    // TODO(TeYo): Ensure the note is within the notes ArrayList
    public Note OpenNote(Note note) {
        currentNote = Optional.of(note);
        UpdateNoteListener();

        return note;
    }

    public void AddNoteListener(NoteListener listener) {
        noteListeners.add(listener);
    }

    private void UpdateNoteListener() {
        for (NoteListener listener : noteListeners) {
            listener.OnModelChanged();
        }
    }
}
