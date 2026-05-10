package com.mgorozii

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TiltSyntaxHighlighterTest {
    private val highlighter = TiltSyntaxHighlighter()

    @Test
    fun testMapsCoreTokenTypes() {
        assertHighlight(TiltTokenTypes.KEYWORD, "TILT_KEYWORD")
        assertHighlight(TiltTokenTypes.BUILTIN, "TILT_BUILTIN")
        assertHighlight(TiltTokenTypes.STRING, "TILT_STRING")
        assertHighlight(TiltTokenTypes.NUMBER, "TILT_NUMBER")
        assertHighlight(TiltTokenTypes.COMMENT, "TILT_COMMENT")
        assertHighlight(TiltTokenTypes.LPAR, "TILT_PARENTHESES")
        assertHighlight(TiltTokenTypes.LBRACK, "TILT_BRACKETS")
        assertHighlight(TiltTokenTypes.LBRACE, "TILT_BRACES")
        assertHighlight(TiltTokenTypes.OPERATOR, "TILT_OPERATOR")
        assertHighlight(TiltTokenTypes.PUNCTUATION, "TILT_PUNCTUATION")
        assertHighlight(TiltTokenTypes.BAD_CHARACTER, "TILT_BAD_CHARACTER")
    }

    @Test
    fun testLeavesIdentifiersUnstyled() {
        assertTrue(highlighter.getTokenHighlights(TiltTokenTypes.IDENTIFIER).isEmpty())
    }

    private fun assertHighlight(
        tokenType: com.intellij.psi.tree.IElementType,
        expected: String,
    ) {
        val keys = highlighter.getTokenHighlights(tokenType)

        assertEquals(1, keys.size)
        assertEquals(expected, keys.single().externalName)
    }
}
