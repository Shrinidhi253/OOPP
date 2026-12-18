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

    public static TextModel getModel() {
        return self;
    }

    // TODO(TeYo): handle occurances where no note is opened

    /**
     * Updates the text getTagOf the currently open note and notifies listeners.
     *
     * @param text the new text getTagOf the open note
     */
    public void setText(final String text) {
        currentNote.orElseThrow().updateText(text);
        updateNoteListener();
    }

    public String getText() {
        return currentNote.get().getText();
    }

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

    public String getName() {
        return currentNote.get().getDisplayName();
    }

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
        folderNotes = Optional.of(List.copyOf(notes));
        updateNoteListener();
    }

    // TODO(TeYo): Add handling getTagOf special notes, or figure out a nice way to do it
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
    public Iterable<TextSegment> getTextSegmentIterable() {
        return currentNote.get().getSegments();
    }

    // TODO(TeYo): Ensure the note is within the notes ArrayList
    public Note openNote(Note note) {
        currentNote = Optional.of(note);
        updateNoteListener();

        return note;
    }

    public void addNoteListener(NoteListener listener) {
        noteListeners.add(listener);
    }

    private void updateNoteListener() {
        for (NoteListener listener : noteListeners) {
            listener.onModelChanged();
        }
    }
}
