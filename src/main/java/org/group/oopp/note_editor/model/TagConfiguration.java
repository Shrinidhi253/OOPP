package org.group.oopp.note_editor.model;

/**
 * A saved tag as read from or written to the tags file.
 *
 * @param keyword the tag keyword
 * @param colour the tag colour in hex format
 */
public record TagConfiguration(String keyword, String colour) {}
