package com.mgorozii

import com.intellij.execution.RunManager
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

class TiltProjectStartupActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        configure(project)
    }

    internal fun configure(project: Project) {
        val workingDirectory = project.tiltWorkingDirectory() ?: return
        val lspAvailabilityCoordinator = TiltLspAvailabilityCoordinator(project)
        project.messageBus.connect(project).subscribe(
            FileEditorManagerListener.FILE_EDITOR_MANAGER,
            object : FileEditorManagerListener {
                override fun fileOpened(
                    source: com.intellij.openapi.fileEditor.FileEditorManager,
                    file: com.intellij.openapi.vfs.VirtualFile,
                ) {
                    lspAvailabilityCoordinator.visit(file)
                }

                override fun selectionChanged(event: com.intellij.openapi.fileEditor.FileEditorManagerEvent) {
                    lspAvailabilityCoordinator.visit(event.newFile)
                }
            },
        )
        lspAvailabilityCoordinator.refreshSelectedFile()
        if (!project.hasTiltfile()) {
            return
        }
        val runManager = RunManager.getInstance(project)
        if (runManager.allConfigurationsList.any { it is TiltRunConfiguration }) {
            return
        }
        val type = TiltConfigurationType()
        val configuration = TiltRunConfiguration(project, type.configurationFactories.single(), "Tilt")
        configuration.workingDirectory = workingDirectory
        runManager.addConfiguration(runManager.createConfiguration(configuration, configuration.factory!!))
    }
}
