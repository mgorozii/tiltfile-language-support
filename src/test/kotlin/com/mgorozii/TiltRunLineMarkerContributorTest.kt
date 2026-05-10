package com.mgorozii

import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltRunLineMarkerContributorTest : BasePlatformTestCase() {
    fun testTiltfileGetsRunIcon() {
        val file = myFixture.configureByText(TiltFileType.INSTANCE, "k8s_yaml('app.yaml')")
        assertNotNull(TiltRunLineMarkerContributor().getInfo(file.firstChild))
    }

    fun testOtherFilesDoNotGetRunIcon() {
        val file = myFixture.configureByText("readme.txt", "Tiltfile")

        assertNull(TiltRunLineMarkerContributor().getInfo(file.firstChild))
    }

    fun testOnlyFirstMeaningfulElementGetsRunIcon() {
        val file =
            myFixture.configureByText(
                TiltFileType.INSTANCE,
                "\n# comment\n\nk8s_resource(\n  'web',\n  port_forwards='5173:5173',\n  labels=['frontend']\n)\n",
            )
        val contributor = TiltRunLineMarkerContributor()
        val leaves = PsiTreeUtil.collectElements(file) { it.firstChild == null }.filterIsInstance<PsiElement>()
        val marked = leaves.filter { contributor.getInfo(it) != null }

        assertEquals(1, marked.size)
        assertEquals("k8s_resource", marked.single().text)
    }
}
