package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests for Link and Image elements. */
class LinkAndImageTest {
    @Test
    void linkBasicAndEmptyTitleEquals() {
        Link l1 = Link.builder().text("Docs").url("https://example.com").build();
        Link l2 = Link.builder().text("Docs").url("https://example.com").title("").build();
        assertEquals("[Docs](https://example.com)", l1.toMarkdown());
        assertEquals(l1, l2);
        assertEquals(l1.hashCode(), l2.hashCode());
    }

    @Test
    void linkWithTitleAndSpecialUrl() {
        Link link =
                Link.builder()
                        .text(new Bold("Go"))
                        .url("https://example.com/a b")
                        .title("Say \"Hi\"")
                        .build();
        assertEquals("[**Go**](<https://example.com/a b> \"Say \\\"Hi\\\"\")", link.toMarkdown());
        assertEquals(
                "[W](https://en.wikipedia.org/wiki/A_(b))",
                Link.builder().text("W").url("https://en.wikipedia.org/wiki/A_(b)").build()
                        .toMarkdown());
        assertEquals(
                "[X](<https://a/b)c>)",
                Link.builder().text("X").url("https://a/b)c").build().toMarkdown());
    }

    @Test
    void linkRejectsInvalid() {
        assertThrows(
                NullPointerException.class,
                () -> Link.builder().url("https://example.com").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Link.builder().text("x").url(" ").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Link.builder().text("x").url("https://a\nb").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Link.builder().text("x").url("https://a").title("a\nb").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Link.builder().text("a\n\nb").url("https://a").build());
    }

    @Test
    void imageRenderAndEquals() {
        Image img = new Image("Logo", "logo.png");
        Image built = Image.builder().alt("Logo").url("logo.png").title("").build();
        assertEquals("![Logo](logo.png)", img.toMarkdown());
        assertEquals("![](pic.png)", Image.builder().url("pic.png").build().toMarkdown());
        assertEquals(img, built);
        assertEquals(img.hashCode(), built.hashCode());
    }

    @Test
    void imageEscapingAndValidation() {
        Image titled =
                Image.builder().alt("fig [1]").url("a b.png").title("T \"1\"").build();
        assertEquals("![fig [1]](<a b.png> \"T \\\"1\\\"\")", titled.toMarkdown());
        assertEquals(
                "![a\\]b](p.png)", Image.builder().alt("a]b").url("p.png").build().toMarkdown());

        assertThrows(NullPointerException.class, () -> Image.builder().alt(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> Image.builder().alt("a\nb").url("p.png").build());
    }
}
