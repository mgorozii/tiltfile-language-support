package com.mgorozii

import com.intellij.openapi.application.ApplicationManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TiltStatusTest : BasePlatformTestCase() {
    fun testMessageBusNotifierPublishesStatusChangesToProjectBusOnly() {
        val projectEvents = mutableListOf<Boolean>()
        val applicationEvents = mutableListOf<Boolean>()

        project.messageBus.connect(testRootDisposable).subscribe(
            TILT_STATUS_TOPIC,
            object : TiltStatusListener {
                override fun onStatusChanged(isActive: Boolean) {
                    projectEvents += isActive
                }
            },
        )
        ApplicationManager.getApplication().messageBus.connect(testRootDisposable).subscribe(
            TILT_STATUS_TOPIC,
            object : TiltStatusListener {
                override fun onStatusChanged(isActive: Boolean) {
                    applicationEvents += isActive
                }
            },
        )

        MessageBusTiltStatusNotifier(project).notify(true)
        MessageBusTiltStatusNotifier(project).notify(false)

        assertEquals(listOf(true, false), projectEvents)
        assertEmpty(applicationEvents)
    }
}
