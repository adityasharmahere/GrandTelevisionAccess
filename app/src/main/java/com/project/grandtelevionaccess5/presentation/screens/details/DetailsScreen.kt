package com.project.grandtelevionaccess5.presentation.screens.details

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.project.grandtelevionaccess5.data.local.WatchProgressEntity
import com.project.grandtelevionaccess5.data.remote.CastDto
import com.project.grandtelevionaccess5.data.remote.EpisodeDto
import com.project.grandtelevionaccess5.data.remote.TmdbDetailsDto
import com.project.grandtelevionaccess5.presentation.components.*
import com.project.grandtelevionaccess5.presentation.theme.*
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import java.util.Locale

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DetailsScreen(
    mediaType: String,
    details: TmdbDetailsDto?,
    isLoading: Boolean,
    episodes: List<EpisodeDto>,
    selectedSeasonNumber: Int,
    isInWatchlist: Boolean,
    savedProgress: WatchProgressEntity?,
    onPlayClick: (subtitle: String, resumeMs: Long) -> Unit,
    onToggleWatchlist: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onRecommendationClick: (Int, String) -> Unit,
    onBackClick: () -> Unit
) {
    val hazeState = rememberHazeState()

    if (isLoading || details == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GtaBlack),
            contentAlignment = Alignment.Center
        ) {
            AmbientAuroraBackdrop()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .liquidGlassSurface(
                        hazeState = null,
                        shape = RoundedCornerShape(24.dp),
                        cornerRadius = 24.dp
                    )
                    .padding(horizontal = 36.dp, vertical = 24.dp)
            ) {
                Text(
                    text = "Loading Cinema Details...",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = GtaTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Fetching 4K metadata, cast & recommendations",
                    fontSize = 13.sp,
                    color = GtaTextSecondary
                )
            }
        }
        return
    }

    val kenBurns = rememberInfiniteTransition(label = "detailsKenBurns")
    val backdropScale by kenBurns.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "detailsBackdropZoom"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        // Blurred / Vignetted Cinema Backdrop Source for Haze
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
        ) {
            AsyncImage(
                model = details.fullBackdropUrl,
                contentDescription = details.displayTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = backdropScale
                        scaleY = backdropScale
                    }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFA04060A),
                                Color(0xDC04060A),
                                Color(0x8804060A)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x4404060A),
                                Color.Transparent,
                                Color(0xEE04060A)
                            )
                        )
                    )
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 48.dp, vertical = 34.dp),
            verticalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            // Top Floating Liquid Glass Hero Overview Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            hazeState = hazeState,
                            shape = RoundedCornerShape(28.dp),
                            style = LiquidGlassPresets.cardGlassStyle,
                            accentColor = GtaGreen,
                            cornerRadius = 28.dp
                        )
                        .padding(28.dp),
                    horizontalArrangement = Arrangement.spacedBy(30.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = details.fullPosterUrl,
                        contentDescription = details.displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(196.dp)
                            .height(290.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = 1.2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.14f))
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(listOf(GtaGreen, GtaCyan)),
                                        CircleShape
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (mediaType == "tv") "TV SERIES" else "FEATURE FILM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                    color = Color.Black
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f), CircleShape)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                    .padding(horizontal = 11.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = GtaGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", details.voteAverage)}  •  ${details.displayDate}  •  ${
                                        if (mediaType == "tv") "${details.numberOfSeasons ?: 1} Seasons"
                                        else "${details.runtime ?: 128} min"
                                    }",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.10f), CircleShape)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "4K DOLBY VISION",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = GtaCyan
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = details.displayTitle,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.8).sp,
                            lineHeight = 44.sp,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            details.genres.orEmpty().forEach { genre ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.10f), CircleShape)
                                        .border(0.8.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = genre.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GtaTextPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = details.overview ?: "No synopsis available.",
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = Color(0xFFE2E8F0),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            val hasResume = savedProgress != null && savedProgress.positionMs > 1500L
                            val resumeSec = (savedProgress?.positionMs ?: 0L) / 1000L

                            LiquidGlassPillButton(
                                text = if (hasResume) "Resume (${resumeSec}s)" else "Play Now",
                                leadingIcon = Icons.Rounded.PlayArrow,
                                hazeState = hazeState,
                                isPrimary = true,
                                fontSize = 13.sp,
                                horizontalPadding = 18.dp,
                                verticalPadding = 11.dp,
                                onClick = {
                                    val resumePos = if (hasResume) savedProgress!!.positionMs else 0L
                                    onPlayClick(
                                        if (mediaType == "tv") "S$selectedSeasonNumber:E1" else "Feature Film",
                                        resumePos
                                    )
                                }
                            )

                            if (hasResume) {
                                LiquidGlassPillButton(
                                    text = "Start Over",
                                    leadingIcon = Icons.Rounded.Replay,
                                    hazeState = hazeState,
                                    fontSize = 13.sp,
                                    horizontalPadding = 15.dp,
                                    verticalPadding = 11.dp,
                                    onClick = {
                                        onPlayClick(
                                            if (mediaType == "tv") "S$selectedSeasonNumber:E1" else "Feature Film",
                                            0L
                                        )
                                    }
                                )
                            }

                            LiquidGlassPillButton(
                                text = if (isInWatchlist) "In My List" else "Watchlist",
                                leadingIcon = if (isInWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                                hazeState = hazeState,
                                isSelected = isInWatchlist,
                                accentColor = GtaGold,
                                fontSize = 13.sp,
                                horizontalPadding = 15.dp,
                                verticalPadding = 11.dp,
                                onClick = onToggleWatchlist
                            )

                            LiquidGlassPillButton(
                                text = "Back",
                                leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                                hazeState = hazeState,
                                fontSize = 13.sp,
                                horizontalPadding = 15.dp,
                                verticalPadding = 11.dp,
                                onClick = onBackClick
                            )
                        }
                    }
                }
            }

            // CAST SECTION
            val castList = details.credits?.cast.orEmpty()
            if (castList.isNotEmpty()) {
                item {
                    Column {
                        GlassSectionTitle(title = "Top Billed Cast")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(castList.take(12)) { actor ->
                                CastMemberGlassCard(actor = actor, hazeState = hazeState)
                            }
                        }
                    }
                }
            }

            // TV SEASONS & EPISODES SECTION
            val validSeasons = details.seasons.orEmpty().filter { it.seasonNumber > 0 }
            if (mediaType == "tv" && validSeasons.isNotEmpty()) {
                item {
                    Column {
                        GlassSectionTitle(
                            title = "Seasons & Episodes",
                            badge = "${validSeasons.size} SEASONS"
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(validSeasons) { season ->
                                LiquidGlassPillButton(
                                    text = "${season.name} (${season.episodeCount})",
                                    hazeState = hazeState,
                                    isSelected = selectedSeasonNumber == season.seasonNumber,
                                    accentColor = GtaCyan,
                                    fontSize = 13.sp,
                                    horizontalPadding = 16.dp,
                                    verticalPadding = 9.dp,
                                    onClick = { onSelectSeason(season.seasonNumber) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            items(episodes) { ep ->
                                EpisodeGlassCard(
                                    episode = ep,
                                    hazeState = hazeState,
                                    onClick = {
                                        onPlayClick("S${ep.seasonNumber}:E${ep.episodeNumber} - ${ep.name}", 0L)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // RECOMMENDATIONS SECTION
            val recs = details.recommendations?.results.orEmpty()
            if (recs.isNotEmpty()) {
                item {
                    Column {
                        GlassSectionTitle(
                            title = "More Like This",
                            subtitle = "Curated based on tone, cast & cinematography"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            items(recs) { rec ->
                                TvMediaPosterCard(
                                    media = rec,
                                    onClick = { onRecommendationClick(rec.id, rec.resolvedMediaType) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CastMemberGlassCard(
    actor: CastDto,
    hazeState: dev.chrisbanes.haze.HazeState
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1f,
        animationSpec = AppleSpringSpec,
        label = "castScale"
    )

    Column(
        modifier = Modifier
            .width(132.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassSurface(
                hazeState = hazeState,
                shape = RoundedCornerShape(20.dp),
                isFocused = isFocused,
                accentColor = GtaCyan,
                cornerRadius = 20.dp
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { }
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = actor.fullProfileUrl,
            contentDescription = actor.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .border(
                    width = if (isFocused) 2.dp else 1.dp,
                    color = Color.White.copy(alpha = if (isFocused) 0.85f else 0.35f),
                    shape = CircleShape
                )
                .background(GtaSurface)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = actor.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = GtaTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = actor.character ?: "Cast",
            fontSize = 11.sp,
            color = GtaTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EpisodeGlassCard(
    episode: EpisodeDto,
    hazeState: dev.chrisbanes.haze.HazeState,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = AppleSpringSpec,
        label = "episodeScale"
    )

    Column(
        modifier = Modifier
            .width(284.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassSurface(
                hazeState = hazeState,
                shape = RoundedCornerShape(20.dp),
                isFocused = isFocused,
                accentColor = GtaViolet,
                cornerRadius = 20.dp
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            AsyncImage(
                model = episode.fullStillUrl,
                contentDescription = episode.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC04060A))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xAA06090F), CircleShape)
                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = GtaGreen,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Ep ${episode.episodeNumber}  •  ${episode.runtime ?: 45}m",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = episode.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GtaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = episode.overview ?: "Select to begin 4K playback.",
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = GtaTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
