package org.group.oopp.note_editor.view;

import java.util.List;
import javafx.scene.control.ListView;
import javafx.scene.control.Button;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

public class GroupTagView
{
    private ListView<String> view;
    private ObservableList<String> contents;

    public GroupTagView()
    {
        contents = FXCollections.observableArrayList("first", "second", "third");
        view = new ListView<String>(contents);
    }

    public Scene Test()
    {
        StringBuilder styleBuilder = new StringBuilder();
        String styles[] = {
            "-fx-border-color: black;\n",
            "-fx-border-insets: 5;\n",
            "-fx-border-width: 3;\n",
            "-fx-spacing: 10;\n"
        };
        String style;
        for (String str : styles)
        {
            styleBuilder.append(str);
        }
        style = styleBuilder.toString();


        Button first = new Button("first");
        first.setMaxWidth(Double.MAX_VALUE);
        first.setAlignment(Pos.CENTER_LEFT);
        Button second = new Button("second");
        second.setMaxWidth(Double.MAX_VALUE);

        VBox vBox = new VBox(first, second);
        vBox.setStyle(style);
        vBox.setPadding(new Insets(10, 10, 10, 10));
        vBox.setAlignment(Pos.TOP_CENTER);
        Scene scene = new Scene(vBox);
        return scene;
    }
}

