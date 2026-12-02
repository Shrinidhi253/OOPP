/* (C)2026 */
package org.group.oopp.note_editor.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.TextSegment;
import org.group.oopp.note_editor.persistence.FileService;

// TODO(TeYo): Connect the view / views to this class
// TODO(TeYo): Actually implement this class, I've left it empty since this requires some input from
// the rest of the teampublic class ButtonController
public class ButtonController {
    private TextModel model;

    public ButtonController(TextModel model) {
        this.model = Objects.requireNonNull(model);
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
