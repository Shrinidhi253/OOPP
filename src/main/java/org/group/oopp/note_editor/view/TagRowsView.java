/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.NoteLine;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.tag.TagRegistry;
import org.group.oopp.note_editor.model.NoteListener;
import org.group.oopp.note_editor.model.loading.LoaderForActiveNote;
import org.group.oopp.note_editor.model.loading.NoteLinesLoader;

public class TagRowsView extends VBox implements NoteListener {
    VBox tagOverview;

    private final NoteLinesLoader loader = new LoaderForActiveNote();

    public TagRowsView() {
        super(15);

        // HÖGER PANEL
        setPadding(new Insets(20));
        setPrefWidth(270);
        setStyle("-fx-background-color: #F8F9FB;");

        tagOverview = new VBox(12);
        tagOverview.setPadding(new Insets(15));
        tagOverview.setStyle(
            "-fx-background-color: white;"
                + "-fx-background-radius: 10;"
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
            "-fx-background-color: #F8F9FB;"
                + "-fx-background-radius: 5;"
        );

        return box;
    }

    private void UpdateTagLines() {
        List<NoteLine> lines = loader.Load();
        ClearChildren();

        for (Tag tag : TagRegistry.getAllTags()) {
            Text label = new Text(tag.getKeyword());
            label.setStyle(
                "-fx-font-weight: bold;"
                    + "-fx-fill:" + tag.getColour() + ";"
            );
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
