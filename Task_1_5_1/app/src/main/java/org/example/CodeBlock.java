package org.example;

import java.util.Objects;

/** Fenced code block element (```...```). */
public final class CodeBlock extends BlockElement {
    private final String code;
    private final String language;

    private CodeBlock(Builder builder) {
        this.code = Objects.requireNonNull(builder.code, "code must not be null");
        String normalizedLang = (builder.language == null) ? null : builder.language.trim();
        if (normalizedLang != null) {
            if (normalizedLang.contains("\n") || normalizedLang.contains("\r")) {
                throw new IllegalArgumentException("language must not contain line breaks");
            }
            if (normalizedLang.contains("`")) {
                throw new IllegalArgumentException("language must not contain backticks");
            }
            if (normalizedLang.isEmpty()) {
                normalizedLang = null;
            }
        }
        this.language = normalizedLang;
    }

    /** Creates a new Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder for CodeBlock. */
    public static class Builder {
        private String code;
        private String language;

        /** Sets the code content. */
        public Builder code(String code) {
            this.code = code;
            return this;
        }

        /** Sets the optional language name. */
        public Builder language(String language) {
            this.language = language;
            return this;
        }

        /** Builds the CodeBlock element. */
        public CodeBlock build() {
            return new CodeBlock(this);
        }
    }

    @Override
    public String toMarkdown() {
        String normalizedCode = MarkdownUtils.normalizeLineEndings(code);
        String fence = "`".repeat(Math.max(3, MarkdownUtils.maxBacktickRun(normalizedCode) + 1));
        String lang = (language == null) ? "" : language;
        if (normalizedCode.isEmpty()) {
            return fence + lang + "\n" + fence;
        }
        String body = normalizedCode.endsWith("\n") ? normalizedCode : normalizedCode + "\n";
        return fence + lang + "\n" + body + fence;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CodeBlock other = (CodeBlock) o;
        return Objects.equals(code, other.code) && Objects.equals(language, other.language);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, language);
    }
}
