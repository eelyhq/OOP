package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests for InlineCode and InlineSequence. */
class InlineCodeTest {
    @Test
    void inlineCodeRenderAndEquals() {
        InlineCode code = new InlineCode("x + 1");
        Text.InlineCode alias = new Text.InlineCode("x + 1");
        assertEquals("`x + 1`", code.toMarkdown());
        assertEquals(code, alias);
        assertEquals(code, InlineCode.builder().code("x + 1").build());
        assertEquals(code.hashCode(), alias.hashCode());
    }

    @Test
    void inlineCodeBackticksAndPadding() {
        assertEquals("", new InlineCode("").toMarkdown());
        assertEquals("` `", new InlineCode(" ").toMarkdown());
        assertEquals("`` ` ``", new InlineCode("`").toMarkdown());
        assertEquals("```a `` b```", new InlineCode("a `` b").toMarkdown());
        assertEquals("```  ``  ```", new InlineCode(" `` ").toMarkdown());
    }

    @Test
    void inlineCodeRejectsInvalid() {
        assertThrows(NullPointerException.class, () -> new InlineCode(null));
        assertThrows(IllegalArgumentException.class, () -> new InlineCode("a\nb"));
        assertThrows(IllegalArgumentException.class, () -> new InlineCode("a\rb"));
    }

    @Test
    void inlineSequenceRenderAndEquals() {
        InlineSequence seq =
                InlineSequence.builder()
                        .add("See ")
                        .add(new Text.Bold("docs"))
                        .add(" and ")
                        .add(new InlineCode("help"))
                        .build();
        assertEquals("See **docs** and `help`", seq.toMarkdown());
        assertEquals("", InlineSequence.builder().build().toMarkdown());

        InlineSequence same =
                InlineSequence.builder()
                        .add(new Text("See "))
                        .add(new Bold("docs"))
                        .add(" and ")
                        .add(new Text.InlineCode("help"))
                        .build();
        assertEquals(seq, same);
        assertEquals(seq.hashCode(), same.hashCode());
    }
}
