package com.mgorozii

import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.execution.runners.ExecutionEnvironmentBuilder
import com.intellij.openapi.project.Project
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jdom.Element
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class TiltRunConfigurationTest : BasePlatformTestCase() {
    fun testConfigurationSerialization() {
        val configuration = newConfiguration()
        configuration.arguments = "--stream=true --legacy=false"
        configuration.workingDirectory = "/tmp/tilt-project"
        val element = Element("configuration")

        configuration.writeExternal(element)

        val restored = newConfiguration()
        restored.readExternal(element)

        assertEquals(configuration.arguments, restored.arguments)
        assertEquals(configuration.workingDirectory, restored.workingDirectory)
    }

    fun testCommandLineExecutionState() {
        val configuration = newConfiguration()
        configuration.arguments = "--stream=true"
        configuration.workingDirectory = "/tmp/tilt-project"
        val environment = ExecutionEnvironmentBuilder.create(project, DefaultRunExecutor.getRunExecutorInstance(), configuration).build()
        val state = configuration.getState(DefaultRunExecutor.getRunExecutorInstance(), environment) as TiltCommandLineState
        val commandLine = state.createCommandLine()

        assertEquals("tilt", commandLine.exePath)
        assertEquals(listOf("up", "--stream=true"), commandLine.parametersList.parameters)
        assertEquals("/tmp/tilt-project", commandLine.workDirectory?.path)
    }

    fun testCommandLineExecutionStateAddsVerboseFlagInDebugMode() {
        val previous = System.getProperty("tilt.debug")
        System.setProperty("tilt.debug", "true")
        try {
            val configuration = newConfiguration()
            configuration.workingDirectory = "/tmp/tilt-project"
            val environment =
                ExecutionEnvironmentBuilder
                    .create(
                        project,
                        DefaultRunExecutor.getRunExecutorInstance(),
                        configuration,
                    ).build()
            val state = configuration.getState(DefaultRunExecutor.getRunExecutorInstance(), environment) as TiltCommandLineState
            val commandLine = state.createCommandLine()

            assertTrue(commandLine.commandLineString.contains("--verbose"))
        } finally {
            if (previous == null) System.clearProperty("tilt.debug") else System.setProperty("tilt.debug", previous)
        }
    }

    fun testWorkingDirectoryIsMissingForDefaultProject() {
        val project = mock<Project>()
        whenever(project.isDefault).thenReturn(true)
        whenever(project.basePath).thenReturn(null)

        assertNull(project.tiltWorkingDirectory())
    }

    private fun newConfiguration(): TiltRunConfiguration {
        val type = TiltConfigurationType()
        return TiltRunConfiguration(project, type.configurationFactories.single(), "Tilt")
    }
}
