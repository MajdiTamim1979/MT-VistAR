package com.mtproducts.mtvistar.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Local offline WAV effect bank. Every generated asset is 48 kHz, mono,
 * signed 16-bit PCM. No network or random particle effects are involved.
 */
class EntitySoundEngine(context: Context) : AutoCloseable {
    private val appContext = context.applicationContext
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundIds = mutableMapOf<String, Int>()
    private val readyIds = mutableSetOf<Int>()

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            synchronized(this) {
                if (status == 0) readyIds += sampleId
            }
        }
        listOf("feed", "drink", "shake", "tickle", "listen").forEach(::preloadWav)
        listOf("apple", "strawberry", "fish", "carrot", "grain", "water", "cup").forEach { entity ->
            listOf("feed", "drink").forEach { action -> preloadWav("$entity-$action") }
        }
    }

    @Synchronized
    fun preloadWav(key: String): Int {
        soundIds[key]?.let { return it }
        val safeName = key.lowercase().replace(Regex("[^a-z0-9-]"), "")
        require(safeName.isNotBlank()) { "Invalid sound key" }
        val directory = File(appContext.filesDir, "audio").apply { mkdirs() }
        val wav = File(directory, "$safeName.wav")
        if (!wav.exists() || wav.length() < WAV_HEADER_BYTES + SAMPLE_RATE / 4L * 2L) {
            FileOutputStream(wav).use { it.write(createWave(safeName)) }
        }
        val id = soundPool.load(wav.absolutePath, 1)
        soundIds[key] = id
        return id
    }

    @Synchronized
    fun playEntitySound(entity: String, action: String): Boolean {
        val key = "$entity-$action".lowercase()
        val id = soundIds[key] ?: soundIds[action.lowercase()] ?: return false
        if (id !in readyIds) return false
        return soundPool.play(id, 1f, 1f, 1, 0, 1f) != 0
    }

    override fun close() {
        synchronized(this) {
            readyIds.clear()
            soundIds.clear()
            soundPool.release()
        }
    }

    private fun createWave(key: String): ByteArray {
        val durationSeconds = if (key.contains("shake")) 0.42 else 0.58
        val count = (SAMPLE_RATE * durationSeconds).toInt()
        val pcm = ByteArray(count * 2)
        val entityHash = key.hashCode().toUInt().toLong()
        val baseHz = 170.0 + (entityHash % 280L)
        val action = when {
            key.contains("drink") -> 2
            key.contains("shake") -> 3
            key.contains("tickle") -> 4
            key.contains("listen") -> 5
            else -> 1
        }
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val envelope = when (action) {
                1 -> exp(-5.2 * progress) * (1.0 - exp(-45.0 * progress))
                2 -> (0.35 + 0.65 * sin(2.0 * PI * 5.0 * t).coerceAtLeast(0.0)) * exp(-2.0 * progress)
                3 -> if ((i / 1900) % 2 == 0) 0.72 else 0.18
                4 -> (0.5 + 0.5 * sin(2.0 * PI * 13.0 * t)) * exp(-1.7 * progress)
                else -> exp(-4.0 * progress) * (0.4 + 0.6 * sin(2.0 * PI * 3.0 * t).coerceAtLeast(0.0))
            }
            val tone = when (action) {
                1 -> sin(2.0 * PI * baseHz * t) * 0.55 + sin(2.0 * PI * baseHz * 2.3 * t) * 0.2
                2 -> sin(2.0 * PI * (baseHz * 0.55 + 90.0 * progress) * t) * 0.45 +
                    sin(2.0 * PI * 43.0 * t) * 0.18
                3 -> sin(2.0 * PI * baseHz * t) * 0.25 + sin(2.0 * PI * baseHz * 3.1 * t) * 0.25
                4 -> sin(2.0 * PI * (baseHz * 1.7) * t) * 0.5
                else -> sin(2.0 * PI * baseHz * 1.5 * t) * 0.45 +
                    sin(2.0 * PI * baseHz * 2.0 * t) * 0.18
            }
            val sample = (tone * envelope * 0.72).coerceIn(-1.0, 1.0)
            val value = (sample * Short.MAX_VALUE).toInt().toShort()
            pcm[i * 2] = (value.toInt() and 0xff).toByte()
            pcm[i * 2 + 1] = ((value.toInt() ushr 8) and 0xff).toByte()
        }

        val dataSize = pcm.size
        val header = ByteBuffer.allocate(WAV_HEADER_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16)
        header.putShort(1)
        header.putShort(1)
        header.putInt(SAMPLE_RATE)
        header.putInt(SAMPLE_RATE * 2)
        header.putShort(2)
        header.putShort(16)
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(dataSize)
        return header.array() + pcm
    }

    private companion object {
        const val SAMPLE_RATE = 48_000
        const val WAV_HEADER_BYTES = 44
    }
}
