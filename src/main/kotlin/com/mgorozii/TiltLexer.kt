package com.mgorozii

import com.intellij.lexer.FlexAdapter

class TiltLexer : FlexAdapter(TiltGeneratedLexer(null))
