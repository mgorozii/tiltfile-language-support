package com.mgorozii

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiFile
import com.mgorozii.rst.RstToMdConverter
import com.redhat.devtools.lsp4ij.LanguageServerFactory
import com.redhat.devtools.lsp4ij.client.features.LSPClientFeatures
import com.redhat.devtools.lsp4ij.client.features.LSPCodeLensFeature
import com.redhat.devtools.lsp4ij.client.features.LSPFoldingRangeFeature
import com.redhat.devtools.lsp4ij.client.features.LSPHoverFeature
import com.redhat.devtools.lsp4ij.server.OSProcessStreamConnectionProvider
import com.redhat.devtools.lsp4ij.server.StreamConnectionProvider
import org.eclipse.lsp4j.MarkupContent
import java.io.FilterOutputStream
import java.io.InputStream
import java.io.OutputStream

open class TiltLspServerFactory : LanguageServerFactory {
    internal open fun findTiltExecutable(): java.io.File? = findTiltExecutableOnPath()

    override fun createConnectionProvider(project: Project): StreamConnectionProvider {
        val workingDirectory = project.tiltWorkingDirectory() ?: return TiltNoOpConnectionProvider
        val tiltExecutable = findTiltExecutable() ?: return TiltNoOpConnectionProvider
        return TiltLspConnectionProvider(createCommandLine(workingDirectory, tiltExecutable.absolutePath))
    }

    fun createCommandLine(
        workingDirectory: String,
        executablePath: String = "tilt",
    ): GeneralCommandLine =
        GeneralCommandLine(
            executablePath,
            *buildList {
                add("lsp")
                add("start")
                TiltDebugSupport.maybeAddVerboseFlag(this)
            }.toTypedArray(),
        ).apply {
            withWorkDirectory(workingDirectory)
        }

    override fun createClientFeatures(): LSPClientFeatures =
        object : LSPClientFeatures() {
            override fun isEnabled(file: VirtualFile): Boolean = file.fileSystem == LocalFileSystem.getInstance()
        }.apply {
            setCodeLensFeature(
                object : LSPCodeLensFeature() {
                    override fun isSupported(file: PsiFile) = false

                    override fun isCodeLensSupported(file: PsiFile) = false

                    override fun isResolveCodeLensSupported(file: PsiFile) = false
                },
            )
            setFoldingRangeFeature(
                object : LSPFoldingRangeFeature() {
                    override fun isSupported(file: PsiFile) = false

                    override fun isFoldingRangeSupported(file: PsiFile) = false
                },
            )
            setHoverFeature(TiltHoverFeature())
        }

    companion object {
        internal fun findTiltExecutableOnPath(): java.io.File? = PathEnvironmentVariableUtil.findInPath("tilt")
    }
}

/**
* Reformats reStructuredText (reST) documentation into Markdown for better display in IDEA.
*/
private class TiltHoverFeature : LSPHoverFeature() {
    override fun getContent(
        content: MarkupContent,
        file: PsiFile,
    ): String? {
        val originalValue = content.value ?: ""
        val reformatted = RstToMdConverter.convert(originalValue)
        content.value = reformatted
        return super.getContent(content, file)
    }
}

class TiltLspConnectionProvider(
    commandLine: GeneralCommandLine,
) : OSProcessStreamConnectionProvider() {
    init {
        setCommandLine(commandLine)
        TiltDebugSupport.attachLanguageServerDiagnostics(this, "Tilt Language Server", commandLine)
    }

    override fun getOutputStream(): OutputStream = AsciiShieldOutputStream(super.getOutputStream())
}

// Workaround for Tilt LSP crash on non-ascii chars. Preserves byte count.
internal class AsciiShieldOutputStream(
    out: OutputStream,
) : FilterOutputStream(out) {
    override fun write(b: Int) {
        if (b and 0xFF > 127) {
            super.write(' '.code)
        } else {
            super.write(b)
        }
    }

    override fun write(
        b: ByteArray,
        off: Int,
        len: Int,
    ) {
        val sanitized = b.copyOfRange(off, off + len)
        for (i in sanitized.indices) {
            if (sanitized[i].toInt() and 0xFF > 127) {
                sanitized[i] = ' '.code.toByte()
            }
        }
        out.write(sanitized, 0, len)
    }
}

object TiltNoOpConnectionProvider : StreamConnectionProvider {
    override fun start() = Unit

    override fun getInputStream(): InputStream = InputStream.nullInputStream()

    override fun getOutputStream(): OutputStream = OutputStream.nullOutputStream()

    override fun stop() = Unit

    override fun isAlive() = false
}
