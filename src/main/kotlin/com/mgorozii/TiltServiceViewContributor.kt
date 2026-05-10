package com.mgorozii

import com.intellij.execution.ProgramRunnerUtil
import com.intellij.execution.RunManager
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.execution.services.ServiceViewContributor
import com.intellij.execution.services.ServiceViewDescriptor
import com.intellij.execution.services.SimpleServiceViewDescriptor
import com.intellij.icons.AllIcons
import com.intellij.ide.BrowserUtil
import com.intellij.openapi.actionSystem.ActionGroup
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.components.service
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project

interface BrowserLauncher {
    fun browse(url: String)
}

object DefaultBrowserLauncher : BrowserLauncher {
    override fun browse(url: String) {
        BrowserUtil.browse(url)
    }
}

interface TiltCommandRunner {
    fun run(
        project: Project,
        vararg arguments: String,
    )
}

object BackgroundTiltCommandRunner : TiltCommandRunner {
    override fun run(
        project: Project,
        vararg arguments: String,
    ) {
        val workingDirectory = project.tiltWorkingDirectory() ?: return
        val commandName = "Tilt ${arguments.joinToString(" ").ifBlank { "Command" }}"
        ProgressManager.getInstance().run(
            object : Task.Backgroundable(project, "Running $commandName", true) {
                override fun run(indicator: ProgressIndicator) {
                    val commandLine =
                        GeneralCommandLine(
                            "tilt",
                            *buildList {
                                addAll(arguments)
                                TiltDebugSupport.maybeAddVerboseFlag(this)
                            }.toTypedArray(),
                        ).withWorkDirectory(workingDirectory)
                    TiltDebugSupport.logCommandStart(commandName, commandLine)
                    val process = commandLine.createProcess()
                    val exitCode = process.waitFor()
                    TiltDebugSupport.logCommandExit(commandName, exitCode)
                }
            },
        )
    }
}

class TiltServiceViewContributor(
    private val healthProviderFactory: (Project) -> TiltHealthStatusProvider = { it.service<TiltHealthMonitorService>() },
    private val browserLauncher: BrowserLauncher = DefaultBrowserLauncher,
    private val commandRunner: TiltCommandRunner = BackgroundTiltCommandRunner,
) : ServiceViewContributor<String> {
    override fun getViewDescriptor(project: Project): ServiceViewDescriptor = descriptor(project, "Tilt Workspace")

    override fun getServices(project: Project) = listOf("Workspace")

    override fun getServiceDescriptor(
        project: Project,
        service: String,
    ): ServiceViewDescriptor = descriptor(project, "Tilt Workspace")

    private fun descriptor(
        project: Project,
        name: String,
    ): ServiceViewDescriptor {
        val actions =
            DefaultActionGroup(
                TiltUpAction(),
                TiltDownAction(project, commandRunner),
                OpenTiltWebUiAction(healthProviderFactory(project), browserLauncher),
            )
        return object : SimpleServiceViewDescriptor(name, AllIcons.Nodes.Folder) {
            override fun getToolbarActions(): ActionGroup = actions
        }
    }
}

class TiltUpAction : AnAction("Tilt Up", "Run tilt up", AllIcons.Actions.Execute) {
    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val workingDirectory = project.tiltWorkingDirectory() ?: return
        val runManager = RunManager.getInstance(project)

        val existing = runManager.allSettings.firstOrNull { it.configuration is TiltRunConfiguration }
        val settings =
            existing ?: runManager.createConfiguration("Tilt", TiltConfigurationType().configurationFactories.single()).apply {
                (configuration as TiltRunConfiguration).workingDirectory = workingDirectory
                runManager.addConfiguration(this)
            }

        ProgramRunnerUtil.executeConfiguration(settings, DefaultRunExecutor.getRunExecutorInstance())
    }
}

class TiltDownAction(
    private val project: Project,
    private val commandRunner: TiltCommandRunner,
) : AnAction("Tilt Down", "Run tilt down", AllIcons.Actions.Suspend) {
    override fun actionPerformed(event: AnActionEvent) {
        commandRunner.run(project, "down")
    }
}

class OpenTiltWebUiAction(
    private val healthProvider: TiltHealthStatusProvider,
    private val browserLauncher: BrowserLauncher,
) : AnAction("Open Web UI", "Open Tilt web UI", null) {
    override fun update(event: AnActionEvent) {
        event.presentation.isEnabled = healthProvider.isActive()
    }

    override fun actionPerformed(event: AnActionEvent) {
        browserLauncher.browse("http://localhost:10350")
    }
}
