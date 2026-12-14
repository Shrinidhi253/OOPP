
/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.ArrayList;
import java.util.Optional;

import org.group.oopp.note_editor.model.Tag;
import org.group.oopp.note_editor.model.TempListener;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.segment.SpaceSegment;
import org.group.oopp.note_editor.model.segment.TextSegment;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class RightPanelView extends VBox implements TempListener {

    VBox tagOverview;

    public RightPanelView() {
        super(15);

        setPadding(new Insets(20));
        setPrefWidth(270);
        setStyle("-fx-background-color: #F8F9FB;");

        tagOverview = new VBox(12);
        tagOverview.setPadding(new Insets(15));
        tagOverview.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );

        AddTitle();

        getChildren().addAll(tagOverview);

        UpdateTagLines();
    }

    
    private void AddTitle() {

        Label title = new Label("Tag Overview");
        title.setFont(Font.font("Arial", 17));

        Button manageTagsButton = new Button("Manage Tags");

        manageTagsButton.setMaxWidth(Double.MAX_VALUE);

        manageTagsButton.setOnAction(event -> {
            ManageTagsView manageTags = new ManageTagsView();
            manageTags.Show();
        });

        tagOverview.getChildren().addAll(
            title,
            manageTagsButton
        );
    }


    /**
     * Opens a dialog where the user can create a custom tag.
     */
    private void CreateCustomTag() {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Create Custom Tag");
        dialog.setHeaderText("Create your own tag");
        dialog.setContentText("Enter tag name:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) {
            return;
        }

        String keyword = result.get().strip();

        // Check that the name is not empty
        if (keyword.isEmpty()) {
            ShowTagError("Tag name cannot be empty.");
            return;
        }

        // Check that the name only contains letters
        if (!keyword.matches("\\p{L}+")) {
            ShowTagError(
                    "Tag names can only contain letters and cannot contain spaces."
            );
            return;
        }

        // Check whether the tag already exists
        if (Tag.of(keyword).isPresent()) {
            ShowTagError("This tag already exists.");
            return;
        }

        // Create the custom tag with the default pink colour
        Tag.createCustomTag(keyword, Tag.CUSTOM_TAG_COLOUR);

        // Reparse the current note so the new tag is recognised immediately
        TextModel model = TextModel.GetModel();

        if (model.HasOpenNote()) {
            model.SetText(model.GetText());
        }
    }

    /**
     * Shows an error when the user enters an invalid tag.
     */
    private void ShowTagError(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Invalid Tag");
        alert.setHeaderText("Could not create custom tag");
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void ClearChildren() {
        tagOverview.getChildren().clear();
        AddTitle();
    }

    private VBox BuildTagLine(final String line) {

        Label text = new Label(line);
        text.setFont(Font.font("Arial", 15));
        text.setWrapText(true);

        VBox box = new VBox(12);
        box.getChildren().addAll(text);

        box.setStyle(
                "-fx-background-color: #F8F9FB;" +
                "-fx-background-radius: 5;"
        );

        return box;
    }

    private String LineSegmentsToString(
            Tag tag,
            ArrayList<TextSegment> line) {

        StringBuilder mainSb = new StringBuilder();
        StringBuilder dateSb = new StringBuilder();

        StringBuilder sb = mainSb;

        for (TextSegment segment : line) {

            if (segment.getTag().isPresent()) {

                Tag segTag = segment.getTag().get();

                sb = (segTag == Tag.DUE || segTag == Tag.DEADLINE)
                        ? dateSb
                        : mainSb;

            } else {
                sb.append(segment.getText());
            }
        }

        return (tag == Tag.DUE || tag == Tag.DEADLINE)
                ? dateSb.toString()
                : mainSb.toString();
    }

    private boolean LineHasTag(
            Tag tag,
            ArrayList<TextSegment> line) {

        boolean result = false;

        for (TextSegment seg : line) {

            Optional<Tag> maybeTag = seg.getTag();

            if (maybeTag.isEmpty()) {
                continue;
            }

            result = result || maybeTag.get().equals(tag);
        }

        return result;
    }

    private void UpdateTagLines() {

        TextModel model = TextModel.GetModel();

        ArrayList<ArrayList<TextSegment>> lines = new ArrayList<>();
        ArrayList<TextSegment> lineBuilder = new ArrayList<>();

        ClearChildren();

        for (TextSegment segment : model.GetTextSegmentIterable()) {

            if (!(segment instanceof SpaceSegment)) {
                lineBuilder.add(segment);
                continue;
            }

            String str = segment.getText();

            if (str.contains("\n")) {

                lines.add(lineBuilder);
                lineBuilder = new ArrayList<>();

            } else {
                lineBuilder.add(segment);
            }
        }

        if (!lineBuilder.isEmpty()) {
            lines.add(lineBuilder);
        }

        // Display all registered tags, including custom tags
        for (Tag tag : Tag.all()) {

            Text label = new Text(tag.getKeyword());

            label.setStyle(
                    "-fx-font-weight: bold;" +
                    "-fx-fill:" + tag.getColour() + ";"
            );

            tagOverview.getChildren().add(label);

            lines.forEach(line -> {

                if (LineHasTag(tag, line)) {

                    tagOverview.getChildren().add(
                            BuildTagLine(LineSegmentsToString(tag, line))
                    );
                }
            });
        }
    }

    @Override
    public void OnModelChanged() {

        TextModel model = TextModel.GetModel();

        if (!model.HasOpenNote()) {
            ClearChildren();
            return;
        }

        UpdateTagLines();
    }
}
