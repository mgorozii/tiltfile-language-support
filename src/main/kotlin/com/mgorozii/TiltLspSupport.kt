package com.mgorozii

import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.redhat.devtools.lsp4ij.LanguageServerManager
import com.redhat.devtools.lsp4ij.ServerStatus
import java.io.File

const val TILT_LSP_SERVER_ID = "tiltLsp"

fun interface TiltExecutableProvider {
    fun find(): File?
}

object DefaultTiltExecutableProvider : TiltExecutableProvider {
    override fun find(): File? = TiltLspServerFactory.findTiltExecutableOnPath()
}

fun interface TiltSelectedFileProvider {
    fun selected(project: Project): VirtualFile?
}

object DefaultTiltSelectedFileProvider : TiltSelectedFileProvider {
    override fun selected(project: Project): VirtualFile? = FileEditorManager.getInstance(project).selectedFiles.firstOrNull()
}

fun interface TiltLspController {
    fun start(project: Project)
}

object DefaultTiltLspController : TiltLspController {
    override fun start(project: Project) {
        val manager = LanguageServerManager.getInstance(project)
        if (manager.getServerStatus(TILT_LSP_SERVER_ID) in setOf(ServerStatus.started, ServerStatus.starting)) return
        manager.start(TILT_LSP_SERVER_ID)
    }
}

fun interface TiltNotifier {
    fun notifyMissing(
        project: Project,
        retry: () -> Unit,
    )
}

object DefaultTiltNotifier : TiltNotifier {
    override fun notifyMissing(
        project: Project,
        retry: () -> Unit,
    ) {
        val notification =
            NotificationGroupManager
                .getInstance()
                .getNotificationGroup("Tilt")
                .createNotification(
                    TiltBundle.message("notification.tilt.missing.title"),
                    TiltBundle.message("notification.tilt.missing.content"),
                    NotificationType.WARNING,
                )
        notification.addAction(
            NotificationAction.createSimple(TiltBundle.message("notification.tilt.missing.retry")) {
                retry()
            },
        )
        notification.notify(project)
    }
}

class TiltLspAvailabilityCoordinator(
    private val project: Project,
    private val executableProvider: TiltExecutableProvider = DefaultTiltExecutableProvider,
    private val notifier: TiltNotifier = DefaultTiltNotifier,
    private val lspController: TiltLspController = DefaultTiltLspController,
    private val selectedFileProvider: TiltSelectedFileProvider = DefaultTiltSelectedFileProvider,
) {
    private var missingNotified = false

    fun refreshSelectedFile() {
        visit(selectedFileProvider.selected(project))
    }

    fun visit(file: VirtualFile?) {
        if (!file.isTiltFile() || project.tiltWorkingDirectory() == null) return
        if (executableProvider.find() == null) {
            notifyMissing()
            return
        }
        missingNotified = false
        lspController.start(project)
    }

    private fun notifyMissing() {
        if (missingNotified) return
        missingNotified = true
        notifier.notifyMissing(project) {
            missingNotified = false
            refreshSelectedFile()
        }
    }
}

internal fun VirtualFile?.isTiltFile(): Boolean =
    this != null && (name == "Tiltfile" || extension == TiltFileType.INSTANCE.defaultExtension)
