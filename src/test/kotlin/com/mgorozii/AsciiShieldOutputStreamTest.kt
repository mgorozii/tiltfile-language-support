package com.mgorozii

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream

class AsciiShieldOutputStreamTest {
    @Test
    fun testShieldsNonAsciiBytes() {
        val out = ByteArrayOutputStream()
        val shield = AsciiShieldOutputStream(out)

        shield.write("привет".toByteArray(Charsets.UTF_8))
        assertEquals(" ".repeat(12), out.toString(Charsets.UTF_8))

        val outChinese = ByteArrayOutputStream()
        AsciiShieldOutputStream(outChinese).write("你好".toByteArray(Charsets.UTF_8))
        assertEquals(" ".repeat(6), outChinese.toString(Charsets.UTF_8))
    }

    @Test
    fun testPassesAsciiBytes() {
        val out = ByteArrayOutputStream()
        val shield = AsciiShieldOutputStream(out)

        val input = "hello 123!".toByteArray(Charsets.UTF_8)
        shield.write(input)

        assertEquals("hello 123!", out.toString(Charsets.UTF_8))
    }

    @Test
    fun testShieldsSingleNonAsciiByteWrites() {
        val out = ByteArrayOutputStream()
        val shield = AsciiShieldOutputStream(out)

        shield.write('A'.code)
        shield.write(0xD0)
        shield.write('!'.code)

        assertEquals("A !", out.toString(Charsets.UTF_8))
    }
}
