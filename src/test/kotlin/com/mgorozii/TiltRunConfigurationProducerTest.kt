package com.mgorozii

import com.intellij.execution.actions.ConfigurationContext
import com.intellij.openapi.util.Ref
import com.intellij.psi.PsiElement
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.lang.reflect.Method

class TiltRunConfigurationProducerTest : BasePlatformTestCase() {
    fun testSetupConfigurationFromContextUsesTiltfileWorkingDirectory() {
        val file = myFixture.addFileToProject("Tiltfile", "k8s_yaml('app.yaml')")
        val context = mock<ConfigurationContext>()
        whenever(context.psiLocation).thenReturn(file)
        val configuration = newConfiguration("Unnamed")
        val sourceElement = Ref.create<PsiElement>()

        val accepted = producer().setup(configuration, context, sourceElement)

        assertTrue(accepted)
        assertEquals("Tilt", configuration.name)
        assertEquals(file.virtualFile.parent.path, configuration.workingDirectory)
        assertSame(file, sourceElement.get())
    }

    fun testRejectsNonTiltfile() {
        val file = myFixture.addFileToProject("not-tilt.star", "print('x')")
        val context = mock<ConfigurationContext>()
        whenever(context.psiLocation).thenReturn(file)
        val configuration = newConfiguration()
        val sourceElement = Ref.create<PsiElement>()

        val accepted = producer().setup(configuration, context, sourceElement)

        assertFalse(accepted)
    }

    private fun newConfiguration(name: String = "Tilt"): TiltRunConfiguration =
        TiltRunConfiguration(project, TiltConfigurationType().configurationFactories.single(), name)

    private fun producer() = TiltRunConfigurationProducerReflection(TiltRunConfigurationProducer())
}

private class TiltRunConfigurationProducerReflection(
    private val producer: TiltRunConfigurationProducer,
) {
    private val method: Method =
        TiltRunConfigurationProducer::class.java
            .getDeclaredMethod(
                "setupConfigurationFromContext",
                TiltRunConfiguration::class.java,
                ConfigurationContext::class.java,
                Ref::class.java,
            ).apply {
                isAccessible = true
            }

    fun setup(
        configuration: TiltRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>,
    ): Boolean = method.invoke(producer, configuration, context, sourceElement) as Boolean
}
