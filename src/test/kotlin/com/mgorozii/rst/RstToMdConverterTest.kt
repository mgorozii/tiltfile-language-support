package com.mgorozii.rst

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RstToMdConverterTest {
    private fun convert(rst: String): String = RstToMdConverter.convert(rst)

    @Test
    fun testParagraphContinuation() {
        val rst = "First line\nSecond line"
        val expected = "First line\nSecond line"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testMultipleBlankLines() {
        val rst = "Paragraph 1\n\n\n\nParagraph 2"
        val expected = "Paragraph 1\n\nParagraph 2"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testTransitions() {
        val rst = "Paragraph\n\n--------\n\nNext paragraph"
        val expected = "Paragraph\n\n---\n\nNext paragraph"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testHeaderLevel1() {
        val rst = "Header\n======"
        val expected = "# Header"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testHeaderLevel2() {
        val rst = "H1\n==\n\nH2\n--"
        val expected = "# H1\n\n## H2"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testBulletLists() {
        val rst = "* Item 1\n* Item 2\n  + Subitem\n- Item 3"
        val expected = "- Item 1\n- Item 2\n    - Subitem\n- Item 3"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testEnumeratedLists() {
        val rst = "1. First\n2. Second\ni. Third\na. Fourth"
        val expected = "1. First\n1. Second\n1. Third\n1. Fourth"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testLiteralBlock() {
        val rst = "Code follows::\n\n    print(1)\n    print(2)"
        val expected = "Code follows:\n\n```\nprint(1)\nprint(2)\n```"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testDirectives() {
        val rst =
            ".. image:: /path/to/img.png\n   :alt: Some image\n\n" +
                ".. code-block:: python\n\n   import math\n\n.. warning::\n\n   Be careful!"
        val expected =
            "![Some image](/path/to/img.png)\n\n```python\nimport math\n```\n\n" +
                "> **Warning**\n>\n> Be careful!"
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testInlineRoles() {
        val rst = "Check :pep:`8` and :rfc:`2822`. Also :math:`x^2` and :sub:`2`."
        val expected =
            "Check [PEP 8](https://peps.python.org/pep-0008/) and " +
                "[RFC 2822](https://tools.ietf.org/html/rfc2822). Also \$x^2$ and <sub>2</sub>."
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testLinks() {
        val rst = "See `Tilt docs <https://docs.tilt.dev>`_ and `API </api>`_."
        val expected = "See [Tilt docs](https://docs.tilt.dev) and [API](/api)."
        assertEquals(expected, convert(rst))
    }

    @Test
    fun testEscapedMarkup() {
        val rst = "Escaped \\*asterisk\\*"
        val expected = "Escaped \\*asterisk\\*"
        assertEquals(expected, convert(rst))
    }
}
