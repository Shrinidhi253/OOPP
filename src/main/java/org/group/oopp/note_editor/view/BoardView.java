/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.group.oopp.note_editor.model.Tag;
import org.group.oopp.note_editor.model.parse.FullParseResult;
import org.group.oopp.note_editor.model.parse.TagParser;
import org.group.oopp.note_editor.model.segment.SpaceSegment;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.persistence.FileService;

/**
 * The board view. Shows one column for each default tag in a horizontally scrollable area.
 * Each card is a line from a saved note that contains that tag.
 */
public class BoardView extends ScrollPane {

    private static final double COLUMN_WIDTH = 260;

    //TODO: Default tags are hardcoded right now. But should probably use active tags after customising is implemented
    private static final List<Tag> DEFAULT_TAGS =
            List.of(Tag.DECISION, Tag.TODO, Tag.DEADLINE, Tag.DUE, Tag.COMPLETED);

    private final HBox columns;

    public BoardView() {
        columns = new HBox(16);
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

    /** Reloads all columns from the notes saved in the MeetingNotes folder. */
    public void Refresh() {
        Map<Tag, List<String>> cards = LoadCards();

        columns.getChildren().clear();
        for (Tag tag : DEFAULT_TAGS) {
            columns.getChildren().add(BuildColumn(tag, cards.get(tag)));
        }
    }

    /**
     * Reads every note file in the notes root and collects the text of each tagged line
     * under the matching tag.
     */
    private Map<Tag, List<String>> LoadCards() {
        Map<Tag, List<String>> cards = new HashMap<>();
        for (Tag tag : DEFAULT_TAGS) {
            cards.put(tag, new ArrayList<>());
        }

        try {
            for (Path file : FileService.listNoteFilesIn(Path.of(""))) {
                try {
                    String text = FileService.loadFile(file);
                    FullParseResult parseResult = TagParser.Parse(text);

                    for (List<TextSegment> line : SplitLines(parseResult.segments)) {
                        for (Tag tag : DEFAULT_TAGS) {
                            if (!LineHasTag(tag, line)) {
                                continue;
                            }

                            String cardText = LineSegmentsToString(tag, line);
                            if (!cardText.isBlank()) {
                                cards.get(tag).add(cardText);
                            }
                        }
                    }
                } catch (IOException exception) {
                    // Skip unreadable files; the board should still show the other notes.
                }
            }
        } catch (IOException exception) {
            // The notes folder could not be listed; leave the columns empty.
        }

        return cards;
    }

    /** Splits the parsed note segments into lines. */
    private List<List<TextSegment>> SplitLines(List<TextSegment> segments) {
        List<List<TextSegment>> lines = new ArrayList<>();
        List<TextSegment> currentLine = new ArrayList<>();

        for (TextSegment segment : segments) {
            if (segment instanceof SpaceSegment && segment.getText().contains("\n")) {
                lines.add(currentLine);
                currentLine = new ArrayList<>();
            } else {
                currentLine.add(segment);
            }
        }

        lines.add(currentLine);
        return lines;
    }

    /** Checks whether a line contains the given tag. */
    private boolean LineHasTag(Tag tag, List<TextSegment> line) {
        for (TextSegment segment : line) {
            if (segment.getTag().isPresent() && segment.getTag().get() == tag) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the line text shown on a card for the given tag, without the tag keyword itself.
     */
    private String LineSegmentsToString(Tag tag, List<TextSegment> line) {
        StringBuilder mainText = new StringBuilder();
        StringBuilder dateText = new StringBuilder();
        StringBuilder current = mainText;

        for (TextSegment segment : line) {
            if (segment.getTag().isPresent()) {
                Tag segmentTag = segment.getTag().get();
                current =
                        (segmentTag == Tag.DUE || segmentTag == Tag.DEADLINE)
                                ? dateText
                                : mainText;
            } else {
                current.append(segment.getText());
            }
        }

        StringBuilder result =
                (tag == Tag.DUE || tag == Tag.DEADLINE) ? dateText : mainText;
        return result.toString().strip();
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
