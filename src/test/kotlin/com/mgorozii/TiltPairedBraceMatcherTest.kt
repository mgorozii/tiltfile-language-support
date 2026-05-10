package com.mgorozii

import com.intellij.lang.BracePair
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltPairedBraceMatcherTest : BasePlatformTestCase() {
    fun testPairs() {
        val pairs = TiltPairedBraceMatcher().pairs.toList()

        assertEquals(3, pairs.size)
        assertPair(BracePair(TiltTokenTypes.LPAR, TiltTokenTypes.RPAR, false), pairs[0])
        assertPair(BracePair(TiltTokenTypes.LBRACK, TiltTokenTypes.RBRACK, false), pairs[1])
        assertPair(BracePair(TiltTokenTypes.LBRACE, TiltTokenTypes.RBRACE, false), pairs[2])
    }

    fun testBracePolicy() {
        val matcher = TiltPairedBraceMatcher()

        assertTrue(matcher.isPairedBracesAllowedBeforeType(TiltTokenTypes.LPAR, TiltTokenTypes.STRING))
        assertEquals(7, matcher.getCodeConstructStart(null, 7))
    }

    private fun assertPair(
        expected: BracePair,
        actual: BracePair,
    ) {
        assertSame(expected.leftBraceType, actual.leftBraceType)
        assertSame(expected.rightBraceType, actual.rightBraceType)
        assertEquals(expected.isStructural, actual.isStructural)
    }
}
