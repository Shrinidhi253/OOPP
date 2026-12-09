/* (C)2026 */
package org.group.oopp.note_editor.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.model.TempListener;
import org.group.oopp.note_editor.model.TextModel;

public class EditorView extends VBox implements TempListener {

    private final InlineCssTextArea textArea;
    private final Label fileName;

    public EditorView(Button saveButton, Button openButton) {
        super(10);

        // MITTENPANEL - TEXTEDITOR
        setPadding(new Insets(20));
        setStyle("-fx-background-color: white;");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        fileName = new Label("");
        fileName.setFont(Font.font("Arial", 14));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        toolbar.getChildren().addAll(fileName, spacer, openButton, saveButton);

        // DEN SKRIVBARA TEXTRUTAN
        textArea = new InlineCssTextArea();
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: Arial; -fx-font-size: 16px;");

        VirtualizedScrollPane<InlineCssTextArea> scrollPane = new VirtualizedScrollPane<>(textArea);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(toolbar, scrollPane);
        // Listen for changes to the active note.
        TextModel.GetModel().AddTempListener(this);
    }

    public InlineCssTextArea getTextArea() {
        return textArea;
    }

    /**
     * Updates the displayed filename when the model changes.
     */
    @Override
    public void OnModelChanged() {
        TextModel model = TextModel.GetModel();
        fileName.setText(model.HasOpenNote() ? model.GetName() : "");
    }
}
