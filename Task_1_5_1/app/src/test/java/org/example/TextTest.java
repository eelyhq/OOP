package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests for Text and text style elements. */
class TextTest {
    @Test
    void plainTextRenderAndEquals() {
        Text t1 = new Text("hello");
        Text t2 = Text.builder().content("hello").build();
        assertEquals("hello", t1.toMarkdown());
        assertEquals("hello", t1.toString());
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
        assertNotEquals(t1, new Text("world"));
    }

    @Test
    void plainTextRejectsNull() {
        assertThrows(NullPointerException.class, () -> new Text(null));
        assertThrows(NullPointerException.class, () -> Text.builder().build());
    }

    @Test
    void stylesAndTextAliases() {
        Bold bold = new Bold("8");
        Text.Bold aliasBold = new Text.Bold("8");
        assertEquals("**8**", bold.toMarkdown());
        assertEquals(bold, aliasBold);
        assertEquals(bold.hashCode(), aliasBold.hashCode());

        Italic italic = new Italic("hi");
        assertEquals("*hi*", italic.toMarkdown());
        assertEquals(italic, new Text.Italic("hi"));

        Strikethrough strike = new Strikethrough("old");
        assertEquals("~~old~~", strike.toMarkdown());
        assertEquals(strike, new Text.Strikethrough("old"));

        assertNotEquals(bold, italic);
        assertNotEquals(bold, strike);
    }

    @Test
    void styleWhitespaceAndEmpty() {
        assertEquals("", new Bold("").toMarkdown());
        assertEquals("   ", new Bold("   ").toMarkdown());
        assertEquals(" **hi** ", new Bold(" hi ").toMarkdown());
    }

    @Test
    void nestedStylesAndBuilders() {
        assertEquals("***hi***", Bold.builder().content(new Italic("hi")).build().toMarkdown());
        assertEquals("_*hi*_", new Italic(new Italic("hi")).toMarkdown());
        assertEquals("*_*hi*_*", new Italic(new Italic(new Italic("hi"))).toMarkdown());
        assertEquals("~~x~~", Strikethrough.builder().content("x").build().toMarkdown());
        assertEquals("*x*", Italic.builder().content("x").build().toMarkdown());
    }
}
