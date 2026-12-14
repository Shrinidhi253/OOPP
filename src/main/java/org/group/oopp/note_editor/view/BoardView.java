/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.group.oopp.note_editor.model.Tag;

/**
 * The board view. Shows one column for each default tag in a horizontally scrollable area.
 * Card contents and tag parsing will be added later.
 */
public class BoardView extends ScrollPane {

    private static final double COLUMN_WIDTH = 260;

    //TODO: Default tags are hardcoded right now. But should probably use active tags after customising is implemented
    private static final List<Tag> DEFAULT_TAGS =
            List.of(Tag.DECISION, Tag.TODO, Tag.DEADLINE, Tag.DUE, Tag.COMPLETED);

    public BoardView() {
        HBox columns = new HBox(16);
        columns.setPadding(new Insets(20));
        columns.setAlignment(Pos.TOP_LEFT);

        for (Tag tag : DEFAULT_TAGS) {
            columns.getChildren().add(BuildColumn(tag));
        }

        setContent(columns);
        setFitToHeight(true);

        //Scroll only if the content doesn't fit
        setHbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setVbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setStyle("-fx-background: #f4f4f6; -fx-background-color: #f4f4f6;");
    }

    /** Builds one tag column with its header and an empty card area. */
    private VBox BuildColumn(Tag tag) {
        Label title = new Label(tag.getKeyword());
        title.setStyle(
                "-fx-text-fill: " + tag.getColour() + ";"
                        + "-fx-font-family: Arial;"
                        + "-fx-font-size: 15px;"
                        + "-fx-font-weight: bold;");

        //Shows number of lines with that tag.
        Label count = new Label("0");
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

        return column;
    }
}
