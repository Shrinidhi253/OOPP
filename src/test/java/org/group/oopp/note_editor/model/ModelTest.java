/* (C)2026 */
package org.group.oopp.note_editor.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifies note text, tag highlighting, and model change notifications. */
class ModelTest {

    private TextModel model;

    /** Opens a fresh, empty note before each test. */
    @BeforeEach
    void setUp() {
        model = TextModel.GetModel();
        model.OpenNote(model.BuildNote("Test note", ""));
    }

    /** Verifies that the model returns the updated note text. */
    @Test
    void testSetGetText() {
        model.SetText("TODO buy milk");
        assertEquals("TODO buy milk", model.GetText());
    }

    /** Verifies that the TODO tag is highlighted over the first four characters. */
    @Test
    void testTagIsHighlighted() {
        model.SetText("TODO buy milk");

        List<HighlightedPiece> pieces = Highlighter.GetHighlightedPieces();
        Tag todo = Tag.of("TODO").orElseThrow();
        assertEquals(new HighlightedPiece(0, 4, Optional.of(todo), false), pieces.get(0));
    }

    /** Verifies that an empty note produces no highlighted pieces. */
    @Test
    void testEmptyTextGivesNoPieces() {
        model.SetText("");
        assertTrue(Highlighter.GetHighlightedPieces().isEmpty());
    }

    /** Verifies that updating the note text notifies the listener exactly once. */
    @Test
    void testListenerIsNotifiedAfterSetText() {
        AtomicInteger count = new AtomicInteger();
        TempListener listener = count::incrementAndGet;
        model.AddTempListener(listener);

        try {
            model.SetText("TODO one");
            assertEquals(1, count.get());
        } finally {
            model.RemoveTempListener(listener);
        }
    }
}
