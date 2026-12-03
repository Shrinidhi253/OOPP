package org.group.oopp.note_editor.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.group.oopp.note_editor.model.segment.TextSegment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TextModelTest {
    @DisplayName("Build Note Text Test")
    @ParameterizedTest(name = "The text '{0}' was not found within the Note")
    @ValueSource(strings = {"hello, world!", "TODO do something idunno"})
    void SingleWordTagParse(String text) {
        TextModel model = new TextModel();
        TextModel.Note note = model.OpenNote(model.BuildNote(text));
        StringBuilder sb = new StringBuilder();
        for (TextSegment segment : model.GetTextSegmentIterable())
        {
            sb.append(segment.getText());
        }
        assertTrue(sb.toString().equals(text));
    }
}
