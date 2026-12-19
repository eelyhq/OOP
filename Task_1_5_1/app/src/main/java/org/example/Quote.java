package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Block quote element (> ...). */
public final class Quote extends BlockElement {
    private final List<Element> elements;

    private Quote(Builder builder) {
        this.elements = List.copyOf(builder.elements);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Quote. */
    public static class Builder {
        private final List<Element> elements = new ArrayList<>();

        /** Adds a Markdown element. */
        public Builder add(Element element) {
            this.elements.add(Objects.requireNonNull(element, "element must not be null"));
            return this;
        }

        /** Adds plain text. */
        public Builder add(String text) {
            return add(new Text(text));
        }

        /** Builds the Quote element. */
        public Quote build() {
            return new Quote(this);
        }
    }

    @Override
    public String toMarkdown() {
        List<String> rawBlocks = new ArrayList<>(elements.size());
        for (Element element : elements) {
            String rendered = MarkdownUtils.normalizeLineEndings(element.toMarkdown());
            if (!rendered.isEmpty()) {
                rawBlocks.add(rendered);
            }
        }
        if (rawBlocks.isEmpty()) {
            return "";
        }
        String joined = String.join("\n\n", rawBlocks);
        String[] lines = joined.split("\n", -1);
        List<String> quotedLines = new ArrayList<>(lines.length);
        for (String line : lines) {
            quotedLines.add(line.isEmpty() ? ">" : "> " + line);
        }
        return String.join("\n", quotedLines);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Quote other = (Quote) o;
        return Objects.equals(elements, other.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(elements);
    }
}
