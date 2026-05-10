package com.mgorozii.rst;

public class RstToMdConverter {
    private static final char SPACE = ' ';
    private static final char LF = '\n';
    private static final char DOT = '.';
    private static final char STAR = '*';
    private static final char PLUS = '+';
    private static final char MINUS = '-';
    private static final char COLON = ':';
    private static final char BACKTICK = '`';
    private static final char BACKSLASH = '\\';
    private static final char HASH = '#';
    private static final char GT = '>';
    private static final char LT = '<';
    private static final char UNDERSCORE = '_';

    private final char[] input;
    private final int length;
    private final StringBuilder output;
    private int pos = 0;

    private final char[] headerLevels = new char[6];
    private int headerLevelCount = 0;

    private boolean inLiteralBlock = false;
    private int literalBlockIndent = -1;
    private int actualLiteralIndent = -1;
    private int pendingLiteralNewlines = 0;
    
    private boolean inAdmonition = false;
    private int admonitionIndent = -1;

    private RstToMdConverter(String rst) {
        this.input = rst.toCharArray();
        this.length = input.length;
        this.output = new StringBuilder((int) (length * 1.15));
    }

    public static String convert(String rst) {
        if (rst == null || rst.isEmpty()) return "";
        return new RstToMdConverter(rst).parseDocument();
    }

    private String parseDocument() {
        while (pos < length) {
            int lineStart = pos;
            int lineEnd = findLineEnd(pos);
            int indent = countIndentation(lineStart, lineEnd);
            int firstNonSpace = lineStart + indent;

            if (firstNonSpace >= lineEnd) {
                if (inLiteralBlock) {
                    pendingLiteralNewlines++;
                } else if (inAdmonition) {
                    output.append(GT).append(LF);
                } else {
                    handleEmptyLine();
                }
                pos = lineEnd + (lineEnd < length ? 1 : 0);
                continue;
            }

            if (inLiteralBlock) {
                if (indent > literalBlockIndent) {
                    if (actualLiteralIndent < 0) {
                        if (actualLiteralIndent == -1) {
                            output.append("```").append(LF);
                        }
                        actualLiteralIndent = indent;
                        pendingLiteralNewlines = 0;
                    }
                    while (pendingLiteralNewlines > 0) {
                        output.append(LF);
                        pendingLiteralNewlines--;
                    }
                    int p = lineStart + Math.min(indent, actualLiteralIndent);
                    for (int i = p; i < lineEnd; i++) output.append(input[i]);
                    output.append(LF);
                    pos = lineEnd + (lineEnd < length ? 1 : 0);
                    continue;
                } else {
                    if (actualLiteralIndent != -1) {
                        output.append("```").append(LF);
                    }
                    inLiteralBlock = false;
                    actualLiteralIndent = -1;
                    pendingLiteralNewlines = 0;
                }
            }

            if (inAdmonition) {
                if (indent > admonitionIndent) {
                    output.append(GT).append(SPACE);
                    appendEscapedInline(firstNonSpace, lineEnd);
                    output.append(LF);
                    pos = lineEnd + (lineEnd < length ? 1 : 0);
                    continue;
                } else {
                    inAdmonition = false;
                }
            }

            if (isTransition(firstNonSpace, lineEnd)) {
                output.append("---").append(LF);
                pos = lineEnd + (lineEnd < length ? 1 : 0);
                continue;
            }

            if (firstNonSpace + 2 < lineEnd && input[firstNonSpace] == DOT && input[firstNonSpace + 1] == DOT && input[firstNonSpace + 2] == SPACE) {
                if (handleExplicitMarkup(lineStart, lineEnd, indent)) continue;
            }

            int nextLineStart = lineEnd + (lineEnd < length ? 1 : 0);
            if (nextLineStart < length) {
                int nextLineEnd = findLineEnd(nextLineStart);
                if (isUnderline(nextLineStart, nextLineEnd, lineEnd - firstNonSpace)) {
                    char underlineChar = getFirstNonSpaceChar(nextLineStart, nextLineEnd);
                    int level = getHeaderLevel(underlineChar);
                    for (int i = 0; i < level; i++) output.append(HASH);
                    output.append(SPACE);
                    appendEscapedInline(firstNonSpace, lineEnd);
                    output.append(LF);
                    pos = nextLineEnd + (nextLineEnd < length ? 1 : 0);
                    continue;
                }
            }

            handleBlock(lineStart, lineEnd, indent);
            pos = lineEnd + (lineEnd < length ? 1 : 0);
        }
        if (inLiteralBlock && (actualLiteralIndent != -1)) {
            output.append("```").append(LF);
        }
        return output.toString().trim();
    }

