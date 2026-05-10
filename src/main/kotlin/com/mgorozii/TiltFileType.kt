package com.mgorozii

import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

class TiltFileType private constructor() : LanguageFileType(TiltLanguage.INSTANCE) {
    override fun getName() = "Tiltfile"

    override fun getDescription() = "Tilt configuration file"

    override fun getDefaultExtension() = "tiltfile"

    override fun getIcon(): Icon? = null

    companion object {
        @JvmField val INSTANCE = TiltFileType()
    }
}
