package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DialogueLine
import com.example.data.SampleDialogue
import com.example.data.SpeakerProfile
import com.example.data.VoiceCatalog
import com.example.data.VoiceProfile
import com.example.ui.MAX_SCRIPT_CHARS
import com.example.ui.MAX_SPEAKERS
import com.example.ui.StudioMode
import com.example.ui.VoicePreviewState

@Composable
fun StudioModeSwitcher(
    mode: StudioMode,
    onModeChange: (StudioMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                Triple(StudioMode.SINGLE, R.string.mode_single, Icons.Filled.Person),
                Triple(StudioMode.DIALOGUE, R.string.mode_multi, Icons.Filled.Groups),
            ).forEach { (itemMode, labelRes, icon) ->
                val selected = mode == itemMode
                Surface(
                    onClick = { onModeChange(itemMode) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mode_tab_${itemMode.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AutoTagActionChip(
    isAutoTagging: Boolean,
    canUndo: Boolean,
    onAutoTagClick: () -> Unit,
    onUndoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (canUndo && !isAutoTagging) {
            Surface(
                onClick = onUndoClick,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.testTag("undo_auto_tag_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Undo,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(R.string.btn_undo_tags),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Surface(
            onClick = onAutoTagClick,
            enabled = !isAutoTagging,
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
            modifier = Modifier.testTag("auto_tag_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (isAutoTagging) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = if (isAutoTagging) {
                        stringResource(R.string.btn_auto_tagging)
                    } else {
                        stringResource(R.string.btn_auto_tag)
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
    }
}

@Composable
fun SpeakersCastSection(
    speakers: List<SpeakerProfile>,
    previewState: VoicePreviewState,
    onAddSpeaker: () -> Unit,
    onEditSpeaker: (SpeakerProfile) -> Unit,
    onPreviewSpeaker: (SpeakerProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${stringResource(R.string.speakers_title)} (${speakers.size}/$MAX_SPEAKERS)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            TextButton(
                onClick = onAddSpeaker,
                enabled = speakers.size < MAX_SPEAKERS,
                modifier = Modifier.testTag("add_speaker_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.btn_add_speaker))
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(speakers, key = { it.id }) { speaker ->
                val color = VoiceCatalog.speakerColor(speaker.colorIndex)
                val voice = VoiceCatalog.findCharacter(speaker.characterKey.ifBlank { speaker.voiceId })
                val isThisActive = previewState.activeId == speaker.id
                val isLoading = isThisActive && previewState.isLoading
                val isPlaying = isThisActive && previewState.isPlaying

                Surface(
                    onClick = { onEditSpeaker(speaker) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isPlaying) {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        if (isPlaying) 1.6.dp else 1.2.dp,
                        color.copy(alpha = if (isPlaying) 0.9f else 0.55f),
                    ),
                    modifier = Modifier.testTag("speaker_chip_${speaker.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = speaker.name.firstOrNull()?.uppercase() ?: "S",
                                style = MaterialTheme.typography.titleSmall,
                                color = color,
                            )
                        }
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = speaker.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = voice.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = color,
                            )
                        }
                        IconButton(
                            onClick = { onPreviewSpeaker(speaker) },
                            modifier = Modifier.testTag("speaker_preview_${speaker.id}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isPlaying) color else color.copy(alpha = 0.16f)
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                when {
                                    isLoading -> CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = color,
                                    )
                                    isPlaying -> Icon(
                                        imageVector = Icons.Filled.Stop,
                                        contentDescription = stringResource(R.string.cd_stop_preview),
                                        tint = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    else -> Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_preview_voice),
                                        tint = color,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DialogueComposerSection(
    speakers: List<SpeakerProfile>,
    lines: List<DialogueLine>,
    isAutoTagging: Boolean,
    canUndoTags: Boolean,
    onAutoTagAll: () -> Unit,
    onUndoTags: () -> Unit,
    onLineTextChange: (Long, String) -> Unit,
    onCycleLineSpeaker: (Long) -> Unit,
    onInsertTag: (Long, String) -> Unit,
    onDeleteLine: (Long) -> Unit,
    onAddLine: () -> Unit,
    onApplySampleDialogue: (SampleDialogue) -> Unit,
    modifier: Modifier = Modifier,
) {
    val speakerMap = remember(speakers) { speakers.associateBy { it.id } }
    val totalChars = remember(lines) { lines.sumOf { it.text.length } }
    var focusedLineId by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header + Auto-Tag All
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Dialogue Script",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "$totalChars/$MAX_SCRIPT_CHARS chars",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AutoTagActionChip(
                isAutoTagging = isAutoTagging,
                canUndo = canUndoTags,
                onAutoTagClick = onAutoTagAll,
                onUndoClick = onUndoTags,
            )
        }

        // Sample Dialogues
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(VoiceCatalog.sampleDialogues, key = { it.id }) { sample ->
                SuggestionChip(
                    onClick = { onApplySampleDialogue(sample) },
                    label = { Text(sample.title) },
                    modifier = Modifier.testTag("sample_dialogue_${sample.id}"),
                )
            }
        }

        // Dialogue Turn Cards
        lines.forEachIndexed { index, line ->
            val speaker = speakerMap[line.speakerId] ?: speakers.first()
            val accent = VoiceCatalog.speakerColor(speaker.colorIndex)
            val voice = VoiceCatalog.findCharacter(speaker.characterKey.ifBlank { speaker.voiceId })

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { onCycleLineSpeaker(line.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = accent.copy(alpha = 0.18f),
                            modifier = Modifier.testTag("line_speaker_switch_${line.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                )
                                Text(
                                    text = "${speaker.name} · ${voice.displayName}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = accent,
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            IconButton(onClick = { onDeleteLine(line.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete dialogue line",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = line.text,
                        onValueChange = {
                            focusedLineId = line.id
                            onLineTextChange(line.id, it)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialogue_input_${line.id}"),
                        placeholder = {
                            Text(
                                text = "${speaker.name} kya bolega? (e.g., [excited] Namaste!)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            )
                        },
                        minLines = 2,
                        maxLines = 5,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                        ),
                    )
                }
            }
        }

        // Quick tag row for active dialogue line
        val targetLineId = focusedLineId?.takeIf { id -> lines.any { it.id == id } } ?: lines.lastOrNull()?.id
        if (targetLineId != null) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(VoiceCatalog.expressionTags.take(8), key = { it.tag }) { tag ->
                    Surface(
                        onClick = { onInsertTag(targetLineId, tag.tag) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = tag.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onAddLine,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("add_dialogue_line_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_add_line))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeakerEditorSheet(
    speaker: SpeakerProfile,
    canDelete: Boolean,
    previewState: VoicePreviewState,
    onPreviewCharacter: (VoiceProfile) -> Unit,
    onSave: (name: String, voiceId: String, characterKey: String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(speaker.id) { mutableStateOf(speaker.name) }
    var voiceId by remember(speaker.id) { mutableStateOf(speaker.voiceId) }
    var characterKey by remember(speaker.id) {
        mutableStateOf(speaker.characterKey.ifBlank { VoiceCatalog.findCharacter(speaker.voiceId).key })
    }
    var searchQuery by remember(speaker.id) { mutableStateOf("") }
    val accent = VoiceCatalog.speakerColor(speaker.colorIndex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Edit Speaker",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (canDelete) {
                    TextButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(24) },
                label = { Text("Speaker Name (e.g., Armaan, Riya, Arjun)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("speaker_name_input"),
                shape = RoundedCornerShape(14.dp),
            )

            var selectedGroup by remember(speaker.id) {
                mutableStateOf<com.example.data.VoiceLanguageGroup?>(null)
            }
            val displayedVoices = remember(selectedGroup, searchQuery) {
                val base = if (selectedGroup == null) {
                    VoiceCatalog.allVoices
                } else {
                    VoiceCatalog.voicesForGroup(selectedGroup!!)
                }
                val q = searchQuery.trim()
                if (q.isEmpty()) {
                    base
                } else {
                    base.filter {
                        it.displayName.contains(q, ignoreCase = true) ||
                            it.roleLabel.contains(q, ignoreCase = true) ||
                            it.category.contains(q, ignoreCase = true)
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search 100 characters…") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("speaker_voice_search_input"),
                shape = RoundedCornerShape(14.dp),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    androidx.compose.material3.FilterChip(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        label = { Text("All (${VoiceCatalog.allVoices.size})") },
                    )
                }
                items(com.example.data.VoiceLanguageGroup.entries, key = { it.id }) { group ->
                    val count = VoiceCatalog.voicesForGroup(group).size
                    androidx.compose.material3.FilterChip(
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group },
                        label = { Text("${group.nativeLabel} ($count)") },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(displayedVoices, key = { it.key }) { voice ->
                    val selected = voice.key == characterKey
                    val previewId = "editor_${voice.key}"
                    val isPreviewActive = previewState.activeId == previewId
                    val isPreviewLoading = isPreviewActive && previewState.isLoading
                    val isPreviewPlaying = isPreviewActive && previewState.isPlaying

                    Surface(
                        onClick = {
                            voiceId = voice.id
                            characterKey = voice.key
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(voice.accentColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = voice.accentColor,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = voice.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (voice.genderTag.isNotBlank()) {
                                        Text(
                                            text = if (voice.genderTag == "F") "· F" else "· M",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = voice.accentColor,
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = accent,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "${voice.roleLabel.ifBlank { voice.category }} · ${voice.tone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { onPreviewCharacter(voice) },
                                modifier = Modifier.testTag("editor_preview_${voice.key}"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isPreviewPlaying) voice.accentColor else voice.accentColor.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    when {
                                        isPreviewLoading -> CircularProgressIndicator(
                                            modifier = Modifier.size(15.dp),
                                            strokeWidth = 2.dp,
                                            color = voice.accentColor,
                                        )
                                        isPreviewPlaying -> Icon(
                                            imageVector = Icons.Filled.Stop,
                                            contentDescription = stringResource(R.string.cd_stop_preview),
                                            tint = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.size(17.dp),
                                        )
                                        else -> Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = stringResource(R.string.cd_preview_voice),
                                            tint = voice.accentColor,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(name, voiceId, characterKey) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_speaker_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Save Speaker")
            }
        }
    }
}
