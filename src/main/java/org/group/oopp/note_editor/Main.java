/* (C)2026 */
package org.group.oopp.note_editor;

import java.io.IOException;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.group.oopp.note_editor.controller.ButtonController;
import org.group.oopp.note_editor.controller.KeyboardController;
import org.group.oopp.note_editor.controller.TextAreaController;
import org.group.oopp.note_editor.model.TextModel;
import org.group.oopp.note_editor.persistence.TagFileService;
import org.group.oopp.note_editor.view.EditorView;
import org.group.oopp.note_editor.view.HelpView;
import org.group.oopp.note_editor.view.TagRowsView;
import org.group.oopp.note_editor.view.SidebarView;
import org.group.oopp.note_editor.view.TagStyle;
import org.group.oopp.note_editor.view.ToolbarButtons;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        TagFileService tagFiles = new TagFileService();
        tagFiles.createTagsFile();
        tagFiles.loadTags();

        TagStyle tagStyle = new TagStyle();

        ButtonController buttonController = new ButtonController();

        Button saveButton = ToolbarButtons.BuildSaveButton(() -> buttonController.HandleSave(primaryStage));
        Button openButton = ToolbarButtons.BuildOpenButton(() -> buttonController.HandleOpen(primaryStage));
        Button newNoteButton = ToolbarButtons.BuildNewNoteButton(() -> buttonController.OnNewNote(primaryStage));

        EditorView editor = new EditorView(saveButton);

        new KeyboardController(editor.getTextArea(), saveButton);

        TextAreaController controller = new TextAreaController(tagStyle, editor.getTextArea());

        // HUVUDLAYOUT - TRE FÄLT
        BorderPane root = new BorderPane();

        buttonController.LoadSavedNotes(primaryStage);
        Button openFolderButton = ToolbarButtons.BuildOpenFolderButton(() -> buttonController.HandleOpenFolder(primaryStage));

        SidebarView sideBar = new SidebarView(
                                    buttonController::OpenNote,
                                    newNoteButton,
                                    openButton,
                                    openFolderButton,
                                    buttonController.GetActiveNotesDirectory()
                                );
        buttonController.NewNote();

        root.setLeft(sideBar);
        root.setCenter(editor);

        TagRowsView rightPanel = new TagRowsView();
        TextModel.GetModel().AddNoteListener(rightPanel);
        root.setRight(rightPanel);

        // The side panels are only part getTagOf the notes view, not the board view.
        var notesViewActive = editor.getNotesButton().selectedProperty();
        sideBar.visibleProperty().bind(notesViewActive);
        sideBar.managedProperty().bind(notesViewActive);
        rightPanel.visibleProperty().bind(notesViewActive);
        rightPanel.managedProperty().bind(notesViewActive);

        // FÖNSTER
        Button helpButton = HelpView.BuildHelpButton();
        StackPane windowContent = new StackPane(root, helpButton);
        StackPane.setAlignment(helpButton, Pos.TOP_RIGHT);
        StackPane.setMargin(helpButton, new Insets(20, 20, 0, 0));

        Scene scene = new Scene(windowContent, 1200, 750);

        primaryStage.setTitle("Meetly - Text Editor");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
