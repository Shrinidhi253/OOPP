

package org.group.oopp.note_editor.view;

import java.io.IOException;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.tag.TagRegistry;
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
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Dialog for viewing, adding, and deleting tags. Changes are saved to tags.csv. */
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

    /** Creates the Manage Tags dialog. */
    public ManageTagsView() {
        this.model = null;
    }

    /** Opens the dialog and waits until the user closes it. */
    public void show() {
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
        refreshList();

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
        buildColourPicker(colourPicker);

        Button addButton = new Button("Add Tag");
        addButton.setMaxWidth(Double.MAX_VALUE);

        addButton.setOnAction(event -> {
            String keyword = tagInput.getText().trim();

            try {
                TagRegistry.createCustomTag(keyword, selectedColour);
                new TagFileService().saveTags();

                tagInput.clear();
                refreshList();
                updateModel();
            }
            catch (IllegalArgumentException exception) {
                showError(exception.getMessage());
            }
            catch (IOException exception) {
                showError("Could not save tags: " + exception.getMessage());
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

    /** Draws the colour choices and highlights the selected one. */
    private void buildColourPicker(HBox colourPicker) {
        colourPicker.getChildren().clear();

        for (String colour : colours) {
            Circle circle = new Circle(13);
            circle.setFill(Color.web(colour));
            circle.setStroke(colour.equals(selectedColour) ? Color.BLACK : Color.TRANSPARENT);
            circle.setStrokeWidth(3);

            circle.setOnMouseClicked(event -> {
                selectedColour = colour;
                buildColourPicker(colourPicker);
            });

            colourPicker.getChildren().add(circle);
        }
    }

    /** Rebuilds the list of tags and their Delete buttons. */
    private void refreshList() {
        tagList.getChildren().clear();

        for (Tag tag : TagRegistry.getAllTags()) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(5));

            Circle colourCircle = new Circle(9);
            colourCircle.setFill(Color.web(tag.getColour()));

            Label tagName = new Label(tag.getKeyword());

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            row.getChildren().addAll(colourCircle, tagName, spacer);

            //Only show the delete button if it is NOT the default DEADLINE tag.
            if (!tag.equals(TagRegistry.DEADLINE)) {
                Button deleteButton = new Button("Delete");
                deleteButton.setStyle(
                    "-fx-background-color: #F5CCCC;" +
                        "-fx-text-fill: #8B0000;"
                );

                deleteButton.setOnAction(event -> deleteTag(tag));

                row.getChildren().add(deleteButton);
            }

            tagList.getChildren().add(row);
        }
    }

    /** Removes a tag, saves the change, and refreshes the list. */
    private void deleteTag(Tag tag) {
        TagRegistry.removeTag(tag);

        // Update tags.csv with the deletion
        try {
            new TagFileService().saveTags();
        }
        catch (IOException exception) {
            showError("Could not save tags: " + exception.getMessage());
        }

        refreshList();
        updateModel();
    }

    /** Refreshes the open note if the dialog has a model attached. */
    private void updateModel() {
        if (model != null) {
            model.setText(model.getText());
        }
    }

    /** Shows an error alert with the given message. */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Tag Error");
        alert.setHeaderText("Could not update tags");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
