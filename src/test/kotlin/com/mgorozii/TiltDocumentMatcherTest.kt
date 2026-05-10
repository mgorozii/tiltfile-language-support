package com.mgorozii

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.ex.temp.TempFileSystem
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class TiltDocumentMatcherTest {
    @Test
    fun testMatchesLocalProjectFile() {
        val project = mock<Project>()
        val file = mock<VirtualFile>()
        val matcher = TiltDocumentMatcher { java.io.File("/mock/tilt") }
        whenever(project.isDefault).thenReturn(false)
        whenever(project.basePath).thenReturn("/tmp/project")
        whenever(file.fileSystem).thenReturn(LocalFileSystem.getInstance())

        assertTrue(matcher.match(file, project))
    }

    @Test
    fun testRejectsTempProjectFile() {
        val project = mock<Project>()
        val file = mock<VirtualFile>()
        val matcher = TiltDocumentMatcher { java.io.File("/mock/tilt") }
        whenever(project.isDefault).thenReturn(false)
        whenever(project.basePath).thenReturn("temp:///src")
        whenever(file.fileSystem).thenReturn(TempFileSystem.getInstance())

        assertFalse(matcher.match(file, project))
    }

    @Test
    fun testRejectsDefaultProjectEvenForLocalFiles() {
        val project = mock<Project>()
        val file = mock<VirtualFile>()
        val matcher = TiltDocumentMatcher { java.io.File("/mock/tilt") }
        whenever(project.isDefault).thenReturn(true)
        whenever(project.basePath).thenReturn("/tmp/project")
        whenever(file.fileSystem).thenReturn(LocalFileSystem.getInstance())

        assertFalse(matcher.match(file, project))
    }

    @Test
    fun testRejectsNonLocalFilesEvenForRealProjects() {
        val project = mock<Project>()
        val file = mock<VirtualFile>()
        val matcher = TiltDocumentMatcher { java.io.File("/mock/tilt") }
        whenever(project.isDefault).thenReturn(false)
        whenever(project.basePath).thenReturn("/tmp/project")
        whenever(file.fileSystem).thenReturn(TempFileSystem.getInstance())

        assertFalse(matcher.match(file, project))
    }

    @Test
    fun testRejectsWhenTiltExecutableMissing() {
        val project = mock<Project>()
        val file = mock<VirtualFile>()
        val matcher = TiltDocumentMatcher { null }
        whenever(project.isDefault).thenReturn(false)
        whenever(project.basePath).thenReturn("/tmp/project")
        whenever(file.fileSystem).thenReturn(LocalFileSystem.getInstance())

        assertFalse(matcher.match(file, project))
    }
}
