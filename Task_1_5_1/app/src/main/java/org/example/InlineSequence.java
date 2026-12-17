package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Sequence of inline elements rendered on one line. */
public final class InlineSequence extends InlineElement {
    private final List<InlineElement> elements;

    private InlineSequence(Builder builder) {
        this.elements = List.copyOf(builder.elements);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for InlineSequence. */
    public static class Builder {
        private final List<InlineElement> elements = new ArrayList<>();

        /** Appends an inline element. */
        public Builder add(InlineElement element) {
            this.elements.add(Objects.requireNonNull(element, "element must not be null"));
            return this;
        }

        /** Appends plain text. */
        public Builder add(String text) {
            return add(new Text(text));
        }

        /** Builds the InlineSequence element. */
        public InlineSequence build() {
            return new InlineSequence(this);
        }
    }

    @Override
    public String toMarkdown() {
        StringBuilder sb = new StringBuilder();
        for (InlineElement element : elements) {
            sb.append(element.toMarkdown());
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        InlineSequence other = (InlineSequence) o;
        return Objects.equals(elements, other.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(elements);
    }
}
