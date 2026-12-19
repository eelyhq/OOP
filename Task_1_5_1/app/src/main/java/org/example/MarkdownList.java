package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Ordered or unordered Markdown list with optional nested sublists. */
public final class MarkdownList extends BlockElement {
    /** List ordering type. */
    public enum Type {
        UNORDERED,
        ORDERED
    }

    /** Single list item with content and optional nested block sublist. */
    public record Item(Element content, BlockElement subList) {
        /** Validates item fields. */
        public Item {
            Objects.requireNonNull(content, "content must not be null");
        }
    }

    private final Type type;
    private final List<Item> items;

    private MarkdownList(Builder builder) {
        this.type = Objects.requireNonNull(builder.type, "type must not be null");
        this.items = List.copyOf(builder.items);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for MarkdownList. */
    public static class Builder {
        private Type type = Type.UNORDERED;
        private final List<Item> items = new ArrayList<>();

        /** Sets the list type. */
        public Builder type(Type type) {
            this.type = Objects.requireNonNull(type, "type must not be null");
            return this;
        }

        /** Configures the list as ordered. */
        public Builder ordered() {
            this.type = Type.ORDERED;
            return this;
        }

        /** Configures the list as unordered. */
        public Builder unordered() {
            this.type = Type.UNORDERED;
            return this;
        }

        /** Adds an item from an element. */
        public Builder addItem(Element content) {
            return addItem(content, null);
        }

        /** Adds an item from plain text. */
        public Builder addItem(String text) {
            return addItem(new Text(text), null);
        }

        /** Adds an item with a nested sublist. */
        public Builder addItem(Element content, BlockElement subList) {
            this.items.add(new Item(content, subList));
            return this;
        }

        /** Adds a plain-text item with a nested sublist. */
        public Builder addItem(String text, BlockElement subList) {
            return addItem(new Text(text), subList);
        }

        /** Builds the MarkdownList element. */
        public MarkdownList build() {
            return new MarkdownList(this);
        }
    }

    @Override
    public String toMarkdown() {
        if (items.isEmpty()) {
            return "";
        }
        List<String> formattedItems = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            String prefix = (type == Type.ORDERED) ? ((i + 1) + ". ") : "- ";
            String indent = " ".repeat(prefix.length());

            StringBuilder sb =
                    new StringBuilder(
                            MarkdownUtils.formatIndentedBlock(prefix, item.content().toMarkdown()));

            if (item.subList() != null) {
                String subMarkdown = item.subList().toMarkdown();
                if (!subMarkdown.isEmpty()) {
                    MarkdownUtils.appendIndentedBlock(sb, indent, subMarkdown);
                }
            }
            formattedItems.add(sb.toString());
        }
        return String.join("\n", formattedItems);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MarkdownList other = (MarkdownList) o;
        return type == other.type && Objects.equals(items, other.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, items);
    }
}
