/* (C)2026 */
package org.group.oopp.note_editor.view;

import java.util.Optional;
import org.group.oopp.note_editor.model.Tag;

/**
 * <p>Applies tag colours to the editor text.</p>
 *
 * <p>The colours themselves are owned by {@link Tag}, so custom tags automatically get their own
 * colour without having to be registered here first.</p>
 * */
public class TagStyle {

    private final String defaultHex = "#000000";
    private final String invalidHex = "#bab3b9";

    public String getDefaultColour() {
        return defaultHex;
    }

    public void setTagColour(Tag tag, String hex) {
        tag.setColour(hex);
    }

    /**@return the tag's hex colour*/
    public String getTagColour(Tag tag) {
        return tag.getColour();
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

    /** @return the CSS for text which is not valid according to the TagParser*/
    public String getInvalidCssStyle() {
        return "-fx-font-style: italic;\n" + "-fx-fill: " + invalidHex + ";"; 
    }
}
