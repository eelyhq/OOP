package org.example;

/** Shared internal utilities for Markdown formatting and escaping. */
final class MarkdownUtils {
    private MarkdownUtils() {}

    static String normalizeLineEndings(String text) {
        return text.replace("\r\n", "\n").replace("\r", "\n");
    }

    static int maxBacktickRun(String text) {
        int max = 0;
        int current = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '`') {
                current++;
                if (current > max) {
                    max = current;
                }
            } else {
                current = 0;
            }
        }
        return max;
    }

    static String formatIndentedBlock(String prefix, String body) {
        String[] lines = normalizeLineEndings(body).split("\n", -1);
        String indent = " ".repeat(prefix.length());
        StringBuilder sb = new StringBuilder();
        sb.append(prefix).append(lines[0]);
        appendIndentedLines(sb, indent, lines, 1);
        return sb.toString();
    }

    static void appendIndentedBlock(StringBuilder sb, String indent, String body) {
        String[] lines = normalizeLineEndings(body).split("\n", -1);
        appendIndentedLines(sb, indent, lines, 0);
    }

    private static void appendIndentedLines(
            StringBuilder sb, String indent, String[] lines, int startIndex) {
        for (int i = startIndex; i < lines.length; i++) {
            sb.append("\n");
            if (!lines[i].isEmpty()) {
                sb.append(indent).append(lines[i]);
            }
        }
    }

    static String validateUrl(String url) {
        if (url == null) {
            throw new NullPointerException("url must not be null");
        }
        if (url.isBlank()) {
            throw new IllegalArgumentException("url must not be blank");
        }
        if (url.contains("\n") || url.contains("\r")) {
            throw new IllegalArgumentException("url must not contain line breaks");
        }
        return url;
    }

    static String normalizeTitle(String title) {
        if (title == null || title.isEmpty()) {
            return null;
        }
        if (title.contains("\n") || title.contains("\r")) {
            throw new IllegalArgumentException("title must not contain line breaks");
        }
        return title;
    }

    static String formatDestination(String url) {
        if (needsAngleBrackets(url)) {
            String escaped = url.replace("<", "\\<").replace(">", "\\>");
            return "<" + escaped + ">";
        }
        return url;
    }

    static String escapeTitle(String title) {
        return title.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    static boolean hasBalancedBrackets(String text, char open, char close) {
        int depth = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                i++;
                continue;
            }
            if (c == open) {
                depth++;
            } else if (c == close) {
                depth--;
                if (depth < 0) {
                    return false;
                }
            }
        }
        return depth == 0;
    }

    private static boolean needsAngleBrackets(String url) {
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (Character.isWhitespace(c) || c == '<' || c == '>') {
                return true;
            }
        }
        return !hasBalancedBrackets(url, '(', ')');
    }
}
