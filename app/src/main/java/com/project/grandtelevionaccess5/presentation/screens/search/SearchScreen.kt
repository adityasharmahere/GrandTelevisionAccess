package com.project.grandtelevionaccess5.presentation.screens.search

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.data.remote.FallbackCatalog
import com.project.grandtelevionaccess5.data.remote.GenreDto
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.components.*
import com.project.grandtelevionaccess5.presentation.theme.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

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
    onSwitchProfile: () -> Unit,
    showTopNav: Boolean = true,
    externalNavHazeState: HazeState? = null,
    externalNavFocusRequester: FocusRequester? = null,
    externalContentFocusRequester: FocusRequester? = null
) {
    val internalNavHazeState = rememberHazeState()
    val navHazeState = externalNavHazeState ?: internalNavHazeState
    val bgHazeState = rememberHazeState()
    val internalNavFocusRequester = remember { FocusRequester() }
    val navFocusRequester = externalNavFocusRequester ?: internalNavFocusRequester
    val internalContentFocus = remember { FocusRequester() }
    val contentFocus = externalContentFocusRequester ?: internalContentFocus
    val firstChipFocus = remember { FocusRequester() }

    val availableGenres = genres.ifEmpty { FallbackCatalog.genres }
    val quickChips = listOf("Dune", "Oppenheimer", "Severance", "Breaking Bad", "Batman", "Interstellar")
    var searchFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        AmbientAuroraBackdrop(
            modifier = Modifier.hazeSource(state = bgHazeState),
            primaryOrb = GtaCyan,
            secondaryOrb = GtaViolet,
            tertiaryOrb = GtaMagenta
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = navHazeState)
                .padding(top = 86.dp, start = 44.dp, end = 44.dp)
        ) {
            // Spotlight Liquid Glass Search Bar (TV D-Pad Up returns to Nav, Down jumps to chips!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlassSurface(
                            hazeState = bgHazeState,
                            shape = RoundedCornerShape(18.dp),
                            isFocused = searchFocused,
                            accentColor = GtaCyan,
                            cornerRadius = 18.dp
                        )
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (searchFocused) GtaCyan else GtaTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Spotlight Search: Movies, TV Series, Cast...",
                                color = GtaTextSecondary,
                                fontSize = 15.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onQueryChange,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            cursorBrush = SolidColor(GtaCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusProperties {
                                    up = navFocusRequester
                                    down = firstChipFocus
                                }
                                .onPreviewKeyEvent { ev ->
                                    if (ev.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                                        when (ev.nativeKeyEvent.keyCode) {
                                            KeyEvent.KEYCODE_DPAD_UP -> {
                                                runCatching { navFocusRequester.requestFocus() }
                                                true
                                            }
                                            KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                runCatching { firstChipFocus.requestFocus() }
                                                true
                                            }
                                            else -> false
                                        }
                                    } else false
                                }
                                .onFocusChanged { searchFocused = it.isFocused }
                        )
                    }
                }

                if (searchQuery.isNotEmpty()) {
                    LiquidGlassPillButton(
                        text = "Clear",
                        leadingIcon = Icons.Rounded.Close,
                        hazeState = bgHazeState,
                        accentColor = GtaCrimson,
                        modifier = Modifier.focusProperties { up = navFocusRequester },
                        onClick = { onQueryChange("") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Showcase Demo Chips (Down from Nav Bar lands here first so remote browsing is instant!)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Text(
                        text = "Trending Searches:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GtaTextSecondary,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
                items(quickChips.size) { idx ->
                    val term = quickChips[idx]
                    LiquidGlassPillButton(
                        text = term,
                        hazeState = bgHazeState,
                        isSelected = searchQuery.equals(term, ignoreCase = true),
                        accentColor = GtaCyan,
                        fontSize = 12.sp,
                        horizontalPadding = 14.dp,
                        verticalPadding = 7.dp,
                        modifier = if (idx == 0) {
                            Modifier
                                .focusRequester(contentFocus)
                                .focusRequester(firstChipFocus)
                        } else Modifier,
                        onClick = {
                            onQueryChange(if (searchQuery.equals(term, ignoreCase = true)) "" else term)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Bar 1: Media Type, Rating & Sort
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    LiquidGlassPillButton(
                        text = "All",
                        leadingIcon = Icons.Rounded.AutoAwesome,
                        hazeState = bgHazeState,
                        isSelected = selectedMediaType == "all",
                        fontSize = 12.sp,
                        horizontalPadding = 15.dp,
                        verticalPadding = 8.dp,
                        onClick = { onMediaTypeChange("all") }
                    )
                }
                item {
                    LiquidGlassPillButton(
                        text = "Movies",
                        leadingIcon = Icons.Rounded.Movie,
                        hazeState = bgHazeState,
                        isSelected = selectedMediaType == "movie",
                        fontSize = 12.sp,
                        horizontalPadding = 15.dp,
                        verticalPadding = 8.dp,
                        onClick = { onMediaTypeChange("movie") }
                    )
                }
                item {
                    LiquidGlassPillButton(
                        text = "Series",
                        leadingIcon = Icons.Rounded.Tv,
                        hazeState = bgHazeState,
                        isSelected = selectedMediaType == "tv",
                        accentColor = GtaCyan,
                        fontSize = 12.sp,
                        horizontalPadding = 15.dp,
                        verticalPadding = 8.dp,
                        onClick = { onMediaTypeChange("tv") }
                    )
                }
                item {
                    LiquidGlassPillButton(
                        text = "7.5+ Rated",
                        leadingIcon = Icons.Rounded.Star,
                        hazeState = bgHazeState,
                        isSelected = selectedMinRating >= 7.5,
                        accentColor = GtaGold,
                        fontSize = 12.sp,
                        horizontalPadding = 15.dp,
                        verticalPadding = 8.dp,
                        onClick = { onMinRatingChange(if (selectedMinRating == 7.5) 0.0 else 7.5) }
                    )
                }
                item {
                    LiquidGlassPillButton(
                        text = "Popular",
                        leadingIcon = Icons.Rounded.Whatshot,
                        hazeState = bgHazeState,
                        isSelected = selectedSortBy == "popularity.desc",
                        fontSize = 12.sp,
                        horizontalPadding = 15.dp,
                        verticalPadding = 8.dp,
                        onClick = { onSortByChange("popularity.desc") }
                    )
                }
                item {
                    LiquidGlassPillButton(
                        text = "Top Rated",
                        leadingIcon = Icons.Rounded.WorkspacePremium,
                        hazeState = bgHazeState,
                        isSelected = selectedSortBy == "vote_average.desc",
                        accentColor = GtaGold,
                        fontSize = 12.sp,
                        horizontalPadding = 15.dp,
                        verticalPadding = 8.dp,
                        onClick = { onSortByChange("vote_average.desc") }
                    )
                }
                item {
                    LiquidGlassPillButton(
                        text = "Newest",
                        leadingIcon = Icons.Rounded.Schedule,
                        hazeState = bgHazeState,
                        isSelected = selectedSortBy == "primary_release_date.desc",
                        accentColor = GtaCyan,
                        fontSize = 12.sp,
                        horizontalPadding = 15.dp,
                        verticalPadding = 8.dp,
                        onClick = { onSortByChange("primary_release_date.desc") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Bar 2: Genres
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    LiquidGlassPillButton(
                        text = "All Genres",
                        hazeState = bgHazeState,
                        isSelected = selectedGenreId == null,
                        fontSize = 12.sp,
                        horizontalPadding = 14.dp,
                        verticalPadding = 7.dp,
                        onClick = { onGenreChange(null) }
                    )
                }
                items(availableGenres) { genre ->
                    LiquidGlassPillButton(
                        text = genre.name,
                        hazeState = bgHazeState,
                        isSelected = selectedGenreId == genre.id,
                        accentColor = GtaCyan,
                        fontSize = 12.sp,
                        horizontalPadding = 14.dp,
                        verticalPadding = 7.dp,
                        onClick = { onGenreChange(if (selectedGenreId == genre.id) null else genre.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Results Grid
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Searching 4K Catalog...", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GtaTextPrimary)
                }
            } else if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .liquidGlassSurface(
                                hazeState = bgHazeState,
                                shape = RoundedCornerShape(26.dp),
                                cornerRadius = 26.dp
                            )
                            .padding(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = GtaTextSecondary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No matching titles found",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = GtaTextPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        LiquidGlassPillButton(
                            text = "Reset All Filters",
                            leadingIcon = Icons.Rounded.Refresh,
                            hazeState = bgHazeState,
                            isPrimary = true,
                            onClick = {
                                onQueryChange("")
                                onMediaTypeChange("all")
                                onGenreChange(null)
                                onMinRatingChange(0.0)
                            }
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 176.dp),
                    contentPadding = PaddingValues(bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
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

        if (showTopNav) {
            TvTopNavigationBar(
                activeTab = "search",
                activeProfile = activeProfile,
                hazeState = navHazeState,
                navFocusRequester = navFocusRequester,
                downFocusRequester = contentFocus,
                onNavigateHome = onNavigateHome,
                onNavigateSearch = {},
                onNavigateMyList = onNavigateMyList,
                onSwitchProfile = onSwitchProfile,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
