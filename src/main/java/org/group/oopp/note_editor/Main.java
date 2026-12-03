
package org.group.oopp.note_editor;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.fxmisc.richtext.InlineCssTextArea;
import org.group.oopp.note_editor.controller.TextAreaController;
import org.group.oopp.note_editor.model.Model;
import org.group.oopp.note_editor.view.TagStyle;
import org.fxmisc.flowless.VirtualizedScrollPane;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        // VÄNSTER PANEL
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: #F3F4F8;");

        Label appName = new Label("SKIP");
        appName.setFont(Font.font("Arial", 22));

        Button newNote = new Button("+ New note");
        newNote.setMaxWidth(Double.MAX_VALUE);

        TextField searchField = new TextField();
        searchField.setPromptText("Search notes...");

        Label projectsTitle = new Label("PROJECTS");

        Button project1 = new Button("📁 OOP Project");
        Button meeting = new Button("Spring kickoff meeting");
        Button planning = new Button("Project planning");
        Button research = new Button("User research");

        Label recentTitle = new Label("RECENT NOTES");

        Button weekly = new Button("Weekly catch-up");
        Button workshop = new Button("Design workshop");
        Button course = new Button("Course meeting");

        sidebar.getChildren().addAll(
            appName,
            newNote,
            searchField,
            projectsTitle,
            project1,
            meeting,
            planning,
            research,
            recentTitle,
            weekly,
            workshop,
            course
        );

        // MITTENPANEL - TEXTEDITOR
        VBox editor = new VBox(10);
        editor.setPadding(new Insets(20));
        editor.setStyle("-fx-background-color: white;");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Label fileName = new Label("Spring kickoff meeting.txt");
        fileName.setFont(Font.font("Arial", 14));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button openButton = new Button("Open");
        Button saveButton = new Button("Save");

        toolbar.getChildren().addAll(
            fileName, spacer, openButton, saveButton
        );

        // DEN SKRIVBARA TEXTRUTAN
        InlineCssTextArea textArea = new InlineCssTextArea();
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: Arial; -fx-font-size: 16px;");

        Model model = new Model();
        TextAreaController controller = new TextAreaController(model, new TagStyle(), textArea);

        VirtualizedScrollPane<InlineCssTextArea> scrollPane = new VirtualizedScrollPane<>(textArea);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        editor.getChildren().addAll(toolbar, scrollPane);

        // HÖGER PANEL
        VBox rightPanel = new VBox(15);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setPrefWidth(270);
        rightPanel.setStyle("-fx-background-color: #F8F9FB;");

        VBox tagOverview = new VBox(12);
        tagOverview.setPadding(new Insets(15));
        tagOverview.setStyle("-fx-background-color: white;");

        Label tagTitle = new Label("Tag overview");
        tagTitle.setFont(Font.font("Arial", 17));

        tagOverview.getChildren().addAll(
            tagTitle,
            new Label("DECISION"),
            new Label("TODO"),
            new Label("DEADLINE"),
            new Label("DUE"),
            new Label("COMPLETED")
        );

        VBox extraPanel = new VBox(10);
        extraPanel.setPadding(new Insets(15));
        extraPanel.setStyle("-fx-background-color: white;");

        Label extraTitle = new Label("Additional panel");
        extraTitle.setFont(Font.font("Arial", 17));

        extraPanel.getChildren().addAll(
            extraTitle,
            new Label("Future functionality")
        );

        rightPanel.getChildren().addAll(tagOverview, extraPanel);

        // HUVUDLAYOUT - TRE FÄLT
        BorderPane root = new BorderPane();

        root.setLeft(sidebar);
        root.setCenter(editor);
        root.setRight(rightPanel);

        // FÖNSTER
        Scene scene = new Scene(root, 1200, 750);

        primaryStage.setTitle("SKIP - Text Editor");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
