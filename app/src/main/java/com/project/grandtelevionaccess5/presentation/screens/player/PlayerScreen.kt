package com.project.grandtelevionaccess5.presentation.screens.player

import android.view.KeyEvent
import android.view.LayoutInflater
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.project.grandtelevionaccess5.R
import com.project.grandtelevionaccess5.presentation.components.LiquidGlassPillButton
import com.project.grandtelevionaccess5.presentation.components.LiquidGlassPresets
import com.project.grandtelevionaccess5.presentation.components.liquidGlassSurface
import com.project.grandtelevionaccess5.presentation.theme.*
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay

data class AudioTrackOption(
    val label: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PlayerScreen(
    title: String,
    subtitle: String,
    initialResumeMs: Long,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val hazeState = rememberHazeState()
    val streamUrl = "https://samplelib.com/mp4/sample-30s.mp4"

    var isPlaying by remember { mutableStateOf(true) }
    var currentPosMs by remember { mutableLongStateOf(initialResumeMs) }
    var durationMs by remember { mutableLongStateOf(30_000L) }
    var isZoomFullscreen by remember { mutableStateOf(false) }
    var showAudioDialog by remember { mutableStateOf(false) }
    var audioTracks by remember { mutableStateOf<List<AudioTrackOption>>(emptyList()) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    val playPauseFocus = remember { FocusRequester() }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(streamUrl))
            prepare()
            if (initialResumeMs > 0L) {
                seekTo(initialResumeMs)
            }
            playWhenReady = true
        }
    }

    BackHandler {
        if (showAudioDialog) {
            showAudioDialog = false
        } else {
            onSaveProgress(exoPlayer.currentPosition, durationMs)
            onBack()
        }
    }

    // Request D-Pad focus on Play/Pause when HUD opens
    LaunchedEffect(controlsVisible, showAudioDialog) {
        if (controlsVisible && !showAudioDialog) {
            delay(80)
            runCatching { playPauseFocus.requestFocus() }
        }
    }

    // Auto-hide HUD after 6s of inactivity while playing
    LaunchedEffect(controlsVisible, isPlaying, interactionTick, showAudioDialog) {
        if (controlsVisible && isPlaying && !showAudioDialog) {
            delay(6000L)
            controlsVisible = false
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (exoPlayer.duration > 0) {
                    durationMs = exoPlayer.duration
                }
                val extracted = mutableListOf<AudioTrackOption>()
                val groups = exoPlayer.currentTracks.groups
                for (gIndex in groups.indices) {
                    val group = groups[gIndex]
                    if (group.type == C.TRACK_TYPE_AUDIO) {
                        for (tIndex in 0 until group.length) {
                            val format = group.getTrackFormat(tIndex)
                            val lang = format.language ?: "Spatial Stereo"
                            val mime = format.sampleMimeType ?: "audio/mp4a-latm"
                            val channels = if (format.channelCount > 0) "${format.channelCount}ch" else "Stereo"
                            extracted.add(
                                AudioTrackOption(
                                    label = "Track ${extracted.size + 1}: $lang ($mime • $channels)",
                                    groupIndex = gIndex,
                                    trackIndex = tIndex,
                                    isSelected = group.isTrackSelected(tIndex)
                                )
                            )
                        }
                    }
                }
                audioTracks = extracted
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.takeIf { it > 0 } ?: durationMs
            onSaveProgress(pos, dur)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            if (exoPlayer.duration > 0) {
                durationMs = exoPlayer.duration
            }
            onSaveProgress(currentPosMs, durationMs)
            delay(1000)
        }
    }

    fun bumpHud() {
        controlsVisible = true
        interactionTick++
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    if (!controlsVisible) {
                        when (keyEvent.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_LEFT -> {
                                val target = (exoPlayer.currentPosition - 5_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                            }
                            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                val target = (exoPlayer.currentPosition + 5_000L).coerceAtMost(durationMs)
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                            }
                        }
                        bumpHud()
                        return@onPreviewKeyEvent true
                    } else {
                        bumpHud()
                    }
                }
                false
            }
            .clickable { bumpHud() }
    ) {
        // TextureView PlayerView tagged as HazeSource -> real-time glass blur over live video!
        AndroidView(
            factory = { ctx ->
                (LayoutInflater.from(ctx).inflate(R.layout.gta_player_view, null) as PlayerView).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            update = { view ->
                view.resizeMode = if (isZoomFullscreen) {
                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                } else {
                    AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
        )

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xB804060A), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC04060A))
                            )
                        )
                )
            }
        }

        // Top Floating Liquid Glass Header Capsule (live video blurred behind it!)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 40.dp, vertical = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .liquidGlassSurface(
                            hazeState = hazeState,
                            shape = CircleShape,
                            style = LiquidGlassPresets.navPillStyle,
                            cornerRadius = 50.dp
                        )
                        .padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) GtaGreen else GtaGold)
                    )
                    Column {
                        Text(
                            text = title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "$subtitle  •  4K HDR  •  Spatial Audio",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = GtaCyan
                        )
                    }
                }

                LiquidGlassPillButton(
                    text = "Done",
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                    hazeState = hazeState,
                    onClick = {
                        bumpHud()
                        onSaveProgress(exoPlayer.currentPosition, durationMs)
                        onBack()
                    }
                )
            }
        }

        // Bottom Floating tvOS 26 Liquid Glass Transport Dock (live video blurred behind it!)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 40.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        hazeState = hazeState,
                        shape = RoundedCornerShape(28.dp),
                        style = LiquidGlassPresets.modalGlassStyle,
                        accentColor = GtaViolet,
                        cornerRadius = 28.dp
                    )
                    .padding(horizontal = 28.dp, vertical = 20.dp)
            ) {
                val progressFraction = if (durationMs > 0) {
                    (currentPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val remainingMs = (durationMs - currentPosMs).coerceAtLeast(0L)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(currentPosMs),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "-${formatTime(remainingMs)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(GtaViolet, GtaMagenta, GtaCyan)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassPillButton(
                            text = "-5s",
                            leadingIcon = Icons.Rounded.Replay5,
                            hazeState = hazeState,
                            fontSize = 13.sp,
                            horizontalPadding = 16.dp,
                            verticalPadding = 10.dp,
                            onClick = {
                                bumpHud()
                                val target = (exoPlayer.currentPosition - 5_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                            }
                        )

                        LiquidGlassPillButton(
                            text = if (isPlaying) "Pause" else "Play",
                            leadingIcon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            hazeState = hazeState,
                            isPrimary = true,
                            fontSize = 14.sp,
                            horizontalPadding = 22.dp,
                            verticalPadding = 11.dp,
                            modifier = Modifier.focusRequester(playPauseFocus),
                            onClick = {
                                bumpHud()
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                isPlaying = exoPlayer.isPlaying
                            }
                        )

                        LiquidGlassPillButton(
                            text = "+5s",
                            leadingIcon = Icons.Rounded.Forward5,
                            hazeState = hazeState,
                            fontSize = 13.sp,
                            horizontalPadding = 16.dp,
                            verticalPadding = 10.dp,
                            onClick = {
                                bumpHud()
                                val target = (exoPlayer.currentPosition + 5_000L).coerceAtMost(durationMs)
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                            }
                        )

                        LiquidGlassPillButton(
                            text = "Restart",
                            leadingIcon = Icons.Rounded.Replay,
                            hazeState = hazeState,
                            fontSize = 13.sp,
                            horizontalPadding = 16.dp,
                            verticalPadding = 10.dp,
                            onClick = {
                                bumpHud()
                                exoPlayer.seekTo(0L)
                                exoPlayer.play()
                                currentPosMs = 0L
                            }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassPillButton(
                            text = "${playbackSpeed}x",
                            leadingIcon = Icons.Rounded.Speed,
                            hazeState = hazeState,
                            isSelected = playbackSpeed != 1.0f,
                            accentColor = GtaGold,
                            fontSize = 13.sp,
                            horizontalPadding = 15.dp,
                            verticalPadding = 10.dp,
                            onClick = {
                                bumpHud()
                                playbackSpeed = when (playbackSpeed) {
                                    1.0f -> 1.25f
                                    1.25f -> 1.5f
                                    1.5f -> 2.0f
                                    else -> 1.0f
                                }
                                exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
                            }
                        )

                        LiquidGlassPillButton(
                            text = "Audio (${audioTracks.size.coerceAtLeast(1)})",
                            leadingIcon = Icons.Rounded.GraphicEq,
                            hazeState = hazeState,
                            isSelected = showAudioDialog,
                            accentColor = GtaCyan,
                            fontSize = 13.sp,
                            horizontalPadding = 15.dp,
                            verticalPadding = 10.dp,
                            onClick = {
                                bumpHud()
                                showAudioDialog = !showAudioDialog
                            }
                        )

                        LiquidGlassPillButton(
                            text = if (isZoomFullscreen) "Fit" else "Fill",
                            leadingIcon = if (isZoomFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            hazeState = hazeState,
                            isSelected = isZoomFullscreen,
                            fontSize = 13.sp,
                            horizontalPadding = 15.dp,
                            verticalPadding = 10.dp,
                            onClick = {
                                bumpHud()
                                isZoomFullscreen = !isZoomFullscreen
                            }
                        )
                    }
                }
            }
        }

        // Liquid Glass Audio Track Modal
        AnimatedVisibility(
            visible = showAudioDialog,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                modifier = Modifier
                    .width(480.dp)
                    .liquidGlassSurface(
                        hazeState = hazeState,
                        shape = RoundedCornerShape(28.dp),
                        style = LiquidGlassPresets.modalGlassStyle,
                        isFocused = true,
                        accentColor = GtaCyan,
                        cornerRadius = 28.dp
                    )
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = GtaCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Audio & Spatial Output",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (audioTracks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Spatial Stereo Active (sample-30s.mp4 carries a single primary audio track).",
                            fontSize = 13.sp,
                            color = GtaTextSecondary
                        )
                    }
                } else {
                    audioTracks.forEach { track ->
                        Spacer(modifier = Modifier.height(8.dp))
                        LiquidGlassPillButton(
                            text = track.label,
                            leadingIcon = if (track.isSelected) Icons.Rounded.Check else Icons.Rounded.Audiotrack,
                            hazeState = hazeState,
                            isSelected = track.isSelected,
                            accentColor = GtaCyan,
                            onClick = {
                                val groups = exoPlayer.currentTracks.groups
                                if (track.groupIndex in groups.indices) {
                                    val mediaGroup = groups[track.groupIndex].mediaTrackGroup
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setOverrideForType(
                                            TrackSelectionOverride(mediaGroup, track.trackIndex)
                                        )
                                        .build()
                                }
                                showAudioDialog = false
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                LiquidGlassPillButton(
                    text = "Close",
                    hazeState = hazeState,
                    isPrimary = true,
                    onClick = { showAudioDialog = false }
                )
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
