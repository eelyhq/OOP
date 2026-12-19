package org.example;

import java.util.Objects;

/** Task item element (- [ ] ... or - [x] ...). */
public final class Task extends BlockElement {
    private final boolean completed;
    private final Element content;
    private final BlockElement subList;

    private Task(Builder builder) {
        this.completed = builder.completed;
        this.content = Objects.requireNonNull(builder.content, "content must not be null");
        this.subList = builder.subList;
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Task. */
    public static class Builder {
        private boolean completed;
        private Element content;
        private BlockElement subList;

        /** Sets the completion state. */
        public Builder completed(boolean completed) {
            this.completed = completed;
            return this;
        }

        /** Marks the task as completed. */
        public Builder done() {
            this.completed = true;
            return this;
        }

        /** Marks the task as not completed. */
        public Builder undone() {
            this.completed = false;
            return this;
        }

        /** Sets the task content element. */
        public Builder content(Element content) {
            this.content = content;
            return this;
        }

        /** Sets the task plain text. */
        public Builder content(String text) {
            this.content = new Text(text);
            return this;
        }

        /** Sets an optional nested sublist. */
        public Builder subList(BlockElement subList) {
            this.subList = subList;
            return this;
        }

        /** Builds the Task element. */
        public Task build() {
            return new Task(this);
        }
    }

    @Override
    public String toMarkdown() {
        String prefix = completed ? "- [x] " : "- [ ] ";
        StringBuilder sb =
                new StringBuilder(MarkdownUtils.formatIndentedBlock(prefix, content.toMarkdown()));
        if (subList != null) {
            String subMarkdown = subList.toMarkdown();
            if (!subMarkdown.isEmpty()) {
                MarkdownUtils.appendIndentedBlock(sb, " ".repeat(prefix.length()), subMarkdown);
            }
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
        Task other = (Task) o;
        return completed == other.completed
                && Objects.equals(content, other.content)
                && Objects.equals(subList, other.subList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(completed, content, subList);
    }
}
