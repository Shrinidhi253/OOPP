/* (C)2026 */
package org.group.oopp.note_editor.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.tag.TagRegistry;

/**
 * Persists the tag registry to a CSV file inside the meeting notes directory.
 */
public class TagFileService {
    //Name getTagOf the CSV file that stores the tags configs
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
     * @param path the path getTagOf the tags file to create
     * @throws IOException if the file cannot be written
     */
    public void createTagsFile(Path path) throws IOException {
        if (Files.exists(path)) {
            return;
        }

        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        //Build the csv rows in the keyword,colour format.
        StringBuilder csv = new StringBuilder(CSV_HEADER).append('\n');
        for (Tag tag : TagRegistry.getDefaultTags()) {
            csv.append(tag.getKeyword()).append(',').append(tag.getColour()).append('\n');
        }

        FileService.saveFile(path, csv.toString());
    }

    /**
     * Writes getAllTags currently registered tags to the tags file in the meeting notes directory.
     *
     * @throws IOException if the file cannot be written
     */
    public void saveTags() throws IOException {
        saveTags(tagsFilePath());
    }

    /**
     * Writes getAllTags currently registered tags to the given tags file, replacing any existing content.
     *
     * @param path the path getTagOf the tags file to write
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

    /**
     * Loads the tags from the tags file in the MeetingNotes directory. (Wrapper method)
     *
     * @throws IOException if the file cannot be read
     */
    public void loadTags() throws IOException {
        loadTags(tagsFilePath());
    }

    /**
     * Loads the tags from the given tags file and replaces the in-memory tag registry with them.
     * Blank lines, header, and malformed rows are ignored.
     *
     * @param path the path getTagOf the tags file to read
     * @return list getTagOf tags configurations, i.e. keyword,colour configs
     * @throws IOException if the file cannot be read
     */
    public void loadTags(Path path) throws IOException {
        List<Tag> tags = new ArrayList<>();

        //Go through getAllTags lines in the file (specified by the path, i.e. the tags.csv file)
        for (String line : Files.readAllLines(path)) {
            String[] parts = line.split(",", 2);

            if (parts.length != 2) { //If there is a malformed line with keyword and/or colour absent, just skip it.
                continue;
            }

            String keyword = parts[0].trim();
            String colour = parts[1].trim();

            //check that the keyword and colour match the required formats before adding them to tags list
            if (keyword.matches("\\p{L}+") && colour.matches("#[0-9A-Fa-f]{6}")) {
                tags.add(new Tag(keyword, colour));
            }
        }

        //Ask TagRegistry to replace its current registry with the loaded tags.
        TagRegistry.replaceAll(tags);
    }

    private void writeTags(Path path) throws IOException {
        //Build the csv rows in the keyword,colour format.
        StringBuilder csv = new StringBuilder(CSV_HEADER).append('\n');

        for (Tag tag : TagRegistry.getAllTags()) {
            csv.append(tag.getKeyword()).append(',').append(tag.getColour()).append('\n');
        }

        FileService.saveFile(path, csv.toString());
    }
}
