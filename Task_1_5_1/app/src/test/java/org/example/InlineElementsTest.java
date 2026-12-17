package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests for inline Markdown elements. */
class InlineElementsTest {
    @Test
    void testPlainTextAndEquality() {
        Text t1 = new Text("hello");
        Text t2 = Text.builder().content("hello").build();
        assertEquals("hello", t1.toMarkdown());
        assertEquals("hello", t1.toString());
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
        Text t3 = new Text("world");
        assertNotEquals(t1, t3);
        assertThrows(NullPointerException.class, () -> new Text(null));
        assertThrows(NullPointerException.class, () -> Text.builder().build());
    }

    @Test
    void testTextStylesAndAliases() {
        Bold bold = new Bold("8");
        Text.Bold nestedBold = new Text.Bold("8");
        Bold builtBold = Bold.builder().content("8").build();

        assertEquals("**8**", bold.toMarkdown());
        assertEquals(bold, nestedBold);
        assertEquals(nestedBold, builtBold);
        assertEquals(bold.hashCode(), nestedBold.hashCode());

        Italic italic = new Italic("hi");
        Text.Italic nestedItalic = new Text.Italic("hi");
        assertEquals("*hi*", italic.toMarkdown());
        assertEquals(italic, nestedItalic);
        assertEquals(italic.hashCode(), nestedItalic.hashCode());

        Strikethrough strike = new Strikethrough("old");
        Text.Strikethrough nestedStrike = new Text.Strikethrough("old");
        assertEquals("~~old~~", strike.toMarkdown());
        assertEquals(strike, nestedStrike);
        assertEquals(strike.hashCode(), nestedStrike.hashCode());

        assertNotEquals(bold, italic);
        assertNotEquals(italic, strike);
        assertNotEquals(bold, strike);
    }

    @Test
    void testTextStyleEdgeCases() {
        assertEquals("", new Bold("").toMarkdown());
        assertEquals("   ", new Bold("   ").toMarkdown());
        assertEquals(" **hello** ", new Bold(" hello ").toMarkdown());

        assertEquals("***hello***", new Bold(new Italic("hello")).toMarkdown());
        assertEquals("***hello***", new Italic(new Bold("hello")).toMarkdown());
        assertEquals("_*hello*_", new Italic(new Italic("hello")).toMarkdown());
        assertEquals("*_*hello*_*", new Italic(new Italic(new Italic("hello"))).toMarkdown());

        assertEquals(
                "~~**text**~~",
                Strikethrough.builder().content(new Bold("text")).build().toMarkdown());
        assertEquals(
                "***hi***",
                Italic.builder().content(new Text.Bold("hi")).build().toMarkdown());
        assertEquals(new Bold(new Text("a")), new Text.Bold(new Text("a")));
        assertEquals(new Italic(new Text("a")), new Text.Italic(new Text("a")));
        assertEquals(new Strikethrough(new Text("a")), new Text.Strikethrough(new Text("a")));
        assertEquals("~~x~~", Strikethrough.builder().content("x").build().toMarkdown());
        assertEquals("*x*", Italic.builder().content("x").build().toMarkdown());
    }

    @Test
    void testInlineCode() {
        InlineCode simple = new InlineCode("x + 1");
        Text.InlineCode alias = new Text.InlineCode("x + 1");
        InlineCode built = InlineCode.builder().code("x + 1").build();

        assertEquals("`x + 1`", simple.toMarkdown());
        assertEquals(simple, alias);
        assertEquals(alias, built);
        assertEquals(simple.hashCode(), alias.hashCode());

        assertEquals("`` ` ``", new InlineCode("`").toMarkdown());
        assertEquals("```a `` b```", new InlineCode("a `` b").toMarkdown());
        assertEquals("```  ``  ```", new InlineCode(" `` ").toMarkdown());
        assertEquals("` `", new InlineCode(" ").toMarkdown());
        assertEquals("", new InlineCode("").toMarkdown());

        assertThrows(NullPointerException.class, () -> new InlineCode(null));
        assertThrows(IllegalArgumentException.class, () -> new InlineCode("a\nb"));
        assertThrows(IllegalArgumentException.class, () -> new InlineCode("a\rb"));
    }

