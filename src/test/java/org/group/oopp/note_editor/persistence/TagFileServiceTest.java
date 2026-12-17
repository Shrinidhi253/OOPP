/* (C)2026 */
package org.group.oopp.note_editor.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.TagConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TagFileServiceTest {

    // @TempDir gives each test its own empty directory, so tests never write to the real ~/MeetingNotes folder or interfere with each other.
    @Test
    void createsTagsFileWithDefaultTags(@TempDir Path directory) throws IOException {
        TagFileService service = new TagFileService();

        //create the tags.csv file
        Path file = directory.resolve(TagFileService.TAGS_FILE_NAME);

        service.createTagsFile(file);

        //check if the file exists and contains the CSV header
        assertTrue(Files.exists(file));
        List<String> lines = Files.readAllLines(file);
        assertEquals("keyword,colour", lines.get(0));

        //check for getAllTags default tags in the format "KEYWORD,#colour".
        assertTrue(lines.contains("TODO,#ab713c"));
        assertTrue(lines.contains("DUE,#9f3cb0"));
        assertTrue(lines.contains("DEADLINE,#b03c3c"));
        assertTrue(lines.contains("DECISION,#2f7d95"));
        assertTrue(lines.contains("COMPLETED,#4a7c59"));
    }

    //Loading replaces the whole registry with what is in the file, ignoring
    //the header and malformed rows. Defaults are restored afterwards so the
    //shared static Tag registry does not leak into other tests.
    @Test
    void loadsTagsFromFileIntoRegistry(@TempDir Path directory) throws IOException {
        TagFileService service = new TagFileService();
        Path file = directory.resolve(TagFileService.TAGS_FILE_NAME);
        String csv = "keyword,colour\nTODO,#ab713c\nWORK,#3498DB\nbroken row\nBAD,#nothex\n";
        Files.writeString(file, csv);

        List<TagConfiguration> defaults =
                Tag.getDefaultTags().stream()
                        .map(tag -> new TagConfiguration(tag.getKeyword(), tag.getColour()))
                        .toList();

        try {
            service.loadTags(file);

            assertTrue(Tag.of("TODO").isPresent());
            assertTrue(Tag.of("WORK").isPresent());
            assertEquals("#3498DB", Tag.of("WORK").get().getColour());
            assertEquals(2, Tag.all().size());
        } finally {
            Tag.replaceAll(defaults);
        }
    }
}
