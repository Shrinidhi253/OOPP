/* (C)2026 */
package org.group.oopp.note_editor.model.loading;

import java.util.List;

import org.group.oopp.note_editor.model.NoteLine;

/** Strategy for loading the note lines that a view categorises by tag. */
public interface NoteLinesLoadingStrategy {

    /** Loads all note lines this strategy provides. */
    List<NoteLine> Load();
}
