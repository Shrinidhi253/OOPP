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

/** Right sidebar that shows the open note's tagged lines grouped by tag. */
public class TagRowsView extends VBox implements NoteListener {
    /** Holds the title and the tag rows. */
    VBox tagOverview;

    private final NoteLinesLoader loader = new LoaderForActiveNote();

    /** Creates the tag overview and fills it from the open note. */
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

        addTitle();

        getChildren().addAll(tagOverview);
        updateTagLines();
    }
    
    /** Adds the title and the Manage Tags button. */
    private void addTitle() {
        Label title = new Label("Tag Overview");
        title.setFont(Font.font("Arial", 17));

        Button manageTagsButton = new Button("Manage Tags");

        manageTagsButton.setMaxWidth(Double.MAX_VALUE);

        manageTagsButton.setOnAction(event -> {
            ManageTagsView manageTags = new ManageTagsView();
            manageTags.show();
        });

        tagOverview.getChildren().addAll(
            title,
            manageTagsButton
        );
    }

    /** Clears the list back to just the title and Manage Tags button. */
    private void clearChildren() {
        tagOverview.getChildren().clear();
        addTitle(); // add back the title
    }

    /** Builds the card for one tagged line. */
    private VBox buildTagLine(final String line) {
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

    /** Reloads the open note's lines and puts them under each tag. */
    private void updateTagLines() {
        List<NoteLine> lines = loader.load();
        clearChildren();

        for (Tag tag : TagRegistry.getAllTags()) {
            Text label = new Text(tag.getKeyword());
            label.setStyle(
                "-fx-font-weight: bold;"
                    + "-fx-fill:" + tag.getColour() + ";"
            );
            tagOverview.getChildren().addAll(label);

            lines.forEach(line -> {
                if (line.hasTag(tag)) {
                    tagOverview.getChildren().addAll(buildTagLine(line.textFor(tag)));
                }
            });
        }
    }

    /** Refreshes the tag rows when the model changes. */
    @Override
    public void onModelChanged() {
        TextModel model = TextModel.getModel();

        if (!model.hasOpenNote()) {
            clearChildren();
            return;
        }

        updateTagLines();
    }
}
