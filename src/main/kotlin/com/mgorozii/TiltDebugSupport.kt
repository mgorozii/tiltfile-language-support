package com.mgorozii

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.openapi.diagnostic.Logger
import com.redhat.devtools.lsp4ij.server.OSProcessStreamConnectionProvider

private const val TILT_DEBUG_PROPERTY = "tilt.debug"

object TiltDebugSupport {
    private val LOG = Logger.getInstance(TiltDebugSupport::class.java)

    fun isEnabled(): Boolean = java.lang.Boolean.getBoolean(TILT_DEBUG_PROPERTY)

    fun maybeAddVerboseFlag(parameters: MutableList<String>) {
        if (isEnabled()) {
            parameters += "--verbose"
        }
    }

    fun logCommandStart(
        label: String,
        commandLine: GeneralCommandLine,
    ) {
        if (isEnabled()) {
            LOG.info("$label start: ${commandLine.commandLineString}")
        }
    }

    fun logCommandExit(
        label: String,
        exitCode: Int,
    ) {
        if (isEnabled()) {
            LOG.info("$label exit: $exitCode")
        }
    }

    fun attachLanguageServerDiagnostics(
        provider: OSProcessStreamConnectionProvider,
        label: String,
        commandLine: GeneralCommandLine,
    ) {
        provider.addUnexpectedServerStopHandler {
            LOG.warn("$label stopped unexpectedly: ${commandLine.commandLineString}")
        }
        if (isEnabled()) {
            provider.addLogErrorHandler { message ->
                LOG.warn("$label stderr: $message")
            }
        }
    }
}
