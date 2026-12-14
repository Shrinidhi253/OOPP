
package org.group.oopp.note_editor;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import org.group.oopp.note_editor.controller.TextAreaController;
import org.group.oopp.note_editor.controller.ButtonController;
import org.group.oopp.note_editor.view.EditorView;
import org.group.oopp.note_editor.view.RightPanelView;
import org.group.oopp.note_editor.view.SidebarView;
import org.group.oopp.note_editor.view.TagStyle;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.controller.KeyboardController;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        TagStyle tagStyle = new TagStyle();

        ButtonController buttonController = new ButtonController();


        
        Button saveButton = buttonController.BuildSaveButton(primaryStage);
        Button openButton = buttonController.BuildOpenButton(primaryStage);
        Button newNoteButton = buttonController.BuildNewNoteButton(primaryStage);

        EditorView editor = new EditorView(saveButton, openButton);



        new KeyboardController(editor.getTextArea(), saveButton);



        // TODO(TeYo): this is kinda ugly, gotta change at some point
        TextModel model = TextModel.GetModel();
        model.OpenNote(model.BuildNote("temp.txt", ""));
        TextAreaController controller = new TextAreaController(tagStyle, editor.getTextArea());

        // HUVUDLAYOUT - TRE FÄLT
        BorderPane root = new BorderPane();

        SidebarView sideBar = new SidebarView(newNoteButton);


        root.setLeft(sideBar);
        root.setCenter(editor);
    
        RightPanelView rightPanel = new RightPanelView();
        model.AddTempListener(rightPanel);
        root.setRight(rightPanel);

        //The side panels are only part of the notes view, not the board view.
        var notesViewActive = editor.getNotesButton().selectedProperty();
        sideBar.visibleProperty().bind(notesViewActive);
        sideBar.managedProperty().bind(notesViewActive);
        rightPanel.visibleProperty().bind(notesViewActive);
        rightPanel.managedProperty().bind(notesViewActive);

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
