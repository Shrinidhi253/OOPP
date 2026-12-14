/* (C)2026 */
package org.group.oopp.note_editor.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.persistence.FileService;

/**
 * Handles saving and opening notes and showing file dialogs.
 */
public class ButtonController {
    /**
     * Creates a controller for saving and opening notes.
     */
    public ButtonController() {}

    /**
     * Saves the open note and links it to the saved file.
     *
     * @param path the file to save to
     * @throws IOException if the file cannot be written
     */
    public void SaveFile(Path path) throws IOException {
        TextModel model = TextModel.GetModel();
        String text = model.GetText();

        FileService.saveFile(path, text);

        TextModel.Note note = model.RegisterFileNote(path, text);
        model.OpenNote(note);
    }

    /**
     * Loads the file and opens the note linked to it.
     *
     * @param path the file to open
     * @throws IOException if the file cannot be read
     */
    public void OpenFile(Path path) throws IOException {
        String text = FileService.loadFile(path);
        TextModel model = TextModel.GetModel();
        TextModel.Note note = model.RegisterFileNote(path, text);
        model.OpenNote(note);
    }

    /**
     * Prompts for a filename in the meeting notes directory.
     *
     * @param owner the window that owns the dialog
     * @return the save path, or empty if cancelled or the filename is invalid
     */
    public Optional<Path> ChooseSaveFile(Window owner) {
        Path directory = FileService.notesDirectory();
        TextInputDialog dialog = new TextInputDialog("notes");
        dialog.initOwner(owner);
        dialog.setTitle("Save notes");
        dialog.setHeaderText("Save to " + directory);
        dialog.setContentText("Filename:");

        try {
            return dialog.showAndWait().map(name -> FileService.notePath(directory, name));
        } catch (IllegalArgumentException exception) {
            ShowFileError(owner, "Save failed", "Invalid filename", exception);
            return Optional.empty();
        }
    }

    /**
     * Lets the user choose a file and saves the current note.
     * Asks before replacing an existing file and shows any save error.
     *
     * @param owner the window that owns the dialogs
     * @return the saved path, or empty if cancelled or saving fails
     */
    public Optional<Path> HandleSave(Window owner) {
        Path directory = FileService.notesDirectory().toAbsolutePath().normalize();

        Optional<Path> currentPath =
                TextModel.GetModel()
                        .GetCurrentNote()
                        .flatMap(TextModel.Note::GetPath)
                        .filter(path -> directory.equals(path.getParent()))
                        .filter(path -> FileService.isNoteFileName(path.getFileName().toString()));

        Optional<Path> selectedPath = currentPath.or(() -> ChooseSaveFile(owner));

        if (selectedPath.isEmpty()) {
            return Optional.empty();
        }

        Path path = selectedPath.get();

        if (currentPath.isEmpty() && Files.exists(path)) {
            Alert confirmation =
                    new Alert(
                            Alert.AlertType.CONFIRMATION,
                            "Replace the existing file " + path.getFileName() + "?",
                            ButtonType.OK,
                            ButtonType.CANCEL);

            confirmation.setTitle("Confirm overwrite");
            confirmation.setHeaderText(null);
            confirmation.initOwner(owner);

            ButtonType answer = confirmation.showAndWait().orElse(ButtonType.CANCEL);

            if (answer != ButtonType.OK) {
                return Optional.empty();
            }
        }

        try {
            Files.createDirectories(path.getParent());
            SaveFile(path);
            return Optional.of(path);
        } catch (IOException exception) {
            ShowFileError(owner, "Save failed", "Could not save your notes", exception);
            return Optional.empty();
        }
    }

    /**
     * Prompts the user to open a meeting note or an older text note.
     *
     * @param owner the window that owns the dialog
     * @return the selected file path, or empty if cancelled
     */
    public Optional<Path> ChooseOpenFile(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open notes");

        Path directory = FileService.notesDirectory();
        if (Files.isDirectory(directory)) {
            chooser.setInitialDirectory(directory.toFile());
        }

        String notePattern = "*" + FileService.NOTE_EXTENSION;
        chooser.getExtensionFilters()
                .addAll(
                        new FileChooser.ExtensionFilter(
                                "Meeting notes (" + notePattern + ")", notePattern),
                        new FileChooser.ExtensionFilter("Text files (*.txt)", "*.txt"));

        File selectedFile = chooser.showOpenDialog(owner);
        return Optional.ofNullable(selectedFile).map(File::toPath);
    }

