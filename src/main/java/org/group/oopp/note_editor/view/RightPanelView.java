/* (C)2026 */
package org.group.oopp.note_editor.view;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class RightPanelView extends VBox {

    public RightPanelView() {
        super(15);

        // HÖGER PANEL
        setPadding(new Insets(20));
        setPrefWidth(270);
        setStyle("-fx-background-color: #F8F9FB;");

        VBox tagOverview = new VBox(12);
        tagOverview.setPadding(new Insets(15));
        tagOverview.setStyle("-fx-background-color: white;");

        Label tagTitle = new Label("Tag overview");
        tagTitle.setFont(Font.font("Arial", 17));

        tagOverview
                .getChildren()
                .addAll(
                        tagTitle,
                        new Label("DECISION"),
                        new Label("TODO"),
                        new Label("DEADLINE"),
                        new Label("DUE"),
                        new Label("COMPLETED"));

        VBox extraPanel = new VBox(10);
        extraPanel.setPadding(new Insets(15));
        extraPanel.setStyle("-fx-background-color: white;");

        Label extraTitle = new Label("Additional panel");
        extraTitle.setFont(Font.font("Arial", 17));

        extraPanel.getChildren().addAll(extraTitle, new Label("Future functionality"));

        getChildren().addAll(tagOverview, extraPanel);
    }
}
