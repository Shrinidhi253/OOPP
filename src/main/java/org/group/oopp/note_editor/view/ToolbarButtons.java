/* (C)2026 */
package org.group.oopp.note_editor.view;

import javafx.scene.control.Button;

/** Creates the note toolbar buttons and wires each one to the supplied action. */
public final class ToolbarButtons {
    public static final String fileIcon = "\uD83D\uDDCB";
    public static final String folderIcon = "\uD83D\uDDC0";

    private ToolbarButtons() {}

    /**
     * Creates the Save button.
     *
     * @param action the action performed when the button is pressed
     * @return the Save button
     */
    public static Button BuildSaveButton(Runnable action) {
        Button save = new Button("Save");
        save.setOnAction(event -> action.run());
        return save;
    }

    /**
     * Creates the Open File button.
     *
     * @param action the action performed when the button is pressed
     * @return the Open File button
     */
    public static Button BuildOpenButton(Runnable action) {
        Button open = new Button(fileIcon + " Open File");
        open.setOnAction(event -> action.run());
        return open;
    }

    /**
     * Creates the Open Folder button.
     *
     * @param action the action performed when the button is pressed
     * @return the Open Folder button
     */
    public static Button BuildOpenFolderButton(Runnable action) {
        Button openFolder = new Button(folderIcon + " Open Folder");
        openFolder.setOnAction(event -> action.run());
        return openFolder;
    }

    /**
     * Creates the New Note button.
     *
     * @param action the action performed when the button is pressed
     * @return the New Note button
     */
    public static Button BuildNewNoteButton(Runnable action) {
        Button newNote = new Button("+ New Note");
        newNote.setOnAction(event -> action.run());
        return newNote;
    }
}
