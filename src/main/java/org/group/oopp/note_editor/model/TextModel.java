/* (C)2026 */
package org.group.oopp.note_editor.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.group.oopp.note_editor.model.segment.TextSegment;

/**
 * The shared model for the editor. It keeps the notes that have been loaded, which note is
 * currently open, the notes in the selected folder, and the listeners that need to be told when
 * something changes.
 *
 * <p>There is only one instance, reached through {@link #getModel()}.</p>
 */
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

    /** Returns the single model instance used by the whole app. */
    public static TextModel getModel() {
        return self;
    }

    /**
     * Updates the text of the currently open note and notifies listeners.
     *
     * @param text the new text of the open note
     */
    public void setText(final String text) {
        // Throws if no note is open.
        currentNote.orElseThrow().updateText(text);
        updateNoteListener();
    }

    /** Returns the text of the currently open note. */
    public String getText() {
        return currentNote.get().getText();
    }

    /** Returns true if a note is currently open. */
    public boolean hasOpenNote() {
        return currentNote.isPresent();
    }

    /**
     * Returns the currently open note.
     *
     * @return the active note, or empty if no note is open
     */
    public Optional<Note> getCurrentNote() {
        return currentNote;
    }

    /** Returns whether the current note differs from the text last opened or saved. */
    public boolean hasUnsavedChanges() {
        return currentNote.isPresent() && currentNote.get().hasUnsavedChanges();
    }

    /** Opens a blank draft with no file attached. */
    public void newDraft() {
        openNote(new Note("Untitled"));
    }

    /** Returns the display name of the currently open note. */
    public String getName() {
        return currentNote.get().getDisplayName();
    }

    /** Returns all notes known to the model, including drafts. */
    public Iterable<Note> getNoteIterable() {
        return notes;
    }

    /** Returns the notes in the selected folder, if a folder has been selected. */
    public Optional<List<Note>> getFolderNotes() {
        return folderNotes;
    }

    /**
     * Updates the selected folder's notes and notifies the views.
     *
     * @param notes the notes loaded from the selected folder
     */
    public void setFolderNotes(List<Note> notes) {
        // Keep a read-only copy so callers cannot change the folder list behind our back.
        folderNotes = Optional.of(List.copyOf(notes));
        updateNoteListener();
    }

    /**
     * Creates an unsaved note and adds it to the model.
     *
     * @param name the name shown for the note
     * @param text the initial text
     * @return the new note
     */
    public Note buildNote(final String name, final String text) {
        Note note = new Note(name);
        note.updateText(text);
        notes.add(note);
        updateNoteListener();
        return note;
    }

    /**
     * Registers a note for the given file or updates the note already linked to it.
     *
     * @param path the path to the note file
     * @param text the text read from or saved to the file
     * @return the note linked to the file
     */
    public Note registerFileNote(Path path, String text) {
        Path normalizedPath = path.toAbsolutePath().normalize();

        // Reuse the existing note if this file is already known, so views keep pointing at
        // the same Note object.
        for (Note note : notes) {
            if (note.getPath().filter(normalizedPath::equals).isPresent()) {
                note.updateText(text);
                note.markSaved(text);
                return note;
            }
        }

        Note note = Note.forFile(normalizedPath);
        note.updateText(text);
        note.markSaved(text);
        notes.add(note);

        return note;
    }

    // In case someone wants to iterate over the segments
    /** Returns the parsed segments of the currently open note. */
    public Iterable<TextSegment> getTextSegmentIterable() {
        return currentNote.get().getSegments();
    }

    /**
     * Makes the given note the active one and notifies listeners.
     *
     * @param note the note to open
     * @return the same note, for chaining
     */
    public Note openNote(Note note) {
        currentNote = Optional.of(note);
        updateNoteListener();

        return note;
    }

    /** Registers a listener that is notified whenever the model changes. */
    public void addNoteListener(NoteListener listener) {
        noteListeners.add(listener);
    }
    /**
     * Unregisters a listener so it no longer receives model updates.
     *
     * @param listener the listener to remove
     */
    public void removeNoteListener(NoteListener listener) {
        noteListeners.remove(listener);
    }

    //Tells every view and controller that the model has changed.
    private void updateNoteListener() {
        for (NoteListener listener : noteListeners) {
            listener.onModelChanged();
        }
    }
}
