package org.example;

import java.util.Objects;

/** Base class for styled inline text (bold, italic, strikethrough). */
public abstract class TextStyle extends InlineElement {
    private final InlineElement content;

    /** Creates a styled wrapper around an inline element. */
    protected TextStyle(InlineElement content) {
        this.content = Objects.requireNonNull(content, "content must not be null");
    }

    /** Creates a styled wrapper around plain text. */
    protected TextStyle(String text) {
        this(new Text(text));
    }

    /** Returns the wrapped inline element. */
    protected final InlineElement getContent() {
        return content;
    }

    /** Returns the Markdown marker for this style. */
    protected abstract String getMarker();

    /** Returns the canonical style class used in equals. */
    protected abstract Class<? extends TextStyle> getStyleType();

    /** Selects the marker for the given inner Markdown. */
    protected String getMarkerFor(String innerRendered) {
        return getMarker();
    }

    @Override
    public final String toMarkdown() {
        String rendered = content.toMarkdown();
        if (rendered.isEmpty()) {
            return "";
        }
        int start = 0;
        while (start < rendered.length() && Character.isWhitespace(rendered.charAt(start))) {
            start++;
        }
        if (start == rendered.length()) {
            return rendered;
        }
        int end = rendered.length();
        while (end > start && Character.isWhitespace(rendered.charAt(end - 1))) {
            end--;
        }
        String inner = rendered.substring(start, end);
        String marker = getMarkerFor(inner);
        return rendered.substring(0, start) + marker + inner + marker + rendered.substring(end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getStyleType(), content);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TextStyle other)) {
            return false;
        }
        return getStyleType() == other.getStyleType() && Objects.equals(content, other.content);
    }
}
