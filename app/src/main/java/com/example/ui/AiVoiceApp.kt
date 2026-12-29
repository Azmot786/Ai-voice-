package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.AudioExportHelper
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.AiVoiceTheme

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    STUDIO(R.string.tab_studio, Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq, "nav_studio"),
    LIBRARY(R.string.tab_library, Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_library"),
    GUIDE(R.string.tab_guide, Icons.Filled.Tune, Icons.Outlined.Tune, "nav_guide"),
}

@Composable
fun AiVoiceApp(viewModel: VoiceViewModel) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    AiVoiceTheme(themeMode = themeMode) {
        AiVoiceAppContent(viewModel = viewModel)
    }
}

@Composable
private fun AiVoiceAppContent(viewModel: VoiceViewModel) {
    val context = LocalContext.current

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val scriptWriterState by viewModel.scriptWriterState.collectAsStateWithLifecycle()
    val savedClips by viewModel.savedClips.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val previewState by viewModel.previewState.collectAsStateWithLifecycle()
    val waveformCache by viewModel.waveformCache.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.STUDIO) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Navigate back to Studio from secondary tabs
    BackHandler(enabled = currentTab != AppTab.STUDIO) {
        currentTab = AppTab.STUDIO
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val shareClipAction: (com.example.data.VoiceClip) -> Unit = { clip ->
        val started = AudioExportHelper.shareClip(context, clip)
        if (!started) {
            viewModel.emitMessage("Could not share audio file.")
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Column {
                        val activeClip = playbackState.activeClip
                        AnimatedVisibility(
                            visible = activeClip != null && currentTab != AppTab.STUDIO,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut(),
                        ) {
                            if (activeClip != null) {
                                MiniPlayerBar(
                                    clip = activeClip,
                                    playback = playbackState,
                                    onTogglePlay = { viewModel.toggleActivePlayback() },
                                    onShare = { shareClipAction(activeClip) },
                                    onOpenStudio = { currentTab = AppTab.STUDIO },
                                )
                            }
                        }
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = {
                                        val suffix = if (tab == AppTab.LIBRARY && savedClips.isNotEmpty()) {
                                            " (${savedClips.size})"
                                        } else {
                                            ""
                                        }
                                        Text(stringResource(tab.labelRes) + suffix)
                                    },
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            AppTab.STUDIO -> StudioScreen(
                                form = formState,
                                generationState = generationState,
                                scriptWriterState = scriptWriterState,
                                playback = playbackState,
                                previewState = previewState,
                                waveformCache = waveformCache,
                                onModeChange = viewModel::setStudioMode,
                                onScriptChange = viewModel::updateScriptText,
                                onClearScript = viewModel::clearScript,
                                onInsertTag = viewModel::insertExpressionTag,
                                onApplySample = viewModel::applySample,
                                onApplySampleDialogue = viewModel::applySampleDialogue,
                                onAutoTagClick = viewModel::autoTagCurrentScript,
                                onUndoAutoTag = viewModel::undoAutoTags,
                                onAddSpeaker = viewModel::addSpeaker,
                                onOpenSpeakerEditor = viewModel::openSpeakerEditor,
                                onPreviewSpeaker = viewModel::previewSpeaker,
                                onPreviewCharacter = { viewModel.previewCharacter(it) },
                                onSaveSpeaker = viewModel::updateSpeaker,
                                onRemoveSpeaker = viewModel::removeSpeaker,
                                onAddDialogueLine = viewModel::addDialogueLine,
                                onDialogueTextChange = viewModel::updateDialogueLineText,
                                onCycleDialogueSpeaker = viewModel::cycleDialogueLineSpeaker,
                                onInsertDialogueTag = viewModel::insertTagIntoDialogueLine,
                                onDeleteDialogueLine = viewModel::deleteDialogueLine,
                                onSelectCharacter = { viewModel.selectCharacter(it) },
                                onSelectLanguage = { viewModel.selectLanguage(it) },
                                onSelectStyle = viewModel::selectStyle,
                                onToggleAllVoicesSheet = viewModel::setAllVoicesSheetVisible,
                                onToggleScriptWriterSheet = viewModel::setScriptWriterSheetVisible,
                                onScriptIdeaChange = viewModel::updateScriptIdea,
                                onDraftScript = viewModel::draftScriptWithAi,
                                onGenerateClick = viewModel::generateVoice,
                                onDismissError = viewModel::dismissError,
                                onTogglePlayClip = viewModel::togglePlayback,
                                onSeekMs = viewModel::seekTo,
                                onSkipBy = viewModel::skipBy,
                                onCycleSpeed = viewModel::cyclePlaybackSpeed,
                                onShareClip = shareClipAction,
                                onSaveClip = viewModel::saveClipToDevice,
                                onLoadWaveform = viewModel::loadWaveform,
                            )

                            AppTab.LIBRARY -> LibraryScreen(
                                clips = savedClips,
                                playback = playbackState,
                                waveformCache = waveformCache,
                                onTogglePlay = viewModel::togglePlayback,
                                onSeekMs = viewModel::seekTo,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onShare = shareClipAction,
                                onSave = viewModel::saveClipToDevice,
                                onDelete = viewModel::deleteClip,
                                onLoadWaveform = viewModel::loadWaveform,
                                onGoToStudio = { currentTab = AppTab.STUDIO },
                            )

                            AppTab.GUIDE -> GuideScreen(
                                themeMode = themeMode,
                                defaultVoiceId = formState.selectedCharacterKey,
                                defaultLanguageCode = formState.selectedLanguageCode,
                                clips = savedClips,
                                onThemeChange = viewModel::setThemeMode,
                                onSetDefaultVoice = { key ->
                                    viewModel.selectVoice(key, saveAsDefault = true)
                                },
                                onSetDefaultLanguage = { code ->
                                    viewModel.selectLanguage(code, saveAsDefault = true)
                                },
                                onClearAllClips = viewModel::clearAllClips,
                            )
                        }
                    }
                }
            }
        }
    }
}

