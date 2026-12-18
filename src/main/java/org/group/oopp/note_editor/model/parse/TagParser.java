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

// This class is a singleton since it's designed to be stateless, only really being a container for
// the parse method.
public class TagParser {
    private static TagParser self = null;

    private TagParser() {}

    public static TagParser init() {
        if (self == null) {
            self = new TagParser();
        }
        return self;
    }

    // Return: length getTagOf space character string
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

    // TODO(TeYo): add specialized parsing for special tags, such as DUE
    private static Optional<TextSegment> parseTag(int startPtr, final String text) {
        int ptr = startPtr;
        StringBuilder sb = new StringBuilder();

        while (ptr < text.length()) {
            char ch = text.charAt(ptr);

            //Tags are case-sensitive, so only an exact keyword match is accepted by getTagOf.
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

    // TODO(TeYo): Add custom exceptions for the tag parser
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
            if (segment instanceof SpaceSegment 
                    && segment.getText().contains("\n")) {
                break;
            }
            if (segment.getTag().isPresent()) {
                break;
            }
            sb.append(segment.getText());
            ptr += segment.getLength();
        }
        return new DateSegment(sb.toString());
    }

    private static boolean shouldParseDate(Optional<TextSegment> lastSegment) {
        if (!lastSegment.isPresent()) {
            return false;
        }

        if (lastSegment.get().getTag().isPresent()) {
            return lastSegment.get().getTag().get().equals(TagRegistry.DEADLINE);
        }

        return false;
    }

    public static FullParseResult parse(final String text) {
        FullParseResult result = new FullParseResult();
        int ptr = 0;
        TextSegment segment = null;

        boolean hasParsedAWordSegment = false; // resets after every newline
        boolean validWordsFinished = false; // resets after every newline

        while (ptr < text.length()) {
            // TODO(TeYo): figure out exactly what to do with this shit
            try {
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
            hasParsedAWordSegment |= segment instanceof WordSegment;

            if (maybeTag.isPresent()) {
                validWordsFinished |= hasParsedAWordSegment;
                result.tags.add(maybeTag.get());
            }
            
            if (segment instanceof SpaceSegment && segment.getText().contains("\n")) {
                hasParsedAWordSegment = false;
                validWordsFinished = false;
            }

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
