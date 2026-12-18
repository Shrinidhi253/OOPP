/* (C)2026 */
package org.group.oopp.note_editor.view;

import javafx.beans.binding.Bindings;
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
import org.group.oopp.note_editor.model.NoteListener;
import org.group.oopp.note_editor.model.TextModel;

/** The main editor area: the toolbar, the notes editor, and the switch to the board. */
public class EditorView extends VBox implements NoteListener {
    private final InlineCssTextArea textArea;
    private final StackPane notesPane;
    private final BoardView boardView;
    private final Label fileName;
    private final ToggleButton notesButton;
    private final ToggleButton boardButton;

    /**
     * Builds the editor area around the given Save button.
     *
     * @param saveButton the Save button placed in the editor toolbar
     */
    public EditorView(Button saveButton) {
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
        // Create a toggle group to switch between notes view and board view
        ToggleGroup viewToggle = new ToggleGroup();

        notesButton = new ToggleButton("Notes");
        boardButton = new ToggleButton("Board");

        notesButton.setToggleGroup(viewToggle);
        boardButton.setToggleGroup(viewToggle);
        notesButton.setSelected(true); // By default, the notes view is selected.

        // The observable is the ToggleProperty, i.e. what is selected.
        // When the property changes, update the toggle style and editor view.
        viewToggle.selectedToggleProperty()
            .addListener((observable, oldToggle, newToggle) -> {
                if (newToggle == null) {
                    oldToggle.setSelected(true);
                    return;
                }
                updateViewState(); // This updates the style and visible view everytime you
                // switch between notes and board
            });

        HBox viewSwitch = new HBox(notesButton, boardButton); // Add the toggle buttons to the view.

        toolbar.getChildren().addAll(fileName, spacer, viewSwitch, saveButton);

        // Leave room for the help button when the Board fills the window.
        toolbar.paddingProperty()
                .bind(
                        Bindings.when(boardButton.selectedProperty())
                                .then(new Insets(0, 38, 0, 0))
                                .otherwise(Insets.EMPTY));

        // DEN SKRIVBARA TEXTRUTAN
        textArea = new InlineCssTextArea();
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: Arial; -fx-font-size: 16px;");

        VirtualizedScrollPane<InlineCssTextArea> scrollPane = new VirtualizedScrollPane<>(textArea);
        notesPane = new StackPane(scrollPane, buildEmptyNoteHint());
        boardView = new BoardView();

        // Only one of the notes editor and the board is visible at a time.
        StackPane content = new StackPane(notesPane, boardView);
        VBox.setVgrow(content, Priority.ALWAYS);

        getChildren().addAll(toolbar, content);

        updateViewState(); // This styles the toggle and shows the notes view when you first run

        // Listen for changes to the active note.
        TextModel.getModel().addNoteListener(this);
    }

    /** Returns the text area used for editing the active note. */
    public InlineCssTextArea getTextArea() {
        return textArea;
    }

    /**
     * Creates the quick guide shown when the note editor is empty.
     *
     * @return the hint displayed over the editor
     */
    private Label buildEmptyNoteHint() {
        Label hint = new Label(
                             """
                                 Get started with Meetly
                
                                 Click here and start typing. To track an action or a decision,
                                 start a line with a tag:
                
                                 TODO Send the agenda before Friday
                                 DECISION Move the next meeting to Monday
                
                                 Use Board to see your tagged lines in one place.
                                 Click Save to keep your note or ? to open the full guide.
                             """
                        );

        hint.setWrapText(true);
        hint.setStyle("-fx-text-fill: #6b6b76; -fx-font-size: 15px;");
        hint.setMouseTransparent(true);
        hint.visibleProperty().bind(Bindings.createBooleanBinding(() -> textArea.getLength() == 0, textArea.lengthProperty()));
        hint.managedProperty().bind(hint.visibleProperty());

        StackPane.setAlignment(hint, Pos.TOP_LEFT);
        StackPane.setMargin(hint, new Insets(12));

        return hint;
    }

    /** Returns the toggle button that switches to the notes view. */
    public ToggleButton getNotesButton() {
        return notesButton;
    }

    /** Returns the toggle button that switches to the board view. */
    public ToggleButton getBoardButton() {
        return boardButton;
    }

    /**
     * Shows the view matching the selected toggle and updates the switch styling.
     */
    private void updateViewState() {
        updateViewToggleStyle();

        boolean showBoard = boardButton.isSelected();

        if (showBoard) {
            // Re-read the saved notes so the board reflects the latest files.
            boardView.refresh();
        }

        boardView.setVisible(showBoard);
        boardView.setManaged(showBoard);
        notesPane.setVisible(!showBoard);
        notesPane.setManaged(!showBoard); // setManaged false makes sure that board can occupy the space that was
        // previously notesView's

        // The board only shows the view switch and Save.
        fileName.setVisible(!showBoard);
        fileName.setManaged(!showBoard);
    }

    /**
     * Styles the Notes/Board switch to highlight the selected one.
     */
    private void updateViewToggleStyle() {
        applyViewToggleStyle(notesButton, notesButton.isSelected());
        applyViewToggleStyle(boardButton, boardButton.isSelected());
    }

    /**
     * Styles a single toggle button based on whether it is selected or not.
     */
    private void applyViewToggleStyle(ToggleButton button, boolean selected) {
        // Different colours for selected and not selected states.
        String background = selected ? "#1e1e1e" : "white";
        String text = selected ? "white" : "#1e1e1e";
        String border = selected ? "#1e1e1e" : "#d0d0d0";

        button.setStyle(
            "-fx-background-color: "
                + background
                + ";"
                + "-fx-text-fill: "
                + text
                + ";"
                + "-fx-font-family: Arial;"
                + "-fx-font-size: 13px;"
                + "-fx-padding: 3 12 3 12;"
                + "-fx-border-color: "
                + border
                + ";"
                + "-fx-border-width: 1;"
                + "-fx-cursor: hand;"
        ); // Change the cursor from usual arrow to hand shape
        // to make it look toggle-able
    }

    /**
     * Updates the displayed filename when the model changes.
     */
    @Override
    public void onModelChanged() {
        TextModel model = TextModel.getModel();
        fileName.setText(model.hasOpenNote() ? model.getName() : "");
    }
}
