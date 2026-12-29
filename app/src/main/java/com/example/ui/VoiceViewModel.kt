package com.example.ui

import android.app.Application
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.DialogueTurn
import com.example.ai.GeminiVoiceEngine
import com.example.audio.AudioExportHelper
import com.example.audio.AudioPlayerController
import com.example.audio.PlaybackState
import com.example.audio.WaveformExtractor
import com.example.data.AppDatabase
import com.example.data.DialogueLine
import com.example.data.PreferencesManager
import com.example.data.SampleDialogue
import com.example.data.SampleScript
import com.example.data.SpeakerProfile
import com.example.data.VoiceCatalog
import com.example.data.VoiceClip
import com.example.data.VoiceLanguageGroup
import com.example.data.VoiceProfile
import com.example.data.VoiceRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "VoiceViewModel"
const val MAX_SCRIPT_CHARS = 20_000
const val MAX_SPEAKERS = 30

data class VoicePreviewState(
    val activeId: String? = null,
    val isLoading: Boolean = false,
    val isPlaying: Boolean = false,
)

enum class StudioMode {
    SINGLE,
    DIALOGUE,
}

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Generating(
        val currentPart: Int = 1,
        val totalParts: Int = 1,
        val statusLabel: String? = null,
    ) : GenerationUiState
    data class Success(val clip: VoiceClip) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

sealed interface ScriptWriterState {
    data object Idle : ScriptWriterState
    data object Writing : ScriptWriterState
    data class Error(val message: String) : ScriptWriterState
}

data class StudioFormState(
    val mode: StudioMode = StudioMode.SINGLE,
    val scriptText: String = "",
    val previousUntaggedScript: String? = null,
    val selectedVoiceId: String = "Puck",
    val selectedCharacterKey: String = "hi_02",
    val selectedLanguageCode: String = "hi-IN",
    val selectedStyleId: String = "natural",
    val showAllVoicesSheet: Boolean = false,
    val showScriptWriterSheet: Boolean = false,
    val scriptIdea: String = "",
    val isAutoTagging: Boolean = false,
    val speakers: List<SpeakerProfile> = listOf(
        SpeakerProfile(id = "sp_1", name = "Aarav", voiceId = "Puck", colorIndex = 0, characterKey = "hi_02"),
        SpeakerProfile(id = "sp_2", name = "Diya", voiceId = "Laomedeia", colorIndex = 1, characterKey = "hi_07"),
    ),
    val dialogueLines: List<DialogueLine> = listOf(
        DialogueLine(id = 1L, speakerId = "sp_1", text = ""),
        DialogueLine(id = 2L, speakerId = "sp_2", text = ""),
    ),
    val previousUntaggedDialogue: List<DialogueLine>? = null,
    val editingSpeakerId: String? = null,
)

class VoiceViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)
    private val db = AppDatabase.getInstance(application)
    private val repository = VoiceRepository(application, db.voiceClipDao())
    private val voiceEngine = GeminiVoiceEngine()
    private val playerController = AudioPlayerController(viewModelScope)

    private var nextLineId = 3L
    private var nextSpeakerNum = 3

    private val _themeMode = MutableStateFlow(prefs.themeMode)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val initialCharacter = VoiceCatalog.findCharacter(prefs.defaultVoiceId)
    private val _formState = MutableStateFlow(
        StudioFormState(
            selectedVoiceId = initialCharacter.id,
            selectedCharacterKey = initialCharacter.key,
            selectedLanguageCode = prefs.defaultLanguageCode,
        )
    )
    val formState: StateFlow<StudioFormState> = _formState.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

    private val _scriptWriterState = MutableStateFlow<ScriptWriterState>(ScriptWriterState.Idle)
    val scriptWriterState: StateFlow<ScriptWriterState> = _scriptWriterState.asStateFlow()

    val savedClips: StateFlow<List<VoiceClip>> = repository.allClips
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList(),
        )

    val playbackState: StateFlow<PlaybackState> = playerController.state

    private val _waveformCache = MutableStateFlow<Map<Long, List<Float>>>(emptyMap())
    val waveformCache: StateFlow<Map<Long, List<Float>>> = _waveformCache.asStateFlow()

    private val _previewState = MutableStateFlow(VoicePreviewState())
    val previewState: StateFlow<VoicePreviewState> = _previewState.asStateFlow()
    private var previewPlayer: MediaPlayer? = null
    private var previewJob: Job? = null

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun setStudioMode(mode: StudioMode) {
        _formState.update { it.copy(mode = mode) }
        if (_generationState.value is GenerationUiState.Error) {
            _generationState.value = GenerationUiState.Idle
        }
    }

    fun updateScriptText(text: String) {
        _formState.update {
            it.copy(
                scriptText = text.take(MAX_SCRIPT_CHARS),
                previousUntaggedScript = null,
            )
        }
        if (_generationState.value is GenerationUiState.Error) {
            _generationState.value = GenerationUiState.Idle
        }
    }

    fun insertExpressionTag(tag: String) {
        _formState.update { state ->
            val current = state.scriptText
            val separator = if (current.isEmpty() || current.endsWith(" ") || current.endsWith("\n")) "" else " "
            val updated = "$current$separator$tag ".take(MAX_SCRIPT_CHARS)
            state.copy(scriptText = updated)
        }
    }

    fun clearScript() {
        _formState.update { it.copy(scriptText = "", previousUntaggedScript = null) }
    }

    fun applySample(sample: SampleScript) {
        val targetGroup = VoiceCatalog.groupForLanguageCode(sample.languageCode)
        val matchedChar = VoiceCatalog.voicesForGroup(targetGroup).firstOrNull { it.id == sample.voiceId }
            ?: VoiceCatalog.findCharacter(sample.voiceId)
        _formState.update {
            it.copy(
                mode = StudioMode.SINGLE,
                scriptText = sample.text,
                previousUntaggedScript = null,
                selectedVoiceId = matchedChar.id,
                selectedCharacterKey = matchedChar.key,
                selectedLanguageCode = sample.languageCode,
                selectedStyleId = sample.styleId,
            )
        }
        _generationState.value = GenerationUiState.Idle
    }

    fun applySampleDialogue(sample: SampleDialogue) {
        val mappedLines = sample.lines.map { (speakerIdx, text) ->
            val speaker = sample.speakers.getOrElse(speakerIdx) { sample.speakers.first() }
            DialogueLine(id = nextLineId++, speakerId = speaker.id, text = text)
        }
        val targetGroup = VoiceCatalog.groupForLanguageCode(sample.languageCode)
        val resolvedSpeakers = sample.speakers.map { sp ->
            val resolved = if (sp.characterKey.isNotBlank()) {
                VoiceCatalog.findCharacter(sp.characterKey)
            } else {
                VoiceCatalog.voicesForGroup(targetGroup).firstOrNull { it.id == sp.voiceId }
                    ?: VoiceCatalog.findCharacter(sp.voiceId)
            }
            sp.copy(characterKey = resolved.key)
        }
        nextSpeakerNum = resolvedSpeakers.size + 1
        _formState.update {
            it.copy(
                mode = StudioMode.DIALOGUE,
                selectedLanguageCode = sample.languageCode,
                speakers = resolvedSpeakers,
                dialogueLines = mappedLines,
                previousUntaggedDialogue = null,
            )
        }
        _generationState.value = GenerationUiState.Idle
    }

    // ---- Speaker Cast CRUD ----

    fun addSpeaker() {
        val current = _formState.value.speakers
        if (current.size >= MAX_SPEAKERS) {
            _messages.tryEmit("Maximum $MAX_SPEAKERS speakers allowed.")
            return
        }
        val usedKeys = current.map { it.characterKey }.toSet()
        val pickedVoice = VoiceCatalog.featuredVoices.firstOrNull { it.key !in usedKeys }
            ?: VoiceCatalog.allVoices.firstOrNull { it.key !in usedKeys }
            ?: VoiceCatalog.featuredVoices[current.size % VoiceCatalog.featuredVoices.size]

        val speaker = SpeakerProfile(
            id = "sp_${System.currentTimeMillis()}_${nextSpeakerNum}",
            name = "Speaker ${nextSpeakerNum++}",
            voiceId = pickedVoice.id,
            colorIndex = current.size,
            characterKey = pickedVoice.key,
        )
        _formState.update {
            it.copy(
                speakers = it.speakers + speaker,
                editingSpeakerId = speaker.id,
            )
        }
    }

    fun openSpeakerEditor(speakerId: String?) {
        _formState.update { it.copy(editingSpeakerId = speakerId) }
    }

    fun updateSpeaker(speakerId: String, name: String, voiceId: String, characterKey: String = "") {
        val cleanName = name.trim().ifEmpty { "Speaker" }.take(24)
        val resolvedKey = characterKey.ifBlank { VoiceCatalog.findCharacter(voiceId).key }
        _formState.update { state ->
            state.copy(
                speakers = state.speakers.map { sp ->
                    if (sp.id == speakerId) {
                        sp.copy(name = cleanName, voiceId = voiceId, characterKey = resolvedKey)
                    } else {
                        sp
                    }
                },
                editingSpeakerId = null,
            )
        }
    }

    fun removeSpeaker(speakerId: String) {
        val current = _formState.value.speakers
        if (current.size <= 1) {
            _messages.tryEmit("Keep at least 1 speaker.")
            return
        }
        val remaining = current.filterNot { it.id == speakerId }
        val fallbackId = remaining.first().id
        _formState.update { state ->
            state.copy(
                speakers = remaining,
                dialogueLines = state.dialogueLines.map { line ->
                    if (line.speakerId == speakerId) line.copy(speakerId = fallbackId) else line
                },
                editingSpeakerId = null,
            )
        }
    }

    // ---- Dialogue Lines CRUD ----

    fun addDialogueLine() {
        val state = _formState.value
        val speakers = state.speakers
        if (speakers.isEmpty()) return
        val lastSpeakerId = state.dialogueLines.lastOrNull()?.speakerId
        val lastIdx = speakers.indexOfFirst { it.id == lastSpeakerId }
        val nextSpeaker = speakers[(lastIdx + 1).mod(speakers.size)]
        val line = DialogueLine(id = nextLineId++, speakerId = nextSpeaker.id, text = "")
        _formState.update {
            it.copy(dialogueLines = it.dialogueLines + line)
        }
    }

    fun updateDialogueLineText(lineId: Long, text: String) {
        _formState.update { state ->
            state.copy(
                dialogueLines = state.dialogueLines.map { line ->
                    if (line.id == lineId) line.copy(text = text.take(4000)) else line
                },
                previousUntaggedDialogue = null,
            )
        }
    }

    fun cycleDialogueLineSpeaker(lineId: Long) {
        _formState.update { state ->
            val speakers = state.speakers
            if (speakers.size <= 1) return@update state
            state.copy(
                dialogueLines = state.dialogueLines.map { line ->
                    if (line.id == lineId) {
                        val idx = speakers.indexOfFirst { it.id == line.speakerId }
                        val next = speakers[(idx + 1).mod(speakers.size)]
                        line.copy(speakerId = next.id)
                    } else {
                        line
                    }
                }
            )
        }
    }

    fun insertTagIntoDialogueLine(lineId: Long, tag: String) {
        _formState.update { state ->
            state.copy(
                dialogueLines = state.dialogueLines.map { line ->
                    if (line.id == lineId) {
                        val current = line.text
                        val sep = if (current.isEmpty() || current.endsWith(" ")) "" else " "
                        line.copy(text = "$current$sep$tag ".take(4000))
                    } else {
                        line
                    }
                }
            )
        }
    }

    fun deleteDialogueLine(lineId: Long) {
        _formState.update { state ->
            if (state.dialogueLines.size <= 1) {
                state.copy(dialogueLines = state.dialogueLines.map { it.copy(text = "") })
            } else {
                state.copy(dialogueLines = state.dialogueLines.filterNot { it.id == lineId })
            }
        }
    }

    // ---- Automatic ElevenLabs-Style Tagging ----

    fun autoTagCurrentScript() {
        val state = _formState.value
        if (state.isAutoTagging) return

        if (state.mode == StudioMode.SINGLE) {
            val original = state.scriptText.trim()
            if (original.isEmpty()) {
                _messages.tryEmit(getApplication<Application>().getString(R.string.error_empty_script))
                return
            }
            val styleLabel = VoiceCatalog.findStyle(state.selectedStyleId).label
            viewModelScope.launch {
                _formState.update { it.copy(isAutoTagging = true) }
                try {
                    val tagged = voiceEngine.autoTagScript(original, styleLabel)
                    _formState.update {
                        it.copy(
                            scriptText = tagged.take(MAX_SCRIPT_CHARS),
                            previousUntaggedScript = original,
                            isAutoTagging = false,
                        )
                    }
                    _messages.tryEmit("Emotion tags added! Tap Undo Tags to revert.")
                } catch (e: TimeoutCancellationException) {
                    Log.e(TAG, "Auto-tag timed out", e)
                    _formState.update { it.copy(isAutoTagging = false) }
                    _messages.tryEmit("Auto-tag timed out. Please try again.")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Auto-tag failed", e)
                    _formState.update { it.copy(isAutoTagging = false) }
                    _messages.tryEmit(e.localizedMessage ?: "Auto-tag failed.")
                }
            }
        } else {
            val nonEmptyIndices = state.dialogueLines.mapIndexedNotNull { idx, line ->
                if (line.text.isNotBlank()) idx else null
            }
            if (nonEmptyIndices.isEmpty()) {
                _messages.tryEmit("Add dialogue text first before auto-tagging.")
                return
            }
            val originalLines = state.dialogueLines
            val payload = nonEmptyIndices.map { idx ->
                val line = originalLines[idx]
                val speaker = state.speakers.firstOrNull { it.id == line.speakerId }
                (speaker?.name ?: "Speaker") to line.text.trim()
            }
            viewModelScope.launch {
                _formState.update { it.copy(isAutoTagging = true) }
                try {
                    val taggedResults = voiceEngine.autoTagDialogueLines(payload)
                    val updatedLines = originalLines.toMutableList()
                    nonEmptyIndices.forEachIndexed { resIdx, lineIdx ->
                        updatedLines[lineIdx] = updatedLines[lineIdx].copy(
                            text = taggedResults[resIdx].take(4000)
                        )
                    }
                    _formState.update {
                        it.copy(
                            dialogueLines = updatedLines,
                            previousUntaggedDialogue = originalLines,
                            isAutoTagging = false,
                        )
                    }
                    _messages.tryEmit("Auto-tags applied to all dialogue lines!")
                } catch (e: TimeoutCancellationException) {
                    Log.e(TAG, "Dialogue auto-tag timed out", e)
                    _formState.update { it.copy(isAutoTagging = false) }
                    _messages.tryEmit("Auto-tag timed out. Please try again.")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Dialogue auto-tag failed", e)
                    _formState.update { it.copy(isAutoTagging = false) }
                    _messages.tryEmit(e.localizedMessage ?: "Auto-tag failed.")
                }
            }
        }
    }

    fun undoAutoTags() {
        _formState.update { state ->
            if (state.mode == StudioMode.SINGLE && state.previousUntaggedScript != null) {
                state.copy(scriptText = state.previousUntaggedScript, previousUntaggedScript = null)
            } else if (state.mode == StudioMode.DIALOGUE && state.previousUntaggedDialogue != null) {
                state.copy(dialogueLines = state.previousUntaggedDialogue, previousUntaggedDialogue = null)
            } else {
                state
            }
        }
        _messages.tryEmit("Restored original text")
    }

    fun selectCharacter(profile: com.example.data.VoiceProfile, saveAsDefault: Boolean = false) {
        _formState.update {
            it.copy(
                selectedVoiceId = profile.id,
                selectedCharacterKey = profile.key,
            )
        }
        if (saveAsDefault) {
            prefs.defaultVoiceId = profile.key
            _messages.tryEmit("Default voice set to ${profile.displayName}")
        }
    }

    fun selectVoice(voiceIdOrKey: String, saveAsDefault: Boolean = false) {
        val profile = VoiceCatalog.findCharacter(voiceIdOrKey)
        selectCharacter(profile, saveAsDefault = saveAsDefault)
    }

    fun selectLanguage(languageCode: String, saveAsDefault: Boolean = false) {
        val targetGroup = VoiceCatalog.groupForLanguageCode(languageCode)
        _formState.update { state ->
            val currentChar = VoiceCatalog.findCharacter(state.selectedCharacterKey.ifBlank { state.selectedVoiceId })
            val nextChar = if (currentChar.languageGroup == targetGroup) {
                currentChar
            } else {
                VoiceCatalog.voicesForGroup(targetGroup).firstOrNull() ?: currentChar
            }
            state.copy(
                selectedLanguageCode = languageCode,
                selectedVoiceId = nextChar.id,
                selectedCharacterKey = nextChar.key,
            )
        }
        if (saveAsDefault) {
            prefs.defaultLanguageCode = languageCode
            val lang = VoiceCatalog.findLanguage(languageCode)
            _messages.tryEmit("Default language set to ${lang.label}")
        }
    }

    fun selectStyle(styleId: String) {
        _formState.update { it.copy(selectedStyleId = styleId) }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.themeMode = mode
        _themeMode.value = mode
    }

    fun setAllVoicesSheetVisible(visible: Boolean) {
        _formState.update { it.copy(showAllVoicesSheet = visible) }
    }

    fun setScriptWriterSheetVisible(visible: Boolean) {
        _formState.update { it.copy(showScriptWriterSheet = visible) }
        if (!visible) {
            _scriptWriterState.value = ScriptWriterState.Idle
        }
    }

    fun updateScriptIdea(idea: String) {
        _formState.update { it.copy(scriptIdea = idea.take(300)) }
    }

    fun draftScriptWithAi() {
        val state = _formState.value
        val topic = state.scriptIdea.trim()
        if (topic.isEmpty()) {
            _scriptWriterState.value = ScriptWriterState.Error("Enter a short topic or idea first.")
            return
        }
        val language = VoiceCatalog.findLanguage(state.selectedLanguageCode)
        val style = VoiceCatalog.findStyle(state.selectedStyleId)

        viewModelScope.launch {
            _scriptWriterState.value = ScriptWriterState.Writing
            try {
                val drafted = voiceEngine.generateScript(
                    topic = topic,
                    languageLabel = language.label,
                    styleLabel = style.label,
                )
                _formState.update {
                    it.copy(
                        mode = StudioMode.SINGLE,
                        scriptText = drafted.take(MAX_SCRIPT_CHARS),
                        previousUntaggedScript = null,
                        showScriptWriterSheet = false,
                        scriptIdea = "",
                    )
                }
                _scriptWriterState.value = ScriptWriterState.Idle
                _messages.tryEmit("Script drafted! Tap Generate AI Voice to hear it.")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI script writer timed out", e)
                _scriptWriterState.value = ScriptWriterState.Error("Script writing timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI script writer failed", e)
                _scriptWriterState.value = ScriptWriterState.Error(
                    e.localizedMessage ?: "Failed to draft script."
                )
            }
        }
    }

    fun generateVoice() {
        val state = _formState.value
        if (state.mode == StudioMode.DIALOGUE) {
            generateDialogueVoice(state)
            return
        }

        val text = state.scriptText.trim()
        if (text.isEmpty()) {
            _generationState.value = GenerationUiState.Error(
                getApplication<Application>().getString(R.string.error_empty_script)
            )
            return
        }

        val selectedStyle = VoiceCatalog.findStyle(state.selectedStyleId)
        val characterProfile = VoiceCatalog.findCharacter(state.selectedCharacterKey.ifBlank { state.selectedVoiceId })
        val effectiveStyle = if (selectedStyle.id == "natural" && characterProfile.characterHint.isNotBlank()) {
            selectedStyle.copy(instruction = characterProfile.characterHint)
        } else {
            selectedStyle
        }

        viewModelScope.launch {
            _generationState.value = GenerationUiState.Generating(1, 1)
            try {
                val audio = voiceEngine.synthesizeSpeech(
                    scriptText = text,
                    voiceId = state.selectedVoiceId,
                    languageCode = state.selectedLanguageCode,
                    style = effectiveStyle,
                    onProgress = { part, total ->
                        _generationState.value = GenerationUiState.Generating(part, total)
                    },
                )
                val savedClip = repository.saveGeneratedAudio(
                    wavBytes = audio.wavBytes,
                    scriptText = text,
                    voiceId = state.selectedVoiceId,
                    languageCode = state.selectedLanguageCode,
                    styleId = state.selectedStyleId,
                )
                loadWaveform(savedClip)
                _generationState.value = GenerationUiState.Success(savedClip)
                playerController.playClip(savedClip)
                _messages.tryEmit("Voice ready & saved to Library")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Voice synthesis timed out", e)
                _generationState.value = GenerationUiState.Error(
                    "Voice generation timed out. Please try a shorter script or retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice synthesis failed", e)
                _generationState.value = GenerationUiState.Error(
                    e.localizedMessage ?: "Voice generation failed. Please try again."
                )
            }
        }
    }

    private fun generateDialogueVoice(state: StudioFormState) {
        val activeLines = state.dialogueLines.filter { it.text.isNotBlank() }
        if (activeLines.isEmpty()) {
            _generationState.value = GenerationUiState.Error("Kam se kam ek dialogue line likhein.")
            return
        }
        val totalChars = activeLines.sumOf { it.text.length }
        if (totalChars > MAX_SCRIPT_CHARS) {
            _generationState.value = GenerationUiState.Error("Dialogue exceeds $MAX_SCRIPT_CHARS characters.")
            return
        }

        val speakerMap = state.speakers.associateBy { it.id }
        val turns = activeLines.map { line ->
            val sp = speakerMap[line.speakerId] ?: state.speakers.first()
            val character = VoiceCatalog.findCharacter(sp.characterKey.ifBlank { sp.voiceId })
            val rawText = line.text.trim()
            val directedText = if (!rawText.startsWith("[") && character.characterHint.isNotBlank()) {
                "${character.characterHint}$rawText"
            } else {
                rawText
            }
            DialogueTurn(
                speakerName = sp.name,
                voiceId = sp.voiceId,
                text = directedText,
            )
        }
        val combinedTranscript = turns.joinToString("\n") { "${it.speakerName}: ${it.text}" }
        val distinctSpeakerCount = turns.map { it.speakerName }.distinct().size
        val badgeId = "Multi ($distinctSpeakerCount)"

        viewModelScope.launch {
            _generationState.value = GenerationUiState.Generating(
                currentPart = 1,
                totalParts = turns.size,
                statusLabel = "Starting multi-speaker studio…",
            )
            try {
                val audio = voiceEngine.synthesizeDialogue(
                    turns = turns,
                    languageCode = state.selectedLanguageCode,
                    onProgress = { lineNum, total, speakerName ->
                        _generationState.value = GenerationUiState.Generating(
                            currentPart = lineNum,
                            totalParts = total,
                            statusLabel = "Synthesizing $speakerName (line $lineNum/$total)…",
                        )
                    },
                )
                val savedClip = repository.saveGeneratedAudio(
                    wavBytes = audio.wavBytes,
                    scriptText = combinedTranscript,
                    voiceId = badgeId,
                    languageCode = state.selectedLanguageCode,
                    styleId = "natural",
                )
                loadWaveform(savedClip)
                _generationState.value = GenerationUiState.Success(savedClip)
                playerController.playClip(savedClip)
                _messages.tryEmit("Multi-speaker audio ready & saved!")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Dialogue synthesis timed out", e)
                _generationState.value = GenerationUiState.Error(
                    "Dialogue generation timed out. Please retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dialogue synthesis failed", e)
                _generationState.value = GenerationUiState.Error(
                    e.localizedMessage ?: "Dialogue generation failed. Please try again."
                )
            }
        }
    }

    fun loadWaveform(clip: VoiceClip) {
        if (_waveformCache.value.containsKey(clip.id)) return
        viewModelScope.launch {
            val bars = WaveformExtractor.extractBars(clip.filePath)
            _waveformCache.update { it + (clip.id to bars) }
        }
    }

    fun previewSpeaker(speaker: SpeakerProfile) {
        val character = VoiceCatalog.findCharacter(speaker.characterKey.ifBlank { speaker.voiceId })
        previewCharacter(
            character = character,
            targetId = speaker.id,
            speakerDisplayName = speaker.name.ifBlank { character.displayName },
        )
    }

    fun previewCharacter(
        character: VoiceProfile,
        targetId: String = "editor_${character.key}",
        speakerDisplayName: String = character.displayName,
    ) {
        val current = _previewState.value
        if (current.activeId == targetId && (current.isPlaying || current.isLoading)) {
            stopPreview()
            return
        }

        // Pause main studio playback so two audio streams never overlap
        if (playerController.state.value.isPlaying) {
            playerController.pause()
        }
        stopPreview()

        val previewDir = File(getApplication<Application>().cacheDir, "previews").apply { mkdirs() }
        val safeKey = character.key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val cachedFile = File(previewDir, "preview_${safeKey}.wav")

        previewJob = viewModelScope.launch {
            try {
                val audioFile = if (cachedFile.exists() && cachedFile.length() > 100L) {
                    cachedFile
                } else {
                    _previewState.value = VoicePreviewState(activeId = targetId, isLoading = true)
                    val sampleLine = when (character.languageGroup) {
                        VoiceLanguageGroup.BENGALI -> "নমস্কার! আমি ${character.displayName}। আমার কণ্ঠস্বর কেমন লাগছে?"
                        VoiceLanguageGroup.HINDI -> "नमस्ते! मैं ${character.displayName} हूँ। मेरी आवाज़ आपको कैसी लगी?"
                        VoiceLanguageGroup.ENGLISH -> "Hi! I'm ${character.displayName}. How does my voice sound?"
                    }
                    val stylePreset = VoiceCatalog.findStyle("natural").copy(
                        instruction = character.characterHint,
                    )
                    val audio = voiceEngine.synthesizeSpeech(
                        scriptText = sampleLine,
                        voiceId = character.id,
                        languageCode = character.languageGroup.defaultLangCode,
                        style = stylePreset,
                    )
                    withContext(Dispatchers.IO) {
                        cachedFile.writeBytes(audio.wavBytes)
                    }
                    cachedFile
                }
                playPreviewFile(audioFile, targetId)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Preview timed out for ${character.key}", e)
                _previewState.value = VoicePreviewState()
                _messages.tryEmit("Preview timed out for $speakerDisplayName.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Preview failed for ${character.key}", e)
                _previewState.value = VoicePreviewState()
                _messages.tryEmit("Could not preview $speakerDisplayName: ${e.localizedMessage ?: "error"}")
            }
        }
    }

    private fun playPreviewFile(file: File, targetId: String) {
        releasePreviewPlayer()
        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(file.absolutePath)
            setOnCompletionListener {
                _previewState.value = VoicePreviewState()
                releasePreviewPlayer()
            }
            setOnErrorListener { _, _, _ ->
                _previewState.value = VoicePreviewState()
                releasePreviewPlayer()
                true
            }
            prepare()
            start()
        }
        previewPlayer = mp
        _previewState.value = VoicePreviewState(activeId = targetId, isLoading = false, isPlaying = true)
    }

    fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        releasePreviewPlayer()
        if (_previewState.value.activeId != null) {
            _previewState.value = VoicePreviewState()
        }
    }

    private fun releasePreviewPlayer() {
        try {
            previewPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Exception) {
        } finally {
            previewPlayer = null
        }
    }

    fun togglePlayback(clip: VoiceClip) {
        stopPreview()
        loadWaveform(clip)
        playerController.toggleClip(clip)
    }

    fun toggleActivePlayback() {
        val current = playerController.state.value
        val active = current.activeClip ?: return
        if (current.isPlaying) {
            playerController.pause()
        } else {
            stopPreview()
            playerController.toggleClip(active)
        }
    }

    fun seekTo(positionMs: Long) {
        playerController.seekTo(positionMs)
    }

    fun skipBy(deltaMs: Long) {
        playerController.skipBy(deltaMs)
    }

    fun cyclePlaybackSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val current = playerController.state.value.speed
        val nextIndex = (speeds.indexOfFirst { kotlin.math.abs(it - current) < 0.05f } + 1) % speeds.size
        playerController.setSpeed(speeds[nextIndex])
    }

    fun toggleFavorite(clip: VoiceClip) {
        viewModelScope.launch {
            repository.toggleFavorite(clip)
        }
    }

    fun saveClipToDevice(clip: VoiceClip) {
        viewModelScope.launch {
            val result = AudioExportHelper.saveToDeviceMusic(getApplication(), clip)
            result.onSuccess {
                _messages.tryEmit(getApplication<Application>().getString(R.string.saved_to_downloads))
            }.onFailure { e ->
                Log.e(TAG, "Failed saving clip to Music", e)
                _messages.tryEmit(e.localizedMessage ?: getApplication<Application>().getString(R.string.save_failed))
            }
        }
    }

    fun deleteClip(clip: VoiceClip) {
        viewModelScope.launch {
            if (playerController.state.value.activeClip?.id == clip.id) {
                playerController.stop()
            }
            if ((_generationState.value as? GenerationUiState.Success)?.clip?.id == clip.id) {
                _generationState.value = GenerationUiState.Idle
            }
            repository.deleteClip(clip)
            _waveformCache.update { it - clip.id }
            _messages.tryEmit("Voice clip deleted")
        }
    }

    fun clearAllClips() {
        viewModelScope.launch {
            playerController.stop()
            _generationState.value = GenerationUiState.Idle
            repository.deleteAllClips()
            _waveformCache.value = emptyMap()
            _messages.tryEmit("All saved voices cleared")
        }
    }

    fun dismissError() {
        if (_generationState.value is GenerationUiState.Error) {
            _generationState.value = GenerationUiState.Idle
        }
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    override fun onCleared() {
        super.onCleared()
        stopPreview()
        playerController.release()
    }
}
