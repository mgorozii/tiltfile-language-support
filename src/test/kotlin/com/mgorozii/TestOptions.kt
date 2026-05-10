package com.mgorozii

import com.intellij.execution.configurations.RunConfigurationOptions

class TestOptions : RunConfigurationOptions() {
    var arguments: String? by string()
    var workingDirectory: String? by string()
}
