package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Tests for Quote and Document elements. */
class QuoteAndDocumentTest {
    @Test
    void quoteSeparatesBlocksAndSkipsEmpty() {
        MarkdownList list = MarkdownList.builder().addItem("a").build();
        Quote quote =
                Quote.builder()
                        .add(new Heading(2, "H"))
                        .add(list)
                        .add(MarkdownList.builder().build())
                        .add("End")
                        .build();
        assertEquals("> ## H\n>\n> - a\n>\n> End", quote.toMarkdown());
        assertEquals("", Quote.builder().build().toMarkdown());
    }

    @Test
    void quoteNestedAndEquals() {
        Quote q1 = Quote.builder().add(Quote.builder().add("hi").build()).build();
        Quote q2 = Quote.builder().add(Quote.builder().add(new Text("hi")).build()).build();
        assertEquals("> > hi", q1.toMarkdown());
        assertEquals(q1, q2);
        assertEquals(q1.hashCode(), q2.hashCode());
    }

    @Test
    void documentRenderAndEquals() {
        Document doc =
                Document.builder()
                        .add(new Heading(1, "Doc"))
                        .add(Quote.builder().build())
                        .add("Body")
                        .build();
        assertEquals("# Doc\n\nBody", doc.toMarkdown());

        Document same =
                Document.builder()
                        .add(new Heading(1, "Doc"))
                        .add(Quote.builder().build())
                        .add(new Text("Body"))
                        .build();
        assertEquals(doc, same);
        assertEquals(doc.hashCode(), same.hashCode());
    }
}
