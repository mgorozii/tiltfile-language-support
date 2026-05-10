package com.mgorozii

import com.intellij.codeInsight.template.TemplateActionContext
import com.intellij.openapi.fileTypes.PlainTextFileType
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class TiltLiveTemplatesTest : BasePlatformTestCase() {
    fun testTiltTemplateContextMatchesOnlyTiltFiles() {
        val context = TiltTemplateContext()
        val tiltFile = myFixture.configureByText(TiltFileType.INSTANCE, "docker_build('img', '.')")
        val textFile = myFixture.configureByText(PlainTextFileType.INSTANCE, "docker_build('img', '.')")

        assertTrue(context.isInContext(TemplateActionContext.expanding(tiltFile, 0)))
        assertFalse(context.isInContext(TemplateActionContext.expanding(textFile, 0)))
    }

    fun testAllTiltSnippetsAreRegistered() {
        val expected =
            setOf(
                "docker_build",
                "docker_build_inline",
                "k8s_yaml",
                "k8s_kustomize",
                "k8s_helm",
                "k8s_yaml_cmd",
                "k8s_port_forward",
                "k8s_resource",
                "k8s_resource_group",
                "k8s_deployment",
                "k8s_secret",
                "k8s_configmap",
                "docker_compose",
                "docker_compose_overrides",
                "local_yarn",
                "local_go_server",
                "local_node_server",
                "kube_logs",
                "tilt_down",
                "k8s_custom_deploy",
                "k8s_app",
                "make_trigger",
                "local_tiltfile",
                "k8s_version",
                "tilt_version",
                "require_tool",
                "socat_tunnel",
                "manual_control",
                "manual_ignore",
                "wait_for_change",
            )
        val aliases =
            setOf(
                "db",
                "dbi",
                "ky",
                "kk",
                "kh",
                "kpf",
                "kr",
                "kg",
                "kd",
                "ks",
                "kcm",
                "dc",
                "dco",
                "ly",
                "lgs",
                "lns",
                "klog",
                "kcd",
                "ka",
                "mt",
                "ltf",
                "kv",
                "tv",
                "rt",
                "st",
                "mc",
                "mi",
                "wfc",
            )

        val pluginXml = javaClass.getResourceAsStream("/META-INF/plugin.xml")!!.reader().readText()
        assertTrue(pluginXml.contains("""<defaultLiveTemplates file="/liveTemplates/Tilt.xml""""))
        assertTrue(pluginXml.contains("""<liveTemplateContext contextId="TILT" implementation="com.mgorozii.TiltTemplateContext""""))

        val xml = javaClass.getResourceAsStream("/liveTemplates/Tilt.xml")!!.readBytes()
        val document =
            DocumentBuilderFactory
                .newInstance()
                .newDocumentBuilder()
                .parse(ByteArrayInputStream(xml))
        val templates =
            (0 until document.getElementsByTagName("template").length)
                .map { document.getElementsByTagName("template").item(it) as Element }

        val keys = templates.map { it.getAttribute("name") }.toSet()

        assertEquals("Tilt", document.documentElement.getAttribute("group"))
        assertEquals(expected + aliases, keys)
        assertEquals(58, templates.size)
        assertEquals(
            "k8s_yaml('\$PATH\$')\$END\$",
            templates.first { it.getAttribute("name") == "k8s_yaml" }.getAttribute("value"),
        )
        assertEquals(
            "k8s_yaml('\$PATH\$')\$END\$",
            templates.first { it.getAttribute("name") == "ky" }.getAttribute("value"),
        )
        assertEquals(
            "docker_build(\"\$IMAGE\$\", \"\$CONTEXT\$\")\$END\$",
            templates.first { it.getAttribute("name") == "docker_build" }.getAttribute("value"),
        )
        assertEquals(
            "docker_build(\"\$IMAGE\$\", \"\$CONTEXT\$\")\$END\$",
            templates.first { it.getAttribute("name") == "db" }.getAttribute("value"),
        )
        assertTrue(templates.none { it.getAttribute("value").startsWith("#") })
        assertTrue(templates.none { it.getAttribute("value").contains("\n\n") })
    }
}
