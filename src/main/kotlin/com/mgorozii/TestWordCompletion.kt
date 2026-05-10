package com.mgorozii

import com.intellij.codeInsight.completion.WordCompletionContributor

fun test() {
    WordCompletionContributor.addWordCompletionVariants(null, null, emptySet<String>())
}
