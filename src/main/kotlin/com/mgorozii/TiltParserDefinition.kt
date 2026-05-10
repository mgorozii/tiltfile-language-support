package com.mgorozii

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.extapi.psi.PsiFileBase
import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiBuilder
import com.intellij.lang.PsiParser
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiReference
import com.intellij.psi.impl.source.resolve.reference.ReferenceProvidersRegistry
import com.intellij.psi.tree.IElementType
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet

class TiltParserDefinition : ParserDefinition {
    override fun createLexer(project: Project?) = TiltLexer()

    override fun createParser(project: Project?): PsiParser = TiltParser

    override fun getFileNodeType(): IFileElementType = FILE

    override fun getCommentTokens(): TokenSet = COMMENT_TOKENS

    override fun getWhitespaceTokens(): TokenSet = WHITE_SPACE_TOKENS

    override fun getStringLiteralElements(): TokenSet = STRING_TOKENS

    override fun createElement(node: ASTNode): PsiElement =
        when (node.elementType) {
            TiltTokenTypes.STRING_LITERAL -> TiltStringLiteral(node)
            else -> ASTWrapperPsiElement(node)
        }

    override fun createFile(viewProvider: FileViewProvider): PsiFile = TiltFile(viewProvider)

    override fun spaceExistenceTypeBetweenTokens(
        left: ASTNode?,
        right: ASTNode?,
    ) = ParserDefinition.SpaceRequirements.MAY

    companion object {
        @JvmField val FILE = IFileElementType(TiltLanguage.INSTANCE)
        private val WHITE_SPACE_TOKENS = TokenSet.create(TiltTokenTypes.WHITE_SPACE)
        private val COMMENT_TOKENS = TokenSet.create(TiltTokenTypes.COMMENT)
        private val STRING_TOKENS = TokenSet.create(TiltTokenTypes.STRING)
    }
}

class TiltFile(
    viewProvider: FileViewProvider,
) : PsiFileBase(viewProvider, TiltLanguage.INSTANCE) {
    override fun getFileType() = TiltFileType.INSTANCE

    override fun toString() = "TiltFile"
}

class TiltStringLiteral(
    node: ASTNode,
) : ASTWrapperPsiElement(node) {
    override fun getReferences(): Array<PsiReference> = ReferenceProvidersRegistry.getReferencesFromProviders(this)
}

private object TiltParser : PsiParser {
    override fun parse(
        root: IElementType,
        builder: PsiBuilder,
    ): ASTNode {
        val file = builder.mark()
        while (!builder.eof()) {
            if (builder.tokenType == TiltTokenTypes.STRING) {
                val str = builder.mark()
                builder.advanceLexer()
                str.done(TiltTokenTypes.STRING_LITERAL)
            } else {
                builder.advanceLexer()
            }
        }
        file.done(root)
        return builder.treeBuilt
    }
}
