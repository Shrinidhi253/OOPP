/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Window;
import org.group.oopp.note_editor.model.tag.TagRegistry;

/** Builds the help button and shows the tutorial dialog. */
public final class HelpView {

    private HelpView() {}

    /**
     * Creates the help button shown in both Notes and Board.
     *
     * @return the button that opens the tutorial
     */
    public static Button BuildHelpButton() {
        Button helpButton = new Button("?");
        helpButton.setShape(new Circle(14));
        helpButton.setMinSize(28, 28);
        helpButton.setPrefSize(28, 28);
        helpButton.setMaxSize(28, 28);
        helpButton.setPadding(Insets.EMPTY);
        helpButton.setCursor(Cursor.HAND);
        helpButton.setAccessibleText("How to use Meetly");
        helpButton.setTooltip(new Tooltip("How to use Meetly"));
        helpButton.setOnAction(event -> Show(helpButton.getScene().getWindow()));
        return helpButton;
    }

    /**
     * Opens the guide to writing, tagging, and finding meeting notes.
     *
     * @param owner the window that owns the dialog
     */
    public static void Show(Window owner) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(owner);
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
                                """, ToolbarButtons.fileIcon)),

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
                                """, ToolbarButtons.folderIcon)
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
    private static VBox BuildHelpSection(String heading, String text) {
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
    private static TextFlow BuildHelpText(String text) {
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
}
