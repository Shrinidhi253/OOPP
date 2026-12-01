package org.group.oopp.note_editor;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.group.oopp.note_editor.controller.TextAreaController;
import org.group.oopp.note_editor.model.Model;
import org.group.oopp.note_editor.view.TagStyle;

import java.util.Objects;

public class Main extends Application {
  public static void main(String[] args) {
    launch(args);
  }
  @Override
  public void start(Stage primaryStage) throws Exception {
    Model model = new Model();
    TextAreaController controller = new TextAreaController(model, new TagStyle());

    FXMLLoader textAreaLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/org/group/oopp/note_editor/view/TextArea.fxml")));
    textAreaLoader.setController(controller);       // set BEFORE load()
    Parent index = textAreaLoader.load();

    primaryStage.setTitle("Writing Assistant Index");
    primaryStage.setResizable(false);
    primaryStage.setScene(new Scene(index));
    primaryStage.show();
  }
}

