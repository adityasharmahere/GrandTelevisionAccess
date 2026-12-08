package com.project.grandtelevionaccess5.presentation.screens.mylist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.data.local.WatchlistEntity
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.components.TvMediaPosterCard
import com.project.grandtelevionaccess5.presentation.components.TvTopNavigationBar
import com.project.grandtelevionaccess5.presentation.theme.*

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MyListScreen(
    activeProfile: ProfileEntity?,
    watchlist: List<WatchlistEntity>,
    onMediaClick: (Int, String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateSearch: () -> Unit,
    onSwitchProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        TvTopNavigationBar(
            activeTab = "mylist",
            activeProfile = activeProfile,
            onNavigateHome = onNavigateHome,
            onNavigateSearch = onNavigateSearch,
            onNavigateMyList = {},
            onSwitchProfile = onSwitchProfile
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 16.dp)
        ) {
            Text(
                text = "\u2605 ${activeProfile?.name ?: "Your"}'s Personal Watchlist",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "Saved locally to this profile \u2022 ${watchlist.size} titles",
                fontSize = 13.sp,
                color = GtaTextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))

            if (watchlist.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Your Watchlist is Empty",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Open any Movie or TV Show and select '+ Add to My List'",
                            fontSize = 14.sp,
                            color = GtaTextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onNavigateHome) {
                            Text(text = "Browse Home Catalog")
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
                    items(watchlist) { item ->
                        TvMediaPosterCard(
                            media = TmdbMediaDto(
                                id = item.mediaId,
                                title = item.title,
                                posterPath = item.posterUrl,
                                backdropPath = item.backdropUrl,
                                voteAverage = item.voteAverage,
                                releaseDate = item.releaseYear,
                                mediaType = item.mediaType
                            ),
                            onClick = { onMediaClick(item.mediaId, item.mediaType) }
                        )
                    }
                }
            }
        }
    }
}