plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.intellij.platform.grammarkit")
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.qodana)
}

group = providers.gradleProperty("group").get()
version = providers.gradleProperty("version").get()

kotlin {
    jvmToolchain(17)
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-Xjvm-default=all")
    }
}

detekt {
    toolVersion = libs.versions.detekt.get()
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(file("config/detekt/detekt.yml"))
}

ktlint {
    version.set(
        libs.versions.ktlint.engine
            .get(),
    )
}

qodana {
    // Defaults are usually fine.
}

tasks.named("qodanaScan") {
    mustRunAfter(tasks.named("detekt"))
    mustRunAfter(tasks.named("ktlintCheck"))
    mustRunAfter(tasks.named("test"))
    mustRunAfter(tasks.named("generateLexer"))
    mustRunAfter(tasks.named("patchPluginXml"))
    mustRunAfter(tasks.named("generateManifest"))

    dependsOn(
        "prepareSandbox",
        "buildPlugin",
        "loadKtlintReporters",
        "runKtlintCheckOverKotlinScripts",
        "runKtlintCheckOverMainSourceSet",
        "runKtlintCheckOverTestSourceSet",
        "ktlintKotlinScriptCheck",
        "ktlintMainSourceSetCheck",
        "ktlintTestSourceSetCheck",
        "verifyPlugin",
    )
}

dependencies {
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.vintage)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.junit4)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)

    intellijPlatform {
        intellijIdea("2025.3.4.1")
        bundledPlugin("com.intellij.java")
        plugin("com.redhat.devtools.lsp4ij", "0.18.0")
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
    }
}

tasks {
    generateLexer {
        sourceFile.set(file("src/main/grammars/TiltLexer.flex"))
        targetRootOutputDir.set(layout.buildDirectory.dir("generated/sources/lexer/main/java"))
        purgeOldFiles.set(true)
    }

    // Ensure all linting tasks depend on lexer generation to avoid validation errors
    withType<org.jlleitschuh.gradle.ktlint.tasks.KtLintCheckTask>().configureEach {
        dependsOn(generateLexer)
    }
    withType<org.jlleitschuh.gradle.ktlint.tasks.KtLintFormatTask>().configureEach {
        dependsOn(generateLexer)
    }
    withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
        dependsOn(generateLexer)
    }

    named("compileKotlin") {
        dependsOn(generateLexer)
    }

    named("compileJava") {
        dependsOn(generateLexer)
    }

    test {
        useJUnitPlatform()
        jvmArgs("-Xshare:off")
    }

    runIde {
        // Suppress the "No URL bundle (CFBundleURLTypes)" warning on macOS sandbox
        // Also suppress PluginManager warnings about Ultimate-only plugins in the unified distribution
        systemProperty(
            "idea.log.debug.categories",
            "#com.intellij.ui.mac.MacOSApplicationProvider:ERROR,#com.intellij.ide.plugins.PluginManager:ERROR",
        )
    }
}

sourceSets {
    main {
        java.srcDir(layout.buildDirectory.dir("generated/sources/lexer/main/java"))
    }
}

intellijPlatform {
    pluginVerification {
        ides {
            val ideVersion = project.findProperty("ideVersion") as String?
            if (ideVersion != null) {
                // Use the version passed from CI matrix
                create(org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.IntellijIdea, ideVersion)
            } else {
                // Default to current for local development
                current()
            }
        }
        freeArgs.set(
            listOf(
                "-missing-layout-classpath-file",
                "skip-silently",
            ),
        )
    }

    pluginConfiguration {
        ideaVersion {
            sinceBuild = "242"
        }
    }
}

tasks.withType<org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask> {
    maxHeapSize = "2g"
}
