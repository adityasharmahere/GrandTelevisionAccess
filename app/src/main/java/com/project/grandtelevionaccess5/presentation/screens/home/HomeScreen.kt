package com.project.grandtelevionaccess5.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.project.grandtelevionaccess5.data.local.WatchlistEntity
import com.project.grandtelevionaccess5.data.remote.HomeFeedData
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.components.*
import com.project.grandtelevionaccess5.presentation.theme.*

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(
    activeProfile: ProfileEntity?,
    homeFeed: HomeFeedData?,
    isLoading: Boolean,
    continueWatching: List<WatchProgressEntity>,
    watchlist: List<WatchlistEntity>,
    onMediaClick: (mediaId: Int, mediaType: String) -> Unit,
    onPlayDirect: (mediaId: Int, mediaType: String, title: String, poster: String, backdrop: String) -> Unit,
    onGenreClick: (genreId: Int) -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateMyList: () -> Unit,
    onSwitchProfile: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        TvTopNavigationBar(
            activeTab = "home",
            activeProfile = activeProfile,
            onNavigateHome = {},
            onNavigateSearch = onNavigateSearch,
            onNavigateMyList = onNavigateMyList,
            onSwitchProfile = onSwitchProfile
        )

        if (isLoading && homeFeed == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Loading TMDB Catalog...", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Fetching Trending, Popular, Ongoing, Upcoming & Top Rated", fontSize = 14.sp, color = GtaTextSecondary)
                }
            }
            return
        }

        val feed = homeFeed ?: return

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 40.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Optional API Status Notice if in Demo/Fallback mode
            if (feed.statusMessage != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .border(1.dp, GtaGold, RoundedCornerShape(10.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "${feed.statusMessage}", fontSize = 13.sp, color = GtaGold)
                        Button(onClick = onRetry) {
                            Text(text = "Retry API", fontSize = 12.sp)
                        }
                    }
                }
            }

            // 1. FEATURED HERO BANNER
            item {
                FeaturedHeroBanner(
                    banner = feed.featuredBanner,
                    onPlayClick = {
                        onPlayDirect(
                            feed.featuredBanner.id,
                            feed.featuredBanner.resolvedMediaType,
                            feed.featuredBanner.displayTitle,
                            feed.featuredBanner.fullPosterUrl,
                            feed.featuredBanner.fullBackdropUrl
                        )
                    },
                    onDetailsClick = {
                        onMediaClick(feed.featuredBanner.id, feed.featuredBanner.resolvedMediaType)
                    }
                )
            }

            // 2. CONTINUE WATCHING (Profile-Specific Progress)
            if (continueWatching.isNotEmpty()) {
                item {
                    Column {
                        SectionTitle(
                            title = "\u25B6 Continue Watching for ${activeProfile?.name ?: "You"}",
                            subtitle = "Pick up right where you left off"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(continueWatching) { item ->
                                TvContinueWatchingCard(
                                    progress = item,
                                    onClick = {
                                        onPlayDirect(
                                            item.mediaId,
                                            item.mediaType,
                                            item.title,
                                            item.posterUrl,
                                            item.backdropUrl
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 3. GENRES BAR (Interactive Discovery Chips)
            item {
                Column {
                    SectionTitle(title = "Browse by Genre", subtitle = "Select any genre to filter catalog")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(feed.genres) { genre ->
                            Button(onClick = { onGenreClick(genre.id) }) {
                                Text(text = genre.name, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // 4. MY LIST (Profile-Specific Watchlist)
            if (watchlist.isNotEmpty()) {
                item {
                    MediaRowSection(
                        title = "\u2605 My List (${activeProfile?.name})",
                        items = watchlist.map {
                            TmdbMediaDto(
                                id = it.mediaId,
                                title = it.title,
                                posterPath = it.posterUrl,
                                backdropPath = it.backdropUrl,
                                voteAverage = it.voteAverage,
                                releaseDate = it.releaseYear,
                                mediaType = it.mediaType
                            )
                        },
                        onMediaClick = onMediaClick
                    )
                }
            }

            // 5. TRENDING TODAY
            item {
                MediaRowSection(
                    title = "Trending Today",
                    items = feed.trendingToday,
                    onMediaClick = onMediaClick
                )
            }

            // 6. TRENDING THIS WEEK
            item {
                MediaRowSection(
                    title = "Trending This Week",
                    items = feed.trendingWeek,
                    onMediaClick = onMediaClick
                )
            }

            // 7. LATEST MOVIES (Now Playing)
            item {
                MediaRowSection(
                    title = "Latest Movies in Theaters",
                    items = feed.latestMovies,
                    onMediaClick = onMediaClick
                )
            }

            // 8. POPULAR MOVIES
            item {
                MediaRowSection(
                    title = "Popular Movies",
                    items = feed.popularMovies,
                    onMediaClick = onMediaClick
                )
            }

            // 9. POPULAR TV SHOWS
            item {
                MediaRowSection(
                    title = "Popular TV Shows",
                    items = feed.popularTvShows,
                    onMediaClick = onMediaClick
                )
            }

            // 10. ONGOING SHOWS (On The Air)
            item {
                MediaRowSection(
                    title = "Ongoing TV Series",
                    items = feed.ongoingShows,
                    onMediaClick = onMediaClick
                )
            }

            // 11. AIRING TODAY
            item {
                MediaRowSection(
                    title = "Airing Today",
                    items = feed.airingToday,
                    onMediaClick = onMediaClick
                )
            }

            // 12. UPCOMING MOVIES
            item {
                MediaRowSection(
                    title = "Upcoming Movies",
                    items = feed.upcomingMovies,
                    onMediaClick = onMediaClick
                )
            }

            // 13. TOP RATED
            item {
                MediaRowSection(
                    title = "Top Rated of All Time",
                    items = feed.topRated,
                    onMediaClick = onMediaClick
                )
            }

            // 14. RECOMMENDATIONS
            item {
                MediaRowSection(
                    title = "Recommended For ${activeProfile?.name ?: "You"}",
                    items = feed.recommendations,
                    onMediaClick = onMediaClick
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FeaturedHeroBanner(
    banner: TmdbMediaDto,
    onPlayClick: () -> Unit,
    onDetailsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(290.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GtaCardBg)
            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(20.dp))
    ) {
        AsyncImage(
            model = banner.fullBackdropUrl,
            contentDescription = banner.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xF507090E), Color(0xCC07090E), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.65f)
                .padding(28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(GtaGreen, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "FEATURED SPOTLIGHT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black
                    )
                }
                Text(
                    text = "\u2605 ${String.format("%.1f", banner.voteAverage)}  \u2022  ${banner.displayYear}  \u2022  4K HDR",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GtaGold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = banner.displayTitle,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = banner.overview ?: "",
                fontSize = 14.sp,
                color = Color(0xFFD1D5DB),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Button(onClick = onPlayClick) {
                    Text(text = "\u25B6 Play Now", fontWeight = FontWeight.Bold)
                }
                Button(onClick = onDetailsClick) {
                    Text(text = "More Details")
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SectionTitle(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = GtaTextSecondary
            )
        }
    }
}

@Composable
private fun MediaRowSection(
    title: String,
    items: List<TmdbMediaDto>,
    onMediaClick: (Int, String) -> Unit
) {
    Column {
        SectionTitle(title = title)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(items) { media ->
                TvMediaPosterCard(
                    media = media,
                    onClick = { onMediaClick(media.id, media.resolvedMediaType) }
                )
            }
        }
    }
}