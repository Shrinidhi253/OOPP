/* (C)2026 */
package org.group.oopp.note_editor.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.group.oopp.note_editor.model.Tag;

/**
 * Persists the tag registry to a CSV file inside the meeting notes directory.
 */
public class TagFileService {
    //Name of the CSV file that stores the tags configs
    public static final String TAGS_FILE_NAME = "tags.csv";

    private static final String CSV_HEADER = "keyword,colour";

    /**
     * Returns the path to the saved tags file.
     *
     * @return the tags file path in the meeting notes directory
     */
    public static Path tagsFilePath() {
        return FileService.notesDirectory().resolve(TAGS_FILE_NAME);
    }

    /**
     * <p>Creates the tags file in the meeting notes directory with the default tags if it does not
     * already exist. An existing tags file is left untouched.</p>
     *
     * <p>This is wrapper method to make sure that the classes that call this method does not have to know the tags file path.</p>
     *
     * @throws IOException if the file cannot be written
     */
    public void createTagsFile() throws IOException {
        createTagsFile(tagsFilePath());
    }

    /**
     * Creates the tags file at the given path with the default tags if it does not already exist.
     * An existing file is left untouched.
     *
     * @param path the path of the tags file to create
     * @throws IOException if the file cannot be written
     */
    public void createTagsFile(Path path) throws IOException {
        if (Files.exists(path)) {
            return;
        }

        writeTags(path);
    }

    /**
     * Writes all currently registered tags to the tags file in the meeting notes directory.
     *
     * @throws IOException if the file cannot be written
     */
    public void saveTags() throws IOException {
        saveTags(tagsFilePath());
    }

    /**
     * Writes all currently registered tags to the given tags file, replacing any existing content.
     *
     * @param path the path of the tags file to write
     * @throws IOException if the file cannot be written
     */
    public void saveTags(Path path) throws IOException {
        //Create the parent MeetingNotes directory. If it already exists, nothing happens.
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        writeTags(path);
    }

    private void writeTags(Path path) throws IOException {
        //Build the csv rows in the keyword,colour format.
        StringBuilder csv = new StringBuilder(CSV_HEADER).append('\n');
        for (Tag tag : Tag.all()) {
            csv.append(tag.getKeyword()).append(',').append(tag.getColour()).append('\n');
        }

        FileService.saveFile(path, csv.toString());
    }
}
