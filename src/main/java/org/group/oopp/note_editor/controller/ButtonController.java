/* (C)2026 */
package org.group.oopp.note_editor.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.stage.Stage;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.persistence.FileService;

/**
 * Handles saving and opening notes and showing file dialogs.
 */
public class ButtonController {
    /**
     * Creates a controller for saving and opening notes.
     */
    public ButtonController() {
    }

    /**
     * Saves the current note to a file.
     *
     * @param path the file to save to
     * @throws IOException if the file cannot be written
     */
    public void SaveFile(Path path) throws IOException {
        FileService.saveFile(path, TextModel.GetModel().GetText());
    }

    /**
     * Reads a file and replaces the current note in the model.
     *
     * @param path the file to open
     * @throws IOException if the file cannot be read
     */
    public void OpenFile(Path path) throws IOException {
        String text = FileService.loadFile(path);
        TextModel.GetModel().SetText(text);
    }

    /**
     * Lets the user choose a save location and file name.
     * Adds the .txt extension if it is missing.
     *
     * @param owner the window that owns the dialog
     * @return the chosen path, or empty if the user cancels
     */
    public Optional<Path> ChooseSaveFile(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save notes");
        chooser.setInitialFileName("notes.txt");
        chooser.getExtensionFilters()
                .add(new FileChooser.ExtensionFilter("Text files (*.txt)", "*.txt"));

        File selectedFile = chooser.showSaveDialog(owner);

        if (selectedFile == null) {
            return Optional.empty();
        }

        Path path = selectedFile.toPath();

        if (!selectedFile.getName().toLowerCase(Locale.ROOT).endsWith(".txt")) {
            path = path.resolveSibling(selectedFile.getName() + ".txt");
        }

        return Optional.of(path);
    }

    /**
     * Lets the user choose a file and saves the current note.
     * Asks before replacing an existing file and shows any save error.
     *
     * @param owner the window that owns the dialogs
     * @return the saved path, or empty if cancelled or saving fails
     */
    public Optional<Path> HandleSave(Window owner) {
        Optional<Path> selectedPath = ChooseSaveFile(owner);

        if (selectedPath.isEmpty()) {
            return Optional.empty();
        }

        Path path = selectedPath.get();

        if (Files.exists(path)) {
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
     * Lets the user choose a text file to open.
     *
     * @param owner the window that owns the dialog
     * @return the chosen path, or empty if the user cancels
     */
    public Optional<Path> ChooseOpenFile(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open notes");
        chooser.getExtensionFilters()
                .add(new FileChooser.ExtensionFilter("Text files (*.txt)", "*.txt"));

        File selectedFile = chooser.showOpenDialog(owner);

        if (selectedFile == null) {
            return Optional.empty();
        }

        return Optional.of(selectedFile.toPath());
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
    private void ShowFileError(Window owner, String title, String header, IOException exception) {

        Alert error = new Alert(Alert.AlertType.ERROR, exception.getMessage(), ButtonType.OK);
        error.setTitle(title);
        error.setHeaderText(header);
        error.initOwner(owner);
        error.showAndWait();
    }

    public Button BuildSaveButton(Stage stage) {
        Button save = new Button("Save");
        save.setOnAction((ActionEvent e) -> {
            OnSave(stage);
        });
        return save;
    }

    public Button BuildOpenButton(Stage stage) {
        Button open = new Button("Open");
        open.setOnAction((ActionEvent e) -> {
            OnOpen(stage);
        });
        return open;
    }

    private void OnSave(Stage stage) {
        HandleSave(stage).ifPresent(path -> {
            TextModel.GetModel().SetName(path.getFileName().toString());
        });
    }

    private void OnOpen(Stage stage) {
        HandleOpen(stage).ifPresent(path -> {
            TextModel.GetModel().SetName(path.getFileName().toString());
        });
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
        if (model.HasOpenNote()) {

            ButtonType save = new ButtonType("Save");
            ButtonType dontSave = new ButtonType("Don't Save");
            ButtonType cancel = ButtonType.CANCEL;

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("New Note");
            alert.setHeaderText("You have an open note.");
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

                model.SetName(savedPath.get().getFileName().toString());

            } else if (answer != dontSave) {
                return;
            }
        }

        // Skapa och öppna en ny tom anteckning
        TextModel.Note newNote = model.BuildNote("Untitled", "");
        model.OpenNote(newNote);
    }

}




