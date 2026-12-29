package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.PlaybackState
import com.example.data.VoiceCatalog
import com.example.data.VoiceClip
import com.example.data.VoiceLanguageGroup
import com.example.ui.components.InteractiveWaveform
import com.example.ui.components.formatDurationMs
import com.example.ui.components.formatFileSize
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(
    clips: List<VoiceClip>,
    playback: PlaybackState,
    waveformCache: Map<Long, List<Float>>,
    onTogglePlay: (VoiceClip) -> Unit,
    onSeekMs: (Long) -> Unit,
    onToggleFavorite: (VoiceClip) -> Unit,
    onShare: (VoiceClip) -> Unit,
    onSave: (VoiceClip) -> Unit,
    onDelete: (VoiceClip) -> Unit,
    onLoadWaveform: (VoiceClip) -> Unit,
    onGoToStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var selectedLangGroup by remember { mutableStateOf<VoiceLanguageGroup?>(null) }
    var clipPendingDelete by remember { mutableStateOf<VoiceClip?>(null) }

    val filteredClips = remember(clips, searchQuery, favoritesOnly, selectedLangGroup) {
        clips.filter { clip ->
            val matchesFav = !favoritesOnly || clip.isFavorite
            val matchesLang = selectedLangGroup == null ||
                VoiceCatalog.groupForLanguageCode(clip.languageCode) == selectedLangGroup
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            val voiceDisplay = VoiceCatalog.findVoice(clip.voiceId).displayName.lowercase(Locale.getDefault())
            val matchesQuery = q.isEmpty() ||
                clip.title.lowercase(Locale.getDefault()).contains(q) ||
                clip.scriptText.lowercase(Locale.getDefault()).contains(q) ||
                clip.voiceId.lowercase(Locale.getDefault()).contains(q) ||
                voiceDisplay.contains(q)
            matchesFav && matchesLang && matchesQuery
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.library_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${clips.size} saved voice ${if (clips.size == 1) "clip" else "clips"} on device",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (clips.isNotEmpty()) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input"),
                        placeholder = { Text(stringResource(R.string.library_search_hint)) },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_clear_script))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = !favoritesOnly && selectedLangGroup == null,
                                onClick = {
                                    favoritesOnly = false
                                    selectedLangGroup = null
                                },
                                label = { Text("All (${clips.size})") },
                            )
                        }
                        items(VoiceLanguageGroup.entries, key = { it.id }) { group ->
                            val count = clips.count { VoiceCatalog.groupForLanguageCode(it.languageCode) == group }
                            FilterChip(
                                selected = selectedLangGroup == group,
                                onClick = {
                                    selectedLangGroup = if (selectedLangGroup == group) null else group
                                },
                                label = { Text("${group.nativeLabel} ($count)") },
                            )
                        }
                        item {
                            FilterChip(
                                selected = favoritesOnly,
                                onClick = { favoritesOnly = !favoritesOnly },
                                label = { Text("Favorites (${clips.count { it.isFavorite }})") },
                            )
                        }
                    }
                }
            }

            if (clips.isEmpty()) {
                item {
                    EmptyLibraryState(onGoToStudio = onGoToStudio)
                }
            } else if (filteredClips.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Text(
                            text = "No matching voice clips found.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(28.dp),
                        )
                    }
                }
            } else {
                items(filteredClips, key = { it.id }) { clip ->
                    LaunchedEffect(clip.id) { onLoadWaveform(clip) }
                    LibraryClipCard(
                        clip = clip,
                        playback = playback,
                        bars = waveformCache[clip.id].orEmpty(),
                        onTogglePlay = { onTogglePlay(clip) },
                        onSeekMs = onSeekMs,
                        onToggleFavorite = { onToggleFavorite(clip) },
                        onShare = { onShare(clip) },
                        onSave = { onSave(clip) },
                        onDeleteClick = { clipPendingDelete = clip },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }

    clipPendingDelete?.let { clip ->
        AlertDialog(
            onDismissRequest = { clipPendingDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(clip)
                        clipPendingDelete = null
                    },
                ) {
                    Text(
                        text = stringResource(R.string.btn_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { clipPendingDelete = null }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@Composable
private fun LibraryClipCard(
    clip: VoiceClip,
    playback: PlaybackState,
    bars: List<Float>,
    onTogglePlay: () -> Unit,
    onSeekMs: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val isThisClip = playback.activeClip?.id == clip.id
    val isPlaying = isThisClip && playback.isPlaying
    val duration = if (isThisClip && playback.durationMs > 0L) playback.durationMs else clip.durationMs
    val position = if (isThisClip) playback.positionMs else 0L
    val progress = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    val voice = VoiceCatalog.findVoice(clip.voiceId)
    val language = VoiceCatalog.findLanguage(clip.languageCode)
    val dateLabel = remember(clip.createdAt) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(clip.createdAt))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clip_card_${clip.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            if (isThisClip) 1.5.dp else 1.dp,
            if (isThisClip) voice.accentColor.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FilledIconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = voice.accentColor.copy(alpha = if (isPlaying) 1f else 0.18f),
                        contentColor = if (isPlaying) MaterialTheme.colorScheme.background else voice.accentColor,
                    ),
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = clip.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${voice.displayName} · ${language.shortBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = voice.accentColor,
                        )
                        Text(
                            text = "· $dateLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (clip.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (clip.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (isThisClip) {
                InteractiveWaveform(
                    bars = if (bars.isNotEmpty()) bars else List(36) { 0.4f },
                    progress = progress,
                    isPlaying = isPlaying,
                    accentColor = voice.accentColor,
                    onSeekFraction = { fraction ->
                        if (duration > 0L) onSeekMs((fraction * duration).toLong())
                    },
                    modifier = Modifier.height(40.dp),
                )
            } else {
                Text(
                    text = clip.scriptText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${formatDurationMs(if (isThisClip) position else duration)} · ${formatFileSize(clip.fileSizeBytes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSave) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = stringResource(R.string.cd_save),
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.cd_share),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    onGoToStudio: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_library)
    } else {
        null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AsyncImage(
                model = R.drawable.img_empty_library,
                contentDescription = stringResource(R.string.cd_empty_library_art),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(18.dp)),
            )
            Text(
                text = stringResource(R.string.library_empty_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.library_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onGoToStudio,
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_library_open_studio_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.btn_go_studio))
            }
        }
    }
}
