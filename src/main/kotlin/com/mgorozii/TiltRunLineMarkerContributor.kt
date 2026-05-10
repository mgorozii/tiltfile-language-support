package com.mgorozii

import com.intellij.execution.lineMarker.RunLineMarkerContributor
import com.intellij.icons.AllIcons
import com.intellij.openapi.project.DumbAware
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil

class TiltRunLineMarkerContributor :
    RunLineMarkerContributor(),
    DumbAware {
    override fun getInfo(element: PsiElement): Info? {
        val file = element.containingFile ?: return null
        if (file.fileType != TiltFileType.INSTANCE || element != file.firstMeaningfulLeaf()) {
            return null
        }
        return withExecutorActions(AllIcons.Actions.Execute)
    }

    override fun producesAllPossibleConfigurations(file: PsiFile) = file.fileType == TiltFileType.INSTANCE
}

private fun PsiFile.firstMeaningfulLeaf(): PsiElement? {
    var leaf: PsiElement? = PsiTreeUtil.getDeepestFirst(this)
    while (leaf != null) {
        val text = leaf.text
        if (text.isNotBlank() && !text.startsWith("#")) {
            return leaf
        }
        leaf = PsiTreeUtil.nextLeaf(leaf)
    }
    return null
}
