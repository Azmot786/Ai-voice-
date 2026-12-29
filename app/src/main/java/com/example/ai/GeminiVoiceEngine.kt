package com.example.ai

import android.util.Log
import com.example.data.StylePreset
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val TAG = "GeminiVoiceEngine"
private const val TTS_MODEL_NAME = "gemini-3.1-flash-tts-preview"
private const val SCRIPT_PRIMARY_MODEL = "gemini-4-hydrogen"
private const val SCRIPT_FALLBACK_MODEL = "gemini-3.5-flash-lite"

private const val TTS_TIMEOUT_MS = 55_000L
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedAudio(
    val wavBytes: ByteArray,
    val mimeType: String,
)

data class DialogueTurn(
    val speakerName: String,
    val voiceId: String,
    val text: String,
)

class GeminiVoiceEngine {

    private fun createScriptModel(
        modelName: String,
        level: ThinkingLevel,
        maxTokens: Int = 1024,
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                maxOutputTokens = maxTokens
            },
        )

    private val primaryScriptModel by lazy {
        createScriptModel(SCRIPT_PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackScriptModel by lazy {
        createScriptModel(SCRIPT_FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val primaryTagModel by lazy {
        createScriptModel(SCRIPT_PRIMARY_MODEL, ThinkingLevel.LOW, maxTokens = 8192)
    }

    private val fallbackTagModel by lazy {
        createScriptModel(SCRIPT_FALLBACK_MODEL, ThinkingLevel.MINIMAL, maxTokens = 8192)
    }

    private val dialogueTagSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "taggedLines" to Schema.array(
                    items = Schema.string(description = "Original line text with inline emotion tags added"),
                    description = "Array of tagged dialogue lines matching input order and count",
                )
            )
        )
    }

    private fun createDialogueTagModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dialogueTagSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryDialogueTagModel by lazy {
        createDialogueTagModel(SCRIPT_PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackDialogueTagModel by lazy {
        createDialogueTagModel(SCRIPT_FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryScriptModel,
        fallback: GenerativeModel = fallbackScriptModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun synthesizeSpeech(
        scriptText: String,
        voiceId: String,
        languageCode: String,
        style: StylePreset,
        onProgress: (currentPart: Int, totalParts: Int) -> Unit = { _, _ -> },
    ): GeneratedAudio {
        val trimmed = scriptText.trim()
        require(trimmed.isNotEmpty()) { "Script text cannot be empty." }

        val chunks = splitScriptIntoChunks(trimmed, maxChunkChars = 1_200)
        val totalParts = chunks.size

        val ttsModel = Firebase.ai.generativeModel(
            modelName = TTS_MODEL_NAME,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice(voiceId))
            },
        )

        val pcmOutput = ByteArrayOutputStream()
        var detectedSampleRate = 24_000

        chunks.forEachIndexed { index, chunkText ->
            currentCoroutineContext().ensureActive()
            onProgress(index + 1, totalParts)

            val styledPrompt = if (style.instruction.isNotBlank() && !chunkText.startsWith("[")) {
                "${style.instruction}$chunkText"
            } else {
                chunkText
            }

            val response = withTimeout(TTS_TIMEOUT_MS) {
                ttsModel.generateContent(styledPrompt)
            }

            val parts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
            val audioParts = parts.filterIsInstance<InlineDataPart>()

            if (audioParts.isEmpty()) {
                val fallbackText = response.text
                Log.e(TAG, "TTS chunk ${index + 1}/$totalParts contained no audio inline data. Text=$fallbackText, lang=$languageCode")
                throw IllegalStateException(
                    "Voice model returned no audio for part ${index + 1} of $totalParts. Please try again."
                )
            }

            val chunkMime = audioParts.first().mimeType
            val chunkBytes = if (audioParts.size == 1) {
                audioParts.first().inlineData
            } else {
                val stream = ByteArrayOutputStream()
                audioParts.forEach { part -> stream.write(part.inlineData) }
                stream.toByteArray()
            }

            if (isWavBytes(chunkBytes)) {
                if (index == 0) {
                    detectedSampleRate = extractWavSampleRate(chunkBytes) ?: extractSampleRate(chunkMime) ?: 24_000
                }
                val dataOffset = findWavDataOffset(chunkBytes)
                if (dataOffset < chunkBytes.size) {
                    pcmOutput.write(chunkBytes, dataOffset, chunkBytes.size - dataOffset)
                }
            } else {
                if (index == 0) {
                    detectedSampleRate = extractSampleRate(chunkMime) ?: 24_000
                }
                pcmOutput.write(chunkBytes)
            }
        }

        val finalWavBytes = wrapPcmAsWav(
            pcmData = pcmOutput.toByteArray(),
            sampleRate = detectedSampleRate,
            channels = 1,
            bitsPerSample = 16,
        )
        return GeneratedAudio(wavBytes = finalWavBytes, mimeType = "audio/wav")
    }

    private fun splitScriptIntoChunks(text: String, maxChunkChars: Int): List<String> {
        if (text.length <= maxChunkChars) return listOf(text)
        val result = mutableListOf<String>()
        var start = 0
        val length = text.length

        while (start < length) {
            val remaining = length - start
            if (remaining <= maxChunkChars) {
                val tail = text.substring(start).trim()
                if (tail.isNotEmpty()) result.add(tail)
                break
            }
            val endLimit = start + maxChunkChars
            val window = text.substring(start, endLimit)

            // Prefer paragraph breaks, then sentence endings (including Hindi danda '।'), then commas/spaces.
            val splitOffset = listOf(
                window.lastIndexOf("\n\n"),
                window.lastIndexOf('\n'),
                window.lastIndexOf('।'),
                window.lastIndexOf('.'),
                window.lastIndexOf('?'),
                window.lastIndexOf('!'),
                window.lastIndexOf(','),
                window.lastIndexOf(' '),
            ).firstOrNull { it >= maxChunkChars / 3 } ?: -1

            val cutIndex = if (splitOffset >= 0) start + splitOffset + 1 else endLimit
            val piece = text.substring(start, cutIndex).trim()
            if (piece.isNotEmpty()) result.add(piece)
            start = cutIndex
        }
        return result
    }

    private fun isWavBytes(bytes: ByteArray): Boolean =
        bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() &&
            bytes[9] == 'A'.code.toByte() &&
            bytes[10] == 'V'.code.toByte() &&
            bytes[11] == 'E'.code.toByte()

    private fun findWavDataOffset(bytes: ByteArray): Int {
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
        return 44.coerceAtMost(bytes.size)
    }

    private fun extractWavSampleRate(bytes: ByteArray): Int? {
        if (bytes.size < 28) return null
        val rate = (bytes[24].toInt() and 0xFF) or
            ((bytes[25].toInt() and 0xFF) shl 8) or
            ((bytes[26].toInt() and 0xFF) shl 16) or
            ((bytes[27].toInt() and 0xFF) shl 24)
        return rate.takeIf { it in 8_000..96_000 }
    }

    suspend fun generateScript(
        topic: String,
        languageLabel: String,
        styleLabel: String,
    ): String {
        val prompt = """
            Write a short, natural, engaging voiceover script (2 to 4 sentences, ready to speak aloud) about:
            "$topic"

            Requirements:
            - Language: $languageLabel (if Hindi, use clean Devanagari script; keep natural conversational flow).
            - Tone/Style: $styleLabel.
            - You may optionally include at most one expressive audio tag like [short pause], [excited], or [warmly] where natural.
            - Output ONLY the spoken script text. No titles, no quotes, no stage headings, no markdown.
        """.trimIndent()

        val result = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }

        if (result.isBlank()) {
            throw IllegalStateException("AI could not draft a script. Please try a different topic.")
        }
        return result
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun synthesizeDialogue(
        turns: List<DialogueTurn>,
        languageCode: String,
        onProgress: (currentLine: Int, totalLines: Int, speakerName: String) -> Unit = { _, _, _ -> },
    ): GeneratedAudio {
        val validTurns = turns.filter { it.text.isNotBlank() }
        require(validTurns.isNotEmpty()) { "Add at least one dialogue line." }

        val pcmOutput = ByteArrayOutputStream()
        var detectedSampleRate = 24_000
        val totalLines = validTurns.size
        val modelCache = mutableMapOf<String, GenerativeModel>()

        validTurns.forEachIndexed { turnIndex, turn ->
            currentCoroutineContext().ensureActive()
            onProgress(turnIndex + 1, totalLines, turn.speakerName)

            val model = modelCache.getOrPut(turn.voiceId) {
                Firebase.ai.generativeModel(
                    modelName = TTS_MODEL_NAME,
                    generationConfig = generationConfig {
                        responseModalities = listOf(ResponseModality.AUDIO)
                        speechConfig = SpeechConfig(voice = Voice(turn.voiceId))
                    },
                )
            }

            val chunks = splitScriptIntoChunks(turn.text.trim(), maxChunkChars = 1_200)
            chunks.forEach { chunkText ->
                currentCoroutineContext().ensureActive()
                val response = withTimeout(TTS_TIMEOUT_MS) {
                    model.generateContent(chunkText)
                }
                val audioParts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
                    .filterIsInstance<InlineDataPart>()

                if (audioParts.isEmpty()) {
                    Log.e(TAG, "Dialogue TTS turn ${turnIndex + 1} (${turn.speakerName}) empty. lang=$languageCode")
                    throw IllegalStateException(
                        "Voice model returned no audio for ${turn.speakerName} (line ${turnIndex + 1})."
                    )
                }

                val chunkMime = audioParts.first().mimeType
                val chunkBytes = if (audioParts.size == 1) {
                    audioParts.first().inlineData
                } else {
                    val stream = ByteArrayOutputStream()
                    audioParts.forEach { part -> stream.write(part.inlineData) }
                    stream.toByteArray()
                }

                if (isWavBytes(chunkBytes)) {
                    if (pcmOutput.size() == 0) {
                        detectedSampleRate = extractWavSampleRate(chunkBytes) ?: extractSampleRate(chunkMime) ?: 24_000
                    }
                    val dataOffset = findWavDataOffset(chunkBytes)
                    if (dataOffset < chunkBytes.size) {
                        pcmOutput.write(chunkBytes, dataOffset, chunkBytes.size - dataOffset)
                    }
                } else {
                    if (pcmOutput.size() == 0) {
                        detectedSampleRate = extractSampleRate(chunkMime) ?: 24_000
                    }
                    pcmOutput.write(chunkBytes)
                }
            }

            // Insert a crisp 260ms silence pause between speaker turns for natural conversation rhythm.
            if (turnIndex < totalLines - 1) {
                val silenceSamples = (detectedSampleRate * 0.26).toInt()
                pcmOutput.write(ByteArray(silenceSamples * 2))
            }
        }

        val finalWavBytes = wrapPcmAsWav(
            pcmData = pcmOutput.toByteArray(),
            sampleRate = detectedSampleRate,
            channels = 1,
            bitsPerSample = 16,
        )
        return GeneratedAudio(wavBytes = finalWavBytes, mimeType = "audio/wav")
    }

    suspend fun autoTagScript(
        scriptText: String,
        styleLabel: String,
    ): String {
        val trimmed = scriptText.trim()
        require(trimmed.isNotEmpty()) { "Script text cannot be empty." }

        val prompt = """
            You are an expert voiceover director adding ElevenLabs-style inline audio emotion tags to a script.

            Rules:
            1. Keep EVERY original word, spelling, punctuation, and language (Hindi Devanagari, Hinglish, English, etc.) 100% EXACTLY the same. Do NOT translate, rewrite, summarize, or remove any text.
            2. Insert natural inline bracketed tags ONLY where they genuinely enhance delivery. Use tags from:
               [excited], [warmly], [cheerfully], [whispering], [laughs], [chuckles], [sighs], [gasp], [curious], [dramatic], [serious], [sadly], [slowly], [short pause], [clears throat].
            3. Keep tags tasteful (roughly 1 to 2 tags per sentence or emotional beat). Don't spam tags on every word.
            4. Overall style hint: $styleLabel.
            5. Output ONLY the tagged script text. No markdown, no explanations, no quotes.

            Script:
            $trimmed
        """.trimIndent()

        val result = runWithFallback(
            primary = primaryTagModel,
            fallback = fallbackTagModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }

        if (result.isBlank()) {
            throw IllegalStateException("AI could not add tags. Please try again.")
        }
        return result
    }

    suspend fun autoTagDialogueLines(
        lines: List<Pair<String, String>>,
    ): List<String> {
        require(lines.isNotEmpty()) { "No dialogue lines to tag." }

        val payload = JSONArray().apply {
            lines.forEachIndexed { index, (speakerName, text) ->
                put(
                    JSONObject().apply {
                        put("index", index)
                        put("speaker", speakerName)
                        put("text", text)
                    }
                )
            }
        }

        val prompt = """
            You are an expert podcast and voiceover director adding ElevenLabs-style inline audio emotion tags to each speaker turn in a dialogue.

            Rules:
            1. Return EXACTLY ${lines.size} items in "taggedLines", matching the input order.
            2. Keep EVERY original word, spelling, punctuation, and language (Hindi Devanagari, Hinglish, English, etc.) 100% EXACTLY the same. Do NOT translate or rewrite.
            3. Add natural contextual inline tags such as:
               [excited], [warmly], [cheerfully], [whispering], [laughs], [chuckles], [sighs], [gasp], [curious], [dramatic], [serious], [sadly], [slowly], [short pause].
            4. Make reactions between speakers feel alive (e.g., [laughs] or [curious] when responding).

            Dialogue JSON:
            $payload
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryDialogueTagModel,
            fallback = fallbackDialogueTagModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned empty dialogue tags.")
        }

        val arr = JSONObject(jsonString).getJSONArray("taggedLines")
        if (arr.length() != lines.size) {
            throw IllegalStateException("Tagged line count mismatch (${arr.length()} vs ${lines.size}). Please retry.")
        }
        return List(arr.length()) { idx -> arr.getString(idx).trim() }
    }

    private fun extractSampleRate(mimeType: String): Int? {
        val match = Regex("rate=(\\d+)", RegexOption.IGNORE_CASE).find(mimeType)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    private fun wrapPcmAsWav(
        pcmData: ByteArray,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int,
    ): ByteArray {
        val byteRate = sampleRate * channels * (bitsPerSample / 8)
        val blockAlign = channels * (bitsPerSample / 8)
        val dataSize = pcmData.size
        val chunkSize = 36 + dataSize

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(chunkSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1) // AudioFormat = PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        return ByteArray(header.size + pcmData.size).apply {
            System.arraycopy(header, 0, this, 0, header.size)
            System.arraycopy(pcmData, 0, this, header.size, pcmData.size)
        }
    }
}
