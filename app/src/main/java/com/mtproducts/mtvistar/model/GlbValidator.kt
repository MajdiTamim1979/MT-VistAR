package com.mtproducts.mtvistar.model

import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Bounded structural validation for a self-contained glTF 2.0 binary container.
 * Reads only the 20-byte GLB header/first-chunk header, never the full model into memory.
 */
object GlbValidator {
    private const val MAX_BYTES = 100L * 1024L * 1024L
    private const val HEADER_BYTES = 12
    private const val JSON_CHUNK_HEADER_BYTES = 8
    private const val JSON_CHUNK_TYPE = 0x4E4F534A // ASCII "JSON"

    fun validate(file: File, declaredSize: Long = -1L) {
        require(file.isFile) { "GLB source is not a regular file." }
        val actualSize = file.length()
        require(actualSize in 20L..MAX_BYTES) { "GLB size must be between 20 bytes and 100 MB." }
        require(declaredSize < 0L || declaredSize == actualSize) {
            "Copied GLB size does not match the selected source."
        }

        FileInputStream(file).use { input ->
            val header = ByteArray(HEADER_BYTES + JSON_CHUNK_HEADER_BYTES)
            var offset = 0
            while (offset < header.size) {
                val count = input.read(header, offset, header.size - offset)
                require(count > 0) { "GLB header or first chunk header is truncated." }
                offset += count
            }

            val data = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            require(data.getInt(0) == 0x46546C67) { "Invalid GLB magic; expected glTF." }
            require(data.getInt(4) == 2) { "Only GLB version 2 is supported." }
            require(data.getInt(8).toLong() == actualSize) {
                "GLB declared container length does not match the file size."
            }

            val jsonLength = data.getInt(12).toLong()
            val jsonType = data.getInt(16)
            require(jsonType == JSON_CHUNK_TYPE) { "The first GLB chunk must contain JSON." }
            require(jsonLength > 0L && jsonLength % 4L == 0L) {
                "GLB JSON chunk length must be positive and 4-byte aligned."
            }
            require(HEADER_BYTES + JSON_CHUNK_HEADER_BYTES + jsonLength <= actualSize) {
                "GLB JSON chunk extends beyond the declared container."
            }
        }
    }
}
