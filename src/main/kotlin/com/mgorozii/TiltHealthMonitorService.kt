package com.mgorozii

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.seconds

interface TiltStatusHttpClient {
    fun fetchStatusCode(): Int
}

internal const val TILT_UI_URL = "http://localhost:10350/"

class DefaultTiltStatusHttpClient(
    private val httpClient: HttpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build(),
) : TiltStatusHttpClient {
    override fun fetchStatusCode(): Int {
        val request =
            HttpRequest
                .newBuilder(URI.create(TILT_UI_URL))
                .timeout(Duration.ofSeconds(1))
                .GET()
                .build()
        return httpClient.send(request, HttpResponse.BodyHandlers.discarding()).statusCode()
    }
}

@Service(Service.Level.PROJECT)
class TiltHealthMonitorService(
    private val project: Project,
    coroutineScope: CoroutineScope,
    private val httpClient: TiltStatusHttpClient = DefaultTiltStatusHttpClient(),
    private val notifier: TiltStatusNotifier = MessageBusTiltStatusNotifier(project),
) : TiltHealthStatusProvider {
    constructor(project: Project, coroutineScope: CoroutineScope) : this(
        project,
        coroutineScope,
        DefaultTiltStatusHttpClient(),
        MessageBusTiltStatusNotifier(project),
    )

    private val active = AtomicBoolean(false)

    init {
        coroutineScope.launch {
            while (true) {
                refreshStatus()
                delay(3.seconds)
            }
        }
    }

    override fun isActive() = active.get()

    fun refreshStatus() {
        updateStatus(runCatching { httpClient.fetchStatusCode() in 200..399 }.getOrDefault(false))
    }

    private fun updateStatus(nextStatus: Boolean) {
        val previous = active.getAndSet(nextStatus)
        if (previous != nextStatus) {
            notifier.notify(nextStatus)
        }
    }
}
