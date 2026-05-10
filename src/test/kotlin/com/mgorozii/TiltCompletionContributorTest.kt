package com.mgorozii

import com.intellij.codeInsight.completion.CompletionType
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltCompletionContributorTest : BasePlatformTestCase() {
    fun testWordCompletion() {
        myFixture.configureByText(TiltFileType.INSTANCE, "Apple\nAp<caret>")

        myFixture.complete(CompletionType.BASIC, 2)
        val lookupStrings = myFixture.lookupElementStrings ?: emptyList()
        val completedText = myFixture.editor.document.text

        assertTrue(
            "Should suggest or insert 'Apple': lookup=$lookupStrings text=$completedText",
            lookupStrings.contains("Apple") || completedText == "Apple\nApple",
        )
    }

    fun testDoesNotSuggestExactPrefixOrDuplicates() {
        myFixture.configureByText(TiltFileType.INSTANCE, "Apple Apple\n<caret>")

        myFixture.complete(CompletionType.BASIC)
        val lookupStrings = myFixture.lookupElementStrings ?: emptyList()

        assertTrue(lookupStrings.isEmpty())
    }

    fun testCompletionKeepsCurrentPrefixOutOfSuggestions() {
        myFixture.configureByText(TiltFileType.INSTANCE, "Apple\nAp<caret>")

        myFixture.complete(CompletionType.BASIC, 2)
        val lookupStrings = myFixture.lookupElementStrings ?: emptyList()

        assertFalse(lookupStrings.contains("Ap"))
    }
}
