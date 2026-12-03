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

public class EditorView extends VBox {

    private final InlineCssTextArea textArea;
    private final Label fileName;
    private final Button openButton;
    private final Button saveButton;

    public EditorView() {
        super(10);

        // MITTENPANEL - TEXTEDITOR
        setPadding(new Insets(20));
        setStyle("-fx-background-color: white;");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        fileName = new Label("Spring kickoff meeting.txt");
        fileName.setFont(Font.font("Arial", 14));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        openButton = new Button("Open");
        saveButton = new Button("Save");

        toolbar.getChildren().addAll(fileName, spacer, openButton, saveButton);

        // DEN SKRIVBARA TEXTRUTAN
        textArea = new InlineCssTextArea();
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: Arial; -fx-font-size: 16px;");

        VirtualizedScrollPane<InlineCssTextArea> scrollPane = new VirtualizedScrollPane<>(textArea);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(toolbar, scrollPane);
    }

    public InlineCssTextArea getTextArea() {
        return textArea;
    }

    /**
     * Sets the action to run when Open is clicked.
     *
     * @param action the action to run
     */
    public void onOpen(Runnable action) {
        openButton.setOnAction(event -> action.run());
    }

    /**
     * Sets the action to run when Save is clicked.
     *
     * @param action the action to run
     */
    public void onSave(Runnable action) {
        saveButton.setOnAction(event -> action.run());
    }

    /**
     * Updates the file name shown above the editor.
     *
     * @param name the file name to display
     */
    public void setFileName(String name) {
        fileName.setText(name);
    }
}
