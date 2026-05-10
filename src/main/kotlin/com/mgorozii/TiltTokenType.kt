package com.mgorozii

import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType

class TiltTokenType(
    debugName: String,
) : IElementType(debugName, TiltLanguage.INSTANCE)

object TiltTokenTypes {
    @JvmField val KEYWORD = TiltTokenType("KEYWORD")

    @JvmField val BUILTIN = TiltTokenType("BUILTIN")

    @JvmField val IDENTIFIER = TiltTokenType("IDENTIFIER")

    @JvmField val STRING = TiltTokenType("STRING")

    @JvmField val NUMBER = TiltTokenType("NUMBER")

    @JvmField val COMMENT = TiltTokenType("COMMENT")

    @JvmField val OPERATOR = TiltTokenType("OPERATOR")

    @JvmField val PUNCTUATION = TiltTokenType("PUNCTUATION")

    @JvmField val LPAR = TiltTokenType("LPAR")

    @JvmField val RPAR = TiltTokenType("RPAR")

    @JvmField val LBRACK = TiltTokenType("LBRACK")

    @JvmField val RBRACK = TiltTokenType("RBRACK")

    @JvmField val LBRACE = TiltTokenType("LBRACE")

    @JvmField val RBRACE = TiltTokenType("RBRACE")

    @JvmField val STRING_LITERAL = TiltTokenType("STRING_LITERAL")

    @JvmField val WHITE_SPACE: IElementType = TokenType.WHITE_SPACE

    @JvmField val BAD_CHARACTER: IElementType = TokenType.BAD_CHARACTER
}
