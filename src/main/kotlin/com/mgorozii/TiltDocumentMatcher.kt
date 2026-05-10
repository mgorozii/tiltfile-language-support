package com.mgorozii

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.redhat.devtools.lsp4ij.DocumentMatcher

class TiltDocumentMatcher(
    private val executableProvider: TiltExecutableProvider = DefaultTiltExecutableProvider,
) : DocumentMatcher {
    override fun match(
        file: VirtualFile,
        project: Project,
    ): Boolean =
        file.fileSystem == LocalFileSystem.getInstance() &&
            project.tiltWorkingDirectory() != null &&
            executableProvider.find() != null
}
