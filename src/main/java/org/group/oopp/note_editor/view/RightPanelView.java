/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.model.segment.SpaceSegment;
import org.group.oopp.note_editor.model.segment.DateSegment;
import org.group.oopp.note_editor.model.Tag;
import org.group.oopp.note_editor.model.TempListener;

public class RightPanelView extends VBox implements TempListener {
    VBox tagOverview;

    public RightPanelView() {
        super(15);

        // HÖGER PANEL
        setPadding(new Insets(20));
        setPrefWidth(270);
        setStyle("-fx-background-color: #F8F9FB;");

        tagOverview = new VBox(12);
        tagOverview.setPadding(new Insets(15));
        tagOverview.setStyle("-fx-background-color: white;" +
                             "-fx-background-radius: 10;");
        AddTitle();

        getChildren().addAll(tagOverview);
        UpdateTagLines();
    }
    
    private void AddTitle() {
        Label title = new Label("Tag Overview");
        title.setFont(Font.font("Arial", 17));
        tagOverview.getChildren().addAll(title);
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
        //box.setPadding(new Insets(15));
        box.getChildren().addAll(text);
        box.setStyle("-fx-background-color: #F8F9FB;" +
                     "-fx-background-radius: 5;");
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

    private boolean LineHasTag(Tag tag, ArrayList<TextSegment> line) {
        boolean result = false;
        for (TextSegment seg : line) {
            Optional<Tag> maybeTag = seg.getTag();
            if (!maybeTag.isPresent()) {
                continue;
            }
            result = result || (maybeTag.get() == tag);
        }
        return result;
    } 

    private void UpdateTagLines() {
        TextModel model = TextModel.GetModel();
        ArrayList<ArrayList<TextSegment>> lines = new ArrayList<ArrayList<TextSegment>>();
        ArrayList<TextSegment> lineBuilder = new ArrayList<TextSegment>();
        ClearChildren();
        for (TextSegment segment : model.GetTextSegmentIterable()) {
            if (!(segment instanceof SpaceSegment)) {
                lineBuilder.add(segment);
                continue;
            }
            String str = segment.getText();
            if (str.contains("\n")) {
                lines.add(lineBuilder);
                lineBuilder = new ArrayList<TextSegment>();
            } else {
                lineBuilder.add(segment);
            }
        }
        if (!lineBuilder.isEmpty()) {
            lines.add(lineBuilder);
        }
        for (Tag tag : Tag.all()) {
            Text label = new Text(tag.getKeyword());
            label.setStyle("-fx-font-weight: bold;" + 
                           "-fx-fill:" + tag.getColour() + ";");
            tagOverview.getChildren().addAll(label);
            lines.forEach(line -> {
                if (LineHasTag(tag, line)) {
                    tagOverview.getChildren().addAll(BuildTagLine(LineSegmentsToString(tag, line)));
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