    @Test
    void testInlineSequence() {
        InlineSequence seq =
                InlineSequence.builder()
                        .add("See ")
                        .add(new Text.Bold("docs"))
                        .add(" or ")
                        .add(new InlineCode("help"))
                        .add(" at ")
                        .add(Link.builder().text("site").url("https://example.com").build())
                        .build();

        assertEquals("See **docs** or `help` at [site](https://example.com)", seq.toMarkdown());
        assertEquals("", InlineSequence.builder().build().toMarkdown());

        InlineSequence same =
                InlineSequence.builder()
                        .add(new Text("See "))
                        .add(new Bold("docs"))
                        .add(" or ")
                        .add(new Text.InlineCode("help"))
                        .add(" at ")
                        .add(Link.builder().text("site").url("https://example.com").build())
                        .build();
        assertEquals(seq, same);
        assertEquals(seq.hashCode(), same.hashCode());
    }

    @Test
    void testLink() {
        Link plain = Link.builder().text("Docs").url("https://example.com").build();
        Link withEmptyTitle =
                Link.builder().text("Docs").url("https://example.com").title("").build();
        assertEquals("[Docs](https://example.com)", plain.toMarkdown());
        assertEquals(plain, withEmptyTitle);
        assertEquals(plain.hashCode(), withEmptyTitle.hashCode());

        Link titled =
                Link.builder()
                        .text(new Bold("Click"))
                        .url("https://example.com/a b")
                        .title("Say \"Hi\" \\ now")
                        .build();
        assertEquals(
                "[**Click**](<https://example.com/a b> \"Say \\\"Hi\\\" \\\\ now\")",
                titled.toMarkdown());

        Link balancedParens =
                Link.builder()
                        .text("Wiki")
                        .url("https://en.wikipedia.org/wiki/Markdown_(software)")
                        .build();
        assertEquals(
                "[Wiki](https://en.wikipedia.org/wiki/Markdown_(software))",
                balancedParens.toMarkdown());

        Link unbalancedParens =
                Link.builder().text("Broken").url("https://example.com/a)b").build();
        assertEquals("[Broken](<https://example.com/a)b>)", unbalancedParens.toMarkdown());

        assertThrows(
                NullPointerException.class,
                () -> Link.builder().url("https://example.com").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Link.builder().text("x").url("   ").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Link.builder().text("x").url("https://a\nb").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Link.builder().text("x").url("https://a").title("bad\ntitle").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Link.builder().text("a\n\nb").url("https://a").build());
    }

    @Test
    void testImage() {
        Image simple = new Image("Logo", "https://example.com/logo.png");
        Image built = Image.builder().alt("Logo").url("https://example.com/logo.png").build();
        Image emptyTitle =
                Image.builder()
                        .alt("Logo")
                        .url("https://example.com/logo.png")
                        .title("")
                        .build();

        assertEquals("![Logo](https://example.com/logo.png)", simple.toMarkdown());
        assertEquals(simple, built);
        assertEquals(simple, emptyTitle);
        assertEquals(simple.hashCode(), built.hashCode());

        Image defaultAlt = Image.builder().url("pic.png").build();
        assertEquals("![](pic.png)", defaultAlt.toMarkdown());

        Image balancedAlt =
                Image.builder()
                        .alt("fig [1]")
                        .url("my dir/pic.png")
                        .title("Figure \"1\"")
                        .build();
        assertEquals(
                "![fig [1]](<my dir/pic.png> \"Figure \\\"1\\\"\")",
                balancedAlt.toMarkdown());

        Image unbalancedAlt = Image.builder().alt("a]b").url("pic.png").build();
        assertEquals("![a\\]b](pic.png)", unbalancedAlt.toMarkdown());

        assertThrows(NullPointerException.class, () -> Image.builder().alt(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> Image.builder().alt("a\nb").url("pic.png").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Image.builder().alt("a").url(" ").build());
    }
}
