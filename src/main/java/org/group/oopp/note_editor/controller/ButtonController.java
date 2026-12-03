/* (C)2026 */
package org.group.oopp.note_editor.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.persistence.FileService;
import javafx.scene.control.Button;
import javafx.event.EventHandler;
import javafx.event.ActionEvent;

// TODO(TeYo): Connect the view / views to this class
// TODO(TeYo): Actually implement this class, I've left it empty since this requires some input from
// the rest of the teampublic class ButtonController
public class ButtonController {
    private TextModel model;
    private Button saveButton, openButton;

    public ButtonController(TextModel model) {
        this.model = Objects.requireNonNull(model);
        this.saveButton = new Button("save");
        EventHandler<ActionEvent> saveEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                // TODO(TeYo): This code is just temporary, we need to actually save to a specific file
                try { 
                    System.out.println("save the file");
                } catch (Exception exception) {
                    // TODO(TeYo): Handle this once it actually is doing real IO
                };
            }
        };
        saveButton.setOnAction(saveEvent);
        this.openButton = new Button("open");
        EventHandler<ActionEvent> openEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                // TODO(TeYo): have a file chooser here
                try { 
                    System.out.println("open a file");
                } catch (Exception exception) {
                    // TODO(TeYo): Handle this once it actually is doing real IO
                };
            }
        };
        openButton.setOnAction(openEvent);
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getOpenButton() {
        return openButton;
    }

    public void saveFile(Path path) throws IOException {
        Objects.requireNonNull(path);

        StringBuilder text = new StringBuilder();
        for (TextSegment segment : model.GetTextSegmentIterable()) {
            text.append(segment.getText());
        }

        FileService.saveFile(path, text.toString());
    }

    public void openFile(Path path) throws IOException {
        String text = FileService.loadFile(path);
        TextModel.Note note = model.BuildNote(text);
        model.OpenNote(note);
    }
}
