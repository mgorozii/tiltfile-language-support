package com.mgorozii

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.File

class TiltLspAvailabilityCoordinatorTest {
    @Test
    fun testMissingTiltShowsNotificationOnce() {
        val notifications = mutableListOf<() -> Unit>()
        val starts = mutableListOf<Project>()
        val coordinator =
            TiltLspAvailabilityCoordinator(
                project("/tmp/project"),
                executableProvider = { null },
                notifier = TiltNotifier { _, retry -> notifications += retry },
                lspController = TiltLspController { starts += it },
            )

        coordinator.visit(tiltFile())
        coordinator.visit(tiltFile())

        assertEquals(1, notifications.size)
        assertEquals(emptyList<Project>(), starts)
    }

    @Test
    fun testRetryStartsLspAfterTiltInstallWithoutRestart() {
        val notifications = mutableListOf<() -> Unit>()
        val starts = mutableListOf<Project>()
        var executable: File? = null
        val project = project("/tmp/project")
        val file = tiltFile()
        val coordinator =
            TiltLspAvailabilityCoordinator(
                project,
                executableProvider = { executable },
                notifier = TiltNotifier { _, retry -> notifications += retry },
                lspController = TiltLspController { starts += it },
                selectedFileProvider = TiltSelectedFileProvider { file },
            )

        coordinator.visit(file)
        executable = File("/mock/tilt")
        notifications.single().invoke()

        assertEquals(listOf(project), starts)
    }

    @Test
    fun testExistingTiltStartsLspImmediately() {
        val starts = mutableListOf<Project>()
        val project = project("/tmp/project")
        val coordinator =
            TiltLspAvailabilityCoordinator(
                project,
                executableProvider = { File("/mock/tilt") },
                notifier = TiltNotifier { _, _ -> error("unexpected notification") },
                lspController = TiltLspController { starts += it },
            )

        coordinator.visit(tiltFile())

        assertEquals(listOf(project), starts)
    }

    @Test
    fun testNonTiltFileDoesNothing() {
        val notifications = mutableListOf<() -> Unit>()
        val starts = mutableListOf<Project>()
        val coordinator =
            TiltLspAvailabilityCoordinator(
                project("/tmp/project"),
                executableProvider = { null },
                notifier = TiltNotifier { _, retry -> notifications += retry },
                lspController = TiltLspController { starts += it },
            )

        coordinator.visit(file("README.md"))

        assertEquals(emptyList<() -> Unit>(), notifications)
        assertEquals(emptyList<Project>(), starts)
    }

    private fun project(basePath: String): Project =
        mock<Project>().also {
            whenever(it.isDefault).thenReturn(false)
            whenever(it.basePath).thenReturn(basePath)
        }

    private fun tiltFile(): VirtualFile = file("Tiltfile")

    private fun file(name: String): VirtualFile =
        mock<VirtualFile>().also {
            whenever(it.name).thenReturn(name)
            whenever(it.extension).thenReturn(name.substringAfterLast('.', ""))
        }
}
