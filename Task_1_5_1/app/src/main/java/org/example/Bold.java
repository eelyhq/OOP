package org.example;

/** Bold text element (**...**). */
public sealed class Bold extends TextStyle permits Text.Bold {
    /** Creates bold text from an inline element. */
    public Bold(InlineElement content) {
        super(content);
    }

    /** Creates bold text from plain text. */
    public Bold(String text) {
        super(text);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Bold. */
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

        /** Builds the Bold element. */
        public Bold build() {
            return new Bold(content);
        }
    }

    @Override
    protected String getMarker() {
        return "**";
    }

    @Override
    protected Class<? extends TextStyle> getStyleType() {
        return Bold.class;
    }
}
