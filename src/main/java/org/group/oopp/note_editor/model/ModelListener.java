/* (C)2026 */
package org.group.oopp.note_editor.model;

/**
 * <b>Observer interface for {@link Model}.</b>
 * Anything that needs to be updated when model (text) changes, implement this interface
 * and registers using {@link Model#addListener(ModelListener)}.
 */
public interface ModelListener {

    /** Called after the model's state has changed. Listeners should re-read what they need. */
    void modelChanged();
}
