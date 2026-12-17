package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Markdown table element with column alignments and row limit. */
public final class Table extends BlockElement {
    /** Column alignment options. */
    public enum Alignment {
        NONE,
        LEFT,
        CENTER,
        RIGHT;

        String formatSeparator(int width) {
            String dashes = "-".repeat(Math.max(3, width));
            return switch (this) {
                case NONE, LEFT -> " " + dashes + " ";
                case RIGHT -> " " + dashes + ":";
                case CENTER -> ":" + dashes + ":";
            };
        }
    }

    /** Default (unaligned) column alignment constant. */
    public static final Alignment ALIGN_NONE = Alignment.NONE;

    /** Left-aligned column constant. */
    public static final Alignment ALIGN_LEFT = Alignment.LEFT;

    /** Center-aligned column constant. */
    public static final Alignment ALIGN_CENTER = Alignment.CENTER;

    /** Right-aligned column constant. */
    public static final Alignment ALIGN_RIGHT = Alignment.RIGHT;

    private final List<Alignment> alignments;
    private final List<List<Element>> rows;

    private Table(Builder builder) {
        if (builder.rows.isEmpty()) {
            throw new IllegalStateException("Table must contain at least a header row");
        }

        int totalRows = builder.rows.size();
        if (builder.rowLimit != null) {
            totalRows = (int) Math.min(totalRows, 1L + builder.rowLimit);
        }

        int colCount = builder.alignments.size();
        for (int r = 0; r < totalRows; r++) {
            colCount = Math.max(colCount, builder.rows.get(r).size());
        }
        if (colCount == 0) {
            throw new IllegalStateException("Table must contain at least one column");
        }

        List<Alignment> normalizedAlignments = new ArrayList<>(colCount);
        for (int i = 0; i < colCount; i++) {
            if (i < builder.alignments.size()) {
                normalizedAlignments.add(builder.alignments.get(i));
            } else {
                normalizedAlignments.add(Alignment.NONE);
            }
        }
        this.alignments = List.copyOf(normalizedAlignments);

        Element emptyCell = new Text("");
        List<List<Element>> normalizedRows = new ArrayList<>(totalRows);
        for (int r = 0; r < totalRows; r++) {
            List<Element> sourceRow = builder.rows.get(r);
            List<Element> paddedRow = new ArrayList<>(colCount);
            for (int c = 0; c < colCount; c++) {
                if (c < sourceRow.size()) {
                    paddedRow.add(sourceRow.get(c));
                } else {
                    paddedRow.add(emptyCell);
                }
            }
            normalizedRows.add(List.copyOf(paddedRow));
        }
        this.rows = List.copyOf(normalizedRows);
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for Table. */
    public static class Builder {
        private final List<Alignment> alignments = new ArrayList<>();
        private final List<List<Element>> rows = new ArrayList<>();
        private Integer rowLimit;

        /** Sets column alignments. */
        public Builder alignments(Alignment... alignments) {
            Objects.requireNonNull(alignments, "alignments must not be null");
            return alignments(Arrays.asList(alignments));
        }

        /** Sets column alignments from a list. */
        public Builder alignments(List<Alignment> alignments) {
            Objects.requireNonNull(alignments, "alignments must not be null");
            List<Alignment> validated = new ArrayList<>(alignments.size());
            for (Alignment alignment : alignments) {
                validated.add(Objects.requireNonNull(alignment, "alignment must not be null"));
            }
            this.alignments.clear();
            this.alignments.addAll(validated);
            return this;
        }

        /** Sets column alignments. */
        public Builder withAlignments(Alignment... alignments) {
            return alignments(alignments);
        }

        /** Sets column alignments from a list. */
        public Builder withAlignments(List<Alignment> alignments) {
            return alignments(alignments);
        }

        /** Sets the maximum number of data rows. */
        public Builder rowLimit(int rowLimit) {
            if (rowLimit < 0) {
                throw new IllegalArgumentException("rowLimit must be non-negative");
            }
            this.rowLimit = rowLimit;
            return this;
        }

        /** Sets the maximum number of data rows. */
        public Builder withRowLimit(int rowLimit) {
            return rowLimit(rowLimit);
        }

        /** Adds a row of Markdown elements. */
        public Builder addRow(Element first, Element... rest) {
            return addRowVarargs(first, rest);
        }

        /** Adds a row of plain text cells. */
        public Builder addRow(String first, String... rest) {
            return addRowVarargs(first, rest);
        }

        /** Adds a row from elements or other non-null values. */
        public Builder addRow(Object first, Object... rest) {
            return addRowVarargs(first, rest);
        }

        /** Adds a row from a list of cells. */
        public Builder addRow(List<?> cells) {
            Objects.requireNonNull(cells, "cells must not be null");
            List<Element> row = new ArrayList<>(cells.size());
            for (Object cell : cells) {
                row.add(toCellElement(cell));
            }
            this.rows.add(row);
            return this;
        }

        private Builder addRowVarargs(Object first, Object[] rest) {
            Objects.requireNonNull(first, "cell must not be null");
            Objects.requireNonNull(rest, "cells must not be null");
            List<Element> row = new ArrayList<>(1 + rest.length);
            row.add(toCellElement(first));
            for (Object cell : rest) {
                row.add(toCellElement(cell));
            }
            this.rows.add(row);
            return this;
        }

        private static Element toCellElement(Object cell) {
            Objects.requireNonNull(cell, "cell must not be null");
            if (cell instanceof Element element) {
                return element;
            }
            return new Text(String.valueOf(cell));
        }

        /** Builds the Table element. */
        public Table build() {
            return new Table(this);
        }
    }

    private static String escapePipes(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int backslashes = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\') {
                backslashes++;
                sb.append(c);
            } else if (c == '|') {
                if (backslashes % 2 == 0) {
                    sb.append('\\');
                }
                sb.append('|');
                backslashes = 0;
            } else {
                backslashes = 0;
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String escapeCell(String text) {
        String normalized = MarkdownUtils.normalizeLineEndings(text).replace("\n", "<br>");
        return escapePipes(normalized);
    }

    private static List<String> renderCells(List<Element> row) {
        List<String> rendered = new ArrayList<>(row.size());
        for (Element cell : row) {
            rendered.add(escapeCell(cell.toMarkdown()));
        }
        return rendered;
    }

    private static String formatRenderedRow(List<String> cells) {
        StringBuilder sb = new StringBuilder("|");
        for (String cell : cells) {
            sb.append(" ").append(cell).append(" |");
        }
        return sb.toString();
    }

    @Override
    public String toMarkdown() {
        List<String> lines = new ArrayList<>(rows.size() + 1);
        List<String> headerCells = renderCells(rows.get(0));
        lines.add(formatRenderedRow(headerCells));

        StringBuilder sep = new StringBuilder("|");
        for (int i = 0; i < alignments.size(); i++) {
            sep.append(alignments.get(i).formatSeparator(headerCells.get(i).length())).append("|");
        }
        lines.add(sep.toString());

        for (int i = 1; i < rows.size(); i++) {
            lines.add(formatRenderedRow(renderCells(rows.get(i))));
        }
        return String.join("\n", lines);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Table other = (Table) o;
        return Objects.equals(alignments, other.alignments) && Objects.equals(rows, other.rows);
    }

    @Override
    public int hashCode() {
        return Objects.hash(alignments, rows);
    }
}
