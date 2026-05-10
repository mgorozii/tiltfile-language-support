package com.mgorozii

import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.lookup.LookupElementBuilder

class TiltCompletionContributor : CompletionContributor() {
    override fun fillCompletionVariants(
        parameters: CompletionParameters,
        result: CompletionResultSet,
    ) {
        super.fillCompletionVariants(parameters, result)
        val prefix = result.prefixMatcher.prefix
        if (prefix.isEmpty()) return

        val text = parameters.editor.document.charsSequence
        val words = mutableSetOf<String>()
        var i = 0

        while (i < text.length) {
            val c = text[i]
            if (c.isLetterOrDigit() || c == '_' || c == '-') {
                val start = i
                while (i < text.length && (text[i].isLetterOrDigit() || text[i] == '_' || text[i] == '-')) i++

                val word = text.subSequence(start, i).toString()
                if (word.startsWith(prefix) && word != prefix) {
                    words.add(word)
                }
            } else {
                i++
            }
        }

        words.forEach { result.addElement(LookupElementBuilder.create(it)) }
    }
}
