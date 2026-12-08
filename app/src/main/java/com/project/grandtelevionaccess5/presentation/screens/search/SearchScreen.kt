package com.project.grandtelevionaccess5.presentation.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.data.remote.FallbackCatalog
import com.project.grandtelevionaccess5.data.remote.GenreDto
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.components.TvMediaPosterCard
import com.project.grandtelevionaccess5.presentation.components.TvTopNavigationBar
import com.project.grandtelevionaccess5.presentation.theme.*

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SearchScreen(
    activeProfile: ProfileEntity?,
    searchQuery: String,
    selectedMediaType: String,
    selectedGenreId: Int?,
    selectedMinRating: Double,
    selectedSortBy: String,
    genres: List<GenreDto>,
    results: List<TmdbMediaDto>,
    isLoading: Boolean,
    onQueryChange: (String) -> Unit,
    onMediaTypeChange: (String) -> Unit,
    onGenreChange: (Int?) -> Unit,
    onMinRatingChange: (Double) -> Unit,
    onSortByChange: (String) -> Unit,
    onMediaClick: (Int, String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateMyList: () -> Unit,
    onSwitchProfile: () -> Unit
) {
    val availableGenres = genres.ifEmpty { FallbackCatalog.genres }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        TvTopNavigationBar(
            activeTab = "search",
            activeProfile = activeProfile,
            onNavigateHome = onNavigateHome,
            onNavigateSearch = {},
            onNavigateMyList = onNavigateMyList,
            onSwitchProfile = onSwitchProfile
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 12.dp)
        ) {
            // Search Input Box + Quick Keyword Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(GtaCardBg, RoundedCornerShape(12.dp))
                        .border(1.5.dp, GtaGreen, RoundedCornerShape(12.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search movies, TV shows, or actors...",
                            color = GtaTextSecondary,
                            fontSize = 16.sp
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onQueryChange,
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        cursorBrush = SolidColor(GtaGreen),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    Button(onClick = { onQueryChange("") }) {
                        Text(text = "\u2715 Clear")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Bar 1: Media Type, Rating & Sort
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Button(onClick = { onMediaTypeChange("all") }) {
                        Text(text = if (selectedMediaType == "all") "\u25CF All Types" else "All Types")
                    }
                }
                item {
                    Button(onClick = { onMediaTypeChange("movie") }) {
                        Text(text = if (selectedMediaType == "movie") "\u25CF Movies Only" else "Movies Only")
                    }
                }
                item {
                    Button(onClick = { onMediaTypeChange("tv") }) {
                        Text(text = if (selectedMediaType == "tv") "\u25CF TV Shows Only" else "TV Shows Only")
                    }
                }
                item {
                    Button(onClick = { onMinRatingChange(if (selectedMinRating == 7.5) 0.0 else 7.5) }) {
                        Text(text = if (selectedMinRating >= 7.5) "\u2605 Rating 7.5+ \u2713" else "\u2605 Rating 7.5+")
                    }
                }
                item {
                    Button(onClick = { onSortByChange("popularity.desc") }) {
                        Text(text = if (selectedSortBy == "popularity.desc") "\u25CF Most Popular" else "Most Popular")
                    }
                }
                item {
                    Button(onClick = { onSortByChange("vote_average.desc") }) {
                        Text(text = if (selectedSortBy == "vote_average.desc") "\u25CF Highest Rated" else "Highest Rated")
                    }
                }
                item {
                    Button(onClick = { onSortByChange("primary_release_date.desc") }) {
                        Text(text = if (selectedSortBy == "primary_release_date.desc") "\u25CF Newest" else "Newest")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Bar 2: Genres
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Button(onClick = { onGenreChange(null) }) {
                        Text(text = if (selectedGenreId == null) "\u25CF All Genres" else "All Genres")
                    }
                }
                items(availableGenres) { genre ->
                    Button(onClick = { onGenreChange(if (selectedGenreId == genre.id) null else genre.id) }) {
                        Text(text = if (selectedGenreId == genre.id) "\u25CF ${genre.name}" else genre.name)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Results Grid
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Searching TMDB...", fontSize = 20.sp, color = Color.White)
                }
            } else if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "No matching titles found", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = {
                            onQueryChange("")
                            onMediaTypeChange("all")
                            onGenreChange(null)
                            onMinRatingChange(0.0)
                        }) {
                            Text(text = "Reset All Filters")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 175.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(results) { media ->
                        TvMediaPosterCard(
                            media = media,
                            onClick = { onMediaClick(media.id, media.resolvedMediaType) }
                        )
                    }
                }
            }
        }
    }
}