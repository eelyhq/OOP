package org.example;

/** Strikethrough text element (~~...~~). */
public sealed class Strikethrough extends TextStyle permits Text.Strikethrough {
    /** Creates strikethrough text from an inline element. */
    public Strikethrough(InlineElement content) {
        super(content);
    }

    /** Creates strikethrough text from plain text. */
    public Strikethrough(String text) {
        super(text);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Strikethrough. */
    public static class Builder {
        private InlineElement content;

        /** Sets the inline content. */
        public Builder content(InlineElement content) {
            this.content = content;
            return this;
        }

        /** Sets the plain text content. */
        public Builder content(String text) {
            this.content = new Text(text);
            return this;
        }

        /** Builds the Strikethrough element. */
        public Strikethrough build() {
            return new Strikethrough(content);
        }
    }

    @Override
    protected String getMarker() {
        return "~~";
    }

    @Override
    protected Class<? extends TextStyle> getStyleType() {
        return Strikethrough.class;
    }
}
