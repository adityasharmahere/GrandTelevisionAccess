package com.project.grandtelevionaccess5.presentation.screens.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DetailsScreen(
    movieTitle: String,
    onPlayClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var addedToWatchlist by remember { mutableStateOf(false) }

    // TODO (Member 4): Fetch full movie synopsis, TMDB rating, cast, and seasons here
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0F))
            .padding(48.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = movieTitle,
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "â˜… 8.9/10 (TMDB)   â€¢   2026   â€¢   4K Ultra HD   â€¢   Action / Crime",
            fontSize = 16.sp,
            color = Color(0xFF4CAF50)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "This is a placeholder synopsis for $movieTitle. Member 4 will connect this screen to the TMDB Details endpoint to display real backdrops, cast lists, seasons, episodes, and recommendations.",
            fontSize = 18.sp,
            color = Color(0xFFD1D5DB),
            modifier = Modifier.fillMaxWidth(0.7f)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = onPlayClick) {
                Text(text = "â–¶ Play Now (30s Sample MP4)")
            }
            Button(onClick = { addedToWatchlist = !addedToWatchlist }) {
                Text(text = if (addedToWatchlist) "âœ“ In My Watchlist" else "+ Add to Watchlist")
            }
            Button(onClick = onBackClick) {
                Text(text = "â† Back")
            }
        }
    }
}
