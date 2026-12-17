/* (C)2026 */
package org.group.oopp.note_editor.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.group.oopp.note_editor.model.highlight.HighlightedPiece;
import org.group.oopp.note_editor.model.tag.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModelTest {

    private Model model;

    @BeforeEach
    void setUp() {
        model = new Model();
    }

    @Test
    void testSetGetText() {
        model.setText("TODO buy milk");
        assertEquals("TODO buy milk", model.getText());
    }

    @Test
    void testTagIsHighlighted() {
        model.setText("TODO buy milk");
        List<HighlightedPiece> pieces = model.getHighlightedPieces();
        assertEquals(new HighlightedPiece(0, 4, Optional.of(Tag.TODO)), pieces.get(0));
    }

    @Test
    void testEmptyTextGivesNoPieces() {
        model.setText("");
        assertTrue(model.getHighlightedPieces().isEmpty());
    }

    @Test
    void testListenerIsNotifiedAfterSetText() {
        AtomicInteger count = new AtomicInteger();
        model.addListener(count::incrementAndGet);
        model.setText("TODO one");
        assertEquals(1, count.get());
    }
}
