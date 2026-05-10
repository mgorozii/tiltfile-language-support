package com.mgorozii

import com.intellij.openapi.project.Project
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.coroutines.EmptyCoroutineContext

class TiltHealthMonitorTest {
    @Test
    fun testApiAvailabilityPing() {
        val httpClient = mock<TiltStatusHttpClient>()
        whenever(httpClient.fetchStatusCode()).thenReturn(302)
        val notifier = RecordingTiltStatusNotifier()
        val scope = CoroutineScope(EmptyCoroutineContext).apply { cancel() }
        val service = TiltHealthMonitorService(mock<Project>(), scope, httpClient, notifier)

        service.refreshStatus()

        assertTrue(service.isActive())
    }

    @Test
    fun testApiTimeout() {
        val httpClient = mock<TiltStatusHttpClient>()
        val notifier = RecordingTiltStatusNotifier()
        val scope = CoroutineScope(EmptyCoroutineContext).apply { cancel() }
        val service = TiltHealthMonitorService(mock<Project>(), scope, httpClient, notifier)
        whenever(httpClient.fetchStatusCode()).thenReturn(200)

        service.refreshStatus()

        whenever(httpClient.fetchStatusCode()).thenThrow(RuntimeException("Connection refused"))

        service.refreshStatus()

        assertFalse(service.isActive())
        assertTrue(notifier.events == listOf(true, false))
    }

    @Test
    fun testNonSuccessStatusIsInactive() {
        val httpClient = mock<TiltStatusHttpClient>()
        whenever(httpClient.fetchStatusCode()).thenReturn(404)
        val notifier = RecordingTiltStatusNotifier()
        val scope = CoroutineScope(EmptyCoroutineContext).apply { cancel() }
        val service = TiltHealthMonitorService(mock<Project>(), scope, httpClient, notifier)

        service.refreshStatus()

        assertFalse(service.isActive())
        assertTrue(notifier.events.isEmpty())
    }
}
