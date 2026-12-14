/* (C)2026 */
package org.group.oopp.note_editor.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.model.TempListener;
import org.group.oopp.note_editor.model.TextModel;

public class EditorView extends VBox implements TempListener {

    private final InlineCssTextArea textArea;
    private final VirtualizedScrollPane<InlineCssTextArea> scrollPane;
    private final BoardView boardView;
    private final Label fileName;
    private final ToggleButton notesButton;
    private final ToggleButton boardButton;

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

        // VYVÄXLARE - NOTES / BOARD
        //Create a toggle group to switch between notes view and board view
        ToggleGroup viewToggle = new ToggleGroup();

        notesButton = new ToggleButton("Notes");
        boardButton = new ToggleButton("Board");

        notesButton.setToggleGroup(viewToggle);
        boardButton.setToggleGroup(viewToggle);
        notesButton.setSelected(true); //By default, the notes view is selected.

        //The observable is the ToggleProperty, i.e. what is selected.
        //When the property changes, update the toggle style and editor view.
        viewToggle.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);
                return;
            }
            UpdateViewState(); //This updates the style and visible view everytime you switch between notes and board
        });

        HBox viewSwitch = new HBox(notesButton, boardButton); //Add the toggle buttons to the view.

        toolbar.getChildren().addAll(fileName, spacer, viewSwitch, openButton, saveButton);

        // DEN SKRIVBARA TEXTRUTAN
        textArea = new InlineCssTextArea();
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: Arial; -fx-font-size: 16px;");

        scrollPane = new VirtualizedScrollPane<>(textArea);
        boardView = new BoardView();

        // Only one of the notes editor and the board is visible at a time.
        StackPane content = new StackPane(scrollPane, boardView);
        VBox.setVgrow(content, Priority.ALWAYS);

        getChildren().addAll(toolbar, content);

        UpdateViewState(); //This styles the toggle and shows the notes view when you first run

        // Listen for changes to the active note.
        TextModel.GetModel().AddTempListener(this);
    }

    public InlineCssTextArea getTextArea() {
        return textArea;
    }

    public ToggleButton getNotesButton() {
        return notesButton;
    }

    public ToggleButton getBoardButton() {
        return boardButton;
    }

    /**
     * Shows the view matching the selected toggle and updates the switch styling.
     */
    private void UpdateViewState() {
        UpdateViewToggleStyle();

        boolean showBoard = boardButton.isSelected();

        if (showBoard) {
            // Re-read the saved notes so the board reflects the latest files.
            boardView.Refresh();
        }

        boardView.setVisible(showBoard);
        boardView.setManaged(showBoard);
        scrollPane.setVisible(!showBoard);
        scrollPane.setManaged(!showBoard); //setManaged false makes sure that board can occupy the space that was previously notesView's

        // The board only shows the view switch, Open and Save.
        fileName.setVisible(!showBoard);
        fileName.setManaged(!showBoard);
    }

    /**
     * Styles the Notes/Board switch to highlight the selected one.
     */
    private void UpdateViewToggleStyle() {
        ApplyViewToggleStyle(notesButton, notesButton.isSelected());
        ApplyViewToggleStyle(boardButton, boardButton.isSelected());
    }

    /**
     * Styles a single toggle button based on whether it is selected or not.
     */
    private void ApplyViewToggleStyle(ToggleButton button, boolean selected) {
        //Different colours for selected and not selected states.
        String background = selected ? "#1e1e1e" : "white";
        String text = selected ? "white" : "#1e1e1e";
        String border = selected ? "#1e1e1e" : "#d0d0d0";

        button.setStyle(
                "-fx-background-color: " + background + ";"
                + "-fx-text-fill: " + text + ";"
                + "-fx-font-family: Arial;"
                + "-fx-font-size: 13px;"
                + "-fx-padding: 3 12 3 12;"
                + "-fx-border-color: " + border + ";"
                + "-fx-border-width: 1;"
                + "-fx-cursor: hand;"); //Change the cursor from usual arrow to hand shape to make it look toggle-able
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
