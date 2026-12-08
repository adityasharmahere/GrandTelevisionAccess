package com.project.grandtelevionaccess5.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.project.grandtelevionaccess5.presentation.theme.*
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
    val streamUrl = "https://samplelib.com/mp4/sample-30s.mp4"

    var isPlaying by remember { mutableStateOf(true) }
    var currentPosMs by remember { mutableStateOf(initialResumeMs) }
    var durationMs by remember { mutableStateOf(30_000L) }
    var isZoomFullscreen by remember { mutableStateOf(false) }
    var showAudioDialog by remember { mutableStateOf(false) }
    var audioTracks by remember { mutableStateOf<List<AudioTrackOption>>(emptyList()) }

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

    // Listen to player state & extract available audio tracks
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (exoPlayer.duration > 0) {
                    durationMs = exoPlayer.duration
                }
                // Inspect Media3 Audio Tracks
                val extracted = mutableListOf<AudioTrackOption>()
                val groups = exoPlayer.currentTracks.groups
                for (gIndex in groups.indices) {
                    val group = groups[gIndex]
                    if (group.type == C.TRACK_TYPE_AUDIO) {
                        for (tIndex in 0 until group.length) {
                            val format = group.getTrackFormat(tIndex)
                            val lang = format.language ?: "Default"
                            val mime = format.sampleMimeType ?: "audio/mp4a-latm"
                            val channels = if (format.channelCount > 0) "${format.channelCount}ch" else "Stereo"
                            extracted.add(
                                AudioTrackOption(
                                    label = "Track ${extracted.size + 1}: $lang ($mime \u2022 $channels)",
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

    // Periodic progress tracker & auto-save every 2 seconds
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false // We render TV D-Pad native overlay below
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
            modifier = Modifier.fillMaxSize()
        )

        // Top Bar Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xDD000000), Color.Transparent)
                    )
                )
                .padding(horizontal = 36.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "$subtitle  \u2022  Native Media3 ExoPlayer (sample-30s.mp4)",
                    fontSize = 13.sp,
                    color = GtaGreen
                )
            }
            Button(
                onClick = {
                    onSaveProgress(exoPlayer.currentPosition, durationMs)
                    onBack()
                }
            ) {
                Text(text = "\u2190 Back to Details")
            }
        }

        // Bottom D-Pad Transport Controls Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xEE07090E))
                    )
                )
                .padding(horizontal = 36.dp, vertical = 20.dp)
        ) {
            // Seek Progress Bar
            val progressFraction = if (durationMs > 0) {
                (currentPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatTime(currentPosMs),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = formatTime(durationMs),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GtaTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Color(0x55FFFFFF), RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(6.dp)
                        .background(GtaGreen, RoundedCornerShape(3.dp))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            val target = (exoPlayer.currentPosition - 5_000L).coerceAtLeast(0L)
                            exoPlayer.seekTo(target)
                            currentPosMs = target
                        }
                    ) {
                        Text(text = "\u23EA -5s")
                    }

                    Button(
                        onClick = {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            isPlaying = exoPlayer.isPlaying
                        }
                    ) {
                        Text(
                            text = if (isPlaying) "\u23F8 Pause" else "\u25B6 Play",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            val target = (exoPlayer.currentPosition + 5_000L).coerceAtMost(durationMs)
                            exoPlayer.seekTo(target)
                            currentPosMs = target
                        }
                    ) {
                        Text(text = "\u23E9 +5s")
                    }

                    Button(
                        onClick = {
                            exoPlayer.seekTo(0L)
                            exoPlayer.play()
                            currentPosMs = 0L
                        }
                    ) {
                        Text(text = "\u21BA Restart")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { showAudioDialog = !showAudioDialog }) {
                        Text(text = "Audio (${audioTracks.size.coerceAtLeast(1)})")
                    }

                    Button(onClick = { isZoomFullscreen = !isZoomFullscreen }) {
                        Text(text = if (isZoomFullscreen) "Fit Screen" else "Fullscreen Fill")
                    }
                }
            }
        }

        // Audio Track Selection Modal
        if (showAudioDialog) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(460.dp)
                    .background(GtaSurface, RoundedCornerShape(16.dp))
                    .border(2.dp, GtaGreen, RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Audio Track Selection",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (audioTracks.isEmpty()) {
                        Text(
                            text = "Default Stream Audio Active (sample-30s.mp4 contains no secondary audio stream).",
                            fontSize = 13.sp,
                            color = GtaTextSecondary
                        )
                    } else {
                        audioTracks.forEach { track ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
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
                            ) {
                                Text(text = if (track.isSelected) "\u2713 ${track.label}" else track.label)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { showAudioDialog = false }) {
                        Text(text = "Close")
                    }
                }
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