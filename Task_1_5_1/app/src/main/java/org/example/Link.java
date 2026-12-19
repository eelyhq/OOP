package org.example;

import java.util.Objects;

/** Hyperlink element ([text](url) or [text](url "title")). */
public final class Link extends InlineElement {
    private final InlineElement text;
    private final String url;
    private final String title;

    private Link(Builder builder) {
        this.text = Objects.requireNonNull(builder.text, "text must not be null");
        String renderedText = MarkdownUtils.normalizeLineEndings(this.text.toMarkdown());
        if (renderedText.contains("\n\n")) {
            throw new IllegalArgumentException("link text must not contain blank lines");
        }
        this.url = MarkdownUtils.validateUrl(builder.url);
        this.title = MarkdownUtils.normalizeTitle(builder.title);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Link. */
    public static class Builder {
        private InlineElement text;
        private String url;
        private String title;

        /** Sets the link label element. */
        public Builder text(InlineElement text) {
            this.text = text;
            return this;
        }

        /** Sets the link label as plain text. */
        public Builder text(String text) {
            this.text = new Text(text);
            return this;
        }

        /** Sets the link URL. */
        public Builder url(String url) {
            this.url = url;
            return this;
        }

        /** Sets the optional link title. */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /** Builds the Link element. */
        public Link build() {
            return new Link(this);
        }
    }

    @Override
    public String toMarkdown() {
        String dest = MarkdownUtils.formatDestination(url);
        if (title != null) {
            return "[" + text.toMarkdown() + "](" + dest + " \""
                    + MarkdownUtils.escapeTitle(title) + "\")";
        }
        return "[" + text.toMarkdown() + "](" + dest + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Link other = (Link) o;
        return Objects.equals(text, other.text)
                && Objects.equals(url, other.url)
                && Objects.equals(title, other.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, url, title);
    }
}
