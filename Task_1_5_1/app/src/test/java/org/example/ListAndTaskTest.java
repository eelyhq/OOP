package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests for MarkdownList, Task, and TaskList elements. */
class ListAndTaskTest {
    @Test
    void nestedListsAndEquality() {
        MarkdownList sub = MarkdownList.builder().ordered().addItem("sub").build();
        MarkdownList list = MarkdownList.builder().unordered().addItem("item", sub).build();
        assertEquals("- item\n  1. sub", list.toMarkdown());

        MarkdownList same =
                MarkdownList.builder()
                        .type(MarkdownList.Type.UNORDERED)
                        .addItem(new Text("item"), sub)
                        .build();
        assertEquals(list, same);
        assertEquals(list.hashCode(), same.hashCode());
        assertNotEquals(list, sub);
    }

    @Test
    void emptyListAndTwoDigitOrderedIndent() {
        assertEquals("", MarkdownList.builder().build().toMarkdown());
        MarkdownList.Builder builder = MarkdownList.builder().ordered();
        for (int i = 1; i <= 10; i++) {
            MarkdownList sub = (i == 10) ? MarkdownList.builder().addItem("sub").build() : null;
            builder.addItem("i" + i, sub);
        }
        assertTrue(builder.build().toMarkdown().endsWith("10. i10\n    - sub"));
    }

    @Test
    void taskRenderAndSubList() {
        Task done = Task.builder().done().content("Done").build();
        Task undone =
                Task.builder()
                        .undone()
                        .content("Todo")
                        .subList(MarkdownList.builder().addItem("step").build())
                        .build();
        assertEquals("- [x] Done", done.toMarkdown());
        assertEquals("- [ ] Todo\n      - step", undone.toMarkdown());
        assertEquals(done, Task.builder().completed(true).content(new Text("Done")).build());
        assertEquals(done.hashCode(), Task.builder().done().content("Done").build().hashCode());
    }

    @Test
    void taskListRenderAndEquality() {
        TaskList list = TaskList.builder().addTask(true, "A").addTask(false, new Text("B")).build();
        TaskList same =
                TaskList.builder()
                        .addTask(Task.builder().done().content("A").build())
                        .addTask(false, "B")
                        .build();
        assertEquals("- [x] A\n- [ ] B", list.toMarkdown());
        assertEquals("", TaskList.builder().build().toMarkdown());
        assertEquals(list, same);
        assertEquals(list.hashCode(), same.hashCode());
    }
}
