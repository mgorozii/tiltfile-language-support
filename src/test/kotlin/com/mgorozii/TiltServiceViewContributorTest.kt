package com.mgorozii

import com.intellij.openapi.actionSystem.ActionPlaces
import com.intellij.openapi.actionSystem.ActionUiKind
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.project.Project
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class TiltServiceViewContributorTest {
    @Test
    fun testToolbarActionsAvailability() {
        val monitor = mock<TiltHealthStatusProvider>()
        val action = OpenTiltWebUiAction(monitor, NoOpBrowserLauncher)

        whenever(monitor.isActive()).thenReturn(true)
        val activeEvent =
            AnActionEvent.createEvent(
                DataContext { null },
                action.templatePresentation.clone(),
                ActionPlaces.UNKNOWN,
                ActionUiKind.NONE,
                null,
            )
        action.update(activeEvent)
        assertTrue(activeEvent.presentation.isEnabled)

        whenever(monitor.isActive()).thenReturn(false)
        val inactiveEvent =
            AnActionEvent.createEvent(
                DataContext { null },
                action.templatePresentation.clone(),
                ActionPlaces.UNKNOWN,
                ActionUiKind.NONE,
                null,
            )
        action.update(inactiveEvent)
        assertFalse(inactiveEvent.presentation.isEnabled)
    }

    @Test
    fun testOpenActionOpensTiltWebUi() {
        var openedUrl: String? = null
        val action =
            OpenTiltWebUiAction(
                StaticHealthStatusProvider(true),
                object : BrowserLauncher {
                    override fun browse(url: String) {
                        openedUrl = url
                    }
                },
            )

        action.actionPerformed(
            AnActionEvent.createEvent(
                DataContext { null },
                action.templatePresentation.clone(),
                ActionPlaces.UNKNOWN,
                ActionUiKind.NONE,
                null,
            ),
        )

        assertEquals("http://localhost:10350", openedUrl)
    }

    @Test
    fun testDownActionDelegatesToRunner() {
        val calls = mutableListOf<List<String>>()
        val action =
            TiltDownAction(
                mock<Project>(),
                object : TiltCommandRunner {
                    override fun run(
                        project: Project,
                        vararg arguments: String,
                    ) {
                        calls += arguments.toList()
                    }
                },
            )

        action.actionPerformed(
            AnActionEvent.createEvent(
                DataContext { null },
                action.templatePresentation.clone(),
                ActionPlaces.UNKNOWN,
                ActionUiKind.NONE,
                null,
            ),
        )

        assertEquals(listOf(listOf("down")), calls)
    }

    @Test
    fun testContributorExposesWorkspaceAndToolbarActions() {
        val contributor =
            TiltServiceViewContributor(
                healthProviderFactory = { StaticHealthStatusProvider(true) },
                browserLauncher = NoOpBrowserLauncher,
                commandRunner =
                    object : TiltCommandRunner {
                        override fun run(
                            project: Project,
                            vararg arguments: String,
                        ) = Unit
                    },
            )
        val project = mock<Project>()

        assertEquals(listOf("Workspace"), contributor.getServices(project))

        val actions =
            contributor
                .getViewDescriptor(project)
                .toolbarActions!!
                .getChildren(null)
                .toList()
        assertEquals(3, actions.size)
        assertInstanceOf(TiltUpAction::class.java, actions[0])
        assertInstanceOf(TiltDownAction::class.java, actions[1])
        assertInstanceOf(OpenTiltWebUiAction::class.java, actions[2])
        assertEquals(listOf("Tilt Up", "Tilt Down", "Open Web UI"), actions.map { it.templateText })
    }
}