    private void handleEmptyLine() {
        if (output.length() > 0 && output.charAt(output.length() - 1) != LF) {
            output.append(LF);
        }
        if (output.length() < 2 || output.charAt(output.length() - 1) != LF || output.charAt(output.length() - 2) != LF) {
            output.append(LF);
        }
    }

    private void ensureBlankLine() {
        if (output.length() == 0) return;
        if (output.charAt(output.length() - 1) != LF) {
            output.append(LF).append(LF);
        } else if (output.length() >= 2 && output.charAt(output.length() - 2) != LF) {
            output.append(LF);
        }
    }

    private boolean handleExplicitMarkup(int start, int end, int indent) {
        int contentStart = start + indent + 3;
        while (contentStart < end && input[contentStart] == SPACE) contentStart++;
        
        if (startsWith(contentStart, end, "image::")) {
            int pUrl = contentStart + 7;
            while (pUrl < end && input[pUrl] == SPACE) pUrl++;
            String url = extractUntilSpace(pUrl, end);
            String alt = "";
            int nextP = end + (end < length ? 1 : 0);
            while (nextP < length) {
                int nextEnd = findLineEnd(nextP);
                int nextIndent = countIndentation(nextP, nextEnd);
                if (nextEnd == nextP + nextIndent) {
                    nextP = nextEnd + (nextEnd < length ? 1 : 0);
                    continue;
                }
                if (nextIndent <= indent) break;
                if (startsWith(nextP + nextIndent, nextEnd, ":alt:")) {
                    int pAlt = nextP + nextIndent + 5;
                    while (pAlt < nextEnd && input[pAlt] == SPACE) pAlt++;
                    alt = extractUntilEnd(pAlt, nextEnd).trim();
                }
                nextP = nextEnd + (nextEnd < length ? 1 : 0);
            }
            output.append("![").append(alt).append("](").append(url).append(")").append(LF);
            pos = nextP;
            return true;
        } else if (startsWith(contentStart, end, "code-block::")) {
            int pLang = contentStart + 12;
            while (pLang < end && input[pLang] == SPACE) pLang++;
            String lang = extractUntilSpace(pLang, end).trim();
            ensureBlankLine();
            output.append("```").append(lang).append(LF);
            inLiteralBlock = true;
            literalBlockIndent = indent;
            actualLiteralIndent = -2; // Header written
            pos = end + (end < length ? 1 : 0);
            return true;
        } else if (isAdmonition(contentStart, end)) {
            String type = extractAdmonitionType(contentStart, end);
            ensureBlankLine();
            output.append(GT).append(SPACE).append("**").append(capitalize(type)).append("**").append(LF);
            inAdmonition = true;
            admonitionIndent = indent;
            pos = end + (end < length ? 1 : 0);
            return true;
        }
        return false;
    }

    private boolean isAdmonition(int start, int end) {
        return startsWith(start, end, "warning::") || startsWith(start, end, "note::") ||
               startsWith(start, end, "tip::") || startsWith(start, end, "danger::") ||
               startsWith(start, end, "important::");
    }

