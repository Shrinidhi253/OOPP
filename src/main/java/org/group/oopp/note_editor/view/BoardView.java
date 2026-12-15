/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.group.oopp.note_editor.model.NoteLine;
import org.group.oopp.note_editor.model.Tag;
import org.group.oopp.note_editor.model.TempListener;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.loading.LoaderForDirectory;
import org.group.oopp.note_editor.model.loading.LoaderForSingleNote;

/**
 * The board view. Shows one column for each default tag in a horizontally scrollable area.
 * Each card is a line from a saved note that contains that tag.
 */
public class BoardView extends ScrollPane implements TempListener {

    private static final double COLUMN_WIDTH = 260;

    //TODO: Default tags are hardcoded right now. But should probably use active tags after customising is implemented
    private static final List<Tag> DEFAULT_TAGS =
            List.of(Tag.DECISION, Tag.TODO, Tag.DEADLINE, Tag.COMPLETED);

    private final Path relativeDirectory;
    private final HBox columns = new HBox(16);

    //If BoardView is created without any parameters, it loads from all files in the default MeetingNotes directory
    public BoardView() {
        this("");
    }

    /**@param directoryRelativePath - relative path of the directory from where the meeting notes are loaded. Leave empty to load from default MeetingNotes directory*/
    public BoardView(String directoryRelativePath) {
        relativeDirectory = Path.of(directoryRelativePath);
        showBoard();
        TextModel.GetModel().AddTempListener(this);
    }

    private void showBoard() {
        columns.setPadding(new Insets(20));
        columns.setAlignment(Pos.TOP_LEFT);

        setContent(columns);
        setFitToHeight(true);

        //Scroll only if the content doesn't fit
        setHbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setVbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setStyle("-fx-background: #f4f4f6; -fx-background-color: #f4f4f6;");

        Refresh();
    }

    /**
     * Reloads all columns from the saved notes in the MeetingNotes folder, using the live text of
     * the currently open note so unsaved edits are shown too.
     */
    public void Refresh() {
        Map<Tag, List<String>> cards = LoadCards();

        columns.getChildren().clear();
        for (Tag tag : DEFAULT_TAGS) {
            columns.getChildren().add(BuildColumn(tag, cards.get(tag)));
        }
    }

    /** Refreshes the board while it is visible when the model changes. */
    @Override
    public void OnModelChanged() {
        if (isVisible()) {
            Refresh();
        }
    }

    /** Collects the text of each tagged line under the matching tag. */
    private Map<Tag, List<String>> LoadCards() {
        Map<Tag, List<String>> cards = new HashMap<>();
        for (Tag tag : DEFAULT_TAGS) {
            cards.put(tag, new ArrayList<>());
        }

        Optional<TextModel.Note> currentNote = TextModel.GetModel().GetCurrentNote();
        Optional<Path> currentPath = currentNote.flatMap(TextModel.Note::GetPath);

        List<NoteLine> lines = new ArrayList<>();
        //Add lines from all files (except the current one) in the directory
        lines.addAll(new LoaderForDirectory(relativeDirectory, currentPath).Load());

        if (currentNote.isPresent()) {
            //Use the model's live text instead of the saved copy of the open note.
            lines.addAll(new LoaderForSingleNote().Load());
        }

        for (NoteLine line : lines) {
            for (Tag tag : DEFAULT_TAGS) {
                if (!line.HasTag(tag)) {
                    continue;
                }

                String cardText = line.TextFor(tag).strip();
                if (!cardText.isBlank()) {
                    cards.get(tag).add(cardText);
                }
            }
        }

        return cards;
    }

    /** Builds one tag column with its header, count, and cards. */
    private VBox BuildColumn(Tag tag, List<String> cards) {
        Label title = new Label(tag.getKeyword());
        title.setStyle(
                "-fx-text-fill: " + tag.getColour() + ";"
                        + "-fx-font-family: Arial;"
                        + "-fx-font-size: 15px;"
                        + "-fx-font-weight: bold;");

        //Shows number of lines with that tag.
        Label count = new Label(String.valueOf(cards.size()));
        count.setStyle(
                "-fx-text-fill: #6b6b76;"
                        + "-fx-font-family: Arial;"
                        + "-fx-font-size: 13px;");

        Region spacer = new Region(); //Invisible region to space the title and the count
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(title, spacer, count);
        header.setAlignment(Pos.CENTER_LEFT);

        //The line below the header
        Region accentLine = new Region();
        accentLine.setMinHeight(2);
        accentLine.setPrefHeight(2);
        accentLine.setMaxHeight(2);
        accentLine.setStyle("-fx-background-color: " + tag.getColour() + ";");

        VBox column = new VBox(12, header, accentLine);
        column.setPadding(new Insets(12));
        column.setPrefWidth(COLUMN_WIDTH);
        column.setMinWidth(COLUMN_WIDTH);
        column.setMaxWidth(COLUMN_WIDTH);
        column.setMaxHeight(Double.MAX_VALUE);
        column.setAlignment(Pos.TOP_LEFT);
        column.setStyle("-fx-background-color: #ececf1; -fx-background-radius: 8;");

        for (String cardText : cards) {
            column.getChildren().add(BuildTagLine(cardText));
        }

        return column;
    }

    /** Builds a single white card showing one line from a note. */
    private VBox BuildTagLine(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setStyle(
                "-fx-text-fill: #1e1e1e;"
                        + "-fx-font-family: Arial;"
                        + "-fx-font-size: 13px;");

        VBox card = new VBox(label);
        card.setPadding(new Insets(10));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 6;");

        return card;
    }
}
