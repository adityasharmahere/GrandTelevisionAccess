package com.project.grandtelevionaccess5.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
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
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.data.local.WatchProgressEntity
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.theme.*

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvTopNavigationBar(
    activeTab: String,
    activeProfile: ProfileEntity?,
    onNavigateHome: () -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateMyList: () -> Unit,
    onSwitchProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xCC07090E))
            .padding(horizontal = 40.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // GTA V Brand Logo
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "GTA ",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "V",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = GtaGreen
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(onClick = onNavigateHome) {
                Text(
                    text = if (activeTab == "home") "\u25CF Home" else "Home",
                    fontWeight = if (activeTab == "home") FontWeight.Bold else FontWeight.Normal
                )
            }
            Button(onClick = onNavigateSearch) {
                Text(
                    text = if (activeTab == "search") "\u25CF Search & Filters" else "Search & Filters",
                    fontWeight = if (activeTab == "search") FontWeight.Bold else FontWeight.Normal
                )
            }
            Button(onClick = onNavigateMyList) {
                Text(
                    text = if (activeTab == "mylist") "\u25CF My List" else "My List",
                    fontWeight = if (activeTab == "mylist") FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        Button(onClick = onSwitchProfile) {
            Text(text = "\u2605 ${activeProfile?.name ?: "Guest"} (Switch)")
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvMediaPosterCard(
    media: TmdbMediaDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .width(175.dp)
            .height(260.dp)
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
        AsyncImage(
            model = media.fullPosterUrl,
            contentDescription = media.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Bottom dark gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xCC000000), Color(0xF207090E)),
                        startY = 220f
                    )
                )
        )

        // Rating Badge Top-Right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .background(Color(0xCC000000), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Text(
                text = "\u2605 ${String.format("%.1f", media.voteAverage)}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = GtaGold
            )
        }

        // Media Type Pill Top-Left
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(
                    if (media.resolvedMediaType == "tv") Color(0xCC2563EB) else Color(0xCC16A34A),
                    RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Text(
                text = media.resolvedMediaType.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }

        // Title & Year at Bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = media.displayTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = media.displayYear,
                fontSize = 11.sp,
                color = GtaTextSecondary
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvContinueWatchingCard(
    progress: WatchProgressEntity,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val remainingSec = ((progress.durationMs - progress.positionMs).coerceAtLeast(0L)) / 1000L

    Box(
        modifier = Modifier
            .width(260.dp)
            .height(155.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(GtaCardBg)
            .border(
                BorderStroke(
                    width = if (isFocused) 3.dp else 1.dp,
                    color = if (isFocused) GtaGold else Color(0x33FFFFFF)
                ),
                RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = progress.backdropUrl,
            contentDescription = progress.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x44000000), Color(0xEE07090E))
                    )
                )
        )

        // Play Icon Badge Center
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(42.dp)
                .background(Color(0xCC000000), CircleShape)
                .border(1.5.dp, GtaGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "\u25B6", color = Color.White, fontSize = 16.sp)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text(
                text = progress.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${remainingSec}s remaining \u2022 Resume",
                fontSize = 11.sp,
                color = GtaGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            // Progress Bar Track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color(0x55FFFFFF), RoundedCornerShape(2.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.progressFraction)
                        .height(4.dp)
                        .background(GtaGreen, RoundedCornerShape(2.dp))
                )
            }
        }
    }
}