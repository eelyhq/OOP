package org.example;

import java.util.Objects;

/** Image element (![alt](url) or ![alt](url "title")). */
public final class Image extends InlineElement {
    private final String alt;
    private final String url;
    private final String title;

    /** Creates an image with alt text and URL. */
    public Image(String alt, String url) {
        this(builder().alt(alt).url(url));
    }

    private Image(Builder builder) {
        this.alt = Objects.requireNonNull(builder.alt, "alt must not be null");
        if (this.alt.contains("\n") || this.alt.contains("\r")) {
            throw new IllegalArgumentException("alt must not contain line breaks");
        }
        this.url = MarkdownUtils.validateUrl(builder.url);
        this.title = MarkdownUtils.normalizeTitle(builder.title);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Image. */
    public static class Builder {
        private String alt = "";
        private String url;
        private String title;

        /** Sets the alternative text. */
        public Builder alt(String alt) {
            this.alt = Objects.requireNonNull(alt, "alt must not be null");
            return this;
        }

        /** Sets the image URL. */
        public Builder url(String url) {
            this.url = url;
            return this;
        }

        /** Sets the optional image title. */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /** Builds the Image element. */
        public Image build() {
            return new Image(this);
        }
    }

    private static String escapeAlt(String alt) {
        if (MarkdownUtils.hasBalancedBrackets(alt, '[', ']')) {
            return alt;
        }
        return alt.replace("[", "\\[").replace("]", "\\]");
    }

    @Override
    public String toMarkdown() {
        String renderedAlt = escapeAlt(alt);
        String dest = MarkdownUtils.formatDestination(url);
        if (title != null) {
            return "![" + renderedAlt + "](" + dest + " \"" + MarkdownUtils.escapeTitle(title)
                    + "\")";
        }
        return "![" + renderedAlt + "](" + dest + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Image other = (Image) o;
        return Objects.equals(alt, other.alt)
                && Objects.equals(url, other.url)
                && Objects.equals(title, other.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(alt, url, title);
    }
}
