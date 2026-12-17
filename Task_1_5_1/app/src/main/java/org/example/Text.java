package org.example;

import java.util.Objects;

/** Plain text element and nested text style aliases. */
public final class Text extends InlineElement {
    private final String content;

    /** Creates a plain text element. */
    public Text(String content) {
        this.content = Objects.requireNonNull(content, "content must not be null");
    }

    private Text(Builder builder) {
        this(builder.content);
    }

    /** Builder for Text. */
    public static class Builder {
        private String content;

        /** Sets the text content. */
        public Builder content(String content) {
            this.content = content;
            return this;
        }

        /** Builds the Text element. */
        public Text build() {
            return new Text(this);
        }
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Bold text alias nested under Text. */
    public static final class Bold extends org.example.Bold {
        /** Creates bold text from an inline element. */
        public Bold(InlineElement content) {
            super(content);
        }

        /** Creates bold text from plain text. */
        public Bold(String text) {
            super(text);
        }
    }

    /** Italic text alias nested under Text. */
    public static final class Italic extends org.example.Italic {
        /** Creates italic text from an inline element. */
        public Italic(InlineElement content) {
            super(content);
        }

        /** Creates italic text from plain text. */
        public Italic(String text) {
            super(text);
        }
    }

    /** Strikethrough text alias nested under Text. */
    public static final class Strikethrough extends org.example.Strikethrough {
        /** Creates strikethrough text from an inline element. */
        public Strikethrough(InlineElement content) {
            super(content);
        }

        /** Creates strikethrough text from plain text. */
        public Strikethrough(String text) {
            super(text);
        }
    }

    /** Inline code alias nested under Text. */
    public static final class InlineCode extends org.example.InlineCode {
        /** Creates an inline code element. */
        public InlineCode(String code) {
            super(code);
        }
    }

    @Override
    public String toMarkdown() {
        return content;
    }

    @Override
    public int hashCode() {
        return Objects.hash(content);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Text other = (Text) o;
        return Objects.equals(this.content, other.content);
    }
}
