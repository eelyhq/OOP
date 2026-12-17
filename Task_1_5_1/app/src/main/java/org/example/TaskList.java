package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** List of Markdown Task items. */
public final class TaskList extends BlockElement {
    private final List<Task> tasks;

    private TaskList(Builder builder) {
        this.tasks = List.copyOf(builder.tasks);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for TaskList. */
    public static class Builder {
        private final List<Task> tasks = new ArrayList<>();

        /** Adds a Task item. */
        public Builder addTask(Task task) {
            this.tasks.add(Objects.requireNonNull(task, "task must not be null"));
            return this;
        }

        /** Adds a task with completion state and content element. */
        public Builder addTask(boolean completed, Element content) {
            return addTask(Task.builder().completed(completed).content(content).build());
        }

        /** Adds a task with completion state and plain text. */
        public Builder addTask(boolean completed, String text) {
            return addTask(Task.builder().completed(completed).content(text).build());
        }

        /** Builds the TaskList element. */
        public TaskList build() {
            return new TaskList(this);
        }
    }

    @Override
    public String toMarkdown() {
        List<String> lines = new ArrayList<>(tasks.size());
        for (Task task : tasks) {
            lines.add(task.toMarkdown());
        }
        return String.join("\n", lines);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TaskList other = (TaskList) o;
        return Objects.equals(tasks, other.tasks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tasks);
    }
}
