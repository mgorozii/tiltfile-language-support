package com.mgorozii

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltSmartKeysTest : BasePlatformTestCase() {
    fun testQuoteMatching() {
        myFixture.configureByText("test.tiltfile", "<caret>")
        myFixture.type('"')
        myFixture.checkResult("\"<caret>\"")
    }

    fun testSingleQuoteMatching() {
        myFixture.configureByText("test.tiltfile", "<caret>")
        myFixture.type('\'')
        myFixture.checkResult("'<caret>'")
    }

    fun testBraceMatching() {
        myFixture.configureByText("test.tiltfile", "<caret>")
        myFixture.type('(')
        myFixture.checkResult("(<caret>)")
    }

    fun testBracketMatching() {
        myFixture.configureByText("test.tiltfile", "<caret>")
        myFixture.type('[')
        myFixture.checkResult("[<caret>]")
    }
}
