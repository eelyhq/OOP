package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for Table generation, alignments, limits, and equality. */
class TableTest {
    @Test
    void testPromptExampleFormat() {
        Table.Builder tableBuilder =
                new Table.Builder()
                        .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                        .withRowLimit(8)
                        .addRow("Index", "Random");
        int[] values = {8, 2, 3, 6, 3};
        for (int i = 1; i <= 5; i++) {
            int value = values[i - 1];
            if (value > 5) {
                tableBuilder.addRow(i, new Text.Bold(String.valueOf(value)));
            } else {
                tableBuilder.addRow(i, value);
            }
        }

        String expected =
                """
                | Index | Random |
                | -----:| ------ |
                | 1 | **8** |
                | 2 | 2 |
                | 3 | 3 |
                | 4 | **6** |
                | 5 | 3 |""";
        assertEquals(expected, tableBuilder.build().toMarkdown());
    }

    @Test
    void testAllAlignmentsAndShortHeaders() {
        Table table =
                Table.builder()
                        .alignments(
                                Table.ALIGN_NONE,
                                Table.ALIGN_LEFT,
                                Table.ALIGN_CENTER,
                                Table.ALIGN_RIGHT)
                        .addRow("A", "B", "Center", "R")
                        .addRow("1", "2", "3", "4")
                        .build();

        String expected =
                """
                | A | B | Center | R |
                | --- | --- |:------:| ---:|
                | 1 | 2 | 3 | 4 |""";
        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void testRowLimitAndColumnWidthIsolation() {
        Table limited =
                Table.builder()
                        .rowLimit(1)
                        .addRow("A", "B")
                        .addRow("1", "2")
                        .addRow("x", "y", "z", "w")
                        .build();
        assertEquals("| A | B |\n| --- | --- |\n| 1 | 2 |", limited.toMarkdown());

        Table headerOnly =
                Table.builder().withRowLimit(0).addRow("A", "B").addRow("1", "2").build();
        assertEquals("| A | B |\n| --- | --- |", headerOnly.toMarkdown());

        Table maxLimit =
                Table.builder().withRowLimit(Integer.MAX_VALUE).addRow("A").addRow("1").build();
        assertEquals("| A |\n| --- |\n| 1 |", maxLimit.toMarkdown());
    }

    @Test
    void testEscapingAndPadding() {
        Table table =
                Table.builder()
                        .addRow("Col 1", "Col 2")
                        .addRow("a|b", "c\\|d")
                        .addRow(new InlineCode("x | y"), new Text("line1\nline2"))
                        .addRow(List.of("only-one"))
                        .build();

        String expected =
                """
                | Col 1 | Col 2 |
                | ----- | ----- |
                | a\\|b | c\\|d |
                | `x \\| y` | line1<br>line2 |
                | only-one |  |""";
        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void testEqualityAndValidation() {
        Table implicit = Table.builder().addRow("A", "B").addRow("1").build();
        Table explicit =
                Table.builder()
                        .withAlignments(List.of(Table.ALIGN_NONE, Table.ALIGN_NONE))
                        .addRow("A", "B")
                        .addRow("1", "")
                        .build();
        assertEquals(implicit, explicit);
        assertEquals(implicit.hashCode(), explicit.hashCode());

        Table leftAligned =
                Table.builder().alignments(Table.ALIGN_LEFT).addRow("A").build();
        assertNotEquals(Table.builder().addRow("A").build(), leftAligned);

        assertThrows(IllegalStateException.class, () -> Table.builder().build());
        assertThrows(
                IllegalStateException.class,
                () -> Table.builder().addRow(List.of()).build());
        assertThrows(
                IllegalArgumentException.class,
                () -> Table.builder().rowLimit(-1));
        assertThrows(
                NullPointerException.class,
                () -> Table.builder().alignments(Table.ALIGN_LEFT, null));
        assertThrows(
                NullPointerException.class,
                () -> Table.builder().addRow(Arrays.asList("a", null)));
    }
}
