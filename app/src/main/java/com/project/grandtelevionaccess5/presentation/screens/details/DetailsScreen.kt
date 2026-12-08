package com.project.grandtelevionaccess5.presentation.screens.details

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.project.grandtelevionaccess5.data.local.WatchProgressEntity
import com.project.grandtelevionaccess5.data.remote.CastDto
import com.project.grandtelevionaccess5.data.remote.EpisodeDto
import com.project.grandtelevionaccess5.data.remote.TmdbDetailsDto
import com.project.grandtelevionaccess5.presentation.components.TvMediaPosterCard
import com.project.grandtelevionaccess5.presentation.theme.*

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
    if (isLoading || details == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GtaBlack),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Loading Title Details from TMDB...", fontSize = 22.sp, color = Color.White)
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        AsyncImage(
            model = details.fullBackdropUrl,
            contentDescription = details.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFA07090E), Color(0xEA07090E), Color(0xBB07090E))
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 48.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Top Hero Overview Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    AsyncImage(
                        model = details.fullPosterUrl,
                        contentDescription = details.displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(190.dp)
                            .height(280.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(14.dp))
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(GtaGreen, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (mediaType == "tv") "TV SERIES" else "FEATURE FILM",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black
                                )
                            }
                            Text(
                                text = "\u2605 ${String.format("%.1f", details.voteAverage)} TMDB   \u2022   ${details.displayDate}   \u2022   ${
                                    if (mediaType == "tv") "${details.numberOfSeasons ?: 1} Seasons"
                                    else "${details.runtime ?: 128} min"
                                }",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = GtaGold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = details.displayTitle,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Genre Tags
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            details.genres.orEmpty().forEach { genre ->
                                Box(
                                    modifier = Modifier
                                        .background(GtaCardBg, RoundedCornerShape(6.dp))
                                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(text = genre.name, fontSize = 12.sp, color = Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = details.overview ?: "No synopsis available.",
                            fontSize = 15.sp,
                            color = Color(0xFFE5E7EB),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        // Action Buttons Row
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            val hasResume = savedProgress != null && savedProgress.positionMs > 1500L
                            Button(
                                onClick = {
                                    val resumePos = if (hasResume) savedProgress!!.positionMs else 0L
                                    onPlayClick(
                                        if (mediaType == "tv") "S$selectedSeasonNumber:E1" else "Feature Film",
                                        resumePos
                                    )
                                }
                            ) {
                                val resumeSec = (savedProgress?.positionMs ?: 0L) / 1000L
                                Text(
                                    text = if (hasResume) "\u25B6 Resume (${resumeSec}s)" else "\u25B6 Play Now",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (hasResume) {
                                Button(
                                    onClick = {
                                        onPlayClick(
                                            if (mediaType == "tv") "S$selectedSeasonNumber:E1" else "Feature Film",
                                            0L
                                        )
                                    }
                                ) {
                                    Text(text = "\u21BA Start Over")
                                }
                            }

                            Button(onClick = onToggleWatchlist) {
                                Text(text = if (isInWatchlist) "\u2713 In My List" else "+ Add to My List")
                            }

                            Button(onClick = onBackClick) {
                                Text(text = "\u2190 Back")
                            }
                        }
                    }
                }
            }

            // CAST SECTION
            val castList = details.credits?.cast.orEmpty()
            if (castList.isNotEmpty()) {
                item {
                    Column {
                        Text(
                            text = "Top Billed Cast",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(castList.take(12)) { actor ->
                                CastMemberCard(actor = actor)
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
                        Text(
                            text = "Seasons & Episodes",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Season Selector Pills
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(validSeasons) { season ->
                                Button(onClick = { onSelectSeason(season.seasonNumber) }) {
                                    Text(
                                        text = if (selectedSeasonNumber == season.seasonNumber)
                                            "\u25CF ${season.name} (${season.episodeCount} Eps)"
                                        else "${season.name} (${season.episodeCount} Eps)"
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Episodes Horizontal Carousel
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(episodes) { ep ->
                                EpisodeCard(
                                    episode = ep,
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
                        Text(
                            text = "More Like This (Recommendations)",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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
private fun CastMemberCard(actor: CastDto) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .background(GtaCardBg, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = actor.fullProfileUrl,
            contentDescription = actor.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(GtaSurface)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = actor.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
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
private fun EpisodeCard(
    episode: EpisodeDto,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .width(270.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(GtaCardBg)
            .border(
                BorderStroke(
                    width = if (isFocused) 3.dp else 1.dp,
                    color = if (isFocused) GtaGreen else Color(0x33FFFFFF)
                ),
                RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
        ) {
            AsyncImage(
                model = episode.fullStillUrl,
                contentDescription = episode.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(Color(0xCC000000), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "\u25B6 Ep ${episode.episodeNumber} \u2022 ${episode.runtime ?: 45}m",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GtaGreen
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = episode.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = episode.overview ?: "Click to play this episode natively.",
                fontSize = 12.sp,
                color = GtaTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}