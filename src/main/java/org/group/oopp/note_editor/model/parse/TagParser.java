/* (C)2026 */
package org.group.oopp.note_editor.model.parse;

import java.util.Optional;

import org.group.oopp.note_editor.model.tag.Tag;
import org.group.oopp.note_editor.model.tag.TagRegistry;
import org.group.oopp.note_editor.model.segment.SpaceSegment;
import org.group.oopp.note_editor.model.segment.TagSegment;
import org.group.oopp.note_editor.model.segment.TextSegment;
import org.group.oopp.note_editor.model.segment.WordSegment;
import org.group.oopp.note_editor.model.segment.DateSegment;
import org.group.oopp.note_editor.model.segment.InvalidSegment;

/**
 * Splits the text of a note into segments and picks out the tags in it.
 *
 * <p>The parser is stateless, so there is only one instance and it is used as a container for
 * the parse method.</p>
 */
public class TagParser {
    private static TagParser self = null;

    private TagParser() {}

    /** Returns the shared parser instance, creating it the first time it is needed. */
    public static TagParser init() {
        if (self == null) {
            self = new TagParser();
        }
        return self;
    }

    //Reads a run of whitespace starting at startPtr.
    //Returns empty if the character there is not whitespace.
    private static Optional<TextSegment> parseSpaceCharacters(int startPtr, final String text) {
        int ptr = startPtr;

        while (ptr < text.length()) {
            if (!Character.isWhitespace(text.charAt(ptr))) {
                break;
            }
            ptr++;
        }

        if (ptr == startPtr) {
            return Optional.empty();
        }
        else {
            return Optional.of(new SpaceSegment(text.substring(startPtr, ptr)));
        }
    }

    //Reads a run of letters starting at startPtr and checks whether it is a registered tag.
    //Tags are case-sensitive, so only an exact keyword match counts.
    //Returns empty if the letters are not a tag
    private static Optional<TextSegment> parseTag(int startPtr, final String text) {
        int ptr = startPtr;
        StringBuilder sb = new StringBuilder();

        while (ptr < text.length()) {
            char ch = text.charAt(ptr);

            // A tag keyword is letters only; anything else ends the candidate keyword.
            if (!Character.isLetter(ch)) {
                break;
            }

            sb.append(ch);
            ptr++;
        }

        String str = sb.toString();
        Optional<Tag> maybeTag = TagRegistry.getTagOf(str);

        if (maybeTag.isPresent()) {
            return Optional.of(new TagSegment(maybeTag.get(), str));
        } else {
            return Optional.empty();
        }
    }

    //Reads a run of non-whitespace characters starting at startPtr as one word.
    private static Optional<TextSegment> parseWord(int startPtr, final String text) {
        int ptr = startPtr;
        while (ptr < text.length()) {
            if (Character.isWhitespace(text.charAt(ptr))) {
                break;
            }
            ptr++;
        }
        if (ptr == startPtr) {
            return Optional.empty();
        } else {
            return Optional.of(new WordSegment(text.substring(startPtr, ptr)));
        }
    }

    //Tries the parsers in order: whitespace, then a tag, then a word.
    //One of them always succeeds, because parseWord takes any non-whitespace character.
    private static TextSegment parseAny(int startPtr, final String text) throws Exception {
        Optional<TextSegment> result = parseSpaceCharacters(startPtr, text);
        if (result.isPresent()) {
            return result.get();
        }
        result = parseTag(startPtr, text);
        if (result.isPresent()) {
            return result.get();
        }
        result = parseWord(startPtr, text);
        if (result.isPresent()) {
            return result.get();
        }

        throw new Exception("TagParser: Impossible to reach exception.");
    }

    //Reads the text after a DEADLINE tag as one date, up to the end of the line or the next tag.
    //The date is kept as a single segment instead of being split into words.
    private static TextSegment parseDate(int startPtr, final String text) {
        int ptr = startPtr;
        StringBuilder sb = new StringBuilder();
        while (ptr < text.length()) {
            TextSegment segment = null;
            try {
                segment = parseAny(ptr, text);
            } catch (Exception e) {
                // No parser could consume this position; stop reading the date.
                break;
            }
            // A date stays on the same line.
            if (segment instanceof SpaceSegment 
                    && segment.getText().contains("\n")) {
                break;
            }
            // Stop before the next tag; the main loop will parse it next.
            if (segment.getTag().isPresent()) {
                break;
            }
            sb.append(segment.getText());
            ptr += segment.getLength();
        }
        return new DateSegment(sb.toString());
    }

    //Only the text after DEADLINE is treated as a date.
    private static boolean shouldParseDate(Optional<TextSegment> lastSegment) {
        if (!lastSegment.isPresent()) {
            return false;
        }

        if (lastSegment.get().getTag().isPresent()) {
            return lastSegment.get().getTag().get().equals(TagRegistry.DEADLINE);
        }

        return false;
    }

    /**
     * Parses the whole text into segments and collects the tags that appear.
     *
     * @param text the note text to parse
     * @return the tags and segments found in the text
     */
    public static FullParseResult parse(final String text) {
        FullParseResult result = new FullParseResult();
        int ptr = 0;
        TextSegment segment = null;

        boolean hasParsedAWordSegment = false; // true once the current line has a word in it; resets on a newline
        boolean validWordsFinished = false; // true once a tag appears after words on the line; resets on a newline

        while (ptr < text.length()) {
            try {
                //After DEADLINE, the rest of the line (or until the next tag) is the date,
                //so it is parsed as one DateSegment.
                if (shouldParseDate(Optional.ofNullable(segment))) {
                    segment = parseDate(ptr, text);
                }
                else {
                    segment = parseAny(ptr, text);
                }
            }
            catch (Exception e) {
                throw new IllegalStateException("Could not parse text at position " + ptr, e);
            }

            Optional<Tag> maybeTag = segment.getTag();
            //Remember whether this line already contains a word.
            hasParsedAWordSegment |= segment instanceof WordSegment;

            if (maybeTag.isPresent()) {
                //If there was already a word on this line, the valid part of the line is
                //over: words after this tag will be marked invalid.
                validWordsFinished |= hasParsedAWordSegment;
                result.tags.add(maybeTag.get());
            }

            //A newline starts a new line, so the per-line flags go back to their initial state.
            if (segment instanceof SpaceSegment && segment.getText().contains("\n")) {
                hasParsedAWordSegment = false;
                validWordsFinished = false;
            }

            //Once a tag has appeared after some words on this line, later words are
            //wrapped as invalid so the editor can show them differently.
            if (validWordsFinished && segment instanceof WordSegment) {
                result.segments.add(new InvalidSegment(segment));
            }
            else {
                result.segments.add(segment);
            }

            ptr += segment.getLength();
        }

        return result;
    }
}
