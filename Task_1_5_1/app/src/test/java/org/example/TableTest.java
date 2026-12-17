package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for Table element. */
class TableTest {
    @Test
    void promptExampleFormat() {
        Table.Builder builder =
                new Table.Builder()
                        .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                        .withRowLimit(8)
                        .addRow("Index", "Random");
        builder.addRow(1, new Text.Bold("8")).addRow(2, 3);
        String expected =
                "| Index | Random |\n| -----:| ------ |\n| 1 | **8** |\n| 2 | 3 |";
        assertEquals(expected, builder.build().toMarkdown());
    }

    @Test
    void allAlignments() {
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
        assertEquals(
                "| A | B | Center | R |\n| --- | --- |:------:| ---:|\n| 1 | 2 | 3 | 4 |",
                table.toMarkdown());
    }

    @Test
    void rowLimitAndOverflowSafety() {
        Table limited =
                Table.builder().rowLimit(1).addRow("A", "B").addRow("1", "2").addRow("x", "y", "z")
                        .build();
        assertEquals("| A | B |\n| --- | --- |\n| 1 | 2 |", limited.toMarkdown());

        Table headerOnly = Table.builder().withRowLimit(0).addRow("A").addRow("1").build();
        assertEquals("| A |\n| --- |", headerOnly.toMarkdown());

        Table maxLimit = Table.builder().withRowLimit(Integer.MAX_VALUE).addRow("A").build();
        assertEquals("| A |\n| --- |", maxLimit.toMarkdown());
    }

    @Test
    void escapingAndPadding() {
        Table table =
                Table.builder()
                        .addRow("C1", "C2")
                        .addRow("a|b", "c\\|d")
                        .addRow(new Text("x\ny"))
                        .build();
        assertEquals(
                "| C1 | C2 |\n| --- | --- |\n| a\\|b | c\\|d |\n| x<br>y |  |",
                table.toMarkdown());
    }

    @Test
    void equalityAndValidation() {
        Table t1 = Table.builder().addRow("A", "B").addRow("1").build();
        Table t2 =
                Table.builder()
                        .withAlignments(List.of(Table.ALIGN_NONE, Table.ALIGN_NONE))
                        .addRow("A", "B")
                        .addRow("1", "")
                        .build();
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
        Table t3 =
                Table.builder()
                        .alignments(Table.ALIGN_LEFT, Table.ALIGN_NONE)
                        .addRow("A", "B")
                        .build();
        assertNotEquals(t1, t3);

        assertThrows(IllegalStateException.class, () -> Table.builder().build());
        assertThrows(IllegalStateException.class, () -> Table.builder().addRow(List.of()).build());
        assertThrows(IllegalArgumentException.class, () -> Table.builder().rowLimit(-1));
        assertThrows(
                NullPointerException.class,
                () -> Table.builder().alignments(Table.ALIGN_LEFT, null));
        assertThrows(
                NullPointerException.class,
                () -> Table.builder().addRow(Arrays.asList("a", null)));
    }
}
