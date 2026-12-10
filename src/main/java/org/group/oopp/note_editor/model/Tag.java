/* (C)2026 */
package org.group.oopp.note_editor.model;

import java.util.*;

/**
 * A Tag that can appear inside a note.
 *
 * <p>Every Tag is identified by its keyword and colour</p>
 */
public final class Tag {

    //Declared before the constants: static fields initialise in textual order.
    private static final Map<String, Tag> REGISTRY = new HashMap<>();

    // Built-in tags: always exist and cannot be removed.
    public static final Tag TODO = createDefaultTag("TODO", "#ab713c");
    public static final Tag DUE = createDefaultTag("DUE", "#9f3cb0");
    public static final Tag DEADLINE = createDefaultTag("DEADLINE", "#b03c3c");
    public static final Tag DECISION = createDefaultTag("DECISION", "#2f7d95");
    public static final Tag COMPLETED = createDefaultTag("COMPLETED", "#4a7c59");

    private final String keyword;
    private final boolean isDefaultTag; //true if the tag is one of the default TODO, DUE, DEADLINE, etc
    private String colour;

    /**
     * <p>Private Tag constructor which takes the following parameters</p>
     * @param keyword the keyword that needs to be recognised as tag
     * @param colour the colour associated with the tag
     * @param isDefaultTag states whether the Tag being created is one of the default ones (TODO, DUE, DEADLINE, DECISION, COMPLETED)
     * */
    private Tag(final String keyword, final String colour, final boolean isDefaultTag) {
        this.keyword = normalise(keyword);
        this.colour = colour;
        this.isDefaultTag = isDefaultTag;
    }


    /**
     * <p>Helper method to create a default {@code Tag} object</p>
     * @return Returns the created default {@code Tag}
     * */
    private static Tag createDefaultTag(final String keyword, final String colour) {
        Tag tag = new Tag(keyword, colour, true);
        REGISTRY.put(tag.getKeyword(), tag);
        return tag;
    }

    /**
     * <p>Helper method to create a custom {@code Tag} object</p>
     * @return  Returns the created custom {@code Tag}
     */
    public static Tag createCustomTag(final String keyword, final String colour) {
        String key = normalise(keyword);

        //If the tag exists already, return it
        Tag existing = REGISTRY.get(key);
        if (existing != null) {
            return existing;
        }
        //Otherwise, create a new custom tag and add it to the registery
        Tag tag = new Tag(key, colour, false);
        REGISTRY.put(key, tag);
        return tag;
    }

    /**Removes a custom tag. Attempt to delete default tags throw an error.
     * @throws {@code UnsupportedOperationsException} if a default tag is tried to remove
     * */
    static void removeTag(final Tag tag) throws UnsupportedOperationException{
        if (!tag.isDefaultTag) {
            REGISTRY.remove(tag.keyword);
            return;
        }
        throw new UnsupportedOperationException("You cannot delete a default tag");

    }


    /**Helper method to remove leading/ trailing whitespaces and convert the keyword to uppercase
     * */
    private static String normalise(final String rawKeyword) {
        return rawKeyword.strip().toUpperCase(Locale.ROOT);
    }

    /**
     * <p>Look up a tag based on its String keyword.</p>
     *
     * Returns an empty {@code Optional} if the keyword is null or
     * no tag with that keyword has been registered.</p>
     *
     * @param keyword the keyword as it appears in the note text
     * @return the matching tag, or empty if none is registered
     * */
    public static Optional<Tag> of(final String keyword) {
        if (keyword == null) {
            return Optional.empty();
        }
        //Return the keyword's tag if it exists otherwise Optional.empty()
        return Optional.ofNullable(REGISTRY.get(normalise(keyword)));
    }

    /**
     * <p>Returns every registered tag (default and custom).</p>
     *
     * <p>Used by the views wherever they used to iterate over the enum with
     * {@code Tag.values()}.</p>
     *
     * @return a copy of the registered tags
     * */
    public static List<Tag> all() {
        return new ArrayList<>(REGISTRY.values());
    }

    //Getters and setters
    public void setColour(String colour) {
        this.colour = colour;
    }
    public String getKeyword() {
        return keyword;
    }

    public String getColour() {
        return colour;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Tag tag && keyword.equals(tag.keyword);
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
