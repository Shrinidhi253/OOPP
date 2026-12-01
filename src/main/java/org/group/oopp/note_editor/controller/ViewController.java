package org.group.oopp.note_editor.controller;

import org.group.oopp.note_editor.model.TextModel;

// Translation layer between view and model
// TODO(TeYo): Since there is no real view class implemented yet (that I have access to), I'll simply leave this blank.
public class ViewController
{
    public TextModel model;

    public ViewController (final TextModel model)
    {
        this.model = model;
    }
}
