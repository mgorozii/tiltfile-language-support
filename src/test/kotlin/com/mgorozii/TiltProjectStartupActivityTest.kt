package com.mgorozii

import com.intellij.execution.RunManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path

class TiltProjectStartupActivityTest : BasePlatformTestCase() {
    override fun setUp() {
        super.setUp()
        deleteTiltfile()
        clearTiltConfigurations()
    }

    override fun tearDown() {
        try {
            deleteTiltfile()
            clearTiltConfigurations()
        } finally {
            super.tearDown()
        }
    }

    fun testCreatesConfigurationWhenTiltfileExists() {
        createTiltfile()

        TiltProjectStartupActivity().configure(project)

        val configurations = RunManager.getInstance(project).allConfigurationsList.filterIsInstance<TiltRunConfiguration>()
        assertEquals(1, configurations.size)
        assertEquals(project.basePath, configurations.single().workingDirectory)
    }

    fun testDoesNotCreateConfigurationWithoutTiltfile() {
        TiltProjectStartupActivity().configure(project)

        assertEmpty(RunManager.getInstance(project).allConfigurationsList.filterIsInstance<TiltRunConfiguration>())
    }

    fun testDoesNotDuplicateConfiguration() {
        createTiltfile()
        val runManager = RunManager.getInstance(project)
        runManager.addConfiguration(
            runManager.createConfiguration(newConfiguration(), TiltConfigurationType().configurationFactories.single()),
        )

        TiltProjectStartupActivity().configure(project)

        assertEquals(1, runManager.allConfigurationsList.filterIsInstance<TiltRunConfiguration>().size)
    }

    private fun newConfiguration(): TiltRunConfiguration =
        TiltRunConfiguration(project, TiltConfigurationType().configurationFactories.single(), "Tilt")

    private fun createTiltfile() {
        Files.createDirectories(Path.of(project.basePath!!))
        Files.writeString(Path.of(project.basePath!!, "Tiltfile"), "")
    }

    private fun deleteTiltfile() {
        Files.deleteIfExists(Path.of(project.basePath!!, "Tiltfile"))
    }

    private fun clearTiltConfigurations() {
        val runManager = RunManager.getInstance(project)
        runManager.allSettings
            .filter { it.configuration is TiltRunConfiguration }
            .forEach(runManager::removeConfiguration)
    }
}
