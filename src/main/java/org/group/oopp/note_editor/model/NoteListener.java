package org.group.oopp.note_editor.model;

/** Implemented by views and controllers that need to react when the model changes. */
public interface NoteListener {
    /** Called after the open note, its text, or the folder's notes change. */
    void onModelChanged();
}
