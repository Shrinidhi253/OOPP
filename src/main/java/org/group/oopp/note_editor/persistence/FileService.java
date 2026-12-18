/* (C)2026 */
package org.group.oopp.note_editor.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Reads and writes note files, and makes sure paths stay inside the MeetingNotes folder. */
public class FileService {
    /** File extension used for saved meeting notes. */
    public static final String NOTE_EXTENSION = ".mnote";

    /** Returns the directory where meeting notes are saved. */
    public static Path notesDirectory() {
        return Path.of(System.getProperty("user.home"), "MeetingNotes");
    }

    /**
     * Gets the path of a specific sub-folder within the main MeetingNotes folder
     *
     * @param relativeDirectory the folder path relative to the notes root
     * @return the absolute, normalized folder path
     * @throws IllegalArgumentException if the path points outside the notes root
     */
    public static Path getSubFolderPath(Path relativeDirectory) {
        Path root = notesDirectory().toAbsolutePath().normalize();
        Path subFolderPath = root.resolve(relativeDirectory).normalize();

        if (!subFolderPath.startsWith(root)) {
            throw new IllegalArgumentException("Folder must be inside the meeting notes directory.");
        }

        return subFolderPath;
    }

    /**
     * Lists the saved meeting notes in a folder inside the notes root.
     *
     * @param relativeDirectory the folder path relative to the notes root
     * @return the note files directly inside that folder, sorted by path
     * @throws IOException if the folder cannot be listed
     */
    public static List<Path> listNoteFilesIn(Path relativeDirectory) throws IOException {
        return listNoteFiles(getSubFolderPath(relativeDirectory));
    }

    /**
     * Validates that a directory is located within MeetingNotes.
     *
     * @param directory the selected directory
     * @return the validated directory path
     * @throws IOException if the directory is invalid or inaccessible
     */
    public static Path validateNotesDirectory(Path directory) throws IOException {
        Path root = Files.createDirectories(notesDirectory()).toRealPath();
        Path selected = directory.toRealPath();

        if (!selected.startsWith(root) || !Files.isDirectory(selected)) {
            throw new IOException("Please select a folder within MeetingNotes.");
        }

        return selected;
    }

    /**
     * Validates that a file is located within MeetingNotes.
     *
     * @param path the file path
     * @return the validated file path
     * @throws IOException if the path is invalid
     */
    public static Path validateNotePath(Path path) throws IOException {
        Path normalizedPath = path.toAbsolutePath().normalize();

        if (normalizedPath.getParent() == null) {
            throw new IOException("Invalid file path.");
        }

        Path directory = validateNotesDirectory(normalizedPath.getParent());
        Path file = directory.resolve(normalizedPath.getFileName());

        if (Files.isSymbolicLink(file)) {
            throw new IOException("Symbolic links are not supported.");
        }

        return file;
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
            || name.codePoints().anyMatch(c -> Character.isISOControl(c) || "<>:\"/\\|?*".indexOf(c) >= 0)
        ) {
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

    /**
     * Lists the meeting notes directly inside a folder within MeetingNotes.
     * @param directory the folder to list
     * @return the sorted paths to the meeting notes
     * @throws IOException if the folder is invalid or cannot be read
     */
    public static List<Path> listNoteFiles(Path directory) throws IOException {
        Path validatedDirectory = validateNotesDirectory(directory);

        try (Stream<Path> paths = Files.list(validatedDirectory)) {
            return paths.filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                        .filter(path -> isNoteFileName(path.getFileName().toString()))
                        .sorted()
                        .toList();
        }
    }

    /**
     * Lists the meeting notes in a folder and its subfolders.
     *
     * @param directory the folder to scan
     * @return the note paths sorted by path
     * @throws IOException if the folder cannot be scanned
     */
    public static List<Path> listNoteFilesInTree(Path directory) throws IOException {
        Path root = validateNotesDirectory(directory);
        List<Path> notes = new ArrayList<>();

        Files.walkFileTree(
            root,

            new SimpleFileVisitor<>() {

                @Override
                public FileVisitResult preVisitDirectory(
                    Path folder, BasicFileAttributes attributes) throws IOException {
                    return folder.equals(folder.toRealPath()) ? FileVisitResult.CONTINUE : FileVisitResult.SKIP_SUBTREE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                    if (attributes.isRegularFile()
                        && isNoteFileName(file.getFileName().toString())) {
                        notes.add(file);
                    }

                    return FileVisitResult.CONTINUE;
                }
            }
        );

        return notes.stream().sorted().toList();
    }

    /**
     * Writes text to a file as UTF-8, replacing any existing content.
     *
     * @param path the file to write
     * @param text the text to save
     * @throws IOException if the file cannot be written
     */
    public static void saveFile(Path path, String text) throws IOException {
        Files.writeString(path, text, StandardCharsets.UTF_8);
    }

    /**
     * Reads a file as UTF-8 text.
     *
     * @param path the file to read
     * @return the file contents
     * @throws IOException if the file cannot be read
     */
    public static String loadFile(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }
}
