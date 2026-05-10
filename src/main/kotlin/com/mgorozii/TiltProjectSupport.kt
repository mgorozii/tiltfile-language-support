package com.mgorozii

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.project.Project
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.search.GlobalSearchScope
import java.nio.file.Files
import java.nio.file.Path

internal fun Project.hasTiltfile(): Boolean = basePath?.let { Files.exists(Path.of(it, "Tiltfile")) } == true

internal fun Project.hasAnyTiltfile(): Boolean {
    if (isDefault) return false
    if (DumbService.isDumb(this)) {
        // During indexing (Dumb Mode), FilenameIndex is unavailable.
        // Fallback to checking the root directory.
        return basePath?.let { Files.exists(Path.of(it, "Tiltfile")) } == true
    }
    return ApplicationManager.getApplication().runReadAction<Boolean> {
        if (isDisposed) {
            false
        } else {
            FilenameIndex.getVirtualFilesByName("Tiltfile", GlobalSearchScope.projectScope(this)).isNotEmpty()
        }
    }
}

internal fun Project.tiltWorkingDirectory(): String? {
    if (isDefault) return null
    val base = basePath ?: return null
    // Avoid non-local paths in tests to prevent LSP4IJ crashes
    if (base.startsWith("temp:") || base.startsWith("dummy:")) return null
    return base
}
