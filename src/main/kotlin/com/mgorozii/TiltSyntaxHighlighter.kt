package com.mgorozii

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.tree.IElementType

class TiltSyntaxHighlighter : SyntaxHighlighterBase() {
    override fun getHighlightingLexer(): Lexer = TiltLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> =
        pack(
            when (tokenType) {
                TiltTokenTypes.KEYWORD -> KEYWORD
                TiltTokenTypes.BUILTIN -> BUILTIN
                TiltTokenTypes.STRING -> STRING
                TiltTokenTypes.NUMBER -> NUMBER
                TiltTokenTypes.COMMENT -> COMMENT
                TiltTokenTypes.LPAR, TiltTokenTypes.RPAR -> PARENTHESES
                TiltTokenTypes.LBRACK, TiltTokenTypes.RBRACK -> BRACKETS
                TiltTokenTypes.LBRACE, TiltTokenTypes.RBRACE -> BRACES
                TiltTokenTypes.OPERATOR -> OPERATOR
                TiltTokenTypes.PUNCTUATION -> PUNCTUATION
                TiltTokenTypes.BAD_CHARACTER -> BAD_CHARACTER
                else -> null
            },
        )

    private companion object {
        val KEYWORD = TextAttributesKey.createTextAttributesKey("TILT_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
        val BUILTIN = TextAttributesKey.createTextAttributesKey("TILT_BUILTIN", DefaultLanguageHighlighterColors.FUNCTION_CALL)
        val STRING = TextAttributesKey.createTextAttributesKey("TILT_STRING", DefaultLanguageHighlighterColors.STRING)
        val NUMBER = TextAttributesKey.createTextAttributesKey("TILT_NUMBER", DefaultLanguageHighlighterColors.NUMBER)
        val COMMENT = TextAttributesKey.createTextAttributesKey("TILT_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT)
        val PARENTHESES = TextAttributesKey.createTextAttributesKey("TILT_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES)
        val BRACKETS = TextAttributesKey.createTextAttributesKey("TILT_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS)
        val BRACES = TextAttributesKey.createTextAttributesKey("TILT_BRACES", DefaultLanguageHighlighterColors.BRACES)
        val OPERATOR = TextAttributesKey.createTextAttributesKey("TILT_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        val PUNCTUATION = TextAttributesKey.createTextAttributesKey("TILT_PUNCTUATION", DefaultLanguageHighlighterColors.COMMA)
        val BAD_CHARACTER = TextAttributesKey.createTextAttributesKey("TILT_BAD_CHARACTER", HighlighterColors.BAD_CHARACTER)
    }
}

class TiltSyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    override fun getSyntaxHighlighter(
        project: Project?,
        virtualFile: VirtualFile?,
    ) = TiltSyntaxHighlighter()
}
