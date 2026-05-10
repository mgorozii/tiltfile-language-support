package com.mgorozii

import com.intellij.openapi.Disposable
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.messages.MessageBus
import com.intellij.util.messages.MessageBusConnection
import com.intellij.util.messages.MessageHandler
import com.intellij.util.messages.SimpleMessageBusConnection
import com.intellij.util.messages.Topic
import kotlinx.coroutines.CoroutineScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import javax.swing.JLabel

class TiltStatusBarWidgetTest {
    @Test
    fun testIconStateUpdate() {
        val widget = TiltStatusBarWidget(testProject(), StaticHealthStatusProvider(false), NoOpStatusBarUpdater, NoOpBrowserLauncher)
        val component = widget.getComponent() as JLabel

        widget.onStatusChanged(true)
        assertSame(TiltStatusBarWidget.ACTIVE_ICON, widget.currentIcon())
        assertSame(TiltStatusBarWidget.ACTIVE_ICON, component.icon)

        widget.onStatusChanged(false)
        assertSame(TiltStatusBarWidget.INACTIVE_ICON, widget.currentIcon())
        assertSame(TiltStatusBarWidget.INACTIVE_ICON, component.icon)
    }

    @Test
    fun testInitialStateUsesHealthProvider() {
        val activeWidget = TiltStatusBarWidget(testProject(), StaticHealthStatusProvider(true), NoOpStatusBarUpdater, NoOpBrowserLauncher)
        val inactiveWidget =
            TiltStatusBarWidget(testProject(), StaticHealthStatusProvider(false), NoOpStatusBarUpdater, NoOpBrowserLauncher)

        assertSame(TiltStatusBarWidget.ACTIVE_ICON, activeWidget.currentIcon())
        assertSame(TiltStatusBarWidget.INACTIVE_ICON, inactiveWidget.currentIcon())
    }

    @Test
    fun testClickOpensWebUi() {
        var openedUrl: String? = null
        val activeWidget =
            TiltStatusBarWidget(
                testProject(),
                StaticHealthStatusProvider(true),
                NoOpStatusBarUpdater,
                object : BrowserLauncher {
                    override fun browse(url: String) {
                        openedUrl = url
                    }
                },
            )
        val component = activeWidget.getComponent() as JLabel

        component.mouseListeners.forEach { it.mouseClicked(java.awt.event.MouseEvent(component, 0, 0, 0, 0, 0, 1, false)) }

        assertEquals("http://localhost:10350", openedUrl)
    }

    @Test
    fun testInactiveStateDoesNotOpenWebUi() {
        var openedUrl: String? = null
        val widget =
            TiltStatusBarWidget(
                testProject(),
                StaticHealthStatusProvider(false),
                NoOpStatusBarUpdater,
                object : BrowserLauncher {
                    override fun browse(url: String) {
                        openedUrl = url
                    }
                },
            )
        val component = widget.getComponent() as JLabel

        component.mouseListeners.forEach { it.mouseClicked(java.awt.event.MouseEvent(component, 0, 0, 0, 0, 0, 1, false)) }

        assertEquals(null, openedUrl)
    }

    @Test
    fun testInactiveTooltipDoesNotPromiseClick() {
        val widget = TiltStatusBarWidget(testProject(), StaticHealthStatusProvider(false), NoOpStatusBarUpdater, NoOpBrowserLauncher)
        val component = widget.getComponent() as JLabel

        assertEquals(TiltBundle.message("status.widget.tooltip.inactive"), widget.currentTooltip())
        assertEquals(TiltBundle.message("status.widget.tooltip.inactive"), component.toolTipText)
    }
}

class TiltStatusBarWidgetFactoryTest : BasePlatformTestCase() {
    fun testAvailabilityDependsOnTiltfile() {
        val factory = TiltStatusBarWidgetFactory()

        assertFalse(factory.isAvailable(project))

        myFixture.addFileToProject("nested/Tiltfile", "")

        assertTrue(factory.isAvailable(project))
    }

    fun testWidgetUpdatesOnlyFromOwnProjectBus() {
        val firstBus = TestMessageBus()
        val secondBus = TestMessageBus()
        var firstUpdates = 0
        var secondUpdates = 0
        val firstWidget =
            TiltStatusBarWidget(
                testProject(firstBus),
                StaticHealthStatusProvider(false),
                object : StatusBarUpdater {
                    override fun update(
                        project: Project,
                        widgetId: String,
                    ) {
                        firstUpdates++
                    }
                },
                NoOpBrowserLauncher,
            )
        val secondWidget =
            TiltStatusBarWidget(
                testProject(secondBus),
                StaticHealthStatusProvider(false),
                object : StatusBarUpdater {
                    override fun update(
                        project: Project,
                        widgetId: String,
                    ) {
                        secondUpdates++
                    }
                },
                NoOpBrowserLauncher,
            )
        Disposer.register(testRootDisposable, firstWidget)
        Disposer.register(testRootDisposable, secondWidget)

        firstBus.syncPublisher(TILT_STATUS_TOPIC).onStatusChanged(true)

        assertSame(TiltStatusBarWidget.ACTIVE_ICON, firstWidget.currentIcon())
        assertSame(TiltStatusBarWidget.INACTIVE_ICON, secondWidget.currentIcon())
        assertEquals(1, firstUpdates)
        assertEquals(0, secondUpdates)
    }
}

private fun testProject(messageBus: MessageBus = TestMessageBus()): Project =
    mock {
        on { this.messageBus } doReturn messageBus
    }

private class TestMessageBus : MessageBus {
    private val listeners = mutableMapOf<Topic<*>, MutableList<Any>>()
    private var disposed = false

    override val parent: MessageBus? = null

    override fun connect(): MessageBusConnection = TestConnection(listeners)

    override fun simpleConnect(): SimpleMessageBusConnection = TestConnection(listeners)

    override fun connect(parentDisposable: Disposable): MessageBusConnection = TestConnection(listeners)

    override fun connect(coroutineScope: CoroutineScope): SimpleMessageBusConnection = TestConnection(listeners)

    @Suppress("UNCHECKED_CAST")
    override fun <L : Any> syncPublisher(topic: Topic<L>): L =
        object : TiltStatusListener {
            override fun onStatusChanged(isActive: Boolean) {
                listeners[topic].orEmpty().forEach { (it as TiltStatusListener).onStatusChanged(isActive) }
            }
        } as L

    override fun <L : Any> syncAndPreloadPublisher(topic: Topic<L>): L = syncPublisher(topic)

    override fun dispose() {
        disposed = true
        listeners.clear()
    }

    override val isDisposed get() = disposed

    override fun hasUndeliveredEvents(topic: Topic<*>) = false
}

private class TestConnection(
    private val listeners: MutableMap<Topic<*>, MutableList<Any>>,
) : MessageBusConnection {
    override fun <L : Any> subscribe(
        topic: Topic<L>,
        handler: L,
    ) {
        listeners.getOrPut(topic) { mutableListOf() }.add(handler)
    }

    override fun disconnect() = Unit

    override fun <L : Any> subscribe(topic: Topic<L>) = Unit

    override fun setDefaultHandler(handler: MessageHandler?) = Unit

    override fun deliverImmediately() = Unit

    override fun dispose() = Unit
}
