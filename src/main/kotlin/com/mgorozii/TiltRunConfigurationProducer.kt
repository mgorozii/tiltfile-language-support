package com.mgorozii

import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.LazyRunConfigurationProducer
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.Ref
import com.intellij.psi.PsiElement

class TiltRunConfigurationProducer :
    LazyRunConfigurationProducer<TiltRunConfiguration>(),
    DumbAware {
    override fun getConfigurationFactory() = TiltConfigurationType().configurationFactories.single()

    override fun setupConfigurationFromContext(
        configuration: TiltRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>,
    ): Boolean {
        val file = context.tiltfile() ?: return false
        configuration.name = "Tilt"
        configuration.workingDirectory = file.parent?.path ?: return false
        context.psiLocation?.let(sourceElement::set)
        return true
    }

    override fun isConfigurationFromContext(
        configuration: TiltRunConfiguration,
        context: ConfigurationContext,
    ): Boolean {
        val file = context.tiltfile() ?: return false
        return configuration.workingDirectory == file.parent?.path
    }

    private fun ConfigurationContext.tiltfile() = psiLocation?.containingFile?.virtualFile?.takeIf { it.name == "Tiltfile" }
}
