/* (C)2026 */
package org.group.oopp.note_editor.model.loading;

import java.util.List;

import org.group.oopp.note_editor.model.NoteLine;

/** Interface for loading the note lines that a view categorises by tag. */
public interface NoteLinesLoader {

    /** Loads getAllTags note lines interface provides. */
    List<NoteLine> load();
}
