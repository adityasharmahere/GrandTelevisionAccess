package com.project.grandtelevionaccess5.presentation.screens.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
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
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.data.local.WatchProgressEntity
import com.project.grandtelevionaccess5.data.local.WatchlistEntity
import com.project.grandtelevionaccess5.data.remote.HomeFeedData
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.components.*
import com.project.grandtelevionaccess5.presentation.theme.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import java.util.Locale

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
    onRetry: () -> Unit,
    showTopNav: Boolean = true,
    externalNavHazeState: HazeState? = null,
    externalNavFocusRequester: FocusRequester? = null,
    externalWatchFocusRequester: FocusRequester? = null
) {
    val internalNavHazeState = rememberHazeState()
    val navHazeState = externalNavHazeState ?: internalNavHazeState
    val bgHazeState = rememberHazeState()
    val internalNavFocusRequester = remember { FocusRequester() }
    val navFocusRequester = externalNavFocusRequester ?: internalNavFocusRequester
    val internalWatchFocusRequester = remember { FocusRequester() }
    val heroWatchFocusRequester = externalWatchFocusRequester ?: internalWatchFocusRequester

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        // Dedicated Ambient Aurora Backdrop source for genre pills & cards
        AmbientAuroraBackdrop(
            modifier = Modifier.hazeSource(state = bgHazeState),
            primaryOrb = GtaViolet,
            secondaryOrb = GtaCyan,
            tertiaryOrb = GtaMagenta
        )

        if (isLoading && homeFeed == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = navHazeState)
            ) {
                HomeGlassSkeleton(bgHazeState)
            }
        } else if (homeFeed != null) {
            val spotlightPool = remember(homeFeed) {
                (listOf(homeFeed.featuredBanner) + homeFeed.trendingToday)
                    .distinctBy { it.id }
                    .take(5)
            }
            var heroIndex by remember(spotlightPool) { mutableIntStateOf(0) }
            var isHeroInteracting by remember { mutableStateOf(false) }

            LaunchedEffect(spotlightPool, isHeroInteracting) {
                if (spotlightPool.size > 1 && !isHeroInteracting) {
                    while (true) {
                        delay(7500L)
                        heroIndex = (heroIndex + 1) % spotlightPool.size
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = navHazeState),
                contentPadding = PaddingValues(bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // 1. FULL-BLEED CINEMATIC HERO CAROUSEL
                item {
                    val activeHero = spotlightPool.getOrElse(heroIndex) { homeFeed.featuredBanner }
                    CinematicLiquidHero(
                        banner = activeHero,
                        index = heroIndex,
                        total = spotlightPool.size,
                        watchFocusRequester = heroWatchFocusRequester,
                        upFocusRequester = navFocusRequester,
                        onInteractionChanged = { isHeroInteracting = it },
                        onSelectIndex = { heroIndex = it },
                        onPlayClick = {
                            onPlayDirect(
                                activeHero.id,
                                activeHero.resolvedMediaType,
                                activeHero.displayTitle,
                                activeHero.fullPosterUrl,
                                activeHero.fullBackdropUrl
                            )
                        },
                        onDetailsClick = {
                            onMediaClick(activeHero.id, activeHero.resolvedMediaType)
                        }
                    )
                }

                // Optional Subtle Offline/Fallback Glass Pill
                if (homeFeed.statusMessage != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 44.dp)
                                .fillMaxWidth()
                                .liquidGlassSurface(
                                    hazeState = bgHazeState,
                                    shape = RoundedCornerShape(18.dp),
                                    accentColor = GtaGold,
                                    cornerRadius = 18.dp
                                )
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = GtaGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = homeFeed.statusMessage,
                                    fontSize = 13.sp,
                                    color = GtaGold,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            LiquidGlassPillButton(
                                text = "Retry Live Feed",
                                leadingIcon = Icons.Rounded.Refresh,
                                hazeState = bgHazeState,
                                accentColor = GtaGold,
                                fontSize = 12.sp,
                                horizontalPadding = 14.dp,
                                verticalPadding = 7.dp,
                                onClick = onRetry
                            )
                        }
                    }
                }

                // 2. CONTINUE WATCHING
                if (continueWatching.isNotEmpty()) {
                    item {
                        Column {
                            GlassSectionTitle(
                                title = "Continue Watching",
                                subtitle = "Synced instantly for ${activeProfile?.name ?: "You"}",
                                badge = "${continueWatching.size} ACTIVE",
                                modifier = Modifier.padding(horizontal = 44.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 44.dp),
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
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

                // 3. REAL HAZE-BLURRED LIQUID GLASS GENRE CAPSULES
                item {
                    Column {
                        GlassSectionTitle(
                            title = "Curated Genres",
                            subtitle = "Instant 4K catalog filtering • D-Pad ready",
                            modifier = Modifier.padding(horizontal = 44.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 44.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(homeFeed.genres) { genre ->
                                LiquidGlassPillButton(
                                    text = genre.name,
                                    leadingIcon = Icons.Rounded.LocalMovies,
                                    hazeState = bgHazeState,
                                    accentColor = GtaCyan,
                                    fontSize = 13.sp,
                                    horizontalPadding = 18.dp,
                                    verticalPadding = 10.dp,
                                    onClick = { onGenreClick(genre.id) }
                                )
                            }
                        }
                    }
                }

                // 4. MY LIST
                if (watchlist.isNotEmpty()) {
                    item {
                        MediaRowSection(
                            title = "${activeProfile?.name ?: "Your"}'s Watchlist",
                            badge = "${watchlist.size} SAVED",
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
                        badge = "TOP PICKS",
                        items = homeFeed.trendingToday,
                        onMediaClick = onMediaClick
                    )
                }

                // 6. TRENDING THIS WEEK
                item {
                    MediaRowSection(
                        title = "Trending This Week",
                        items = homeFeed.trendingWeek,
                        onMediaClick = onMediaClick
                    )
                }

                // 7. LATEST MOVIES
                item {
                    MediaRowSection(
                        title = "In Theaters & Premieres",
                        badge = "4K HDR",
                        items = homeFeed.latestMovies,
                        onMediaClick = onMediaClick
                    )
                }

                // 8. POPULAR MOVIES
                item {
                    MediaRowSection(
                        title = "Popular Movies",
                        items = homeFeed.popularMovies,
                        onMediaClick = onMediaClick
                    )
                }

                // 9. POPULAR TV SHOWS
                item {
                    MediaRowSection(
                        title = "Acclaimed Series",
                        items = homeFeed.popularTvShows,
                        onMediaClick = onMediaClick
                    )
                }

                // 10. ONGOING SHOWS
                item {
                    MediaRowSection(
                        title = "Ongoing TV Series",
                        items = homeFeed.ongoingShows,
                        onMediaClick = onMediaClick
                    )
                }

                // 11. AIRING TODAY
                item {
                    MediaRowSection(
                        title = "Airing Today",
                        items = homeFeed.airingToday,
                        onMediaClick = onMediaClick
                    )
                }

                // 12. UPCOMING MOVIES
                item {
                    MediaRowSection(
                        title = "Coming Soon",
                        items = homeFeed.upcomingMovies,
                        onMediaClick = onMediaClick
                    )
                }

                // 13. TOP RATED
                item {
                    MediaRowSection(
                        title = "Critically Acclaimed",
                        badge = "TMDB 4K",
                        items = homeFeed.topRated,
                        onMediaClick = onMediaClick
                    )
                }

                // 14. RECOMMENDATIONS
                item {
                    MediaRowSection(
                        title = "Selected For ${activeProfile?.name ?: "You"}",
                        items = homeFeed.recommendations,
                        onMediaClick = onMediaClick
                    )
                }
            }
        }

        // FLOATING LIQUID GLASS NAVIGATION BAR
        if (showTopNav) {
            TvTopNavigationBar(
                activeTab = "home",
                activeProfile = activeProfile,
                hazeState = navHazeState,
                navFocusRequester = navFocusRequester,
                downFocusRequester = heroWatchFocusRequester,
                onNavigateHome = {},
                onNavigateSearch = onNavigateSearch,
                onNavigateMyList = onNavigateMyList,
                onSwitchProfile = onSwitchProfile,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CinematicLiquidHero(
    banner: TmdbMediaDto,
    index: Int,
    total: Int,
    watchFocusRequester: FocusRequester,
    upFocusRequester: FocusRequester,
    onInteractionChanged: (Boolean) -> Unit,
    onSelectIndex: (Int) -> Unit,
    onPlayClick: () -> Unit,
    onDetailsClick: () -> Unit
) {
    val heroHazeState = rememberHazeState()
    val kenBurnsTransition = rememberInfiniteTransition(label = "kenBurns")
    val zoom by kenBurnsTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroZoom"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(445.dp)
            .clipToBounds()
            .onFocusChanged { onInteractionChanged(it.hasFocus) }
    ) {
        // Hero Backdrop marked as HazeSource so Hero Buttons & Pills blur the live movie poster behind them!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = heroHazeState)
        ) {
            Crossfade(
                targetState = banner.fullBackdropUrl,
                animationSpec = tween(durationMillis = 750),
                label = "heroBackdropCrossfade"
            ) { backdropUrl ->
                AsyncImage(
                    model = backdropUrl,
                    contentDescription = banner.displayTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                        }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEB04060A),
                                Color(0x9904060A),
                                Color(0x1E04060A),
                                Color.Transparent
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
                                Color(0x5504060A),
                                Color.Transparent,
                                Color(0x8804060A),
                                GtaBlack
                            )
                        )
                    )
            )
        }

        // Bottom-Left Hero Editorial Info
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.68f)
                .padding(start = 44.dp, bottom = 22.dp, end = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(GtaViolet, GtaCyan)),
                            CircleShape
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SPOTLIGHT #${index + 1}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                }

                // Real Haze-blurred Tech Specs Pill
                Row(
                    modifier = Modifier
                        .liquidGlassSurface(
                            hazeState = heroHazeState,
                            shape = CircleShape,
                            style = LiquidGlassPresets.crystalGlassStyle,
                            accentColor = GtaGold,
                            cornerRadius = 50.dp
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = GtaGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.1f", banner.voteAverage)}  •  ${banner.displayYear}  •  4K DOLBY VISION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Crossfade(targetState = banner.displayTitle, label = "heroTitle") { title ->
                Text(
                    text = title,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.8).sp,
                    lineHeight = 44.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = banner.overview.orEmpty(),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color(0xFFD5DCE6),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LiquidGlassPillButton(
                    text = "Watch Now",
                    leadingIcon = Icons.Rounded.PlayArrow,
                    hazeState = heroHazeState,
                    isPrimary = true,
                    accentColor = GtaViolet,
                    fontSize = 15.sp,
                    horizontalPadding = 24.dp,
                    verticalPadding = 12.dp,
                    modifier = Modifier
                        .focusRequester(watchFocusRequester)
                        .focusProperties { up = upFocusRequester },
                    onClick = onPlayClick
                )

                LiquidGlassPillButton(
                    text = "More Details",
                    leadingIcon = Icons.Rounded.Info,
                    hazeState = heroHazeState,
                    accentColor = GtaCyan,
                    fontSize = 14.sp,
                    horizontalPadding = 20.dp,
                    verticalPadding = 12.dp,
                    modifier = Modifier.focusProperties { up = upFocusRequester },
                    onClick = onDetailsClick
                )
            }
        }

        // Bottom-Right Real Haze Liquid Glass Page Indicator Dock
        if (total > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 44.dp, bottom = 28.dp)
                    .liquidGlassSurface(
                        hazeState = heroHazeState,
                        shape = CircleShape,
                        style = LiquidGlassPresets.navPillStyle,
                        cornerRadius = 50.dp
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(total) { dotIdx ->
                    val isCurrent = dotIdx == index
                    var dotFocused by remember { mutableStateOf(false) }
                    val dotWidth by animateDpAsState(
                        targetValue = if (isCurrent) 24.dp else 8.dp,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = 360f),
                        label = "dotWidth"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            dotFocused -> GtaCyan
                            isCurrent -> Color.White
                            else -> Color.White.copy(alpha = 0.38f)
                        },
                        animationSpec = tween(200),
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .width(dotWidth)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .onFocusChanged { dotFocused = it.isFocused }
                            .clickable { onSelectIndex(dotIdx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaRowSection(
    title: String,
    items: List<TmdbMediaDto>,
    badge: String? = null,
    onMediaClick: (Int, String) -> Unit
) {
    Column {
        GlassSectionTitle(
            title = title,
            badge = badge,
            modifier = Modifier.padding(horizontal = 44.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 44.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(items) { media ->
                TvMediaPosterCard(
                    media = media,
                    onClick = { onMediaClick(media.id, media.resolvedMediaType) }
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HomeGlassSkeleton(bgHazeState: HazeState) {
    val shimmerTransition = rememberInfiniteTransition(label = "skeleton")
    val alpha by shimmerTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeletonAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 100.dp, start = 44.dp, end = 44.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .liquidGlassSurface(
                    hazeState = bgHazeState,
                    shape = RoundedCornerShape(28.dp),
                    cornerRadius = 28.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Curating 4K Liquid Glass Cinema...",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = GtaTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Synchronizing Trending, Premieres & Top Rated",
                    fontSize = 13.sp,
                    color = GtaTextSecondary
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            repeat(5) {
                Box(
                    modifier = Modifier
                        .width(176.dp)
                        .height(250.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = alpha))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                )
            }
        }
    }
}
