/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.HashMap;
import java.util.Optional;
import org.group.oopp.note_editor.model.Tag;

/**
 * <p>The class allows the user to set the </p>
 * */
public class TagStyle {

    private HashMap<Tag, String> tags = new HashMap<>();
    private final String defaultHex = "#000000";

    public TagStyle() {
        tags.put(Tag.TODO, "#ab713c");
        tags.put(Tag.DUE, "#9f3cb0");
        tags.put(Tag.DEADLINE, "#b03c3c");
        tags.put(Tag.DECISION, "#2f7d95");
        tags.put(Tag.COMPLETED, "#4a7c59");
        tags.put(Tag.CUSTOM, "#3c6ab0");
    }

    public String getDefaultColour() {
        return defaultHex;
    }

    public void setTagColour(Tag tag, String hex) {
        tags.put(tag, hex);
    }

    /**@return set tag hex colour or the default hex*/
    public String getTagColour(Tag tag) {
        // Use default hex if colour not set for tag, otherwise, use the set colour.
        String hex = tags.get(tag);
        if (hex == null) {
            return defaultHex;
        }
        return hex;
    }

    /** @return the CSS for text with this tag, or the default colour for plain text */
    public String getCssStyle(Optional<Tag> tag) {
        String hex = defaultHex;
        String style = "";
        if (tag.isPresent()) {
            hex = getTagColour(tag.get());
            style = "-fx-font-weight: bold;";
        }
        style = style + "-fx-fill:" + hex;
        return style;
    }
}
