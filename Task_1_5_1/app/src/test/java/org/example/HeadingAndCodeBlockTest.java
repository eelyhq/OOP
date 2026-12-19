package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests for Heading and CodeBlock elements. */
class HeadingAndCodeBlockTest {
    @Test
    void headingRenderAndEquals() {
        Heading h1 = new Heading(1, "Title");
        Heading h1Built = Heading.builder().level(1).content("Title").build();
        Heading h3 = Heading.builder().level(3).content(new Bold("B")).build();

        assertEquals("# Title", h1.toMarkdown());
        assertEquals("### **B**", h3.toMarkdown());
        assertEquals(h1, h1Built);
        assertEquals(h1.hashCode(), h1Built.hashCode());
        assertNotEquals(h1, new Heading(2, "Title"));
    }

    @Test
    void headingRejectsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> new Heading(0, "x"));
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, "x"));
        assertThrows(IllegalArgumentException.class, () -> new Heading(1, "a\nb"));
        assertThrows(NullPointerException.class, () -> new Heading(1, (InlineElement) null));
    }

    @Test
    void codeBlockLanguageAndNewlines() {
        CodeBlock c1 = CodeBlock.builder().language("java").code("int x = 1;").build();
        CodeBlock c2 = CodeBlock.builder().language("  java  ").code("int x = 1;").build();
        assertEquals("```java\nint x = 1;\n```", c1.toMarkdown());
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());

        assertEquals(
                "```java\nint x = 1;\n```",
                CodeBlock.builder().language("java").code("int x = 1;\n").build().toMarkdown());
        assertEquals("```\n```", CodeBlock.builder().code("").build().toMarkdown());
        assertEquals(
                CodeBlock.builder().code("x").build(),
                CodeBlock.builder().language(" ").code("x").build());
    }

    @Test
    void codeBlockDynamicFenceAndValidation() {
        assertEquals(
                "````\n```\nx\n```\n````",
                CodeBlock.builder().code("```\nx\n```").build().toMarkdown());
        assertThrows(NullPointerException.class, () -> CodeBlock.builder().build());
        assertThrows(
                IllegalArgumentException.class,
                () -> CodeBlock.builder().code("x").language("ja\nva").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> CodeBlock.builder().code("x").language("ja`va").build());
    }
}
