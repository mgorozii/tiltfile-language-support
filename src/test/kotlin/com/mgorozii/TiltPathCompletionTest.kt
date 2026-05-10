package com.mgorozii

import com.intellij.codeInsight.completion.CompletionType
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltPathCompletionTest : BasePlatformTestCase() {
    fun testPathReference() {
        myFixture.addFileToProject("api.yaml", "")
        val file = myFixture.configureByText(TiltFileType.INSTANCE, "k8s_yaml('api.yaml')")

        val leaf = file.findElementAt(10) // inside 'api.yaml'
        val element = leaf?.parent
        assertEquals("STRING_LITERAL", element?.node?.elementType.toString())

        val references = element?.references ?: emptyArray()
        assertTrue("Should have references for element ${element?.text}", references.isNotEmpty())

        val resolved = references.lastOrNull()?.resolve()
        assertNotNull("Reference should resolve to api.yaml", resolved)
        assertEquals("api.yaml", (resolved as com.intellij.psi.PsiFileSystemItem).name)
    }

    fun testDeepPathCompletion() {
        myFixture.addFileToProject("deploy/kubernetes/api.yaml", "")
        myFixture.addFileToProject("deploy/kubernetes/redis.yaml", "")

        val file = myFixture.configureByText(TiltFileType.INSTANCE, "k8s_yaml('deploy/kubernetes/<caret>')")
        val element = file.findElementAt(myFixture.caretOffset - 1)?.parent
        val references = element?.references ?: emptyArray()
        val lastRef = references.lastOrNull()
        assertNotNull("Last reference should exist", lastRef)

        val variants = lastRef?.variants ?: emptyArray()
        val variantNames =
            variants.mapNotNull {
                when (it) {
                    is com.intellij.psi.PsiFileSystemItem -> it.name
                    is com.intellij.codeInsight.lookup.LookupElement -> it.lookupString
                    else -> it.toString()
                }
            }

        assertTrue("api.yaml should be in variants, but got $variantNames", variantNames.contains("api.yaml"))
    }

    fun testDotSlashDirectoryCompletion() {
        myFixture.addFileToProject("deploy/api.yaml", "")
        myFixture.addFileToProject("deploy/redis.yaml", "")

        val file = myFixture.configureByText(TiltFileType.INSTANCE, "k8s_yaml('./deploy/<caret>')")
        val element = file.findElementAt(myFixture.caretOffset - 1)?.parent
        val references = element?.references ?: emptyArray()
        val lastRef = references.lastOrNull()
        assertNotNull("Last reference should exist", lastRef)

        val variants = lastRef?.variants ?: emptyArray()
        val variantNames =
            variants.mapNotNull {
                when (it) {
                    is com.intellij.psi.PsiFileSystemItem -> it.name
                    is com.intellij.codeInsight.lookup.LookupElement -> it.lookupString
                    else -> it.toString()
                }
            }

        assertTrue("api.yaml should be in variants, but got $variantNames", variantNames.contains("api.yaml"))
    }

    fun testDotSlashDirectoryBasicCompletion() {
        myFixture.addFileToProject("deploy/api.yaml", "")
        myFixture.addFileToProject("deploy/redis.yaml", "")
        myFixture.configureByText(TiltFileType.INSTANCE, "k8s_yaml('./deploy/<caret>')")

        myFixture.complete(CompletionType.BASIC)
        val lookupStrings = myFixture.lookupElementStrings ?: emptyList()

        assertTrue("api.yaml should be suggested, but got $lookupStrings", lookupStrings.contains("api.yaml"))
    }

    fun testDeepPathReference() {
        myFixture.addFileToProject("deploy/kubernetes/api.yaml", "")
        val file = myFixture.configureByText(TiltFileType.INSTANCE, "k8s_yaml('deploy/kubernetes/api.yaml')")

        val leaf = file.findElementAt(file.text.indexOf("api.yaml"))
        val element = leaf?.parent
        val references = element?.references ?: emptyArray()

        val apiYamlRef = references.lastOrNull()
        assertNotNull("Last reference should not be null", apiYamlRef)
        assertNotNull("Last segment (api.yaml) should resolve", apiYamlRef?.resolve())
    }

    fun testTripleQuotePathReference() {
        myFixture.addFileToProject("script.sh", "")
        val file = myFixture.configureByText(TiltFileType.INSTANCE, "local_resource('x', '''script.sh''')")

        val leaf = file.findElementAt(file.text.indexOf("script.sh"))
        val element = leaf?.parent
        assertEquals("STRING_LITERAL", element?.node?.elementType.toString())

        val resolved = element?.references?.lastOrNull()?.resolve()
        assertNotNull("Should resolve script.sh in triple quotes", resolved)
        assertEquals("script.sh", (resolved as com.intellij.psi.PsiFileSystemItem).name)
    }
}
