package com.mtproducts.mtvistar.model

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertThrows
import org.junit.Test

class GlbValidatorTest {
    @Test fun acceptsMinimalGlbV2WithJsonFirstChunk() {
        withGlbFile(validGlb()) { file ->
            GlbValidator.validate(file, file.length())
        }
    }

    @Test fun rejectsWrongMagic() {
        val bytes = validGlb().also { it[0] = 0 }
        withGlbFile(bytes) { file -> assertThrows(IllegalArgumentException::class.java) { GlbValidator.validate(file) } }
    }

    @Test fun rejectsUnsupportedVersion() {
        val bytes = validGlb()
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).putInt(4, 1)
        withGlbFile(bytes) { file -> assertThrows(IllegalArgumentException::class.java) { GlbValidator.validate(file) } }
    }

    @Test fun rejectsContainerLengthMismatch() {
        val bytes = validGlb()
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).putInt(8, bytes.size + 4)
        withGlbFile(bytes) { file -> assertThrows(IllegalArgumentException::class.java) { GlbValidator.validate(file) } }
    }

    @Test fun rejectsNonJsonFirstChunk() {
        val bytes = validGlb()
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).putInt(16, 0x004E4942)
        withGlbFile(bytes) { file -> assertThrows(IllegalArgumentException::class.java) { GlbValidator.validate(file) } }
    }

    @Test fun rejectsChunkBeyondContainer() {
        val bytes = validGlb()
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).putInt(12, 64)
        withGlbFile(bytes) { file -> assertThrows(IllegalArgumentException::class.java) { GlbValidator.validate(file) } }
    }

    @Test fun rejectsDeclaredSourceSizeMismatch() {
        withGlbFile(validGlb()) { file ->
            assertThrows(IllegalArgumentException::class.java) { GlbValidator.validate(file, file.length() + 1) }
        }
    }

    private fun validGlb(): ByteArray {
        val bytes = ByteArray(24)
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).apply {
            putInt(0, 0x46546C67)
            putInt(4, 2)
            putInt(8, bytes.size)
            putInt(12, 4)
            putInt(16, 0x4E4F534A)
            put(20, '{'.code.toByte())
            put(21, '}'.code.toByte())
            put(22, ' '.code.toByte())
            put(23, ' '.code.toByte())
        }
        return bytes
    }

    private fun withGlbFile(bytes: ByteArray, block: (File) -> Unit) {
        val file = File.createTempFile("mtvistar-", ".glb")
        try {
            file.writeBytes(bytes)
            block(file)
        } finally {
            file.delete()
        }
    }
}
