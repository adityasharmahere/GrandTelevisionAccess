package com.project.grandtelevionaccess5.presentation.screens.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.data.local.WatchProgressEntity
import com.project.grandtelevionaccess5.data.local.WatchlistEntity
import com.project.grandtelevionaccess5.data.remote.HomeFeedData
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.components.TvTopNavigationBar
import com.project.grandtelevionaccess5.presentation.screens.home.HomeScreen
import com.project.grandtelevionaccess5.presentation.screens.mylist.MyListScreen
import com.project.grandtelevionaccess5.presentation.screens.search.SearchScreen
import dev.chrisbanes.haze.rememberHazeState

/**
 * Unified Apple tvOS-style top-tab shell keeping TvTopNavigationBar mounted so
 * D-Pad Left/Right immediately switches between Home, Search & Filters, and My List
 * without dropping remote focus, while D-Pad Down enters the active screen's content.
 */
@Composable
fun MainShellScreen(
    activeProfile: ProfileEntity?,
    homeFeed: HomeFeedData?,
    isHomeLoading: Boolean,
    continueWatching: List<WatchProgressEntity>,
    watchlist: List<WatchlistEntity>,
    searchQuery: String,
    selectedMediaType: String,
    selectedGenreId: Int?,
    selectedMinRating: Double,
    selectedSortBy: String,
    searchResults: List<TmdbMediaDto>,
    isSearchLoading: Boolean,
    onMediaClick: (mediaId: Int, mediaType: String) -> Unit,
    onPlayDirect: (mediaId: Int, mediaType: String, title: String, poster: String, backdrop: String) -> Unit,
    onGenreFromHomeClick: (genreId: Int) -> Unit,
    onQueryChange: (String) -> Unit,
    onMediaTypeChange: (String) -> Unit,
    onGenreChange: (Int?) -> Unit,
    onMinRatingChange: (Double) -> Unit,
    onSortByChange: (String) -> Unit,
    onSwitchProfile: () -> Unit,
    onRetryHome: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf("home") }
    val navHazeState = rememberHazeState()
    val navFocusRequester = remember { FocusRequester() }
    val homeWatchFocus = remember { FocusRequester() }
    val searchContentFocus = remember { FocusRequester() }
    val myListContentFocus = remember { FocusRequester() }

    val currentDownFocus = when (activeTab) {
        "search" -> searchContentFocus
        "mylist" -> myListContentFocus
        else -> homeWatchFocus
    }

    BackHandler(enabled = activeTab != "home") {
        activeTab = "home"
        runCatching { navFocusRequester.requestFocus() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = activeTab,
            animationSpec = tween(durationMillis = 220),
            label = "mainTabCrossfade"
        ) { tab ->
            when (tab) {
                "search" -> SearchScreen(
                    activeProfile = activeProfile,
                    searchQuery = searchQuery,
                    selectedMediaType = selectedMediaType,
                    selectedGenreId = selectedGenreId,
                    selectedMinRating = selectedMinRating,
                    selectedSortBy = selectedSortBy,
                    genres = homeFeed?.genres.orEmpty(),
                    results = searchResults,
                    isLoading = isSearchLoading,
                    onQueryChange = onQueryChange,
                    onMediaTypeChange = onMediaTypeChange,
                    onGenreChange = onGenreChange,
                    onMinRatingChange = onMinRatingChange,
                    onSortByChange = onSortByChange,
                    onMediaClick = onMediaClick,
                    onNavigateHome = { activeTab = "home" },
                    onNavigateMyList = { activeTab = "mylist" },
                    onSwitchProfile = onSwitchProfile,
                    showTopNav = false,
                    externalNavHazeState = navHazeState,
                    externalNavFocusRequester = navFocusRequester,
                    externalContentFocusRequester = searchContentFocus
                )

                "mylist" -> MyListScreen(
                    activeProfile = activeProfile,
                    watchlist = watchlist,
                    onMediaClick = onMediaClick,
                    onNavigateHome = { activeTab = "home" },
                    onNavigateSearch = { activeTab = "search" },
                    onSwitchProfile = onSwitchProfile,
                    showTopNav = false,
                    externalNavHazeState = navHazeState,
                    externalNavFocusRequester = navFocusRequester,
                    externalContentFocusRequester = myListContentFocus
                )

                else -> HomeScreen(
                    activeProfile = activeProfile,
                    homeFeed = homeFeed,
                    isLoading = isHomeLoading,
                    continueWatching = continueWatching,
                    watchlist = watchlist,
                    onMediaClick = onMediaClick,
                    onPlayDirect = onPlayDirect,
                    onGenreClick = { genreId ->
                        onGenreFromHomeClick(genreId)
                        activeTab = "search"
                    },
                    onNavigateSearch = { activeTab = "search" },
                    onNavigateMyList = { activeTab = "mylist" },
                    onSwitchProfile = onSwitchProfile,
                    onRetry = onRetryHome,
                    showTopNav = false,
                    externalNavHazeState = navHazeState,
                    externalNavFocusRequester = navFocusRequester,
                    externalWatchFocusRequester = homeWatchFocus
                )
            }
        }

        // Persistent Floating Liquid Glass Nav Dock — Left/Right immediately switches screens!
        TvTopNavigationBar(
            activeTab = activeTab,
            activeProfile = activeProfile,
            hazeState = navHazeState,
            navFocusRequester = navFocusRequester,
            downFocusRequester = currentDownFocus,
            switchOnTabFocus = true,
            onNavigateHome = { activeTab = "home" },
            onNavigateSearch = { activeTab = "search" },
            onNavigateMyList = { activeTab = "mylist" },
            onSwitchProfile = onSwitchProfile,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
