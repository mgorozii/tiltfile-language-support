package com.mgorozii

import com.intellij.openapi.project.Project
import com.intellij.util.messages.Topic

interface TiltStatusListener {
    fun onStatusChanged(isActive: Boolean)
}

@JvmField
@Topic.ProjectLevel
val TILT_STATUS_TOPIC: Topic<TiltStatusListener> = Topic.create("Tilt status", TiltStatusListener::class.java)

interface TiltHealthStatusProvider {
    fun isActive(): Boolean
}

interface TiltStatusNotifier {
    fun notify(isActive: Boolean)
}

class MessageBusTiltStatusNotifier(
    private val project: Project,
) : TiltStatusNotifier {
    override fun notify(isActive: Boolean) {
        project.messageBus.syncPublisher(TILT_STATUS_TOPIC).onStatusChanged(isActive)
    }
}
