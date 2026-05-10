package com.mgorozii

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.junit.jupiter.api.Test

class TiltLexerTest : BasePlatformTestCase() {
    @Test
    fun testKeywordsAndBuiltinsTokenization() {
        val lexer = TiltLexer()
        lexer.start("load('ext', 'fn')\nk8s_yaml('a.yaml')\ndef build():\n  return 1")

        val tokens =
            buildList {
                while (lexer.tokenType != null) {
                    add(lexer.tokenType to lexer.bufferSequence.subSequence(lexer.tokenStart, lexer.tokenEnd).toString())
                    lexer.advance()
                }
            }.filterNot { it.first == TiltTokenTypes.WHITE_SPACE }

        assertEquals(
            listOf(
                TiltTokenTypes.KEYWORD to "load",
                TiltTokenTypes.LPAR to "(",
                TiltTokenTypes.STRING to "'ext'",
                TiltTokenTypes.PUNCTUATION to ",",
                TiltTokenTypes.STRING to "'fn'",
                TiltTokenTypes.RPAR to ")",
                TiltTokenTypes.BUILTIN to "k8s_yaml",
                TiltTokenTypes.LPAR to "(",
                TiltTokenTypes.STRING to "'a.yaml'",
                TiltTokenTypes.RPAR to ")",
                TiltTokenTypes.KEYWORD to "def",
                TiltTokenTypes.IDENTIFIER to "build",
                TiltTokenTypes.LPAR to "(",
                TiltTokenTypes.RPAR to ")",
                TiltTokenTypes.PUNCTUATION to ":",
                TiltTokenTypes.KEYWORD to "return",
                TiltTokenTypes.NUMBER to "1",
            ),
            tokens,
        )
    }

    @Test
    fun testCommentsAndNumbersTokenization() {
        val lexer = TiltLexer()
        lexer.start("# note\nlocal_resource('x', 123, 4.5)")

        val tokens =
            buildList {
                while (lexer.tokenType != null) {
                    add(lexer.tokenType to lexer.bufferSequence.subSequence(lexer.tokenStart, lexer.tokenEnd).toString())
                    lexer.advance()
                }
            }.filterNot { it.first == TiltTokenTypes.WHITE_SPACE }

        assertEquals(
            listOf(
                TiltTokenTypes.COMMENT to "# note",
                TiltTokenTypes.BUILTIN to "local_resource",
                TiltTokenTypes.LPAR to "(",
                TiltTokenTypes.STRING to "'x'",
                TiltTokenTypes.PUNCTUATION to ",",
                TiltTokenTypes.NUMBER to "123",
                TiltTokenTypes.PUNCTUATION to ",",
                TiltTokenTypes.NUMBER to "4.5",
                TiltTokenTypes.RPAR to ")",
            ),
            tokens,
        )
    }

    fun testUnicodeTextDoesNotBreakPsiTree() {
        myFixture.configureByText(TiltFileType.INSTANCE, "привет = 1")

        assertEquals("TiltFile", myFixture.file.javaClass.simpleName)
        assertEquals("привет = 1", myFixture.file.text)
    }
}
