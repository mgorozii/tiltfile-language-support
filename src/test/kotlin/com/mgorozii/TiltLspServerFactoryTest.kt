package com.mgorozii

import com.intellij.openapi.project.Project
import com.intellij.psi.PsiFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class TiltLspServerFactoryTest {
    @Test
    fun testServerCommandLineCreation() {
        val commandLine = TiltLspServerFactory().createCommandLine("/tmp/project")

        assertEquals("tilt", commandLine.exePath)
        assertEquals(listOf("lsp", "start"), commandLine.parametersList.parameters)
        assertEquals("/tmp/project", commandLine.workDirectory?.path)
        assertTrue(commandLine.commandLineString.contains("tilt"))
        assertTrue(commandLine.commandLineString.contains("lsp"))
    }

    @Test
    fun testServerCommandLineCreationInDebugModeAddsVerboseFlag() {
        val previous = System.getProperty("tilt.debug")
        System.setProperty("tilt.debug", "true")
        try {
            val commandLine = TiltLspServerFactory().createCommandLine("/tmp/project")

            assertTrue(commandLine.commandLineString.contains("--verbose"))
        } finally {
            if (previous == null) System.clearProperty("tilt.debug") else System.setProperty("tilt.debug", previous)
        }
    }

    @Test
    fun testConnectionProviderCreation() {
        val project = mock<Project>()
        whenever(project.isDefault).thenReturn(false)
        whenever(project.basePath).thenReturn("/tmp/project")

        val factory =
            object : TiltLspServerFactory() {
                override fun findTiltExecutable() = java.io.File("/mock/tilt")
            }
        val provider = factory.createConnectionProvider(project)

        assertInstanceOf(TiltLspConnectionProvider::class.java, provider)
    }

    @Test
    fun testConnectionProviderCreationWhenTiltMissing() {
        val project = mock<Project>()
        val messageBus = mock<com.intellij.util.messages.MessageBus>()
        val notifications = mock<com.intellij.notification.Notifications>()
        whenever(project.isDefault).thenReturn(false)
        whenever(project.basePath).thenReturn("/tmp/project")
        whenever(project.getMessageBus()).thenReturn(messageBus)
        whenever(messageBus.syncPublisher(com.intellij.notification.Notifications.TOPIC)).thenReturn(notifications)

        val factory =
            object : TiltLspServerFactory() {
                override fun findTiltExecutable(): java.io.File? = null
            }
        val provider = factory.createConnectionProvider(project)

        assertInstanceOf(TiltNoOpConnectionProvider::class.java, provider)
    }

    @Test
    fun testDefaultProjectCreatesNoOpProvider() {
        val project = mock<Project>()
        whenever(project.isDefault).thenReturn(true)
        whenever(project.basePath).thenReturn(null)

        val provider = TiltLspServerFactory().createConnectionProvider(project)

        assertInstanceOf(TiltNoOpConnectionProvider::class.java, provider)
    }

    @Test
    fun testFoldingRangeIsDisabled() {
        val features = TiltLspServerFactory().createClientFeatures()

        assertFalse(features.foldingRangeFeature.isFoldingRangeSupported(mock<PsiFile>()))
    }

    @Test
    fun testCodeLensIsDisabled() {
        val features = TiltLspServerFactory().createClientFeatures()
        val file = mock<PsiFile>()

        assertFalse(features.codeLensFeature.isCodeLensSupported(file))
        assertFalse(features.codeLensFeature.isResolveCodeLensSupported(file))
    }

    @Test
    fun testClientFeaturesDisableTempFiles() {
        val features = TiltLspServerFactory().createClientFeatures()
        val tempFile = mock<com.intellij.openapi.vfs.VirtualFile>()
        whenever(tempFile.fileSystem).thenReturn(
            com.intellij.openapi.vfs.ex.temp.TempFileSystem
                .getInstance(),
        )
        whenever(tempFile.path).thenReturn("temp:///src/aaa.tiltfile")

        assertFalse(features.isEnabled(tempFile))
    }
}
