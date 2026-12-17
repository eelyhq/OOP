package org.example;

import java.util.Objects;

/** Heading element (# through ######). */
public final class Heading extends BlockElement {
    private final int level;
    private final InlineElement content;

    /** Creates a heading with level 1..6 and inline content. */
    public Heading(int level, InlineElement content) {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("level must be between 1 and 6");
        }
        Objects.requireNonNull(content, "content must not be null");
        String rendered = content.toMarkdown();
        if (rendered.contains("\n") || rendered.contains("\r")) {
            throw new IllegalArgumentException("heading content must not contain line breaks");
        }
        this.level = level;
        this.content = content;
    }

    /** Creates a heading with level 1..6 and plain text. */
    public Heading(int level, String text) {
        this(level, new Text(text));
    }

    private Heading(Builder builder) {
        this(builder.level, builder.content);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Heading. */
    public static class Builder {
        private int level = 1;
        private InlineElement content;

        /** Sets the heading level (1..6). */
        public Builder level(int level) {
            this.level = level;
            return this;
        }

        /** Sets the heading inline content. */
        public Builder content(InlineElement content) {
            this.content = content;
            return this;
        }

        /** Sets the heading plain text. */
        public Builder content(String text) {
            this.content = new Text(text);
            return this;
        }

        /** Builds the Heading element. */
        public Heading build() {
            return new Heading(this);
        }
    }

    @Override
    public String toMarkdown() {
        return "#".repeat(level) + " " + content.toMarkdown();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Heading other = (Heading) o;
        return level == other.level && Objects.equals(content, other.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(level, content);
    }
}
