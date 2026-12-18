/* (C)2026 */
package org.group.oopp.note_editor.model.loading;

import java.util.List;

import org.group.oopp.note_editor.model.NoteLine;
import org.group.oopp.note_editor.model.TextModel;

/** Loads the note lines of the currently open note. */
public final class LoaderForActiveNote implements NoteLinesLoader {

    /** Returns the active note split into lines, or an empty list if no note is open. */
    @Override
    public List<NoteLine> load() {
        TextModel model = TextModel.getModel();

        if (!model.hasOpenNote()) { return List.of(); }

        return NoteLine.split(model.getTextSegmentIterable());
    }
}
