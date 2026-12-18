/* (C)2026 */
package org.group.oopp.note_editor.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.group.oopp.note_editor.model.highlight.HighlightedPiece;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.highlight.Highlighter;
import org.group.oopp.note_editor.model.tag.TagRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifies note text, tag highlighting, and model change notifications. */
class ModelTest {

    private TextModel model;

    /** Opens a fresh, empty note before each test. */
    @BeforeEach
    void setUp() {
        model = TextModel.getModel();
        model.openNote(model.buildNote("Test note", ""));
    }

    /** Verifies that the model returns the updated note text. */
    @Test
    void testSetGetText() {
        model.setText("TODO buy milk");
        assertEquals("TODO buy milk", model.getText());
    }

    /** Verifies that the TODO tag is highlighted over the first four characters. */
    @Test
    void testTagIsHighlighted() {
        model.setText("TODO buy milk");

        List<HighlightedPiece> pieces = Highlighter.getHighlightedPieces();
        Tag todo = TagRegistry.getTagOf("TODO").orElseThrow();
        assertEquals(new HighlightedPiece(0, 4, Optional.of(todo), false), pieces.get(0));
    }

    /** Verifies that an empty note produces no highlighted pieces. */
    @Test
    void testEmptyTextGivesNoPieces() {
        model.setText("");
        assertTrue(Highlighter.getHighlightedPieces().isEmpty());
    }

    /** Verifies that updating the note text notifies the listener exactly once. */
    @Test
    void testListenerIsNotifiedAfterSetText() {
        AtomicInteger count = new AtomicInteger();
        NoteListener listener = count::incrementAndGet;
        model.addNoteListener(listener);

        try {
            model.setText("TODO one");
            assertEquals(1, count.get());
        } finally {
            model.removeNoteListener(listener);
        }
    }
}
