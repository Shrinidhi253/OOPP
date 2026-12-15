/* (C)2026 */
package org.group.oopp.note_editor.model.loading;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.group.oopp.note_editor.model.NoteLine;
import org.group.oopp.note_editor.model.parse.FullParseResult;
import org.group.oopp.note_editor.model.parse.TagParser;
import org.group.oopp.note_editor.persistence.FileService;

/** Loads the note lines of every note file in a folder inside the MeetingNotes root. */
public final class LoaderForDirectory implements NoteLinesLoader {

    private final Path relativeDirectory;
    private final Optional<Path> currentFile;

    /**
     * @param relativeDirectory folder relative to the MeetingNotes root
     * @param currentFile the active file which is being edited at the moment.
     *                    It could be a previously saved file or a file that hasn't been saved yet.
     *                    It's contents will be provided by {@code TextModel}.
     */
    public LoaderForDirectory(Path relativeDirectory, Optional<Path> currentFile) {
        this.relativeDirectory = relativeDirectory;
        this.currentFile = currentFile.map(path -> path.toAbsolutePath().normalize());
    }

    @Override
    public List<NoteLine> Load() {
        List<NoteLine> lines = new ArrayList<>();

        try {
            for (Path file : FileService.listNoteFilesIn(relativeDirectory)) {
                //Ignore the currentFile. It's contents are not fixed and onModelChanged will handle it.
                if (currentFile.isPresent()
                        && currentFile.get().equals(file.toAbsolutePath().normalize())) {
                    continue;
                }
                try {
                    String text = FileService.loadFile(file);
                    FullParseResult parseResult = TagParser.Parse(text);
                    lines.addAll(NoteLine.Split(parseResult.segments));
                } catch (IOException exception) {
                    // Skip unreadable files; the other notes should still be shown.
                }
            }
        } catch (IOException exception) {
            // The folder could not be listed; return the lines collected so far.
        }

        return lines;
    }
}
