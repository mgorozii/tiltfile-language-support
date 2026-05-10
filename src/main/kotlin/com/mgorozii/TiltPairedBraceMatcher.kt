package com.mgorozii

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType

class TiltPairedBraceMatcher : PairedBraceMatcher {
    override fun getPairs(): Array<BracePair> =
        arrayOf(
            BracePair(TiltTokenTypes.LPAR, TiltTokenTypes.RPAR, false),
            BracePair(TiltTokenTypes.LBRACK, TiltTokenTypes.RBRACK, false),
            BracePair(TiltTokenTypes.LBRACE, TiltTokenTypes.RBRACE, false),
        )

    override fun isPairedBracesAllowedBeforeType(
        lbraceType: IElementType,
        contextType: IElementType?,
    ): Boolean = true

    override fun getCodeConstructStart(
        file: PsiFile?,
        lbraceOffset: Int,
    ): Int = lbraceOffset
}
