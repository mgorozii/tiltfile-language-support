package com.mgorozii

import com.intellij.openapi.project.Project
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class TiltProjectSupportTest : BasePlatformTestCase() {
    fun testHasAnyTiltfileFindsNestedTiltfile() {
        myFixture.addFileToProject("nested/Tiltfile", "")
        assertTrue(project.hasAnyTiltfile())
    }

    fun testHasAnyTiltfileIsFalseWithoutTiltfile() {
        assertFalse(project.hasAnyTiltfile())
    }

    fun testTiltWorkingDirectoryRejectsSyntheticRoots() {
        assertNull(projectWithBasePath("temp:///src").tiltWorkingDirectory())
        assertNull(projectWithBasePath("dummy:///src").tiltWorkingDirectory())
    }

    private fun projectWithBasePath(basePath: String): Project =
        mock<Project>().also {
            whenever(it.isDefault).thenReturn(false)
            whenever(it.basePath).thenReturn(basePath)
        }
}
