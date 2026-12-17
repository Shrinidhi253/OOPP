/* (C)2026 */
package org.group.oopp.note_editor.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.group.oopp.note_editor.model.Note;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.persistence.FileService;

/**
 * Handles saving and opening notes and showing file dialogs.
 */
public class ButtonController {
    /**
     * Creates a controller for saving and opening notes.
     */
    private Path activeNotesDirectory = FileService.notesDirectory();
    public static final String fileIcon = "\uD83D\uDDCB";
    public static final String folderIcon = "\uD83D\uDDC0";

    public ButtonController() {}

    /**
     * Saves the open note and adds it to the active folder's list when applicable.
     *
     * @param path the file to save to
     * @throws IOException if the path is invalid or the file cannot be written
     */
    public void SaveFile(Path path) throws IOException {
        Path validatedPath = FileService.validateNotePath(path);
        TextModel model = TextModel.GetModel();
        String text = model.GetText();

        FileService.saveFile(validatedPath, text);
        Note note = model.RegisterFileNote(validatedPath, text);

        if (validatedPath.getParent().equals(activeNotesDirectory)
                && FileService.isNoteFileName(validatedPath.getFileName().toString())) {
            model.GetFolderNotes()
                    .filter(notes -> !notes.contains(note))
                    .ifPresent(notes -> {
                        List<Note> updatedNotes = new ArrayList<>(notes);
                        updatedNotes.add(note);
                        updatedNotes.sort(
                                Comparator.comparing(item -> item.GetPath().orElseThrow()));
                        model.SetFolderNotes(updatedNotes);
                    });
        }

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
        Note note = model.RegisterFileNote(path, text);
        model.OpenNote(note);
    }

    /**
     * Prompts for a filename in the active notes directory
     *
     * @param owner the window that owns the dialog
     * @return the save path, or empty if cancelled or the filename is invalid
     */
    public Optional<Path> ChooseSaveFile(Window owner) {
        Path directory = activeNotesDirectory;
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
        Optional<Path> currentPath =
                TextModel.GetModel()
                        .GetCurrentNote()
                        .flatMap(Note::GetPath)
                        .filter(this::CanSaveToCurrentPath);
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

            SaveFile(path);
            return Optional.of(path);
        } catch (IOException exception) {
            ShowFileError(owner, "Save failed", "Could not save your notes", exception);
            return Optional.empty();
        }
    }

    /**
     * Checks whether the open note can be saved back to its file.
     *
     * @param path the file linked to the open note
     * @return whether the path points to a meeting note within MeetingNotes
     */
    private boolean CanSaveToCurrentPath(Path path) {
        if (!FileService.isNoteFileName(path.getFileName().toString())) {
            return false;
        }

        try {
            FileService.validateNotePath(path);
            return true;
        } catch (IOException exception) {
            return false;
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
     * @param header a short description getTagOf the problem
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
        try {
            activeNotesDirectory = FileService.validateNotesDirectory(FileService.notesDirectory());
            LoadNotesInFolder(owner, activeNotesDirectory);
        } catch (IOException exception) {
            ShowFileError(owner, "Open failed", "Could not list saved notes", exception);
        }
    }

    /** Returns the directory currently selected for browsing and saving notes. */
    public Path GetActiveNotesDirectory() {
        return activeNotesDirectory;
    }

    /**
     * Loads the notes in a folder and reuses notes already in the model.
     *
     * @param owner the window that owns any error dialogs
     * @param directory the folder to read
     * @return the notes found in the folder
     * @throws IOException if the folder cannot be listed
     */
    private List<Note> LoadNotesInFolder(Window owner, Path directory)
            throws IOException {
        TextModel model = TextModel.GetModel();
        Map<Path, Note> existingNotes = new HashMap<>();

        for (Note note : model.GetNoteIterable()) {
            note.GetPath().ifPresent(path -> existingNotes.put(path, note));
        }

        List<Note> folderNotes = new ArrayList<>();
        for (Path path : FileService.listNoteFilesInTree(directory)) {
            Note note = existingNotes.get(path);
            if (note != null) {
                folderNotes.add(note);
                continue;
            }

            try {
                folderNotes.add(model.RegisterFileNote(path, FileService.loadFile(path)));
            } catch (IOException exception) {
                ShowFileError(
                        owner, "Open failed", "Could not load " + path.getFileName(), exception);
            }
        }

        return folderNotes;
    }

    public Button BuildSaveButton(Stage stage) {
        Button save = new Button("Save");
        save.setOnAction(event -> HandleSave(stage));
        return save;
    }

    public Button BuildOpenButton(Stage stage) {
        Button open = new Button(ButtonController.fileIcon + " Open File");
        open.setOnAction(event -> HandleOpen(stage));
        return open;
    }

    /**
     * Creates the button that opens the folder chooser.
     *
     * @param stage the window that owns the chooser
     * @return the Open Folder button
     */
    public Button BuildOpenFolderButton(Stage stage) {
        Button openFolder = new Button(ButtonController.folderIcon + " Open Folder");
        openFolder.setOnAction(event -> HandleOpenFolder(stage));
        return openFolder;
    }

    /**
     * Lets the user select an existing folder within MeetingNotes.
     *
     * @param owner the window that owns the chooser and any error dialog
     */
    private void HandleOpenFolder(Window owner) {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Open MeetingNotes folder");

        Path initialDirectory =
                Files.isDirectory(activeNotesDirectory)
                        ? activeNotesDirectory
                        : FileService.notesDirectory();
        if (Files.isDirectory(initialDirectory)) {
            chooser.setInitialDirectory(initialDirectory.toFile());
        }

        File selectedFolder = chooser.showDialog(owner);
        if (selectedFolder == null) {
            return;
        }

        try {
            Path directory = FileService.validateNotesDirectory(selectedFolder.toPath());
            List<Note> notes = LoadNotesInFolder(owner, directory);
            activeNotesDirectory = directory;
            TextModel.GetModel().SetFolderNotes(notes);
        } catch (IOException exception) {
            ShowFileError(owner, "Open failed", "Could not open the selected folder", exception);
        }
    }

    /**
     * Opens a note already loaded in the model.
     *
     * @param note the note selected in the sidebar
     */
    public void OpenNote(Note note) {
        TextModel.GetModel().OpenNote(note);
    }

    /** Starts a new draft in the editor. */
    public void NewNote() {
        TextModel.GetModel().NewDraft();
    }

    // MOSE------------------------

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
