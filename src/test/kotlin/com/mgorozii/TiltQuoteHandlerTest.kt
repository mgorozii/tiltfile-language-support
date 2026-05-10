package com.mgorozii

import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.highlighter.HighlighterIterator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class TiltQuoteHandlerTest {
    private val handler = TiltQuoteHandler()

    @Test
    fun testOpeningAndClosingQuoteDetection() {
        val iterator = iterator(TiltTokenTypes.STRING, "\"x\"", 0, 3)

        assertTrue(handler.isOpeningQuote(iterator, 0))
        assertTrue(handler.isClosingQuote(iterator, 2))
        assertTrue(handler.isInsideLiteral(iterator))
        assertTrue(handler.hasNonClosedLiteral(mock<Editor>(), iterator, 0))
    }

    @Test
    fun testNonStringTokensAreNotQuotes() {
        val iterator = iterator(TiltTokenTypes.IDENTIFIER, "abc", 0, 3)

        assertFalse(handler.isOpeningQuote(iterator, 0))
        assertFalse(handler.isClosingQuote(iterator, 2))
        assertFalse(handler.isInsideLiteral(iterator))
        assertEquals(null, handler.getClosingQuote(iterator, 0))
    }

    @Test
    fun testTripleDoubleQuoteClosingText() {
        val iterator = iterator(TiltTokenTypes.STRING, "\"\"\"", 0, 3)

        assertEquals("\"\"\"", handler.getClosingQuote(iterator, 2))
    }

    @Test
    fun testTripleSingleQuoteClosingText() {
        val iterator = iterator(TiltTokenTypes.STRING, "'''", 0, 3)

        assertEquals("'''", handler.getClosingQuote(iterator, 2))
    }

    private fun iterator(
        tokenType: com.intellij.psi.tree.IElementType,
        text: String,
        start: Int,
        end: Int,
    ): HighlighterIterator {
        val document = mock<Document>()
        whenever(document.charsSequence).thenReturn(text)
        return mock<HighlighterIterator>().also {
            whenever(it.tokenType).thenReturn(tokenType)
            whenever(it.start).thenReturn(start)
            whenever(it.end).thenReturn(end)
            whenever(it.document).thenReturn(document)
        }
    }
}
