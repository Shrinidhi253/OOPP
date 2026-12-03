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
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.group.oopp.note_editor.model.Model;
import org.group.oopp.note_editor.persistence.FileService;

/**
 * Handles saving and opening notes and showing file dialogs.
 */
public class ButtonController {

    private final Model model;
    private final FileService fileService;

    /**
     * Creates a controller for saving and opening notes.
     *
     * @param model the shared model containing the note text
     * @param fileService the service used to write and read files
     */
    public ButtonController(Model model, FileService fileService) {
        this.model = Objects.requireNonNull(model);
        this.fileService = Objects.requireNonNull(fileService);
    }

    /**
     * Saves the current note to a file.
     *
     * @param path the file to save to
     * @throws IOException if the file cannot be written
     */
    public void saveFile(Path path) throws IOException {
        fileService.saveFile(path, model.getText());
    }

    /**
     * Reads a file and replaces the current note in the model.
     *
     * @param path the file to open
     * @throws IOException if the file cannot be read
     */
    public void openFile(Path path) throws IOException {
        String text = fileService.loadFile(path);
        model.setText(text);
    }

    /**
     * Lets the user choose a save location and file name.
     * Adds the .txt extension if it is missing.
     *
     * @param owner the window that owns the dialog
     * @return the chosen path, or empty if the user cancels
     */
    public Optional<Path> chooseSaveFile(Window owner) {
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
    public Optional<Path> handleSave(Window owner) {
        Optional<Path> selectedPath = chooseSaveFile(owner);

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
            saveFile(path);
            return Optional.of(path);
        } catch (IOException exception) {
            showFileError(owner, "Save failed", "Could not save your notes", exception);
            return Optional.empty();
        }
    }

    /**
     * Lets the user choose a text file to open.
     *
     * @param owner the window that owns the dialog
     * @return the chosen path, or empty if the user cancels
     */
    public Optional<Path> chooseOpenFile(Window owner) {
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
    public Optional<Path> handleOpen(Window owner) {
        Optional<Path> selectedPath = chooseOpenFile(owner);

        if (selectedPath.isEmpty()) {
            return Optional.empty();
        }

        Path path = selectedPath.get();

        try {
            openFile(path);
            return Optional.of(path);
        } catch (IOException exception) {
            showFileError(owner, "Open failed", "Could not open your notes", exception);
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
    private void showFileError(Window owner, String title, String header, IOException exception) {

        Alert error = new Alert(Alert.AlertType.ERROR, exception.getMessage(), ButtonType.OK);
        error.setTitle(title);
        error.setHeaderText(header);
        error.initOwner(owner);
        error.showAndWait();
    }
}
