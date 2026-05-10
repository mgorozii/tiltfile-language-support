package com.mgorozii

class RecordingTiltStatusNotifier : TiltStatusNotifier {
    val events = mutableListOf<Boolean>()

    override fun notify(isActive: Boolean) {
        events += isActive
    }
}

object NoOpBrowserLauncher : BrowserLauncher {
    override fun browse(url: String) = Unit
}

object NoOpStatusBarUpdater : StatusBarUpdater {
    override fun update(
        project: com.intellij.openapi.project.Project,
        widgetId: String,
    ) = Unit
}

class StaticHealthStatusProvider(
    private val active: Boolean,
) : TiltHealthStatusProvider {
    override fun isActive() = active
}
