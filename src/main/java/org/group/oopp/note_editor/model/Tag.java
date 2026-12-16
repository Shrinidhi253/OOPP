
package org.group.oopp.note_editor.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class Tag {

    private static final Map<String, Tag> REGISTRY = new LinkedHashMap<>();

    private static final List<String> DEFAULT_KEYWORDS =
        List.of("TODO", "DUE", "DEADLINE", "DECISION", "COMPLETED");

    public static final String CUSTOM_TAG_COLOUR = "#E78AB5";

    public static final Tag TODO = createDefaultTag("TODO", "#ab713c");
    public static final Tag DUE = createDefaultTag("DUE", "#9f3cb0");
    public static final Tag DEADLINE = createDefaultTag("DEADLINE", "#b03c3c");
    public static final Tag DECISION = createDefaultTag("DECISION", "#2f7d95");
    public static final Tag COMPLETED = createDefaultTag("COMPLETED", "#4a7c59");

    private final String keyword;
    private final boolean isDefaultTag;
    private String colour;

    private Tag(String keyword, String colour, boolean isDefaultTag) {
        this.keyword = normalise(keyword);
        this.colour = colour;
        this.isDefaultTag = isDefaultTag;
    }

    private static Tag createDefaultTag(String keyword, String colour) {
        Tag tag = new Tag(keyword, colour, true);
        REGISTRY.put(tag.getKeyword(), tag);
        return tag;
    }

    public static Tag createCustomTag(String keyword, String colour) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Tag name cannot be empty.");
        }

        String key = normalise(keyword);

        if (!key.matches("\\p{L}+")) {
            throw new IllegalArgumentException(
                "Tag names can only contain letters.");
        }

        if (REGISTRY.containsKey(key)) {
            throw new IllegalArgumentException("Tag already exists.");
        }

        Tag tag = new Tag(key, colour, false);
        REGISTRY.put(key, tag);

        return tag;
    }

    /**
     * Returns the default tags used to create a new tags file.
     *
     * @return the default tags
     */
    public static List<Tag> getDefaultTags() {
        return List.of(TODO, DUE, DEADLINE, DECISION, COMPLETED);
    }

    /**
     * Replaces all registered tags with the given, loaded tag tagConfigs.
     *
     * @param tagConfigs the tag tagConfigs to register
     */
    public static void replaceAll(List<TagConfiguration> tagConfigs) {
        REGISTRY.clear();

        for (TagConfiguration tagConfig : tagConfigs) {
            String key = normalise(tagConfig.keyword());
            REGISTRY.put(key, new Tag(key, tagConfig.colour(), isDefaultKeyword(key)));
        }
    }

    private static boolean isDefaultKeyword(String keyword) {
        return DEFAULT_KEYWORDS.contains(keyword);
    }

    public static void removeTag(Tag tag) {

        if (tag == null) {
            return;
        }

        if (tag.isDefaultTag) {
            throw new UnsupportedOperationException(
                "Default tags cannot be deleted.");
        }

        REGISTRY.remove(tag.keyword);
    }

    public boolean isDefaultTag() {
        return isDefaultTag;
    }

    private static String normalise(String keyword) {
        return keyword.strip().toUpperCase(Locale.ROOT);
    }

    public static Optional<Tag> of(String keyword) {
        if (keyword == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(REGISTRY.get(normalise(keyword)));
    }

    public static List<Tag> all() {
        return new ArrayList<>(REGISTRY.values());
    }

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
