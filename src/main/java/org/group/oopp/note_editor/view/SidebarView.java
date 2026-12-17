/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import org.group.oopp.note_editor.model.NoteListener;
import org.group.oopp.note_editor.model.TextModel;

/** Displays saved notes and recently opened files in the sidebar. */
public class SidebarView extends VBox implements NoteListener {
    private TreeItem<String> root;
    private TreeItem<String> all;
    private TreeView<String> treeView;
    private final TreeItem<String> recent = new TreeItem<>("RECENT NOTES");
    private final List<TextModel.Note> recentNotes = new ArrayList<>();
    private List<TextModel.Note> displayedFiles = List.of();
    private TextModel.Note activeNote;
    private boolean updatingTree;
    private final Path notesRoot;
    private final Map<Path, Boolean> folderExpansion = new HashMap<>();

    /**
     * Creates the sidebar for browsing and opening notes.
     * @param openNoteAction the action used to open a selected note
     * @param newNote the button that starts a new note
     * @param openFolder the button that opens the folder chooser
     * @param notesRoot the root MeetingNotes directory
     */
    public SidebarView(
            Consumer<TextModel.Note> openNoteAction,
            Button newNote,
            Button openFolder,
            Path notesRoot) {
        super(20);
        this.notesRoot = notesRoot;

        // VÄNSTER PANEL
        setPadding(new Insets(20));
        setPrefWidth(200);
        setStyle("-fx-background-color: #F3F4F8;");

        Label appName = new Label("SKIP");
        appName.setFont(Font.font("Arial", 22));

        newNote.setMaxWidth(Double.MAX_VALUE);
        openFolder.setMaxWidth(Double.MAX_VALUE);

        TextField searchField = new TextField();
        searchField.setPromptText("Search notes...");

        this.root = new TreeItem<String>("Notes");
        this.treeView = new TreeView<>(root);

        treeView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, previous, selected) -> {
                    if (!updatingTree
                            && selected instanceof NoteItem item
                            && TextModel.GetModel().GetCurrentNote().orElse(null) != item.note) {
                        Platform.runLater(() -> {
                            if (treeView.getSelectionModel().getSelectedItem() == item) {
                                openNoteAction.accept(item.note);
                            }
                        });
                    }
                });

        setVgrow(treeView, Priority.ALWAYS);
        this.all = new TreeItem<>("ALL NOTES");
        root.getChildren().setAll(List.of(all, recent));
        root.setExpanded(true);
        treeView.setShowRoot(false);
        all.setExpanded(true);
        recent.setExpanded(true);
        getChildren().addAll(appName, newNote, openFolder, searchField, treeView);

        TextModel.GetModel().AddTempListener(this);
        this.UpdateNotes(); // here in case there were already notes in the TextModel before
        // this views creation
    }

    private static class NoteItem extends TreeItem<String> {
        private final TextModel.Note note;

        private NoteItem(TextModel.Note note) {
            super(note.GetName());
            this.note = note;
        }
    }

    @Override
    public void OnModelChanged() {
        UpdateNotes();
    }

    /** Rebuilds All Notes from the saved paths of the displayed notes. */
    private void RebuildAllNotes(List<TextModel.Note> files) {
        Map<Path, TreeItem<String>> folderRows = new HashMap<>();
        folderRows.put(notesRoot, all);
        all.getChildren().clear();

        for (TextModel.Note note : files) {
            Path directory = note.GetPath().orElseThrow().getParent();
            GetFolderRow(directory, folderRows).getChildren().add(new NoteItem(note));
        }
    }

    /** Finds or creates the folder row, including its parent folders. */
    private TreeItem<String> GetFolderRow(Path directory, Map<Path, TreeItem<String>> folderRows) {
        if (directory == null || !directory.startsWith(notesRoot)) {
            return all;
        }

        TreeItem<String> existing = folderRows.get(directory);
        if (existing != null) {
            return existing;
        }

        TreeItem<String> parent = GetFolderRow(directory.getParent(), folderRows);
        TreeItem<String> folder = new TreeItem<>(directory.getFileName().toString());
        folder.setExpanded(folderExpansion.getOrDefault(directory, true));
        folder.expandedProperty()
                .addListener((observable, previous, expanded) ->
                        folderExpansion.put(directory, expanded));

        folderRows.put(directory, folder);
        parent.getChildren().add(folder);
        return folder;
    }

    /** Selects the active note if its row is visible in the given section. */
    private boolean SelectVisibleNote(TreeItem<String> section, TextModel.Note note) {
        if (!section.isExpanded() || note == null) {
            return false;
        }

        for (TreeItem<String> row : section.getChildren()) {
            if (row instanceof NoteItem item && item.note == note) {
                treeView.getSelectionModel().select(row);
                return true;
            }

            if (SelectVisibleNote(row, note)) {
                return true;
            }
        }

        return false;
    }

    /** Refreshes the file lists and tracks the three most recently opened files. */
    private void UpdateNotes() {
        TextModel model = TextModel.GetModel();
        TextModel.Note currentNote = model.GetCurrentNote().orElse(null);

        List<TextModel.Note> files =
                model.GetFolderNotes()
                        .orElseGet(() -> {
                            List<TextModel.Note> savedNotes = new ArrayList<>();
                            for (TextModel.Note note : model.GetNoteIterable()) {
                                if (note.GetPath().isPresent()) {
                                    savedNotes.add(note);
                                }
                            }
                            return savedNotes;
                        });

        boolean filesChanged = !files.equals(displayedFiles);
        if (currentNote == activeNote && !filesChanged) {
            return;
        }

        if (currentNote != activeNote && currentNote != null && currentNote.GetPath().isPresent()) {
            recentNotes.remove(currentNote);
            recentNotes.addFirst(currentNote);
            if (recentNotes.size() > 3) {
                recentNotes.removeLast();
            }
        }

        TreeItem<String> selected = treeView.getSelectionModel().getSelectedItem();
        boolean selectedFromRecent = selected != null && selected.getParent() == recent;

        activeNote = currentNote;
        displayedFiles = files;
        updatingTree = true;

        try {
            if (filesChanged) {
                RebuildAllNotes(files);
            }
            recent.getChildren().setAll(recentNotes.stream().map(NoteItem::new).toList());

            treeView.getSelectionModel().clearSelection();
            TreeItem<String> preferredSection = selectedFromRecent ? recent : all;
            if (!SelectVisibleNote(preferredSection, currentNote)) {
                SelectVisibleNote(selectedFromRecent ? all : recent, currentNote);
            }
        } finally {
            updatingTree = false;
        }
    }
}
