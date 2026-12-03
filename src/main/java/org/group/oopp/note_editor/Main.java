/* (C)2026 */
package org.group.oopp.note_editor;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.group.oopp.note_editor.controller.ButtonController;
import org.group.oopp.note_editor.controller.TextAreaController;
import org.group.oopp.note_editor.model.Model;
import org.group.oopp.note_editor.persistence.FileService;
import org.group.oopp.note_editor.view.EditorView;
import org.group.oopp.note_editor.view.RightPanelView;
import org.group.oopp.note_editor.view.SidebarView;
import org.group.oopp.note_editor.view.TagStyle;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        Model model = new Model();
        TagStyle tagStyle = new TagStyle();

        EditorView editor = new EditorView();
        TextAreaController controller =
                new TextAreaController(model, tagStyle, editor.getTextArea());
        FileService fileService = new FileService();
        ButtonController buttonController = new ButtonController(model, fileService);

        // Connect the existing buttons to the file actions.
        editor.onSave(() -> {
            buttonController
                    .handleSave(primaryStage)
                    .ifPresent(path -> {
                        editor.setFileName(path.getFileName().toString());
                    });
        });

        editor.onOpen(() -> {
            buttonController
                    .handleOpen(primaryStage)
                    .ifPresent(path -> {
                        editor.setFileName(path.getFileName().toString());
                    });
        });

        // HUVUDLAYOUT - TRE FÄLT
        BorderPane root = new BorderPane();

        root.setLeft(new SidebarView());
        root.setCenter(editor);
        root.setRight(new RightPanelView());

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
