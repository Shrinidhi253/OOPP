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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import org.group.oopp.note_editor.model.Note;
import org.group.oopp.note_editor.model.NoteListener;
import org.group.oopp.note_editor.model.TextModel;

/** Displays saved notes and recently opened files in the sidebar. */
public class SidebarView extends VBox implements NoteListener {
    private TreeItem<String> root;
    private TreeItem<String> all;
    private TreeView<String> treeView;
    private final TreeItem<String> recent = new TreeItem<>("RECENT NOTES");
    private final List<Note> recentNotes = new ArrayList<>();
    private List<Note> displayedFiles = List.of();
    private Note activeNote;
    private boolean updatingTree;
    private final Path notesRoot;
    private final Map<Path, Boolean> folderExpansion = new HashMap<>();

    /**
     * Creates the sidebar for browsing and opening notes.
     *
     * @param openNoteAction the action used to open a selected note
     * @param newNote the button that starts a new note
     * @param openFile the button that opens a single note file
     * @param openFolder the button that opens the folder chooser
     * @param notesRoot the root MeetingNotes directory
     */
    public SidebarView(
        Consumer<Note> openNoteAction,
        Button newNote,
        Button openFile,
        Button openFolder,
        Path notesRoot
    ) {
        super(20);
        this.notesRoot = notesRoot;

        // VÄNSTER PANEL
        setPadding(new Insets(20));
        setPrefWidth(200);
        setStyle("-fx-background-color: #F3F4F8;");

        Label appName = new Label("Meetly");
        appName.setFont(Font.font("Arial", 22));

        newNote.setMaxWidth(Double.MAX_VALUE);
        openFile.setMaxWidth(Double.MAX_VALUE);
        openFolder.setMaxWidth(Double.MAX_VALUE);

        VBox openActions = new VBox(5, openFile, openFolder);
        HBox.setHgrow(openFile, Priority.ALWAYS);
        HBox.setHgrow(openFolder, Priority.ALWAYS);

        TextField searchField = new TextField();
        searchField.setPromptText("Search notes...");

        this.root = new TreeItem<String>("Notes");
        this.treeView = new TreeView<>(root);

        treeView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, previous, selected) -> {
                    if (!updatingTree
                        && selected instanceof NoteItem item
                        && TextModel.getModel().getCurrentNote().orElse(null) != item.note
                    ) {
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
        getChildren().addAll(appName, newNote, openActions, searchField, treeView);

        TextModel.getModel().addNoteListener(this);
        this.updateNotes(); // here in case there were already notes in the TextModel before
        // this views creation
    }

    /** A tree row that opens a particular note. */
    private static class NoteItem extends TreeItem<String> {
        private final Note note;

        private NoteItem(Note note) {
            super(note.getDisplayName());
            this.note = note;
        }
    }

    /** Updates the sidebar when the open note or the folder's notes change. */
    @Override
    public void onModelChanged() {
        updateNotes();
    }

    /** Rebuilds All Notes from the paths of the displayed notes. */
    private void rebuildAllNotes(List<Note> files) {
        Map<Path, TreeItem<String>> folderRows = new HashMap<>();
        folderRows.put(notesRoot, all);
        all.getChildren().clear();

        for (Note note : files) {
            Path directory = note.getPath().orElseThrow().getParent();
            getFolderRow(directory, folderRows).getChildren().add(new NoteItem(note));
        }
    }

    /** Finds or creates the folder row, including its parent folders. */
    private TreeItem<String> getFolderRow(Path directory, Map<Path, TreeItem<String>> folderRows) {
        if (directory == null || !directory.startsWith(notesRoot)) {
            return all;
        }

        TreeItem<String> existing = folderRows.get(directory);
        if (existing != null) {
            return existing;
        }

        TreeItem<String> parent = getFolderRow(directory.getParent(), folderRows);
        TreeItem<String> folder = new TreeItem<>(directory.getFileName().toString());

        folder.setExpanded(folderExpansion.getOrDefault(directory, true));
        folder.expandedProperty()
            .addListener((observable, previous, expanded) -> folderExpansion.put(directory, expanded));

        folderRows.put(directory, folder);
        parent.getChildren().add(folder);

        return folder;
    }

    /** Selects the active note if its row is visible in the given section. */
    private boolean selectVisibleNote(TreeItem<String> section, Note note) {
        if (!section.isExpanded() || note == null) {
            return false;
        }

        for (TreeItem<String> row : section.getChildren()) {
            if (row instanceof NoteItem item && item.note == note) {
                treeView.getSelectionModel().select(row);
                return true;
            }

            if (selectVisibleNote(row, note)) {
                return true;
            }
        }

        return false;
    }

    /** Refreshes the file lists and tracks the three most recently opened files. */
    private void updateNotes() {
        TextModel model = TextModel.getModel();
        Note currentNote = model.getCurrentNote().orElse(null);

        List<Note> files = model.getFolderNotes()
                                .orElseGet(() -> {
                                    List<Note> savedNotes = new ArrayList<>();
                                    for (Note note : model.getNoteIterable()) {
                                        if (note.getPath().isPresent()) {
                                            savedNotes.add(note);
                                        }
                                    }
                                    return savedNotes;
                                });

        boolean filesChanged = !files.equals(displayedFiles);

        if (currentNote == activeNote && !filesChanged) {
            return;
        }

        if (currentNote != activeNote && currentNote != null && currentNote.getPath().isPresent()) {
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
                rebuildAllNotes(files);
            }

            recent.getChildren().setAll(recentNotes.stream().map(NoteItem::new).toList());

            treeView.getSelectionModel().clearSelection();
            TreeItem<String> preferredSection = selectedFromRecent ? recent : all;

            if (!selectVisibleNote(preferredSection, currentNote)) {
                selectVisibleNote(selectedFromRecent ? all : recent, currentNote);
            }
        }
        finally {
            updatingTree = false;
        }
    }
}
