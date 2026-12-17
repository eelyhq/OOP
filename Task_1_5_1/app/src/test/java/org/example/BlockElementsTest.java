package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests for block-level Markdown elements. */
class BlockElementsTest {
    @Test
    void testHeading() {
        Heading h1 = new Heading(1, "Title");
        Heading h1Built = Heading.builder().level(1).content("Title").build();
        Heading h3 =
                Heading.builder()
                        .level(3)
                        .content(
                                InlineSequence.builder()
                                        .add("Hello ")
                                        .add(new Text.Bold("World"))
                                        .build())
                        .build();

        assertEquals("# Title", h1.toMarkdown());
        assertEquals("### Hello **World**", h3.toMarkdown());
        assertEquals(h1, h1Built);
        assertEquals(h1.hashCode(), h1Built.hashCode());
        assertNotEquals(h1, new Heading(2, "Title"));

        assertThrows(IllegalArgumentException.class, () -> new Heading(0, "bad"));
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, "bad"));
        assertThrows(IllegalArgumentException.class, () -> new Heading(1, "line1\nline2"));
        assertThrows(NullPointerException.class, () -> new Heading(1, (InlineElement) null));
    }

    @Test
    void testCodeBlock() {
        CodeBlock javaBlock =
                CodeBlock.builder().language("java").code("System.out.println(1);").build();
        CodeBlock paddedLang =
                CodeBlock.builder().language("  java  ").code("System.out.println(1);").build();

        assertEquals("```java\nSystem.out.println(1);\n```", javaBlock.toMarkdown());
        assertEquals(javaBlock, paddedLang);
        assertEquals(javaBlock.hashCode(), paddedLang.hashCode());

        CodeBlock noLang = CodeBlock.builder().code("x").build();
        CodeBlock blankLang = CodeBlock.builder().language("   ").code("x").build();
        assertEquals("```\nx\n```", noLang.toMarkdown());
        assertEquals(noLang, blankLang);
        assertEquals(noLang.hashCode(), blankLang.hashCode());

        CodeBlock trailingNewline =
                CodeBlock.builder().language("java").code("int x = 1;\n").build();
        assertEquals("```java\nint x = 1;\n```", trailingNewline.toMarkdown());

        CodeBlock nestedFences = CodeBlock.builder().code("```\ncode\n```").build();
        assertEquals("````\n```\ncode\n```\n````", nestedFences.toMarkdown());

        CodeBlock empty = CodeBlock.builder().code("").build();
        assertEquals("```\n```", empty.toMarkdown());

        assertThrows(NullPointerException.class, () -> CodeBlock.builder().build());
        assertThrows(
                IllegalArgumentException.class,
                () -> CodeBlock.builder().code("x").language("ja\nva").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> CodeBlock.builder().code("x").language("ja`va").build());
    }

    @Test
    void testQuote() {
        MarkdownList list = MarkdownList.builder().addItem("item 1").addItem("item 2").build();
        Quote quote =
                Quote.builder()
                        .add(new Heading(2, "Note"))
                        .add(list)
                        .add(MarkdownList.builder().build())
                        .add("After list")
                        .build();

        String expected =
                """
                > ## Note
                >
                > - item 1
                > - item 2
                >
                > After list""";
        assertEquals(expected, quote.toMarkdown());
        assertEquals("", Quote.builder().build().toMarkdown());

        Quote nested = Quote.builder().add(Quote.builder().add("inner").build()).build();
        assertEquals("> > inner", nested.toMarkdown());

        Quote q1 = Quote.builder().add("a").build();
        Quote q2 = Quote.builder().add(new Text("a")).build();
        assertEquals(q1, q2);
        assertEquals(q1.hashCode(), q2.hashCode());
    }

    @Test
    void testMarkdownList() {
        MarkdownList sub =
                MarkdownList.builder().ordered().addItem("sub 1").addItem("sub 2").build();
        MarkdownList root =
                MarkdownList.builder()
                        .unordered()
                        .addItem("first", sub)
                        .addItem(CodeBlock.builder().language("sh").code("echo 1").build())
                        .build();

        String expected =
                """
                - first
                  1. sub 1
                  2. sub 2
                - ```sh
                  echo 1
                  ```""";
        assertEquals(expected, root.toMarkdown());

        MarkdownList.Builder tenItems = MarkdownList.builder().ordered();
        for (int i = 1; i <= 10; i++) {
            if (i == 10) {
                tenItems.addItem("ten", MarkdownList.builder().addItem("nested").build());
            } else {
                tenItems.addItem("item " + i);
            }
        }
        String tenMd = tenItems.build().toMarkdown();
        assertEquals(true, tenMd.endsWith("10. ten\n    - nested"));

        assertEquals("", MarkdownList.builder().build().toMarkdown());
        MarkdownList listA =
                MarkdownList.builder().type(MarkdownList.Type.ORDERED).addItem("a").build();
        MarkdownList listB = MarkdownList.builder().ordered().addItem("a").build();
        assertEquals(listA, listB);
        assertEquals(listA.hashCode(), listB.hashCode());
        assertNotEquals(listA, MarkdownList.builder().unordered().addItem("a").build());
    }

    @Test
    void testTaskAndTaskList() {
        Task done = Task.builder().done().content("Write tests").build();
        Task undone =
                Task.builder()
                        .undone()
                        .content(
                                InlineSequence.builder()
                                        .add("Fix ")
                                        .add(new InlineCode("Table"))
                                        .build())
                        .subList(MarkdownList.builder().addItem("subtask").build())
                        .build();

        assertEquals("- [x] Write tests", done.toMarkdown());
        assertEquals("- [ ] Fix `Table`\n      - subtask", undone.toMarkdown());

        TaskList tasks =
                TaskList.builder()
                        .addTask(done)
                        .addTask(false, "Review")
                        .build();
        assertEquals("- [x] Write tests\n- [ ] Review", tasks.toMarkdown());
        assertEquals("", TaskList.builder().build().toMarkdown());

        TaskList same =
                TaskList.builder()
                        .addTask(true, "Write tests")
                        .addTask(false, new Text("Review"))
                        .build();
        assertEquals(tasks, same);
        assertEquals(tasks.hashCode(), same.hashCode());
    }

    @Test
    void testDocument() {
        Document doc =
                Document.builder()
                        .add(new Heading(1, "Overview"))
                        .add(
                                InlineSequence.builder()
                                        .add("Text with ")
                                        .add(new Image("img", "a.png"))
                                        .build())
                        .add(Quote.builder().build())
                        .add(CodeBlock.builder().code("x = 1").build())
                        .build();

        String expected =
                """
                # Overview

                Text with ![img](a.png)

                ```
                x = 1
                ```""";
        assertEquals(expected, doc.toMarkdown());

        Document same =
                Document.builder()
                        .add(Heading.builder().level(1).content("Overview").build())
                        .add(
                                InlineSequence.builder()
                                        .add("Text with ")
                                        .add(Image.builder().alt("img").url("a.png").build())
                                        .build())
                        .add(Quote.builder().build())
                        .add(CodeBlock.builder().code("x = 1").build())
                        .build();
        assertEquals(doc, same);
        assertEquals(doc.hashCode(), same.hashCode());
    }
}
