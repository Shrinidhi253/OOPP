/* (C)2026 */
package org.group.oopp.note_editor.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Priority;

import java.util.HashMap;
import java.util.Map;

import org.group.oopp.note_editor.model.Tag;
import org.group.oopp.note_editor.model.TempListener;
import org.group.oopp.note_editor.model.TextModel;

// TODO(TeYo): add updates for when a single note changes its tags, something like an OnNoteTagsChanged(Note note) or something

public class SidebarView extends VBox implements TempListener {
    private TreeItem<String> root;
    private TreeItem<String> all;
    private HashMap<Tag, TreeItem<String>> tagToTagView;

    public SidebarView(Button newNote) {
        super(20);

        tagToTagView = new HashMap<Tag, TreeItem<String>>();

        // VÄNSTER PANEL
        setPadding(new Insets(20));
        setPrefWidth(200);
        setStyle("-fx-background-color: #F3F4F8;");

        Label appName = new Label("SKIP");
        appName.setFont(Font.font("Arial", 22));

        //Button newNote = new Button("+ New note");
        //newNote.setMaxWidth(Double.MAX_VALUE);

        TextField searchField = new TextField();
        searchField.setPromptText("Search notes...");
        
        this.root = new TreeItem<String>("Notes");
        TreeView<String> treeView = new TreeView<String>(root);
        setVgrow(treeView, Priority.ALWAYS);
        this.all = new TreeItem<String>("ALL");
        root.getChildren().addAll(all);
        for (Tag tag : Tag.values()) {
            if (!tag.getStringRepr().isPresent()) {
                continue;
            }
            TreeItem<String> tagView = new TreeItem<String>(tag.getStringRepr().get());
            root.getChildren().addAll(tagView);
            tagToTagView.put(tag, tagView);
        }
        
        /*
        Label projectsTitle = new Label("PROJECTS");

        Button project1 = new Button("📁 OOP Project");
        Button meeting = new Button("Spring kickoff meeting");
        Button planning = new Button("Project planning");
        Button research = new Button("User research");

        Label recentTitle = new Label("RECENT NOTES");

        Button weekly = new Button("Weekly catch-up");
        Button workshop = new Button("Design workshop");
        Button course = new Button("Course meeting");
        */

        getChildren()
                .addAll(
                        appName,
                        newNote,
                        searchField,
                        treeView);

        TextModel.GetModel().AddTempListener(this);
        this.UpdateNotes(); // here in case there were already notes in the TextModel before this views creation
    }

    @Override
    public void OnModelChanged() {
        UpdateNotes();
    }

    private void UpdateNotes() {
        TextModel model = TextModel.GetModel();
        for (Map.Entry<Tag, TreeItem<String>> entry : tagToTagView.entrySet()) {
            Tag tag = entry.getKey();
            TreeItem<String> tagView = entry.getValue();
            tagView.getChildren().clear();
            for (TextModel.Note note : model.GetNoteIterable()) {
                if (!note.HasTag(tag)) {
                    continue;
                }
                // TODO(TeYo): Notes currently don't have names, this will need to be changed once we add that
                tagView.getChildren().addAll(new TreeItem<String>(note.GetName()));
            }   
        }
        all.getChildren().clear();
        for (TextModel.Note note : model.GetNoteIterable()) {
            all.getChildren().addAll(new TreeItem<String>(note.GetName()));
        }
    }
}
