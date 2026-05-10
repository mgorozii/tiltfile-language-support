package com.mgorozii

import com.intellij.lang.Language

class TiltLanguage private constructor() : Language(ID) {
    companion object {
        const val ID = "Tilt"

        @JvmField val INSTANCE = TiltLanguage()
    }
}
