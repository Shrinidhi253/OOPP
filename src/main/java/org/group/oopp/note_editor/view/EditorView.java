/* (C)2026 */
package org.group.oopp.note_editor.view;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.model.TempListener;
import org.group.oopp.note_editor.model.TextModel;

public class EditorView extends VBox implements TempListener {

    private final InlineCssTextArea textArea;
    private final StackPane notesPane;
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
        // Create a toggle group to switch between notes view and board view
        ToggleGroup viewToggle = new ToggleGroup();

        notesButton = new ToggleButton("Notes");
        boardButton = new ToggleButton("Board");

        notesButton.setToggleGroup(viewToggle);
        boardButton.setToggleGroup(viewToggle);
        notesButton.setSelected(true); // By default, the notes view is selected.

        // The observable is the ToggleProperty, i.e. what is selected.
        // When the property changes, update the toggle style and editor view.
        viewToggle
                .selectedToggleProperty()
                .addListener((observable, oldToggle, newToggle) -> {
                    if (newToggle == null) {
                        oldToggle.setSelected(true);
                        return;
                    }
                    UpdateViewState(); // This updates the style and visible view everytime you
                    // switch between notes and board
                });

        HBox viewSwitch = new HBox(notesButton, boardButton); // Add the toggle buttons to the view.

        toolbar.getChildren().addAll(fileName, spacer, viewSwitch, openButton, saveButton);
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
        notesPane = new StackPane(scrollPane, BuildEmptyNoteHint());
        boardView = new BoardView();

        // Only one of the notes editor and the board is visible at a time.
        StackPane content = new StackPane(notesPane, boardView);
        VBox.setVgrow(content, Priority.ALWAYS);

        getChildren().addAll(toolbar, content);

        UpdateViewState(); // This styles the toggle and shows the notes view when you first run

        // Listen for changes to the active note.
        TextModel.GetModel().AddTempListener(this);
    }

    public InlineCssTextArea getTextArea() {
        return textArea;
    }

    /**
     * Creates the quick guide shown when the note editor is empty.
     *
     * @return the hint displayed over the editor
     */
    private Label BuildEmptyNoteHint() {
        Label hint =
                new Label(
                        """
                                    Get started with Meetly

                                    Click here and start typing. To track an action or a decision,
                                    start a line with a tag:

                                    TODO Send the agenda before Friday
                                    DECISION Move the next meeting to Monday

                                    Use Board to see your tagged lines in one place.
                                    Click Save to keep your note or ? to open the full guide.
                        """);
        hint.setWrapText(true);
        hint.setStyle("-fx-text-fill: #6b6b76; -fx-font-size: 15px;");
        hint.setMouseTransparent(true);
        hint.visibleProperty()
                .bind(
                        Bindings.createBooleanBinding(
                                () -> textArea.getLength() == 0, textArea.lengthProperty()));
        hint.managedProperty().bind(hint.visibleProperty());

        StackPane.setAlignment(hint, Pos.TOP_LEFT);
        StackPane.setMargin(hint, new Insets(12));
        return hint;
    }

    /**
     * Creates the help button shown in both Notes and Board.
     *
     * @return the button that opens the tutorial
     */
    public Button BuildHelpButton() {
        Button helpButton = new Button("?");
        helpButton.setShape(new Circle(14));
        helpButton.setMinSize(28, 28);
        helpButton.setPrefSize(28, 28);
        helpButton.setMaxSize(28, 28);
        helpButton.setPadding(Insets.EMPTY);
        helpButton.setCursor(Cursor.HAND);
        helpButton.setAccessibleText("How to use Meetly");
        helpButton.setTooltip(new Tooltip("How to use Meetly"));
        helpButton.setOnAction(event -> ShowHelp());
        return helpButton;
    }

    /** Opens the guide to writing, tagging, and finding meeting notes. */
    private void ShowHelp() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(getScene().getWindow());
        dialog.setTitle("Help");
        dialog.setHeaderText("How to use Meetly");

        Label instructions =
                new Label(
                        """
                        Write and save a note
                        Click + New Note to start a note or Open to pick up where you left off.
                        Click Save when you're ready. While editing, you can also use Ctrl+S
                        on Windows or Cmd+S on Mac.

                        Track actions and decisions
                        Start a line with a tag to make it easier to find later.

                        TODO Send the agenda before Friday
                        DECISION Move the next meeting to Monday

                        Use Manage Tags to create your own tags and choose their colors.

                        Find tagged lines
                        Switch to Board to see your tagged lines grouped by tag.
                        Switch back to Notes to continue writing.
                        """);
        instructions.setWrapText(true);
        instructions.setPrefWidth(420);

        dialog.getDialogPane().setContent(instructions);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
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
        notesPane.setVisible(!showBoard);
        notesPane.setManaged(
                !showBoard); // setManaged false makes sure that board can occupy the space that was
        // previously notesView's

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
                        + "-fx-cursor: hand;"); // Change the cursor from usual arrow to hand shape
        // to make it look toggle-able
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
