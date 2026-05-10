package com.mgorozii

import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltFileTypeTest : BasePlatformTestCase() {
    fun testFileTypeRegistration() {
        val file = myFixture.tempDirFixture.createFile("Tiltfile", "")

        assertSame(TiltFileType.INSTANCE, FileTypeManager.getInstance().getFileTypeByFileName(file.name))
    }

    fun testFileTypeMetadata() {
        assertEquals("Tiltfile", TiltFileType.INSTANCE.name)
        assertEquals("Tilt configuration file", TiltFileType.INSTANCE.description)
        assertEquals("tiltfile", TiltFileType.INSTANCE.defaultExtension)
        assertEquals(null, TiltFileType.INSTANCE.icon)
    }
}
