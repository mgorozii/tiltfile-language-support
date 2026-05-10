package com.mgorozii

import com.mgorozii.rst.RstToMdConverter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TiltHoverFeatureTest {
    @Test
    fun testReformatReST() {
        val rst =
            """
            .. code-block:: python
            
               print("ok")
            """.trimIndent()

        val md = RstToMdConverter.convert(rst)
        assertEquals("```python\nprint(\"ok\")\n```", md)
    }
}
