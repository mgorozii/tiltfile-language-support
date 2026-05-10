package com.mgorozii

import com.intellij.openapi.Disposable
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.CustomStatusBarWidget
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.openapi.wm.WindowManager
import java.awt.Color
import java.awt.Component
import java.awt.Cursor
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.Icon
import javax.swing.JComponent
import javax.swing.JLabel

interface StatusBarUpdater {
    fun update(
        project: Project,
        widgetId: String,
    )
}

object DefaultStatusBarUpdater : StatusBarUpdater {
    override fun update(
        project: Project,
        widgetId: String,
    ) {
        WindowManager.getInstance().getStatusBar(project)?.updateWidget(widgetId)
    }
}

class TiltStatusBarWidgetFactory : StatusBarWidgetFactory {
    override fun getId() = TiltStatusBarWidget.ID

    override fun getDisplayName() = TiltBundle.message("status.widget.display.name")

    override fun isAvailable(project: Project) = project.hasAnyTiltfile()

    override fun createWidget(project: Project): StatusBarWidget =
        TiltStatusBarWidget(project, project.service<TiltHealthMonitorService>(), DefaultStatusBarUpdater, DefaultBrowserLauncher)

    override fun disposeWidget(widget: StatusBarWidget) = Disposer.dispose(widget as Disposable)

    override fun canBeEnabledOn(statusBar: StatusBar) = true
}

class TiltStatusBarWidget(
    private val project: Project,
    healthStatusProvider: TiltHealthStatusProvider,
    private val updater: StatusBarUpdater,
    private val browserLauncher: BrowserLauncher,
) : CustomStatusBarWidget,
    TiltStatusListener,
    Disposable {
    @Volatile
    private var active = healthStatusProvider.isActive()
    private val component =
        JLabel(currentIcon()).apply {
            toolTipText = currentTooltip()
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            addMouseListener(
                object : MouseAdapter() {
                    override fun mouseClicked(e: MouseEvent) {
                        if (active) browserLauncher.browse(TILT_UI_URL.removeSuffix("/"))
                    }
                },
            )
        }

    init {
        project.messageBus.connect(this).subscribe(TILT_STATUS_TOPIC, this)
    }

    override fun ID() = TiltStatusBarWidget.ID

    override fun install(statusBar: StatusBar) = Unit

    override fun dispose() = Unit

    override fun getComponent(): JComponent = component

    override fun onStatusChanged(isActive: Boolean) {
        active = isActive
        component.icon = currentIcon()
        component.toolTipText = currentTooltip()
        updater.update(project, TiltStatusBarWidget.ID)
    }

    internal fun currentIcon(): Icon = if (active) ACTIVE_ICON else INACTIVE_ICON

    internal fun currentTooltip() =
        if (active) TiltBundle.message("status.widget.tooltip.active") else TiltBundle.message("status.widget.tooltip.inactive")

    companion object {
        const val ID = "TiltStatusWidget"

        @JvmField val ACTIVE_ICON: Icon = FlatColorIcon(Color(0x2E, 0xCC, 0x71))

        @JvmField val INACTIVE_ICON: Icon = FlatColorIcon(Color(0x7F, 0x8C, 0x8D))
    }
}

private class FlatColorIcon(
    private val color: Color,
) : Icon {
    override fun paintIcon(
        c: Component?,
        g: Graphics,
        x: Int,
        y: Int,
    ) {
        val g2d = g.create() as Graphics2D
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g2d.color = color
            g2d.fillOval(x + 1, y + 1, iconWidth - 2, iconHeight - 2)
        } finally {
            g2d.dispose()
        }
    }

    override fun getIconWidth() = 16

    override fun getIconHeight() = 16
}
