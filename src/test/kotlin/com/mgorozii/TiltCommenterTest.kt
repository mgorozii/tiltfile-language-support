package com.mgorozii

import com.intellij.codeInsight.generation.actions.CommentByLineCommentAction
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltCommenterTest : BasePlatformTestCase() {
    fun testLineCommentToggle() {
        myFixture.configureByText(TiltFileType.INSTANCE, "<caret>k8s_yaml('app.yaml')")

        CommentByLineCommentAction().actionPerformedImpl(project, myFixture.editor)

        myFixture.checkResult("#k8s_yaml('app.yaml')")

        CommentByLineCommentAction().actionPerformedImpl(project, myFixture.editor)

        myFixture.checkResult("k8s_yaml('app.yaml')")
    }

    fun testSelectionCommentsMultipleLines() {
        myFixture.configureByText(TiltFileType.INSTANCE, "<caret>k8s_yaml('app.yaml')\ndocker_build('img', '.')")
        myFixture.editor.selectionModel.setSelection(0, myFixture.file.textLength)

        CommentByLineCommentAction().actionPerformedImpl(project, myFixture.editor)

        myFixture.checkResult("#k8s_yaml('app.yaml')\n#docker_build('img', '.')")
    }
}
