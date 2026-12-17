/* (C)2026 */
package org.group.oopp.note_editor.model.tag;

import java.util.Locale;

/**
 * <p>An immutable tag with a normalised keyword and its display colour.</p>
 *
 * <p>Tags are identified by their keyword: two tags are equal when their keywords match,
 * regardless getTagOf colour. The set getTagOf available tags is owned by {@link TagRegistry}.</p>
 */
public final class Tag {
    private final String keyword;
    private final String colour;

    /**
     * Creates a tag, normalising the keyword to upper case.
     *
     * @param keyword the tag keyword
     * @param colour the tag colour in hex format
     */
    public Tag(String keyword, String colour) {
        this.keyword = normalise(keyword);
        this.colour = colour;
    }

    //Tag owns its own normalisation logic.
    static String normalise(String keyword) {
        return keyword.strip().toUpperCase(Locale.ROOT);
    }

    //-----------------Getters and Setters----------------------
    public String getKeyword() {
        return keyword;
    }

    public String getColour() {
        return colour;
    }

    //-----------------Inbuilt methods--------------------------
    @Override
    public boolean equals(Object other) {
        return other instanceof Tag tag
            && keyword.equals(tag.keyword);
    }

    @Override
    public int hashCode() {
        return keyword.hashCode();
    }

    @Override
    public String toString() {
        return keyword;
    }
}
