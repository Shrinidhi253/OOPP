package org.group.oopp.note_editor;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class Main extends Application {
  private static final String indexFXMLFileName="/org/group/oopp/note_editor/view/TextArea.fxml";
  public static void main(String[] args) {
    launch(args);
  }
  @Override
  public void start(Stage primaryStage) throws Exception {
    Parent index= FXMLLoader.load(
            Objects.requireNonNull(getClass().getResource("/org/group/oopp/note_editor/view/TextArea.fxml"))
    );
    primaryStage.setTitle("Writing Assitant Index");
    primaryStage.setResizable(false);
    primaryStage.setScene(new Scene(index));
    primaryStage.show();
  }
}

