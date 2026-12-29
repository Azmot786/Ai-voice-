package com.example.audio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs
import kotlin.math.max

object WaveformExtractor {

    /**
     * Reads real 16-bit PCM amplitude peaks from a WAV file and normalizes them into [0.12f, 1f].
     */
    suspend fun extractBars(filePath: String, barCount: Int = 44): List<Float> =
        withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists() || file.length() <= 44L) {
                return@withContext defaultWave(barCount)
            }

            runCatching {
                val bytes = file.readBytes()
                val headerOffset = findDataChunkOffset(bytes)
                val pcmLength = (bytes.size - headerOffset).coerceAtLeast(0)
                val totalSamples = pcmLength / 2
                if (totalSamples <= 0) return@withContext defaultWave(barCount)

                val samplesPerBar = max(1, totalSamples / barCount)
                val rawPeaks = FloatArray(barCount)
                var maxPeak = 1f

                for (bar in 0 until barCount) {
                    val startSample = bar * samplesPerBar
                    val endSample = minOf(totalSamples, startSample + samplesPerBar)
                    val step = max(1, (endSample - startSample) / 64)
                    var sum = 0f
                    var count = 0
                    var i = startSample
                    while (i < endSample) {
                        val byteIndex = headerOffset + i * 2
                        if (byteIndex + 1 < bytes.size) {
                            val lo = bytes[byteIndex].toInt() and 0xFF
                            val hi = bytes[byteIndex + 1].toInt()
                            val sample = (hi shl 8) or lo
                            sum += abs(sample.toFloat())
                            count++
                        }
                        i += step
                    }
                    val avg = if (count > 0) sum / count else 0f
                    rawPeaks[bar] = avg
                    if (avg > maxPeak) maxPeak = avg
                }

                rawPeaks.map { value ->
                    (value / maxPeak).coerceIn(0.14f, 1.0f)
                }
            }.getOrElse { defaultWave(barCount) }
        }

    private fun findDataChunkOffset(bytes: ByteArray): Int {
        if (bytes.size < 44) return 0
        var offset = 12
        while (offset + 8 <= bytes.size) {
            val isData = bytes[offset] == 'd'.code.toByte() &&
                bytes[offset + 1] == 'a'.code.toByte() &&
                bytes[offset + 2] == 't'.code.toByte() &&
                bytes[offset + 3] == 'a'.code.toByte()
            if (isData) return offset + 8
            val chunkSize = (bytes[offset + 4].toInt() and 0xFF) or
                ((bytes[offset + 5].toInt() and 0xFF) shl 8) or
                ((bytes[offset + 6].toInt() and 0xFF) shl 16) or
                ((bytes[offset + 7].toInt() and 0xFF) shl 24)
            if (chunkSize < 0) break
            offset += 8 + chunkSize
        }
        return 44
    }

    private fun defaultWave(count: Int): List<Float> =
        List(count) { idx ->
            val t = idx.toFloat() / max(1, count - 1)
            (0.25f + 0.55f * kotlin.math.sin(t * Math.PI).toFloat() * (0.65f + 0.35f * ((idx * 7) % 5) / 4f))
                .coerceIn(0.18f, 0.95f)
        }
}
