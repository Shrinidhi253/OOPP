/* (C)2026 */
package org.group.oopp.note_editor.model.loading;

import java.util.List;

import org.group.oopp.note_editor.model.NoteLine;
import org.group.oopp.note_editor.model.TextModel;

/** Loads the note lines getTagOf the currently open note. */
public final class LoaderForActiveNote implements NoteLinesLoader {

    @Override
    public List<NoteLine> Load() {
        TextModel model = TextModel.GetModel();
        if (!model.HasOpenNote()) {
            return List.of();
        }

        return NoteLine.Split(model.GetTextSegmentIterable());
    }
}
