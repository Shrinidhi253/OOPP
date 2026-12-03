/* (C)2026 */
package org.group.oopp.note_editor.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class SidebarView extends VBox {

    public SidebarView() {
        super(20);

        // VÄNSTER PANEL
        setPadding(new Insets(20));
        setPrefWidth(200);
        setStyle("-fx-background-color: #F3F4F8;");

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

        getChildren()
                .addAll(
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
                        course);
    }
}
