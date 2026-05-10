package com.mgorozii

import com.intellij.codeInsight.template.TemplateActionContext
import com.intellij.codeInsight.template.TemplateContextType

class TiltTemplateContext : TemplateContextType("TILT") {
    override fun isInContext(templateActionContext: TemplateActionContext) = templateActionContext.file.fileType == TiltFileType.INSTANCE

    override fun getPresentableName() = "Tilt"
}
