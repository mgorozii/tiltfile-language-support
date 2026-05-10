package com.mgorozii

import com.intellij.codeInsight.AutoPopupController
import com.intellij.codeInsight.editorActions.TypedHandlerDelegate
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiFile

internal fun shouldAutoPopupPathCompletion(
    file: PsiFile,
    offset: Int,
    charTyped: Char,
): Boolean {
    if (charTyped != '/') return false
    val leaf = file.findElementAt((offset - 1).coerceAtLeast(0)) ?: return false
    return leaf.parent?.node?.elementType == TiltTokenTypes.STRING_LITERAL
}

class TiltPathAutoPopupHandler : TypedHandlerDelegate() {
    override fun checkAutoPopup(
        charTyped: Char,
        project: Project,
        editor: Editor,
        file: PsiFile,
    ): Result {
        if (!shouldAutoPopupPathCompletion(file, editor.caretModel.offset, charTyped)) return Result.CONTINUE
        AutoPopupController.getInstance(project).scheduleAutoPopup(editor)
        return Result.STOP
    }
}
