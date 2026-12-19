package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Document container joining block elements with blank lines. */
public final class Document extends BlockElement {
    private final List<Element> elements;

    private Document(Builder builder) {
        this.elements = List.copyOf(builder.elements);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Document. */
    public static class Builder {
        private final List<Element> elements = new ArrayList<>();

        /** Appends a Markdown element. */
        public Builder add(Element element) {
            this.elements.add(Objects.requireNonNull(element, "element must not be null"));
            return this;
        }

        /** Appends a plain text block. */
        public Builder add(String text) {
            return add(new Text(text));
        }

        /** Builds the Document element. */
        public Document build() {
            return new Document(this);
        }
    }

    @Override
    public String toMarkdown() {
        List<String> parts = new ArrayList<>(elements.size());
        for (Element element : elements) {
            String rendered = element.toMarkdown();
            if (!rendered.isEmpty()) {
                parts.add(rendered);
            }
        }
        return String.join("\n\n", parts);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Document other = (Document) o;
        return Objects.equals(elements, other.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(elements);
    }
}