    private String extractAdmonitionType(int start, int end) {
        if (startsWith(start, end, "warning::")) return "warning";
        if (startsWith(start, end, "note::")) return "note";
        if (startsWith(start, end, "tip::")) return "tip";
        if (startsWith(start, end, "danger::")) return "danger";
        if (startsWith(start, end, "important::")) return "important";
        return "note";
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void handleBlock(int start, int end, int indent) {
        int firstNonSpace = start + indent;
        char c = input[firstNonSpace];

        if (isBullet(c) && (firstNonSpace + 1 < end && input[firstNonSpace + 1] == SPACE)) {
            for (int i = 0; i < indent * 2; i++) output.append(SPACE);
            output.append("- ");
            appendEscapedInline(firstNonSpace + 2, end);
            output.append(LF);
            return;
        }

        if (isEnumerated(firstNonSpace, end)) {
            for (int i = 0; i < indent * 2; i++) output.append(SPACE);
            output.append("1. ");
            int p = firstNonSpace;
            while (p < end && input[p] != SPACE && input[p] != DOT && input[p] != ')') p++;
            if (p < end && (input[p] == DOT || input[p] == ')')) p++;
            while (p < end && input[p] == SPACE) p++;
            appendEscapedInline(p, end);
            output.append(LF);
            return;
        }

        if (end >= 2 && input[end - 1] == COLON && input[end - 2] == COLON) {
            appendEscapedInline(firstNonSpace, end - 2);
            if (end > firstNonSpace + 2 && input[end - 3] != SPACE) {
                output.append(COLON);
            }
            ensureBlankLine();
            inLiteralBlock = true;
            literalBlockIndent = indent;
            actualLiteralIndent = -1;
            return;
        }

        appendEscapedInline(firstNonSpace, end);
        output.append(LF);
    }

    private boolean isBullet(char c) {
        return c == STAR || c == PLUS || c == MINUS;
    }

    private boolean isEnumerated(int start, int end) {
        int p = start;
        if (p >= end) return false;
        char c = input[p];
        if (Character.isDigit(c)) {
            while (p < end && Character.isDigit(input[p])) p++;
        } else if (isRoman(c) || (c >= 'a' && c <= 'z' && p + 1 < end && (input[p+1] == DOT || input[p+1] == ')'))) {
            p++;
        } else {
            return false;
        }
        return p < end && (input[p] == DOT || input[p] == ')');
    }

    private boolean isRoman(char c) {
        char low = Character.toLowerCase(c);
        return low == 'i' || low == 'v' || low == 'x' || low == 'l' || low == 'c' || low == 'd' || low == 'm';
    }

    private boolean startsWith(int start, int end, String s) {
        if (end - start < s.length()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (input[start + i] != s.charAt(i)) return false;
        }
        return true;
    }

    private String extractUntilSpace(int start, int end) {
        int p = start;
        while (p < end && input[p] != SPACE) p++;
        return new String(input, start, p - start);
    }

    private String extractUntilEnd(int start, int end) {
        return new String(input, start, end - start);
    }

    private int findLineEnd(int start) {
        int p = start;
        while (p < length && input[p] != LF) p++;
        return p;
    }

    private int countIndentation(int start, int end) {
        int count = 0;
        int p = start;
        while (p < end && input[p] == SPACE) {
            count++;
            p++;
        }
        return count;
    }

    private char getFirstNonSpaceChar(int start, int end) {
        int p = start;
        while (p < end && input[p] == SPACE) p++;
        return p < end ? input[p] : 0;
    }

    private boolean isTransition(int start, int end) {
        if (end - start < 4) return false;
        char c = input[start];
        if (Character.isLetterOrDigit(c)) return false;
        for (int i = start + 1; i < end; i++) {
            if (input[i] != c) return false;
        }
        return true;
    }

    private boolean isUnderline(int start, int end, int minLength) {
        int p = start;
        while (p < end && input[p] == SPACE) p++;
        if (p >= end) return false;
        char c = input[p];
        if (Character.isLetterOrDigit(c)) return false;
        int count = 0;
        for (int i = p; i < end; i++) {
            if (input[i] != c) return false;
            count++;
        }
        return count >= minLength;
    }

    private int getHeaderLevel(char c) {
        for (int i = 0; i < headerLevelCount; i++) {
            if (headerLevels[i] == c) return i + 1;
        }
        if (headerLevelCount < 6) {
            headerLevels[headerLevelCount++] = c;
            return headerLevelCount;
        }
        return 6;
    }

    private void appendEscapedInline(int start, int end) {
        for (int i = start; i < end; i++) {
            char c = input[i];
            if (c == BACKSLASH && i + 1 < end) {
                output.append(BACKSLASH).append(input[i + 1]);
                i++;
                continue;
            }
            if (c == STAR) {
                if (i + 1 < end && input[i + 1] == STAR) {
                    output.append("**");
                    i++;
                } else {
                    output.append(STAR);
                }
                continue;
            }
            if (c == BACKTICK) {
                if (i + 1 < end && input[i + 1] == BACKTICK) {
                    output.append('`');
                    i++;
                    continue;
                }
                // Check for link: `Name <URL>`_
                int linkEnd = findLinkEnd(i + 1, end);
                if (linkEnd != -1) {
                    handleLink(i + 1, linkEnd);
                    i = linkEnd + 1; // Skip ` and _
                    continue;
                }
                output.append('`');
                continue;
            }
            if (c == COLON) {
                int roleEnd = findClosingColon(i + 1, end);
                if (roleEnd != -1) {
                    String role = new String(input, i + 1, roleEnd - (i + 1));
                    int contentStart = roleEnd + 1;
                    if (contentStart < end && input[contentStart] == BACKTICK) {
                        int contentEnd = findClosingBacktick(contentStart + 1, end);
                        if (contentEnd != -1) {
                            handleRole(role, contentStart + 1, contentEnd);
                            i = contentEnd;
                            continue;
                        }
                    }
                }
            }
            output.append(c);
        }
    }

    private int findLinkEnd(int start, int end) {
        int pLT = -1;
        int pGT = -1;
        for (int i = start; i < end; i++) {
            if (input[i] == LT) pLT = i;
            if (input[i] == GT) pGT = i;
            if (input[i] == BACKTICK && i + 1 < length && input[i + 1] == UNDERSCORE) {
                if (pLT != -1 && pGT != -1 && pLT < pGT && pGT < i) return i;
            }
        }
        return -1;
    }

    private void handleLink(int start, int end) {
        int pLT = -1;
        int pGT = -1;
        for (int i = start; i < end; i++) {
            if (input[i] == LT) pLT = i;
            if (input[i] == GT) pGT = i;
        }
        String name = new String(input, start, pLT - start).trim();
        String url = new String(input, pLT + 1, pGT - (pLT + 1)).trim();
        output.append("[").append(name).append("](").append(url).append(")");
    }

    private int findClosingColon(int start, int end) {
        for (int i = start; i < end; i++) {
            if (input[i] == COLON) return i;
            if (input[i] == SPACE) return -1;
        }
        return -1;
    }

    private int findClosingBacktick(int start, int end) {
        for (int i = start; i < end; i++) {
            if (input[i] == BACKTICK) return i;
        }
        return -1;
    }

    private void handleRole(String role, int start, int end) {
        String content = new String(input, start, end - start);
        if ("pep".equals(role)) {
            StringBuilder num = new StringBuilder(content);
            while (num.length() < 4) num.insert(0, "0");
            output.append("[PEP ").append(content).append("](https://peps.python.org/pep-").append(num).append("/)");
        } else if ("rfc".equals(role)) {
            output.append("[RFC ").append(content).append("](https://tools.ietf.org/html/rfc").append(content).append(")");
        } else if ("math".equals(role)) {
            output.append("$").append(content).append("$");
        } else if ("sub".equals(role) || "subscript".equals(role)) {
            output.append("<sub>").append(content).append("</sub>");
        } else if ("sup".equals(role) || "superscript".equals(role)) {
            output.append("<sup>").append(content).append("</sup>");
        } else {
            output.append("`").append(content).append("`");
        }
    }
}
