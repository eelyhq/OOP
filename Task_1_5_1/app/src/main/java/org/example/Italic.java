package org.example;

/** Italic text element (*...*). */
public sealed class Italic extends TextStyle permits Text.Italic {
    /** Creates italic text from an inline element. */
    public Italic(InlineElement content) {
        super(content);
    }

    /** Creates italic text from plain text. */
    public Italic(String text) {
        super(text);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Italic. */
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

        /** Builds the Italic element. */
        public Italic build() {
            return new Italic(content);
        }
    }

    @Override
    protected String getMarker() {
        return "*";
    }

    @Override
    protected String getMarkerFor(String innerRendered) {
        boolean singleStarEdge =
                (innerRendered.startsWith("*") && !innerRendered.startsWith("**"))
                        || (innerRendered.endsWith("*") && !innerRendered.endsWith("**"));
        boolean singleUnderscoreEdge =
                (innerRendered.startsWith("_") && !innerRendered.startsWith("__"))
                        || (innerRendered.endsWith("_") && !innerRendered.endsWith("__"));
        if (singleStarEdge && !singleUnderscoreEdge) {
            return "_";
        }
        return "*";
    }

    @Override
    protected Class<? extends TextStyle> getStyleType() {
        return Italic.class;
    }
}
