/* (C)2026 */
package org.group.oopp.note_editor.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.group.oopp.note_editor.model.parse.FullParseResult;
import org.group.oopp.note_editor.model.parse.TagParser;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.model.segment.TagSegment;
import org.group.oopp.note_editor.model.segment.DateSegment;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.tag.TagRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TagParserTest {
    @DisplayName("Single Word Tag Parse Test")
    @ParameterizedTest(name = "The sting {0} was not parsed correctly")
    @ValueSource(strings = {"TODO", "DEADLINE", "DECISION", "COMPLETED"})
    void SingleWordTagParse(String text) {
        TagParser.init();
        FullParseResult result = TagParser.parse(text);
        assertEquals(1, result.tags.size());
        assertEquals(1, result.segments.size());
        assertTrue(result.segments.get(0).getText().equals(text));
        assertTrue(result.segments.get(0).getTag().isPresent());
    }

    @DisplayName("Simple Note Example Parsing Test")
    @Test
    void SimpleNoteExampleParsingTest() {
        String text = "TODO This is the main body getTagOf note 1";
        FullParseResult result = TagParser.parse(text);
        assertEquals(1, result.tags.size());
        TagRegistry.TODO.equals(result.tags.get(0));

        StringBuilder sb = new StringBuilder();
        for (TextSegment seg : result.segments) {
            sb.append(seg.getText());
        }
        assertTrue(sb.toString().equals(text));
    }

    @DisplayName("Simple DEADLINE Example Parsing Test")
    @Test
    void SimpleDeadlineNoteExampleParsingTest() {
        String text = "DEADLINE today";
        FullParseResult result = TagParser.parse(text);
        assertEquals(1, result.tags.size());

        StringBuilder sb = new StringBuilder();
        for (TextSegment seg : result.segments) {
            sb.append(seg.getText());
        }
        assertTrue(result.segments.getLast() instanceof DateSegment, "Last element was not a DateSegment");
        assertTrue(result.segments.getLast().getText().equals(" today"));
        assertTrue(sb.toString().equals(text));
    }

    @DisplayName("Multi-line DEADLINE Example Parsing Test")
    @Test
    void MultilineNoteExampleParsingTest() {
        String text = "DEADLINE today\nTODO second line";
        FullParseResult result = TagParser.parse(text);
        assertEquals(2, result.tags.size());

        StringBuilder sb = new StringBuilder();
        for (TextSegment seg : result.segments) {
            sb.append(seg.getText());
        }
        if (result.segments.size() < 2) {
            assertTrue(false);
        }
        assertTrue(result.segments.get(1) instanceof DateSegment);
        assertTrue(result.segments.get(1).getText().equals(" today"));
        assertTrue(sb.toString().equals(text));
    }

    @DisplayName("Full Example Parsing Test")
    @Test
    void FullNoteExampleParsingTest() {
        String text = "TODO do something DEADLINE 2026/01/05 DECISION";
        FullParseResult result = TagParser.parse(text);
        assertEquals(3, result.tags.size());

        boolean hasTODO = false;
        boolean hasDEADLINE = false;
        boolean hasDECISION = false;
        StringBuilder sb = new StringBuilder();
        for (TextSegment seg : result.segments) {
            sb.append(seg.getText());
            if (seg instanceof TagSegment) {
                Tag tag = seg.getTag().get();
                if ( TagRegistry.TODO.equals(tag)) {
                    hasTODO = true;
                }
                if (TagRegistry.DEADLINE.equals(tag)) {
                    hasDEADLINE = true;
                }
                if (TagRegistry.DECISION.equals(tag)) {
                    hasDECISION = true;
                }
            }
            if (seg instanceof DateSegment) {
                assertTrue(seg.getText().equals(" 2026/01/05 "));
            }
        }
        assertTrue(hasTODO);
        assertTrue(hasDEADLINE);
        assertTrue(hasDECISION);
        assertTrue(sb.toString().equals(text));
    }
}
