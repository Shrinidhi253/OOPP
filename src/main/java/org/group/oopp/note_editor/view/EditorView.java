/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.controller.ButtonController;
import org.group.oopp.note_editor.model.TagRegistry;
import org.group.oopp.note_editor.model.NoteListener;
import org.group.oopp.note_editor.model.TextModel;

public class EditorView extends VBox implements NoteListener {

    private final InlineCssTextArea textArea;
    private final StackPane notesPane;
    private final BoardView boardView;
    private final Label fileName;
    private final ToggleButton notesButton;
    private final ToggleButton boardButton;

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
        notesPane = new StackPane(scrollPane, BuildEmptyNoteHint());
        boardView = new BoardView();

        // Only one getTagOf the notes editor and the board is visible at a time.
        StackPane content = new StackPane(notesPane, boardView);
        VBox.setVgrow(content, Priority.ALWAYS);

        getChildren().addAll(toolbar, content);

        UpdateViewState(); // This styles the toggle and shows the notes view when you first run

        // Listen for changes to the active note.
        TextModel.GetModel().AddNoteListener(this);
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

        VBox instructions =
                new VBox(
                        16,
                        BuildHelpSection(
                                "1. Write and save your first note",
                                String.format("""
                                Click Notes at the top of the window, then click inside the white
                                editor and start typing. Click + New Note on the left whenever
                                you want to start a separate note.

                                Click Save in the toolbar. The first time you save, enter a name,
                                such as Weekly Planning, and confirm. To find that note later,
                                click its name in the left sidebar or click "%s Open File".

                                While typing, you can also press Ctrl+S on Windows or Cmd+S on Mac.
                                """, ButtonController.fileIcon)),
                        BuildHelpSection(
                                "2. Mark tasks, decisions, and deadlines",
                                """
                                A tag helps you find an important line later in Tag Overview or
                                on the Board. Start the line with a tag, then write your note.

                                TODO Send the agenda
                                DECISION Move the next meeting to Monday
                                COMPLETED Share last week's notes with the team

                                Write tags in all capital letters. Use TODO instead of todo or
                                todO. The rest of the line can be written normally.

                                Use one main tag per line. DEADLINE is the only built-in tag
                                you can add alongside another tag on the same line. Write
                                DEADLINE after the task or decision, then enter the date.

                                TODO Send the agenda DEADLINE 20 December

                                On the Board, the task appears under TODO. You can also find
                                the task and its date under DEADLINE.

                                If you have a task and a decision, give each its own line:

                                TODO Send the agenda
                                DECISION Move the next meeting to Monday
                                """),
                        BuildHelpSection(
                                "3. Find tagged lines on the Board",
                                """
                                Click Board at the top of the window. Look for “Send the agenda” in the TODO column. The Board groups tagged lines
                                from your notes so you can review tasks and decisions in one place.

                                Scroll sideways if you don’t see the column you’re looking for.
                                Click Notes to return to the editor.
                                """),
                        BuildHelpSection(
                                "4. Create your own tag",
                                """
                                In Notes, click Manage Tags in the right sidebar. Enter a name
                                using letters only, such as QUESTION. Pick a color and click
                                Add Tag. You can now use it in a note:

                                QUESTION Who will lead the next meeting?
                                """),
                        BuildHelpSection(
                                "5. Saving to and opening folders",
                                String.format("""
                                By default all your notes are saved to the "~/MeetingNotes" directory.
                                If you want to organise your notes, click on "%s Open Folder" and navigate to the
                                folder where you want to save your note.
                                
                                When you have a folder opened, the board view will load notes only from that specific folder.  
                                """, ButtonController.folderIcon)
                                )
                        );
        instructions.setPadding(new Insets(12));
        ScrollPane guide = new ScrollPane(instructions);
        guide.setFitToWidth(true);
        guide.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        guide.setPrefViewportWidth(460);
        guide.setPrefViewportHeight(360);
        dialog.getDialogPane().setContent(guide);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    /**
     * Creates a help section with a bold heading and wrapped instructions.
     *
     * @param heading the section title
     * @param text the instructions shown below the heading
     * @return the section displayed in the help dialog
     */
    private VBox BuildHelpSection(String heading, String text) {
        Label title = new Label(heading);
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        title.setWrapText(true);

        return new VBox(6, title, BuildHelpText(text.strip()));
    }

    /**
     * Displays help text using the editor's colors for the built-in tag examples.
     *
     * @param text the instructions to display
     * @return the text with tag keywords styled
     */
    private TextFlow BuildHelpText(String text) {
        TextFlow body = new TextFlow();
        TagStyle tagStyle = new TagStyle();
        Matcher tags = Pattern.compile("\\b(TODO|DECISION|COMPLETED|DEADLINE)\\b").matcher(text);
        int position = 0;

        while (tags.find()) {
            body.getChildren().add(new Text(text.substring(position, tags.start())));

            Text tag = new Text(tags.group());
            tag.setStyle(tagStyle.getCssStyle(TagRegistry.getTagOf(tags.group())));
            body.getChildren().add(tag);

            position = tags.end();
        }

        body.getChildren().add(new Text(text.substring(position)));
        return body;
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

        // The board only shows the view switch and Save.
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
