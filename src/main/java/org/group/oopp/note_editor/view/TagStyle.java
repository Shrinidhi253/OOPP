package org.group.oopp.note_editor.view;

import org.group.oopp.note_editor.model.Tag;
import java.util.HashMap;

/**
 * <p>The class allows the user to set the </p>
 * */
public class TagStyle {

    private HashMap<Tag, String> tags = new HashMap<>();
    private final String defaultHex = "#000000";

    public void setTagColour(Tag tag, String hex) {
        tags.put(tag, hex);
    }

    /**@return set tag hex colour or the default hex*/
    public String getTagColour(Tag tag) {
        //If the tag has a set colour, use it, otherwise, use the default colour.
        String tagHex = (tags.get(tag) != null) ? tags.get(tag) : defaultHex;

        return tagHex;
    }
}
