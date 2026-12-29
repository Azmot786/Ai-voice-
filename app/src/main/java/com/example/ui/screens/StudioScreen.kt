package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.PlaybackState
import com.example.data.SampleDialogue
import com.example.data.SampleScript
import com.example.data.SpeakerProfile
import com.example.data.VoiceCatalog
import com.example.data.VoiceClip
import com.example.data.VoiceLanguageGroup
import com.example.data.VoiceProfile
import com.example.ui.GenerationUiState
import com.example.ui.MAX_SCRIPT_CHARS
import com.example.ui.ScriptWriterState
import com.example.ui.StudioFormState
import com.example.ui.StudioMode
import com.example.ui.VoicePreviewState
import com.example.ui.components.AiScriptWriterSheet
import com.example.ui.components.AllVoicesSheet
import com.example.ui.components.AutoTagActionChip
import com.example.ui.components.DialogueComposerSection
import com.example.ui.components.GeneratingWaveBanner
import com.example.ui.components.NowPlayingStudioDeck
import com.example.ui.components.SpeakerEditorSheet
import com.example.ui.components.SpeakersCastSection
import com.example.ui.components.StudioModeSwitcher
import com.example.ui.components.VoiceCard

@Composable
fun StudioScreen(
    form: StudioFormState,
    generationState: GenerationUiState,
    scriptWriterState: ScriptWriterState,
    playback: PlaybackState,
    previewState: VoicePreviewState,
    waveformCache: Map<Long, List<Float>>,
    onModeChange: (StudioMode) -> Unit,
    onScriptChange: (String) -> Unit,
    onClearScript: () -> Unit,
    onInsertTag: (String) -> Unit,
    onApplySample: (SampleScript) -> Unit,
    onApplySampleDialogue: (SampleDialogue) -> Unit,
    onAutoTagClick: () -> Unit,
    onUndoAutoTag: () -> Unit,
    onAddSpeaker: () -> Unit,
    onOpenSpeakerEditor: (String?) -> Unit,
    onPreviewSpeaker: (SpeakerProfile) -> Unit,
    onPreviewCharacter: (VoiceProfile) -> Unit,
    onSaveSpeaker: (String, String, String, String) -> Unit,
    onRemoveSpeaker: (String) -> Unit,
    onAddDialogueLine: () -> Unit,
    onDialogueTextChange: (Long, String) -> Unit,
    onCycleDialogueSpeaker: (Long) -> Unit,
    onInsertDialogueTag: (Long, String) -> Unit,
    onDeleteDialogueLine: (Long) -> Unit,
    onSelectCharacter: (VoiceProfile) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectStyle: (String) -> Unit,
    onToggleAllVoicesSheet: (Boolean) -> Unit,
    onToggleScriptWriterSheet: (Boolean) -> Unit,
    onScriptIdeaChange: (String) -> Unit,
    onDraftScript: () -> Unit,
    onGenerateClick: () -> Unit,
    onDismissError: () -> Unit,
    onTogglePlayClip: (VoiceClip) -> Unit,
    onSeekMs: (Long) -> Unit,
    onSkipBy: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onShareClip: (VoiceClip) -> Unit,
    onSaveClip: (VoiceClip) -> Unit,
    onLoadWaveform: (VoiceClip) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val selectedVoice = VoiceCatalog.findCharacter(form.selectedCharacterKey.ifBlank { form.selectedVoiceId })
    val selectedLanguage = VoiceCatalog.findLanguage(form.selectedLanguageCode)
    val activeLangGroup = VoiceCatalog.groupForLanguageCode(form.selectedLanguageCode)
    val languageVoices = VoiceCatalog.voicesForGroup(activeLangGroup)
    val languageSamples = VoiceCatalog.samplesForGroup(activeLangGroup)
    val selectedStyle = VoiceCatalog.findStyle(form.selectedStyleId)
    val isGenerating = generationState is GenerationUiState.Generating
    val activeDeckClip = (generationState as? GenerationUiState.Success)?.clip ?: playback.activeClip

    LaunchedEffect(activeDeckClip?.id) {
        if (activeDeckClip != null) onLoadWaveform(activeDeckClip)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Studio Hero Header
            item {
                val badge = if (form.mode == StudioMode.DIALOGUE) {
                    "${form.speakers.size} Speakers · ${selectedLanguage.shortBadge}"
                } else {
                    "${activeLangGroup.nativeLabel} · ${selectedVoice.displayName} · 24 kHz"
                }
                StudioHeroHeader(
                    badgeText = badge,
                    accentColor = if (form.mode == StudioMode.DIALOGUE) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        selectedVoice.accentColor
                    },
                )
            }

            // Dedicated Language Voice Hubs (বাংলা / हिन्दी / English)
            item {
                LanguageHubTabs(
                    activeGroup = activeLangGroup,
                    onSelectGroup = { group -> onSelectLanguage(group.defaultLangCode) },
                )
            }

            // Mode Switcher (Single Voice vs Multi-Speaker)
            item {
                StudioModeSwitcher(
                    mode = form.mode,
                    onModeChange = onModeChange,
                )
            }

            // Now Playing Deck
            item {
                AnimatedVisibility(
                    visible = activeDeckClip != null && !isGenerating,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    if (activeDeckClip != null) {
                        NowPlayingStudioDeck(
                            clip = activeDeckClip,
                            playback = playback,
                            bars = waveformCache[activeDeckClip.id].orEmpty(),
                            onTogglePlay = { onTogglePlayClip(activeDeckClip) },
                            onSeekMs = onSeekMs,
                            onSkipBy = onSkipBy,
                            onCycleSpeed = onCycleSpeed,
                            onShare = { onShareClip(activeDeckClip) },
                            onSave = { onSaveClip(activeDeckClip) },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }

            // Generating animated waveform
            item {
                AnimatedVisibility(
                    visible = isGenerating,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    val genState = generationState as? GenerationUiState.Generating
                    GeneratingWaveBanner(
                        voiceName = selectedVoice.displayName,
                        currentPart = genState?.currentPart ?: 1,
                        totalParts = genState?.totalParts ?: 1,
                        statusLabel = genState?.statusLabel,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // Error banner
            item {
                AnimatedVisibility(
                    visible = generationState is GenerationUiState.Error,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    val msg = (generationState as? GenerationUiState.Error)?.message.orEmpty()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onDismissError) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_close),
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                }
            }

            if (form.mode == StudioMode.SINGLE) {
                // Single Voice Script Card
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.script_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AutoTagActionChip(
                                    isAutoTagging = form.isAutoTagging,
                                    canUndo = form.previousUntaggedScript != null,
                                    onAutoTagClick = onAutoTagClick,
                                    onUndoClick = onUndoAutoTag,
                                )
                                Surface(
                                    onClick = { onToggleScriptWriterSheet(true) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.testTag("open_script_writer_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.btn_enhance_script),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                OutlinedTextField(
                                    value = form.scriptText,
                                    onValueChange = onScriptChange,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("script_input_field"),
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.script_placeholder),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        )
                                    },
                                    minLines = 4,
                                    maxLines = 8,
                                    textStyle = MaterialTheme.typography.bodyLarge,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                    ),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(
                                            onClick = {
                                                val clipText = clipboard.getText()?.text
                                                if (!clipText.isNullOrBlank()) {
                                                    onScriptChange(clipText)
                                                }
                                            },
                                            modifier = Modifier.testTag("paste_script_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentPaste,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(stringResource(R.string.btn_paste))
                                        }
                                        if (form.scriptText.isNotEmpty()) {
                                            TextButton(
                                                onClick = onClearScript,
                                                modifier = Modifier.testTag("clear_script_button"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = stringResource(R.string.cd_clear_script),
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(stringResource(R.string.btn_clear))
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${form.scriptText.length}/$MAX_SCRIPT_CHARS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 6.dp),
                                    )
                                }
                            }
                        }

                        // Quick Sample Scripts for active language
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(languageSamples, key = { it.id }) { sample ->
                                SuggestionChip(
                                    onClick = { onApplySample(sample) },
                                    label = {
                                        Text(
                                            text = sample.title,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    modifier = Modifier.testTag("sample_chip_${sample.id}"),
                                )
                            }
                        }
                    }
                }

                // Quick Expression Tags (ElevenLabs-style)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.tags_section_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(VoiceCatalog.expressionTags, key = { it.tag }) { tag ->
                                AssistChip(
                                    onClick = { onInsertTag(tag.tag) },
                                    label = {
                                        Text(
                                            text = tag.label,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                )
                            }
                        }
                    }
                }

                // Voice Picker Carousel (dedicated to active language!)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${activeLangGroup.nativeLabel} ${activeLangGroup.label} Voices (${languageVoices.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            TextButton(
                                onClick = { onToggleAllVoicesSheet(true) },
                                modifier = Modifier.testTag("see_all_voices_button"),
                            ) {
                                Text(stringResource(R.string.see_all_voices))
                            }
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(languageVoices, key = { it.key }) { voice ->
                                VoiceCard(
                                    voice = voice,
                                    selected = voice.key == selectedVoice.key,
                                    onClick = { onSelectCharacter(voice) },
                                )
                            }
                        }
                    }
                }

                // Mood & Style Selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.style_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(VoiceCatalog.styles, key = { it.id }) { style ->
                                val selected = style.id == form.selectedStyleId
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectStyle(style.id) },
                                    label = { Text(style.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                )
                            }
                        }
                    }
                }
            } else {
                // Multi-Speaker Cast Section
                item {
                    SpeakersCastSection(
                        speakers = form.speakers,
                        previewState = previewState,
                        onAddSpeaker = onAddSpeaker,
                        onEditSpeaker = { sp -> onOpenSpeakerEditor(sp.id) },
                        onPreviewSpeaker = onPreviewSpeaker,
                    )
                }

                // Dialogue Lines Composer + Auto-Tag All
                item {
                    DialogueComposerSection(
                        speakers = form.speakers,
                        lines = form.dialogueLines,
                        isAutoTagging = form.isAutoTagging,
                        canUndoTags = form.previousUntaggedDialogue != null,
                        onAutoTagAll = onAutoTagClick,
                        onUndoTags = onUndoAutoTag,
                        onLineTextChange = onDialogueTextChange,
                        onCycleLineSpeaker = onCycleDialogueSpeaker,
                        onInsertTag = onInsertDialogueTag,
                        onDeleteLine = onDeleteDialogueLine,
                        onAddLine = onAddDialogueLine,
                        onApplySampleDialogue = onApplySampleDialogue,
                    )
                }
            }

            // Language & Accent Selector (shared)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.language_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(VoiceCatalog.languages, key = { it.code }) { lang ->
                            val selected = lang.code == form.selectedLanguageCode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLanguage(lang.code) },
                                label = { Text("${lang.nativeLabel} · ${lang.shortBadge}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                            )
                        }
                    }
                }
            }

            // Primary Generate CTA
            item {
                Button(
                    onClick = onGenerateClick,
                    enabled = !isGenerating && !form.isAutoTagging,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(58.dp)
                        .testTag("generate_voice_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = if (form.mode == StudioMode.DIALOGUE) Icons.Filled.Groups else Icons.Filled.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = when {
                            isGenerating -> stringResource(R.string.btn_generating)
                            form.mode == StudioMode.DIALOGUE -> "Generate Multi-Speaker Voice"
                            else -> stringResource(R.string.btn_generate)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }

    if (form.showAllVoicesSheet) {
        AllVoicesSheet(
            selectedCharacterKey = selectedVoice.key,
            onSelectCharacter = onSelectCharacter,
            onDismiss = { onToggleAllVoicesSheet(false) },
        )
    }

    if (form.showScriptWriterSheet) {
        AiScriptWriterSheet(
            idea = form.scriptIdea,
            languageLabel = selectedLanguage.label,
            styleLabel = selectedStyle.label,
            state = scriptWriterState,
            onIdeaChange = onScriptIdeaChange,
            onDraftClick = onDraftScript,
            onDismiss = { onToggleScriptWriterSheet(false) },
        )
    }

    val editingSpeaker = form.editingSpeakerId?.let { id ->
        form.speakers.firstOrNull { it.id == id }
    }
    if (editingSpeaker != null) {
        SpeakerEditorSheet(
            speaker = editingSpeaker,
            canDelete = form.speakers.size > 1,
            previewState = previewState,
            onPreviewCharacter = onPreviewCharacter,
            onSave = { name, voiceId, charKey -> onSaveSpeaker(editingSpeaker.id, name, voiceId, charKey) },
            onDelete = { onRemoveSpeaker(editingSpeaker.id) },
            onDismiss = { onOpenSpeakerEditor(null) },
        )
    }
}

@Composable
private fun StudioHeroHeader(
    badgeText: String,
    accentColor: Color,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_header)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(132.dp)
            .clip(RoundedCornerShape(24.dp)),
    ) {
        AsyncImage(
            model = R.drawable.img_studio_header,
            contentDescription = stringResource(R.string.cd_studio_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xE80E0E12),
                            Color(0x990E0E12),
                            Color(0x330E0E12),
                        )
                    )
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF5F3EE),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.app_name) + " Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFF5F3EE),
                )
                Text(
                    text = stringResource(R.string.studio_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD2D0DC),
                )
            }
        }
    }
}

@Composable
private fun LanguageHubTabs(
    activeGroup: VoiceLanguageGroup,
    onSelectGroup: (VoiceLanguageGroup) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            VoiceLanguageGroup.entries.forEach { group ->
                val selected = group == activeGroup
                Surface(
                    onClick = { onSelectGroup(group) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("lang_hub_${group.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        Color.Transparent
                    },
                    border = if (selected) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f))
                    } else {
                        null
                    },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = group.nativeLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                        )
                        Text(
                            text = group.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
