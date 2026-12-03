/* (C)2026 */
package org.group.oopp.note_editor.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.group.oopp.note_editor.model.TextModel;

// Translation layer between view and model
// TODO(TeYo): Since there is no real view class implemented yet (that I have access to), I'll
// simply leave this blank.
public class ViewController {
    public TextModel model;
    public ButtonController buttonController;

    public ViewController(final TextModel model, final ButtonController buttonController) {
        this.model = model;
        this.buttonController = buttonController;
    }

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
            buttonController.saveFile(path);
            return Optional.of(path);
        } catch (IOException exception) {
            showFileError(owner, "Save failed", "Could not save your notes", exception);
            return Optional.empty();
        }
    }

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

    public Optional<Path> handleOpen(Window owner) {
        Optional<Path> selectedPath = chooseOpenFile(owner);

        if (selectedPath.isEmpty()) {
            return Optional.empty();
        }

        Path path = selectedPath.get();

        try {
            buttonController.openFile(path);
            return Optional.of(path);
        } catch (IOException exception) {
            showFileError(owner, "Open failed", "Could not open your notes", exception);
            return Optional.empty();
        }
    }

    private void showFileError(Window owner, String title, String header, IOException exception) {

        Alert error = new Alert(Alert.AlertType.ERROR, exception.getMessage(), ButtonType.OK);

        error.setTitle(title);
        error.setHeaderText(header);
        error.initOwner(owner);
        error.showAndWait();
    }
}
