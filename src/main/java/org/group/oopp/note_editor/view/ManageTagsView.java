

package org.group.oopp.note_editor.view;

import java.io.IOException;
import org.group.oopp.note_editor.model.Tag;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.persistence.TagFileService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ManageTagsView {

    private final TextModel model;

    private Stage stage;
    private VBox tagList;
    private String selectedColour = "#E78AB5";

    private final String[] colours = {
        "#E74C3C", // Red
        "#3498DB", // Blue
        "#2ECC71", // Green
        "#F1C40F", // Yellow
        "#9B59B6", // Purple
        "#E67E22", // Orange
        "#1ABC9C", // Turquoise
        "#E78AB5", // Pink
        "#34495E", // Dark blue
        "#A3E4D7"  // Mint green
    };

    public ManageTagsView() {
        this.model = null;
    }

    public ManageTagsView(TextModel model) {
        this.model = model;
    }

    public void Show() {
        stage = new Stage();
        stage.setTitle("Manage Tags");
        stage.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(12);
        root.setPadding(new Insets(15));
        root.setPrefSize(380, 520);

        Label title = new Label("Tag Overview");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tag list
        tagList = new VBox(10);
        RefreshList();

        ScrollPane scrollPane = new ScrollPane(tagList);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Add tag section
        Label addLabel = new Label("Add Custom Tag");
        addLabel.setStyle("-fx-font-weight: bold;");

        TextField tagInput = new TextField();
        tagInput.setPromptText("Enter tag name");

        Label colourLabel = new Label("Choose colour:");

        HBox colourPicker = new HBox(10);
        colourPicker.setAlignment(Pos.CENTER_LEFT);
        BuildColourPicker(colourPicker);

        Button addButton = new Button("Add Tag");
        addButton.setMaxWidth(Double.MAX_VALUE);

        addButton.setOnAction(event -> {
            String keyword = tagInput.getText().trim();

            try {
                Tag.createCustomTag(keyword, selectedColour);
                new TagFileService().saveTags();
                tagInput.clear();
                RefreshList();
                UpdateModel();
            } catch (IllegalArgumentException exception) {
                ShowError(exception.getMessage());
            } catch (IOException exception) {
                ShowError("Could not save tags: " + exception.getMessage());
            }
        });

        root.getChildren().addAll(
            title,
            scrollPane,
            new Label(""),
            addLabel,
            tagInput,
            colourLabel,
            colourPicker,
            addButton
        );

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.showAndWait();
    }

    private void BuildColourPicker(HBox colourPicker) {
        colourPicker.getChildren().clear();

        for (String colour : colours) {
            Circle circle = new Circle(13);
            circle.setFill(Color.web(colour));
            circle.setStroke(
                colour.equals(selectedColour) ? Color.BLACK : Color.TRANSPARENT
            );
            circle.setStrokeWidth(3);

            circle.setOnMouseClicked(event -> {
                selectedColour = colour;
                BuildColourPicker(colourPicker);
            });

            colourPicker.getChildren().add(circle);
        }
    }

    private void RefreshList() {
        tagList.getChildren().clear();

        for (Tag tag : Tag.all()) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(5));

            Circle colourCircle = new Circle(9);
            colourCircle.setFill(Color.web(tag.getColour()));

            Label tagName = new Label(tag.getKeyword());

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            row.getChildren().addAll(colourCircle, tagName, spacer);

            // Only custom tags can be deleted
            if (!tag.isDefaultTag()) {
                Button deleteButton = new Button("Delete");
                deleteButton.setStyle(
                    "-fx-background-color: #F5CCCC;" +
                    "-fx-text-fill: #8B0000;"
                );

                deleteButton.setOnAction(event -> DeleteTag(tag));

                row.getChildren().add(deleteButton);
            }

            tagList.getChildren().add(row);
        }
    }

    private void DeleteTag(Tag tag) {
        Tag.removeTag(tag);

        //Update tags.csv with the deletion
        try {
            new TagFileService().saveTags();
        } catch (IOException exception) {
            ShowError("Could not save tags: " + exception.getMessage());
        }

        RefreshList();
        UpdateModel();
    }

    private void UpdateModel() {
        if (model != null) {
            model.SetText(model.GetText());
        }
    }

    private void ShowError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Tag Error");
        alert.setHeaderText("Could not update tags");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
