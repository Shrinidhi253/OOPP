/* (C)2026 */
package org.group.oopp.note_editor.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Saves and loads note text using UTF-8.
 */
public class FileService {

    /**
     * Saves text to a file. Replaces the content if the file already exists.
     *
     * @param path the file to save to
     * @param text the text to save
     * @throws IOException if the file cannot be written
     */
    public static void saveFile(Path path, String text) throws IOException {
        Files.writeString(path, text, StandardCharsets.UTF_8);
    }

    /**
     * Reads text from a file.
     *
     * @param path the file to read
     * @return the text in the file
     * @throws IOException if the file cannot be read
     */
    public static String loadFile(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }
}
