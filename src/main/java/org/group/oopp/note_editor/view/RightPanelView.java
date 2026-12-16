/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.List;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.model.segment.SpaceSegment;
import org.group.oopp.note_editor.model.segment.DateSegment;
import org.group.oopp.note_editor.model.NoteLine;
import org.group.oopp.note_editor.model.Tag;
import org.group.oopp.note_editor.model.TempListener;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.loading.LoaderForSingleNote;
import org.group.oopp.note_editor.model.loading.NoteLinesLoader;

public class RightPanelView extends VBox implements TempListener {
    VBox tagOverview;

    private final NoteLinesLoader loader = new LoaderForSingleNote();

    public RightPanelView() {
        super(15);

        // HÖGER PANEL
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
        AddTitle(); // add back the title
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

    private String LineSegmentsToString(Tag tag, ArrayList<TextSegment> line) {
        StringBuilder mainSb = new StringBuilder();
        StringBuilder dateSb = new StringBuilder();
        for (TextSegment segment : line) {
            if (segment.getTag().isPresent()) {
                continue;
            }
            if (segment instanceof DateSegment) {
                dateSb.append(segment.getText());
            } else {
                mainSb.append(segment.getText());
            }
        }
        dateSb.insert(0, "\"" + mainSb.toString() + "\": ");
        return (tag == Tag.DEADLINE) ? dateSb.toString() : mainSb.toString();
    }        

    private void UpdateTagLines() {
        List<NoteLine> lines = loader.Load();
        ClearChildren();
        for (Tag tag : Tag.all()) {
            Text label = new Text(tag.getKeyword());
            label.setStyle("-fx-font-weight: bold;" + 
                           "-fx-fill:" + tag.getColour() + ";");
            tagOverview.getChildren().addAll(label);
            lines.forEach(line -> {
                if (line.HasTag(tag)) {
                    tagOverview.getChildren().addAll(BuildTagLine(line.TextFor(tag)));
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
