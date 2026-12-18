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

/** Starts Meetly and wires the model, views, and controllers together. */
public class Main extends Application {

    /** Builds the main window and shows it. */
    @Override
    public void start(Stage primaryStage) throws IOException {
        TagFileService tagFiles = new TagFileService();
        tagFiles.createTagsFile();
        tagFiles.loadTags();

        TagStyle tagStyle = new TagStyle();

        ButtonController buttonController = new ButtonController();

        Button saveButton = ToolbarButtons.buildSaveButton(() -> buttonController.handleSave(primaryStage));
        Button openButton = ToolbarButtons.buildOpenButton(() -> buttonController.handleOpen(primaryStage));
        Button newNoteButton = ToolbarButtons.buildNewNoteButton(() -> buttonController.onNewNote(primaryStage));

        EditorView editor = new EditorView(saveButton);

        new KeyboardController(editor.getTextArea(), saveButton);

        TextAreaController controller = new TextAreaController(tagStyle, editor.getTextArea());

        // HUVUDLAYOUT - TRE FÄLT
        BorderPane root = new BorderPane();

        buttonController.loadSavedNotes(primaryStage);
        Button openFolderButton = ToolbarButtons.buildOpenFolderButton(() -> buttonController.handleOpenFolder(primaryStage));

        SidebarView sideBar = new SidebarView(
                                    buttonController::openNote,
                                    newNoteButton,
                                    openButton,
                                    openFolderButton,
                                    buttonController.getActiveNotesDirectory()
                                );
        buttonController.newNote();

        root.setLeft(sideBar);
        root.setCenter(editor);

        TagRowsView rightPanel = new TagRowsView();
        TextModel.getModel().addNoteListener(rightPanel);
        root.setRight(rightPanel);

        // SIDOPANELER - VÄNSTER (anteckningar), HÖGER (taggar)
        // The side panels are only part of the notes view, not the board view.
        var notesViewActive = editor.getNotesButton().selectedProperty();
        sideBar.visibleProperty().bind(notesViewActive);
        sideBar.managedProperty().bind(notesViewActive);
        rightPanel.visibleProperty().bind(notesViewActive);
        rightPanel.managedProperty().bind(notesViewActive);

        // FÖNSTER
        Button helpButton = HelpView.buildHelpButton();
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

    /** Launches the JavaFX application. */
    public static void main(String[] args) {
        launch(args);
    }
}
