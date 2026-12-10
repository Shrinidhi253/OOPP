/* (C)2026 */
package org.group.oopp.note_editor.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class FileService {
    public static final String NOTE_EXTENSION = ".mnote";

    /** Returns the directory where meeting notes are saved. */
    public static Path notesDirectory() {
        return Path.of(System.getProperty("user.home"), "MeetingNotes");
    }

    /**
     * Builds a path for a meeting note, adding the file extension if needed.
     *
     * @param directory the directory where the note will be saved
     * @param fileName the requested filename without a directory path
     * @return the path to the note file
     * @throws IllegalArgumentException if the filename is invalid
     */
    public static Path notePath(Path directory, String fileName) {
        String name = fileName.strip();

        if (name.isEmpty()
                || name.equals(".")
                || name.equals("..")
                || name.codePoints()
                        .anyMatch(
                                c -> Character.isISOControl(c) || "<>:\"/\\|?*".indexOf(c) >= 0)) {
            throw new IllegalArgumentException("Enter a valid filename without a folder path.");
        }

        if (!isNoteFileName(name)) {
            name += NOTE_EXTENSION;
        }

        return directory.resolve(name);
    }

    /** Checks whether a filename has the meeting note extension. */
    public static boolean isNoteFileName(String fileName) {
        return fileName.toLowerCase(Locale.ROOT).endsWith(NOTE_EXTENSION);
    }

    /** Lists the saved meeting notes in the given directory. */
    public static List<Path> listNoteFiles(Path directory) throws IOException {
        Files.createDirectories(directory);

        try (Stream<Path> paths = Files.list(directory)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> isNoteFileName(path.getFileName().toString()))
                    .sorted()
                    .toList();
        }
    }

    public static void saveFile(Path path, String text) throws IOException {
        Files.writeString(path, text, StandardCharsets.UTF_8);
    }

    public static String loadFile(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }
}
