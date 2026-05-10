package com.mgorozii

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltPathAutoPopupHandlerTest : BasePlatformTestCase() {
    fun testAutoPopupAfterSlashInStringLiteral() {
        val file = myFixture.configureByText(TiltFileType.INSTANCE, "k8s_yaml('./deploy/')")
        val offset = file.text.indexOf("/')")

        assertTrue(shouldAutoPopupPathCompletion(file, offset + 1, '/'))
    }

    fun testNoAutoPopupOutsideStringLiteral() {
        val file = myFixture.configureByText(TiltFileType.INSTANCE, "k8s_yaml(1 / 2)")
        val offset = file.text.indexOf('/')

        assertFalse(shouldAutoPopupPathCompletion(file, offset + 1, '/'))
    }
}
