package com.mgorozii

import com.intellij.codeInsight.editorActions.MultiCharQuoteHandler
import com.intellij.codeInsight.editorActions.QuoteHandler
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.highlighter.HighlighterIterator

class TiltQuoteHandler :
    QuoteHandler,
    MultiCharQuoteHandler {
    override fun isClosingQuote(
        iterator: HighlighterIterator,
        offset: Int,
    ): Boolean {
        val tokenType = iterator.tokenType
        if (tokenType != TiltTokenTypes.STRING) return false
        return iterator.end == offset + 1
    }

    override fun isOpeningQuote(
        iterator: HighlighterIterator,
        offset: Int,
    ): Boolean {
        val tokenType = iterator.tokenType
        if (tokenType != TiltTokenTypes.STRING) return false
        return iterator.start == offset
    }

    override fun hasNonClosedLiteral(
        editor: Editor,
        iterator: HighlighterIterator,
        offset: Int,
    ): Boolean = true

    override fun isInsideLiteral(iterator: HighlighterIterator): Boolean = iterator.tokenType == TiltTokenTypes.STRING

    override fun getClosingQuote(
        iterator: HighlighterIterator,
        offset: Int,
    ): CharSequence? {
        val text = iterator.document.charsSequence
        if (offset >= 2 && text[offset] == '"' && text[offset - 1] == '"' && text[offset - 2] == '"') return "\"\"\""
        if (offset >= 2 && text[offset] == '\'' && text[offset - 1] == '\'' && text[offset - 2] == '\'') return "'''"
        return null
    }
}
