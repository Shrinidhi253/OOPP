/* (C)2026 */
package org.group.oopp.note_editor.model.tag;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * <p>Facade over the tags in memory.</p>
 *
 * <p>All tag lookup, creation, removal and replacement goes through this class. It hides the
 * backing map, keyword normalisation and the seeding of the default tags, so parsers and views
 * only need to ask by keyword or iterate over the registered tags.</p>
 *
 * <p>Tags in this class only have runtime-persistence</p>
 */
public final class TagRegistry {
    //Registry storing both default and customised tags, which gets populated by TagFileService after loading tags file
    private static final Map<String, Tag> REGISTRY = new LinkedHashMap<>();

    //The default tags
    public static final Tag TODO = createDefaultTag("TODO", "#ab713c");
    public static final Tag DEADLINE = createDefaultTag("DEADLINE", "#b03c3c");
    public static final Tag DECISION = createDefaultTag("DECISION", "#2f7d95");
    public static final Tag COMPLETED = createDefaultTag("COMPLETED", "#4a7c59");

    private TagRegistry() {}

    //Used to create one of the TODO, DEADLINE, DECISION, COMPLETED tags
    private static Tag createDefaultTag(String keyword, String colour) {
        Tag tag = new Tag(keyword, colour);
        REGISTRY.put(tag.getKeyword(), tag);
        return tag;
    }

    /**
     * Creates and registers a new tag.
     *
     * @param keyword the tag name; only letters are allowed
     * @param colour the tag colour in hex format
     * @return the new tag
     * @throws IllegalArgumentException if the keyword is blank, contains non-letters, or already exists
     */
    public static Tag createCustomTag(String keyword, String colour) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Tag name cannot be empty.");
        }

        //Use the tag's own normalisation
        String key = Tag.normalise(keyword);

        //Valid keywords contain only single words with only letters.
        String validKeywordRegex = "\\p{L}+";

        //Error if the custom tags contain non-letter characters
        if (!key.matches(validKeywordRegex)) {
            throw new IllegalArgumentException("Tag names can only contain letters.");
        }

        //Check for duplicate tags
        if (REGISTRY.containsKey(key)) {
            throw new IllegalArgumentException("Tag already exists.");
        }

        Tag tag = new Tag(key, colour);
        REGISTRY.put(key, tag);

        return tag;
    }

    /**
     * Removes the tag from the in-memory registry.
     * DEADLINE is kept because dates in notes are parsed after it.
     *
     * @param tag the tag to remove; ignored if null
     * @throws IllegalArgumentException if the tag is DEADLINE
     */
    public static void removeTag(Tag tag) {
        if (tag == null) { return; }

        if (DEADLINE.equals(tag)) {
            throw new IllegalArgumentException("DEADLINE cannot be deleted.");
        }

        REGISTRY.remove(tag.getKeyword());
    }

    /**
     * Replaces all tags in the registry with the tags loaded from tags.csv.
     *
     * @param tags the tags to register
     */
    public static void replaceAll(List<Tag> tags) {
        REGISTRY.clear();

        for (Tag tag : tags) {
            REGISTRY.put(tag.getKeyword(), tag);
        }
    }

    /**
     * Returns the default tags. Used to create tags.csv file for the first time.
     *
     * @return the default tags (TODO, DEADLINE, DECISION, COMPLETED)
     */
    public static List<Tag> getDefaultTags() {
        return List.of(TODO, DEADLINE, DECISION, COMPLETED);
    }

    /**
     * Returns the {@link Tag} object associated with the keyword.
     * The lookup is case-sensitive and expects the normalised (upper-case) keyword.
     *
     * @param keyword the keyword to look up
     * @return the matching tag, or empty if none is registered
     */
    public static Optional<Tag> getTagOf(String keyword) {
        if (keyword == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(REGISTRY.get(keyword));
    }

    /**
     * Returns all tags in the registry, both default and custom ones.
     *
     * @return the registered tags
     */
    public static List<Tag> getAllTags() {
        return new ArrayList<>(REGISTRY.values());
    }
}