    /**
     * Lets the user choose a file and opens it in the model.
     * Shows an error if the file cannot be read.
     *
     * @param owner the window that owns the dialogs
     * @return the opened path, or empty if cancelled or opening fails
     */
    public Optional<Path> HandleOpen(Window owner) {
        Optional<Path> selectedPath = ChooseOpenFile(owner);

        if (selectedPath.isEmpty()) {
            return Optional.empty();
        }

        Path path = selectedPath.get();

        try {
            OpenFile(path);
            return Optional.of(path);
        } catch (IOException exception) {
            ShowFileError(owner, "Open failed", "Could not open your notes", exception);
            return Optional.empty();
        }
    }

    /**
     * Shows an error message when saving or opening fails.
     *
     * @param owner the window that owns the dialog
     * @param title the dialog title
     * @param header a short description of the problem
     * @param exception the error containing more details
     */
    private void ShowFileError(Window owner, String title, String header, Exception exception) {

        Alert error = new Alert(Alert.AlertType.ERROR, exception.getMessage(), ButtonType.OK);
        error.setTitle(title);
        error.setHeaderText(header);
        error.initOwner(owner);
        error.showAndWait();
    }

    /**
     * Loads the saved meeting notes into the model on startup.
     *
     * @param owner the window that owns any error dialogs
     */
    public void LoadSavedNotes(Window owner) {
        TextModel model = TextModel.GetModel();

        try {
            for (Path path : FileService.listNoteFiles(FileService.notesDirectory())) {
                try {
                    String text = FileService.loadFile(path);
                    model.RegisterFileNote(path, text);
                } catch (IOException exception) {
                    ShowFileError(
                            owner,
                            "Open failed",
                            "Could not load " + path.getFileName(),
                            exception);
                }
            }
        } catch (IOException exception) {
            ShowFileError(owner, "Open failed", "Could not list saved notes", exception);
        }
    }

    public Button BuildSaveButton(Stage stage) {
        Button save = new Button("Save");
        save.setOnAction(event -> HandleSave(stage));
        return save;
    }

    public Button BuildOpenButton(Stage stage) {
        Button open = new Button("Open");
        open.setOnAction(event -> HandleOpen(stage));
        return open;
    }

    /**
     * Opens a note already loaded in the model.
     *
     * @param note the note selected in the sidebar
     */
    public void OpenNote(TextModel.Note note) {
        TextModel.GetModel().OpenNote(note);
    }

    /** Starts a new draft in the editor. */
    public void NewNote() {
        TextModel.GetModel().NewDraft();
    }



    //MOSE------------------------

    public Button BuildNewNoteButton(Stage stage) {
        Button newNote = new Button("+ New Note");

        newNote.setOnAction(e -> OnNewNote(stage));

        return newNote;
    }

    private void OnNewNote(Stage stage) {
        TextModel model = TextModel.GetModel();

        // Kontrollera om det redan finns en öppen anteckning
        if (model.HasUnsavedChanges()) {

            ButtonType save = new ButtonType("Save");
            ButtonType dontSave = new ButtonType("Don't Save");
            ButtonType cancel = ButtonType.CANCEL;

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("New Note");
            alert.setHeaderText("You have unsaved changes.");
            alert.setContentText("Would you like to save it before creating a new note?");

            alert.getButtonTypes().setAll(save, dontSave, cancel);
            alert.initOwner(stage);

            ButtonType answer = alert.showAndWait().orElse(cancel);

            if (answer == save) {
                Optional<Path> savedPath = HandleSave(stage);

                // Avbryt om användaren avbryter eller om sparandet misslyckas
                if (savedPath.isEmpty()) {
                    return;
                }


            } else if (answer != dontSave) {
                return;
            }
        }

        // Skapa och öppna en ny tom anteckning
        NewNote();
    }

}




