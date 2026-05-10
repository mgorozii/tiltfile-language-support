package com.mgorozii

import com.intellij.execution.ExecutionException
import com.intellij.execution.Executor
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationType
import com.intellij.execution.configurations.ConfigurationTypeBase
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.configurations.RunConfigurationBase
import com.intellij.execution.configurations.RunConfigurationOptions
import com.intellij.execution.configurations.RunProfileState
import com.intellij.execution.process.KillableProcessHandler
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.icons.AllIcons
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBTextField
import com.intellij.util.io.BaseOutputReader
import javax.swing.JComponent

class TiltConfigurationType :
    ConfigurationTypeBase(
        "TiltRunConfiguration",
        TiltBundle.message("run.configuration.name"),
        TiltBundle.message("run.configuration.description"),
        AllIcons.Actions.Execute,
    ) {
    private val factory = TiltConfigurationFactory(this)

    init {
        addFactory(factory)
    }
}

class TiltConfigurationFactory(
    type: ConfigurationType,
) : ConfigurationFactory(type) {
    override fun getId() = "TiltFactory"

    override fun getOptionsClass() = TiltRunConfigurationOptions::class.java

    override fun createTemplateConfiguration(project: Project) =
        TiltRunConfiguration(project, this, TiltBundle.message("run.configuration.name"))
}

class TiltRunConfigurationOptions : RunConfigurationOptions() {
    var arguments by string()
    var workingDirectory by string()
}

class TiltRunConfiguration(
    project: Project,
    factory: ConfigurationFactory,
    name: String,
) : RunConfigurationBase<TiltRunConfigurationOptions>(project, factory, name) {
    var arguments: String
        get() = options.arguments ?: ""
        set(value) {
            options.arguments = value
        }

    var workingDirectory: String?
        get() = options.workingDirectory ?: project.tiltWorkingDirectory()
        set(value) {
            options.workingDirectory = value
        }

    override fun getOptions(): TiltRunConfigurationOptions = super.getOptions() as TiltRunConfigurationOptions

    override fun getConfigurationEditor(): SettingsEditor<out TiltRunConfiguration> = TiltSettingsEditor(project)

    override fun checkConfiguration() = Unit

    override fun getState(
        executor: Executor,
        environment: ExecutionEnvironment,
    ): RunProfileState = TiltCommandLineState(environment, workingDirectory, arguments)
}

class TiltSettingsEditor(
    private val project: Project,
) : SettingsEditor<TiltRunConfiguration>() {
    private val argumentsField = JBTextField()
    private val workingDirectoryField =
        TextFieldWithBrowseButton().apply {
            val descriptor =
                FileChooserDescriptorFactory
                    .createSingleFolderDescriptor()
                    .withTitle(TiltBundle.message("run.configuration.working.directory.title"))
                    .withDescription(TiltBundle.message("run.configuration.working.directory.description"))
            addBrowseFolderListener(
                com.intellij.openapi.ui
                    .TextBrowseFolderListener(descriptor, project),
            )
        }

    override fun resetEditorFrom(configuration: TiltRunConfiguration) {
        argumentsField.text = configuration.arguments
        workingDirectoryField.text = configuration.workingDirectory.orEmpty()
    }

    override fun applyEditorTo(configuration: TiltRunConfiguration) {
        configuration.arguments = argumentsField.text.trim()
        configuration.workingDirectory = workingDirectoryField.text.trim().ifBlank { project.tiltWorkingDirectory() }
    }

    override fun createEditor(): JComponent =
        com.intellij.ui.dsl.builder.panel {
            row(TiltBundle.message("run.configuration.arguments.label")) {
                cell(argumentsField).align(com.intellij.ui.dsl.builder.AlignX.FILL)
            }
            row(TiltBundle.message("run.configuration.working.directory.label")) {
                cell(workingDirectoryField).align(com.intellij.ui.dsl.builder.AlignX.FILL)
            }
        }
}

class TiltCommandLineState(
    environment: ExecutionEnvironment,
    private val workingDirectory: String?,
    private val arguments: String,
) : com.intellij.execution.configurations.CommandLineState(environment) {
    fun createCommandLine(): GeneralCommandLine {
        val workDirectory = requireNotNull(workingDirectory) { "Tilt working directory is unavailable." }
        val parameters = mutableListOf("up")
        TiltDebugSupport.maybeAddVerboseFlag(parameters)
        if (arguments.isNotBlank()) {
            parameters += arguments.split(Regex("\\s+")).filter(String::isNotBlank)
        }
        return GeneralCommandLine("tilt", *parameters.toTypedArray()).withWorkDirectory(workDirectory).also {
            TiltDebugSupport.logCommandStart("Tilt Up", it)
        }
    }

    @Throws(ExecutionException::class)
    override fun startProcess(): KillableProcessHandler =
        object : KillableProcessHandler(createCommandLine()) {
            override fun readerOptions(): BaseOutputReader.Options = BaseOutputReader.Options.forMostlySilentProcess()
        }
}
