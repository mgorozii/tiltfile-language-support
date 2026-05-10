package com.mgorozii

import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiReference
import com.intellij.psi.PsiReferenceContributor
import com.intellij.psi.PsiReferenceProvider
import com.intellij.psi.PsiReferenceRegistrar
import com.intellij.psi.impl.source.resolve.reference.impl.providers.FileReferenceSet
import com.intellij.util.ProcessingContext

class TiltReferenceContributor : PsiReferenceContributor() {
    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            PlatformPatterns.psiElement().withElementType(TiltTokenTypes.STRING_LITERAL),
            object : PsiReferenceProvider() {
                override fun getReferencesByElement(
                    element: PsiElement,
                    context: ProcessingContext,
                ): Array<PsiReference> {
                    val text = element.text
                    val startOffset =
                        when {
                            text.startsWith("\"\"\"") || text.startsWith("'''") -> 3
                            text.startsWith("\"") || text.startsWith("'") -> 1
                            else -> 0
                        }
                    val endOffset =
                        when {
                            text.endsWith("\"\"\"") || text.endsWith("'''") -> 3
                            text.endsWith("\"") || text.endsWith("'") -> 1
                            else -> 0
                        }

                    if (text.length < startOffset + endOffset) return PsiReference.EMPTY_ARRAY

                    val pathText = text.substring(startOffset, text.length - endOffset)
                    val referenceSet =
                        object : FileReferenceSet(pathText, element, startOffset, null, true) {
                            override fun isSoft() = true
                        }
                    return referenceSet.allReferences.map { it as PsiReference }.toTypedArray()
                }
            },
        )
    }
}
