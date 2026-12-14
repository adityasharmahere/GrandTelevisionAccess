package com.project.grandtelevionaccess5.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.project.grandtelevionaccess5.presentation.screens.details.DetailsScreen
import com.project.grandtelevionaccess5.presentation.screens.main.MainShellScreen
import com.project.grandtelevionaccess5.presentation.screens.player.PlayerScreen
import com.project.grandtelevionaccess5.presentation.screens.profiles.ProfileScreen
import com.project.grandtelevionaccess5.presentation.screens.splash.SplashScreen
import com.project.grandtelevionaccess5.presentation.viewmodel.GtaViewModel

private data class ActivePlaybackRequest(
    val mediaId: Int,
    val mediaType: String,
    val title: String,
    val subtitle: String,
    val posterUrl: String,
    val backdropUrl: String,
    val resumeMs: Long
)

@Composable
fun AppNavigation(gtaViewModel: GtaViewModel = viewModel()) {
    val navController = rememberNavController()

    val profiles by gtaViewModel.profiles.collectAsState()
    val activeProfile by gtaViewModel.activeProfile.collectAsState()
    val homeFeed by gtaViewModel.homeFeed.collectAsState()
    val isHomeLoading by gtaViewModel.isHomeLoading.collectAsState()
    val watchlist by gtaViewModel.activeWatchlist.collectAsState()
    val continueWatching by gtaViewModel.activeContinueWatching.collectAsState()

    val searchQuery by gtaViewModel.searchQuery.collectAsState()
    val selectedMediaType by gtaViewModel.selectedMediaType.collectAsState()
    val selectedGenreId by gtaViewModel.selectedGenreId.collectAsState()
    val selectedMinRating by gtaViewModel.selectedMinRating.collectAsState()
    val selectedSortBy by gtaViewModel.selectedSortBy.collectAsState()
    val searchResults by gtaViewModel.searchResults.collectAsState()
    val isSearchLoading by gtaViewModel.isSearchLoading.collectAsState()

    val currentDetails by gtaViewModel.currentDetails.collectAsState()
    val currentEpisodes by gtaViewModel.currentSeasonEpisodes.collectAsState()
    val selectedSeasonNumber by gtaViewModel.selectedSeasonNumber.collectAsState()
    val isDetailsLoading by gtaViewModel.isDetailsLoading.collectAsState()

    var playbackRequest by remember {
        mutableStateOf(
            ActivePlaybackRequest(
                mediaId = 693134,
                mediaType = "movie",
                title = "Dune: Part Two",
                subtitle = "Feature Film",
                posterUrl = "",
                backdropUrl = "",
                resumeMs = 0L
            )
        )
    }

    NavHost(
        navController = navController,
        startDestination = "splash",
        enterTransition = { fadeIn(animationSpec = tween(320)) + scaleIn(initialScale = 0.98f, animationSpec = tween(320)) },
        exitTransition = { fadeOut(animationSpec = tween(240)) },
        popEnterTransition = { fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.98f, animationSpec = tween(300)) },
        popExitTransition = { fadeOut(animationSpec = tween(240)) }
    ) {
        composable("splash") {
            SplashScreen(
                onSplashFinished = {
                    // Project Scope: Display profile selection on every launch
                    navController.navigate("profiles") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("profiles") {
            ProfileScreen(
                profiles = profiles,
                onProfileSelected = { profile ->
                    gtaViewModel.selectProfile(profile)
                    navController.navigate("home") {
                        popUpTo("profiles") { inclusive = false }
                    }
                },
                onCreateProfile = { name, color, tagline ->
                    gtaViewModel.createProfile(name, color, tagline)
                },
                onDeleteProfile = { profile ->
                    gtaViewModel.deleteProfile(profile)
                }
            )
        }

        composable("home") {
            MainShellScreen(
                activeProfile = activeProfile,
                homeFeed = homeFeed,
                isHomeLoading = isHomeLoading,
                continueWatching = continueWatching,
                watchlist = watchlist,
                searchQuery = searchQuery,
                selectedMediaType = selectedMediaType,
                selectedGenreId = selectedGenreId,
                selectedMinRating = selectedMinRating,
                selectedSortBy = selectedSortBy,
                searchResults = searchResults,
                isSearchLoading = isSearchLoading,
                onMediaClick = { id, type ->
                    navController.navigate("details/$type/$id")
                },
                onPlayDirect = { id, type, title, poster, backdrop ->
                    val saved = continueWatching.find { it.mediaId == id && it.mediaType == type }
                    playbackRequest = ActivePlaybackRequest(
                        mediaId = id,
                        mediaType = type,
                        title = title,
                        subtitle = if (type == "tv") "TV Series" else "Feature Film",
                        posterUrl = poster,
                        backdropUrl = backdrop,
                        resumeMs = saved?.positionMs ?: 0L
                    )
                    navController.navigate("player")
                },
                onGenreFromHomeClick = { genreId ->
                    gtaViewModel.updateGenreFilter(genreId)
                },
                onQueryChange = { gtaViewModel.updateSearchQuery(it) },
                onMediaTypeChange = { gtaViewModel.updateMediaTypeFilter(it) },
                onGenreChange = { gtaViewModel.updateGenreFilter(it) },
                onMinRatingChange = { gtaViewModel.updateMinRatingFilter(it) },
                onSortByChange = { gtaViewModel.updateSortBy(it) },
                onSwitchProfile = { navController.navigate("profiles") },
                onRetryHome = { gtaViewModel.refreshHomeFeed() }
            )
        }

        composable(
            route = "details/{mediaType}/{mediaId}",
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("mediaId") { type = NavType.IntType }
            )
        ) { entry ->
            val mediaType = entry.arguments?.getString("mediaType") ?: "movie"
            val mediaId = entry.arguments?.getInt("mediaId") ?: 693134

            LaunchedEffect(mediaId, mediaType) {
                gtaViewModel.loadDetails(mediaId, mediaType)
            }

            val inWatchlist = watchlist.any { it.mediaId == mediaId && it.mediaType == mediaType }
            val savedProgress = continueWatching.find { it.mediaId == mediaId && it.mediaType == mediaType }

            DetailsScreen(
                mediaType = mediaType,
                details = currentDetails,
                isLoading = isDetailsLoading,
                episodes = currentEpisodes,
                selectedSeasonNumber = selectedSeasonNumber,
                isInWatchlist = inWatchlist,
                savedProgress = savedProgress,
                onPlayClick = { subtitle, resumeMs ->
                    val det = currentDetails
                    if (det != null) {
                        playbackRequest = ActivePlaybackRequest(
                            mediaId = det.id,
                            mediaType = mediaType,
                            title = det.displayTitle,
                            subtitle = subtitle,
                            posterUrl = det.fullPosterUrl,
                            backdropUrl = det.fullBackdropUrl,
                            resumeMs = resumeMs
                        )
                        navController.navigate("player")
                    }
                },
                onToggleWatchlist = {
                    currentDetails?.let { gtaViewModel.toggleWatchlist(it, mediaType) }
                },
                onSelectSeason = { seasonNum ->
                    gtaViewModel.loadSeasonEpisodes(mediaId, seasonNum)
                },
                onRecommendationClick = { recId, recType ->
                    navController.navigate("details/$recType/$recId")
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("player") {
            PlayerScreen(
                title = playbackRequest.title,
                subtitle = playbackRequest.subtitle,
                initialResumeMs = playbackRequest.resumeMs,
                onSaveProgress = { posMs, durMs ->
                    gtaViewModel.savePlaybackProgress(
                        mediaId = playbackRequest.mediaId,
                        mediaType = playbackRequest.mediaType,
                        title = playbackRequest.title,
                        subtitle = playbackRequest.subtitle,
                        posterUrl = playbackRequest.posterUrl,
                        backdropUrl = playbackRequest.backdropUrl,
                        positionMs = posMs,
                        durationMs = durMs
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}