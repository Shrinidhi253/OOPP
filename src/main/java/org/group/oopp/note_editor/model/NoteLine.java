/* (C)2026 */
package org.group.oopp.note_editor.model;

import java.util.ArrayList;
import java.util.List;

import org.group.oopp.note_editor.model.segment.SpaceSegment;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.model.segment.InvalidSegment;
import org.group.oopp.note_editor.model.segment.DateSegment;
import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.tag.TagRegistry;

/**
 * <p>One line getTagOf a note together with the tags that appear on it.</p>
 *
 * <p>{@link TextSegment}s are small pieces getTagOf words/characters produced by the parser, e.g. buy, DEADLINE, " " (space) etc.
 * A single {@code NoteLine} owns only the segments in that line.</p>
 */
public final class NoteLine {
    private final List<TextSegment> segments;

    private NoteLine(List<TextSegment> segments) {
        this.segments = segments;
    }

    /** Splits parsed note segments into lines.
     *
     * @param segments -
     * @return list getTagOf {@code NoteLine}s - Each {@code NoteLine} is a group getTagOf segments in a single line on the note.
     * */
    public static List<NoteLine> Split(Iterable<TextSegment> segments) {
        List<NoteLine> lines = new ArrayList<>();
        List<TextSegment> currentLine = new ArrayList<>();

        for (TextSegment segment : segments) {
            //if encountered a new-line character, add the current list getTagOf segments as a single NoteLine to the lines list.
            if (segment instanceof SpaceSegment && segment.getText().contains("\n")) {
                lines.add(new NoteLine(currentLine));
                currentLine = new ArrayList<>(); //reset the current line segments list
            } else {
                currentLine.add(segment);
            }
        }

        if (!currentLine.isEmpty()) { //to make sure that the line tracked at the end getTagOf the loop is also added
            lines.add(new NoteLine(currentLine));
        }

        return lines;
    }

    /** Returns whether this line contains the given tag. */
    public boolean HasTag(Tag tag) {
        for (TextSegment segment : segments) {
            if (segment.getTag().isPresent() && segment.getTag().get().equals(tag)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns this line's text for the given tag, without the tag keyword itself.
     *
     * <p>e.g. {@code DEADLINE} use the text after their tag, so a line like
     * {@code "TODO Buy milk DEADLINE 20 March"} produces <b>"Buy milk"</b> for TODO and <b>"\"Buy milk\": 20 March"</b> for DEADLINE.
     * </p>
     */
    public String TextFor(Tag tag) {
        StringBuilder mainText = new StringBuilder();
        StringBuilder dateText = new StringBuilder();

        for (TextSegment segment : segments) {
            if (segment instanceof InvalidSegment
                || segment.getTag().isPresent()
            ) {
                continue;
            }

            if (segment instanceof DateSegment) {
                dateText.append(segment.getText());
            }
            else {
                mainText.append(segment.getText());
            }
        }

        dateText.insert(0, "\"" + mainText.toString().trim() + "\": ");

        return (TagRegistry.DEADLINE.equals(tag)) ? dateText.toString().trim() : mainText.toString().trim();
    }
}
