package com.example.data

import android.content.Context
import android.media.MediaMetadataRetriever
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VoiceRepository(
    context: Context,
    private val dao: VoiceClipDao,
) {
    private val voicesDir = File(context.filesDir, "voices").apply { mkdirs() }

    val allClips: Flow<List<VoiceClip>> = dao.observeAllClips()

    suspend fun saveGeneratedAudio(
        wavBytes: ByteArray,
        scriptText: String,
        voiceId: String,
        languageCode: String,
        styleId: String,
    ): VoiceClip = withContext(Dispatchers.IO) {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val safeVoice = voiceId.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
        val fileName = "aivoice_${safeVoice}_${timestamp}.wav"
        val file = File(voicesDir, fileName)
        file.writeBytes(wavBytes)

        val durationMs = computeWavDurationMs(file, wavBytes)
        val title = buildClipTitle(scriptText, voiceId)

        val clip = VoiceClip(
            title = title,
            scriptText = scriptText.trim(),
            voiceId = voiceId,
            languageCode = languageCode,
            styleId = styleId,
            filePath = file.absolutePath,
            durationMs = durationMs,
            fileSizeBytes = file.length(),
        )
        val id = dao.insertClip(clip)
        clip.copy(id = id)
    }

    suspend fun toggleFavorite(clip: VoiceClip) {
        dao.updateFavorite(clip.id, !clip.isFavorite)
    }

    suspend fun deleteClip(clip: VoiceClip) = withContext(Dispatchers.IO) {
        dao.deleteById(clip.id)
        runCatching {
            val file = File(clip.filePath)
            if (file.exists()) file.delete()
        }
    }

    suspend fun deleteAllClips() = withContext(Dispatchers.IO) {
        val clips = dao.getAllOnce()
        dao.deleteAll()
        clips.forEach { clip ->
            runCatching {
                val file = File(clip.filePath)
                if (file.exists()) file.delete()
            }
        }
        voicesDir.listFiles()?.forEach { file ->
            runCatching { file.delete() }
        }
    }

    private fun buildClipTitle(scriptText: String, voiceId: String): String {
        val cleaned = scriptText
            .replace(Regex("\\[[^\\]]*]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isBlank()) return "$voiceId Voice Clip"
        return if (cleaned.length <= 36) cleaned else cleaned.take(36).trimEnd() + "…"
    }

    private fun computeWavDurationMs(file: File, wavBytes: ByteArray): Long {
        val retriever = MediaMetadataRetriever()
        val retrieved = runCatching {
            retriever.setDataSource(file.absolutePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        }.getOrNull()
        runCatching { retriever.release() }
        if (retrieved != null && retrieved > 0L) return retrieved

        // Fallback: parse RIFF/WAVE header (sampleRate * byteRate) for exact duration.
        if (wavBytes.size >= 44) {
            val byteRate = ((wavBytes[28].toInt() and 0xFF)) or
                ((wavBytes[29].toInt() and 0xFF) shl 8) or
                ((wavBytes[30].toInt() and 0xFF) shl 16) or
                ((wavBytes[31].toInt() and 0xFF) shl 24)
            if (byteRate > 0) {
                val dataSize = (wavBytes.size - 44).coerceAtLeast(0)
                return (dataSize * 1000L) / byteRate
            }
        }
        return 0L
    }
}
