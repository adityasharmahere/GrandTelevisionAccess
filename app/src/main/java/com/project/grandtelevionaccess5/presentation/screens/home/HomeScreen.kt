package com.project.grandtelevionaccess5.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
fun HomeScreen(
    activeProfile: String,
    onMovieClick: (String) -> Unit,
    onSwitchProfile: () -> Unit
) {
    // TODO (Member 1 & 3): Replace sample rows with real TMDB API data via ViewModel
    val categories = listOf(
        "Continue Watching for $activeProfile" to listOf("The Big Score", "Vinewood Nights", "Los Santos Drift"),
        "Trending Today (TMDB)" to listOf("Dune: Part Two", "Oppenheimer", "The Batman", "Interstellar", "Inception"),
        "Popular TV Shows (TMDB)" to listOf("Breaking Bad", "Stranger Things", "The Boys", "Severance", "Shogun")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0F))
            .padding(horizontal = 48.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        // Top Navigation Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GTA V  |  Welcome, $activeProfile",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Button(onClick = onSwitchProfile) {
                    Text(text = "Switch Profile")
                }
            }
        }

        // Featured Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    Text(
                        text = "FEATURED PREMIERE",
                        fontSize = 12.sp,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Grand Heist: The Final Cut",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { onMovieClick("Grand Heist: The Final Cut") }) {
                        Text(text = "View Details & Play")
                    }
                }
            }
        }

        // Movie & TV Rows
        items(categories) { (categoryTitle, movies) ->
            Column {
                Text(
                    text = categoryTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(movies) { movieTitle ->
                        Button(
                            onClick = { onMovieClick(movieTitle) },
                            modifier = Modifier.size(width = 180.dp, height = 110.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = movieTitle, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
