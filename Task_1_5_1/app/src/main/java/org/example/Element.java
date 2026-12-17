package org.example;

/** Base class for all Markdown elements. */
public abstract class Element {
    /** Serializes this element into Markdown. */
    public abstract String toMarkdown();

    @Override
    public abstract int hashCode();

    @Override
    public abstract boolean equals(Object o);

    @Override
    public String toString() {
        return toMarkdown();
    }
}
