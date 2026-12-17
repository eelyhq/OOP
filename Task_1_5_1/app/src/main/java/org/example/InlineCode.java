package org.example;

import java.util.Objects;

/** Inline code span element (`...`). */
public sealed class InlineCode extends InlineElement permits Text.InlineCode {
    private final String code;

    /** Creates an inline code element. */
    public InlineCode(String code) {
        Objects.requireNonNull(code, "code must not be null");
        if (code.contains("\n") || code.contains("\r")) {
            throw new IllegalArgumentException("code must not contain \\n or \\r");
        }
        this.code = code;
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for InlineCode. */
    public static class Builder {
        private String code;

        /** Sets the code string. */
        public Builder code(String code) {
            this.code = code;
            return this;
        }

        /** Builds the InlineCode element. */
        public InlineCode build() {
            return new InlineCode(code);
        }
    }

    private static boolean needsPadding(String code) {
        if (code.startsWith("`") || code.endsWith("`")) {
            return true;
        }
        return code.startsWith(" ") && code.endsWith(" ") && !code.trim().isEmpty();
    }

    @Override
    public String toMarkdown() {
        if (code.isEmpty()) {
            return "";
        }
        int fenceLength = MarkdownUtils.maxBacktickRun(code) + 1;
        String fence = "`".repeat(fenceLength);
        if (needsPadding(code)) {
            return fence + " " + code + " " + fence;
        }
        return fence + code + fence;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InlineCode other)) {
            return false;
        }
        return Objects.equals(this.code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
